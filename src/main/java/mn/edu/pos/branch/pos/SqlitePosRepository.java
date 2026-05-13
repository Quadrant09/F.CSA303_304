package mn.edu.pos.branch.pos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * SQLite Repository — POS терминалын локал өгөгдлийн сан.
 *
 * Branch server унтарсан үед борлуулалтыг энд хадгалж,
 * сервер буцаж ирэхэд retry-гаар дамжуулна.
 * JPA ашигладаггүй — шууд JDBC ашигладаг (SQLite JPA dialect нь хязгаарлагдмал).
 */
@Repository
public class SqlitePosRepository {

    private static final Logger log = LoggerFactory.getLogger(SqlitePosRepository.class);

    private final String dbPath;

    public SqlitePosRepository(@Value("${pos.sqlite.path:pos_local.db}") String dbPath) {
        this.dbPath = dbPath;
        initSchema();
    }

    /** SQLite холболт нээнэ */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    /**
     * SQLite хүснэгт үүсгэнэ (програм анх эхлэхэд нэг удаа дуудагдана).
     * Хэрэв хүснэгт байгаа бол алгасна (IF NOT EXISTS).
     */
    private void initSchema() {
        String sql = """
            CREATE TABLE IF NOT EXISTS pos_local_sale (
                id               TEXT PRIMARY KEY,
                branch_id        INTEGER NOT NULL,
                pos_id           INTEGER NOT NULL,
                payment_type_id  INTEGER NOT NULL,
                total_amount     REAL NOT NULL,
                items_json       TEXT NOT NULL,
                created_at       TEXT NOT NULL,
                synced           INTEGER NOT NULL DEFAULT 0,
                retry_count      INTEGER NOT NULL DEFAULT 0
            )
            """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("[POS SQLite] Schema initialized at: {}", dbPath);
        } catch (SQLException e) {
            log.error("[POS SQLite] Schema init failed", e);
        }
    }

    /**
     * Борлуулалтыг SQLite-д хадгална.
     * Branch server-т хүрч чадаагүй тохиолдолд энд хадгалаад retry хийнэ.
     */
    public void save(PosLocalSale sale) {
        String sql = """
            INSERT OR IGNORE INTO pos_local_sale
            (id, branch_id, pos_id, payment_type_id,
             total_amount, items_json, created_at, synced, retry_count)
            VALUES (?, ?, ?, ?, ?, ?, ?, 0, 0)
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sale.getId().toString());
            ps.setInt(2, sale.getBranchId());
            ps.setInt(3, sale.getPosId());
            ps.setInt(4, sale.getPaymentTypeId());
            ps.setDouble(5, sale.getTotalAmount().doubleValue());
            ps.setString(6, sale.getItemsJson());
            ps.setString(7, sale.getCreatedAt().toString());
            ps.executeUpdate();
            log.info("[POS SQLite] Saved locally: {}", sale.getId());
        } catch (SQLException e) {
            log.error("[POS SQLite] Save failed: {}", e.getMessage());
        }
    }

    /**
     * Sync хийгдээгүй (synced = 0) борлуулалтуудыг буцаана.
     * Retry механизм дуудах үед ашиглагдана.
     */
    public List<PosLocalSale> findUnsynced() {
        String sql = "SELECT * FROM pos_local_sale WHERE synced = 0 ORDER BY created_at";
        List<PosLocalSale> result = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("[POS SQLite] findUnsynced failed", e);
        }
        return result;
    }

    /**
     * Амжилттай sync хийсний дараа synced = 1 болгоно.
     */
    public void markSynced(UUID id) {
        String sql = "UPDATE pos_local_sale SET synced = 1 WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
            log.info("[POS SQLite] Marked synced: {}", id);
        } catch (SQLException e) {
            log.error("[POS SQLite] markSynced failed", e);
        }
    }

    /**
     * Retry тоог нэмэгдүүлнэ. Хэт олон retry хийсэн бол алгасна.
     */
    public void incrementRetry(UUID id) {
        String sql = "UPDATE pos_local_sale SET retry_count = retry_count + 1 WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("[POS SQLite] incrementRetry failed", e);
        }
    }

    /** Sync хийгдсэн борлуулалтуудыг устгана (хуучин мэдээлэл цэвэрлэх) */
    public int deleteSynced() {
        String sql = "DELETE FROM pos_local_sale WHERE synced = 1";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            log.error("[POS SQLite] deleteSynced failed", e);
            return 0;
        }
    }

    private PosLocalSale mapRow(ResultSet rs) throws SQLException {
        PosLocalSale s = new PosLocalSale();
        s.setId(UUID.fromString(rs.getString("id")));
        s.setBranchId(rs.getInt("branch_id"));
        s.setPosId(rs.getInt("pos_id"));
        s.setPaymentTypeId(rs.getInt("payment_type_id"));
        s.setTotalAmount(BigDecimal.valueOf(rs.getDouble("total_amount")));
        s.setItemsJson(rs.getString("items_json"));
        s.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        s.setSynced(rs.getInt("synced") == 1);
        s.setRetryCount(rs.getInt("retry_count"));
        return s;
    }
}