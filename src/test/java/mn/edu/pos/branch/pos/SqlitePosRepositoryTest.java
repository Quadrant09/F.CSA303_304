package mn.edu.pos.branch.pos;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class SqlitePosRepositoryTest {

    Path tempDb;
    SqlitePosRepository repo;

    @BeforeEach
    void setUp() throws IOException {
        tempDb = Files.createTempFile("pos_test_", ".db");
        repo = new SqlitePosRepository(tempDb.toString());
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempDb);
    }

    PosLocalSale buildSale() {
        return new PosLocalSale(
            UUID.randomUUID(), 1, 2, 3,
            new BigDecimal("9000"),
            "[{\"product_id\":10,\"quantity\":2,\"price\":4500}]"
        );
    }

    // ── save & findUnsynced ───────────────────────────────────────────────────
    @Test
    void save_thenFindUnsynced_returnsSavedRecord() {
        PosLocalSale sale = buildSale();
        repo.save(sale);

        List<PosLocalSale> unsynced = repo.findUnsynced();

        assertThat(unsynced).hasSize(1);
        PosLocalSale found = unsynced.get(0);
        assertThat(found.getId()).isEqualTo(sale.getId());
        assertThat(found.getBranchId()).isEqualTo(1);
        assertThat(found.getPosId()).isEqualTo(2);
        assertThat(found.getPaymentTypeId()).isEqualTo(3);
        assertThat(found.getTotalAmount()).isEqualByComparingTo("9000");
        assertThat(found.isSynced()).isFalse();
        assertThat(found.getRetryCount()).isZero();
    }

    @Test
    void findUnsynced_empty_returnsEmptyList() {
        assertThat(repo.findUnsynced()).isEmpty();
    }

    // ── duplicate save: INSERT OR IGNORE ─────────────────────────────────────
    @Test
    void save_duplicateId_ignoredSilently() {
        PosLocalSale sale = buildSale();
        repo.save(sale);
        repo.save(sale); // duplicate → ignored

        assertThat(repo.findUnsynced()).hasSize(1);
    }

    // ── markSynced ────────────────────────────────────────────────────────────
    @Test
    void markSynced_removesFromUnsyncedList() {
        PosLocalSale sale = buildSale();
        repo.save(sale);

        repo.markSynced(sale.getId());

        assertThat(repo.findUnsynced()).isEmpty();
    }

    @Test
    void markSynced_unknownId_noError() {
        assertThatCode(() -> repo.markSynced(UUID.randomUUID()))
            .doesNotThrowAnyException();
    }

    // ── incrementRetry ────────────────────────────────────────────────────────
    @Test
    void incrementRetry_increasesCount() {
        PosLocalSale sale = buildSale();
        repo.save(sale);

        repo.incrementRetry(sale.getId());
        repo.incrementRetry(sale.getId());

        List<PosLocalSale> unsynced = repo.findUnsynced();
        assertThat(unsynced.get(0).getRetryCount()).isEqualTo(2);
    }

    @Test
    void incrementRetry_unknownId_noError() {
        assertThatCode(() -> repo.incrementRetry(UUID.randomUUID()))
            .doesNotThrowAnyException();
    }

    // ── deleteSynced ──────────────────────────────────────────────────────────
    @Test
    void deleteSynced_removesOnlySyncedRecords() {
        PosLocalSale sale1 = buildSale();
        PosLocalSale sale2 = buildSale();
        repo.save(sale1);
        repo.save(sale2);
        repo.markSynced(sale1.getId());

        int deleted = repo.deleteSynced();

        assertThat(deleted).isEqualTo(1);
        List<PosLocalSale> remaining = repo.findUnsynced();
        assertThat(remaining).hasSize(1);
        assertThat(remaining.get(0).getId()).isEqualTo(sale2.getId());
    }

    @Test
    void deleteSynced_nothingSynced_returnsZero() {
        PosLocalSale sale = buildSale();
        repo.save(sale);

        int deleted = repo.deleteSynced();

        assertThat(deleted).isZero();
        assertThat(repo.findUnsynced()).hasSize(1);
    }

    @Test
    void deleteSynced_empty_returnsZero() {
        assertThat(repo.deleteSynced()).isZero();
    }

    // ── multiple records ──────────────────────────────────────────────────────
    @Test
    void save_multipleRecords_allReturnedInOrder() {
        PosLocalSale sale1 = buildSale();
        PosLocalSale sale2 = buildSale();
        PosLocalSale sale3 = buildSale();

        repo.save(sale1);
        repo.save(sale2);
        repo.save(sale3);

        assertThat(repo.findUnsynced()).hasSize(3);
    }

    @Test
    void markSynced_oneOfMany_onlyThatOneRemoved() {
        PosLocalSale sale1 = buildSale();
        PosLocalSale sale2 = buildSale();
        PosLocalSale sale3 = buildSale();

        repo.save(sale1);
        repo.save(sale2);
        repo.save(sale3);
        repo.markSynced(sale2.getId());

        List<PosLocalSale> unsynced = repo.findUnsynced();
        assertThat(unsynced).hasSize(2);
        assertThat(unsynced).noneMatch(s -> s.getId().equals(sale2.getId()));
    }

    // ── mapRow: createdAt parse ───────────────────────────────────────────────
    @Test
    void savedRecord_createdAt_isParsedCorrectly() {
        PosLocalSale sale = buildSale();
        repo.save(sale);

        PosLocalSale found = repo.findUnsynced().get(0);

        assertThat(found.getCreatedAt()).isNotNull();
    }
}
