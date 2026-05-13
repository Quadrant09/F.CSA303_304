package mn.edu.pos.branch.pos;

import com.fasterxml.jackson.databind.ObjectMapper;
import mn.edu.pos.branch.dto.request.CreateSaleRequest;
import mn.edu.pos.branch.dto.request.SaleItemRequest;
import mn.edu.pos.branch.dto.response.CreateSaleResponse;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.service.SaleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * POS Simulator Service
 *
 * POS терминалын offline ажиллагааг дуурайна:
 *  1. Барааны кодыг уншуулна
 *  2. Борлуулалтыг ЭХЛЭЭД локал SQLite-д хадгална
 *  3. Branch server-т илгээхийг оролдоно
 *  4. Сервер унтарсан бол SQLite-д synced=false хэвээр үлдэнэ
 *  5. Scheduler 30 секунд тутам retry хийнэ
 */
@Service
@EnableScheduling
public class PosSimulatorService {

    private static final Logger log = LoggerFactory.getLogger(PosSimulatorService.class);
    private static final int MAX_RETRY = 5;

    private final SqlitePosRepository sqliteRepo;
    private final SaleService saleService;
    private final ObjectMapper objectMapper;

    public PosSimulatorService(SqlitePosRepository sqliteRepo,
                               SaleService saleService,
                               ObjectMapper objectMapper) {
        this.sqliteRepo = sqliteRepo;
        this.saleService = saleService;
        this.objectMapper = objectMapper;
    }

    /**
     * POS-аас борлуулалт хийх үндсэн метод.
     *
     * Алхамууд:
     *  1. UUID үүсгэнэ (idempotency key)
     *  2. Борлуулалтыг SQLite-д хадгална (offline backup)
     *  3. Branch server-т (SaleService) дамжуулна
     *  4. Амжилттай бол SQLite-д synced=true болгоно
     *  5. Алдаа гарвал SQLite-д үлдэнэ → retry дараа хийнэ
     */
    public PosSubmitResult submitSale(PosSaleRequest request) {
        UUID saleId = UUID.randomUUID();

        // Step 1: JSON items serialize
        String itemsJson;
        try {
            itemsJson = objectMapper.writeValueAsString(request.getItems());
        } catch (Exception e) {
            return PosSubmitResult.error("JSON serialize алдаа: " + e.getMessage());
        }

        // Step 2: SQLite-д хадгална (офлайн нөхцөлд ч мэдээлэл хадгалагдана)
        PosLocalSale localSale = new PosLocalSale(
            saleId,
            request.getBranchId(),
            request.getPosId(),
            request.getPaymentTypeId(),
            request.getTotalAmount(),
            itemsJson
        );
        sqliteRepo.save(localSale);
        log.info("[POS] Локал SQLite-д хадгаллаа: {}", saleId);

        // Step 3: Branch server-т илгээхийг оролдоно
        return trySync(saleId, request, itemsJson);
    }

    /**
     * Branch server-т синхрончлохыг оролдоно.
     * Онлайн үед шууд, офлайн үед retry-гаар.
     */
    private PosSubmitResult trySync(UUID saleId, PosSaleRequest req, String itemsJson) {
        try {
            CreateSaleRequest saleReq = buildSaleRequest(saleId, req);
            CreateSaleResponse resp = saleService.createSale(saleReq);

            // Амжилттай → SQLite-д synced болгоно
            sqliteRepo.markSynced(saleId);
            log.info("[POS] Branch server-т амжилттай илгээлээ: {} ({})",
                saleId, resp.getStatus());

            return PosSubmitResult.success(saleId, resp.getStatus(), true);

        } catch (ResourceNotFoundException | IllegalArgumentException e) {
            // Бизнесийн алдаа — retry хийхгүй
            log.error("[POS] Бизнесийн алдаа (retry хийхгүй): {}", e.getMessage());
            return PosSubmitResult.error(e.getMessage());

        } catch (Exception e) {
            // Сервер унтарсан эсвэл сүлжээний алдаа — SQLite-д хадгалаад retry хийнэ
            log.warn("[POS] Branch server хүрэхгүй байна. " +
                     "SQLite-д хадгалагдлаа, retry хийнэ: {}", e.getMessage());
            return PosSubmitResult.success(saleId, "queued_offline", false);
        }
    }

    /**
     * Scheduled Retry — 30 секунд тутам sync хийгдээгүй борлуулалтуудыг дахин илгээнэ.
     *
     * Observer pattern-тэй хослуулан ашиглавал сервер буцаж ирсэн мэдэгдлийг
     * автоматаар авч retry хийх боломжтой.
     */
    @Scheduled(fixedDelay = 30_000)   // 30 секунд тутам
    public void retryUnsynced() {
        List<PosLocalSale> unsynced = sqliteRepo.findUnsynced();
        if (unsynced.isEmpty()) return;

        log.info("[POS Retry] {} ширхэг sync хийгдээгүй борлуулалт олдлоо", unsynced.size());

        for (PosLocalSale local : unsynced) {
            if (local.getRetryCount() >= MAX_RETRY) {
                log.warn("[POS Retry] Хэт олон retry: {} ({}x) — алгасав",
                    local.getId(), local.getRetryCount());
                continue;
            }

            try {
                List<SaleItemRequest> items = objectMapper.readValue(
                    local.getItemsJson(),
                    objectMapper.getTypeFactory()
                        .constructCollectionType(List.class, SaleItemRequest.class));

                CreateSaleRequest req = new CreateSaleRequest();
                req.setId(local.getId());
                req.setBranchId(local.getBranchId());
                req.setPosId(local.getPosId());
                req.setPaymentTypeId(local.getPaymentTypeId());
                req.setTotalAmount(local.getTotalAmount());
                req.setItems(items);

                saleService.createSale(req);
                sqliteRepo.markSynced(local.getId());
                log.info("[POS Retry] Амжилттай sync: {}", local.getId());

            } catch (Exception e) {
                sqliteRepo.incrementRetry(local.getId());
                log.warn("[POS Retry] Дахин алдаа ({}x): {} — {}",
                    local.getRetryCount() + 1, local.getId(), e.getMessage());
            }
        }
    }

    /** SQLite-д хадгалагдсан, sync хийгдсэн бичлэгүүдийг цэвэрлэнэ */
    public int cleanSynced() {
        int deleted = sqliteRepo.deleteSynced();
        log.info("[POS] {} sync хийгдсэн бичлэг устгагдлаа", deleted);
        return deleted;
    }

    /** SQLite-д хэдэн борлуулалт хүлээж байгааг буцаана */
    public int pendingCount() {
        return sqliteRepo.findUnsynced().size();
    }

    private CreateSaleRequest buildSaleRequest(UUID id, PosSaleRequest req) {
        CreateSaleRequest r = new CreateSaleRequest();
        r.setId(id);
        r.setBranchId(req.getBranchId());
        r.setPosId(req.getPosId());
        r.setPaymentTypeId(req.getPaymentTypeId());
        r.setTotalAmount(req.getTotalAmount());
        r.setItems(req.getItems());
        return r;
    }
}