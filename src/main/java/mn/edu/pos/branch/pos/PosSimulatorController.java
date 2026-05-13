package mn.edu.pos.branch.pos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * POS Simulator API
 *
 * POS терминалын ажиллагааг дуурайна.
 * Барааны кодыг уншуулахад SQLite-д хадгалж,
 * branch server-т дамжуулна. Офлайн үед автоматаар retry хийнэ.
 */
@RestController
@RequestMapping("/api/pos")
@Tag(name = "POS Simulator", description = "POS терминалын offline/online симулятор")
public class PosSimulatorController {

    private final PosSimulatorService posService;

    public PosSimulatorController(PosSimulatorService posService) {
        this.posService = posService;
    }

    /**
     * POST /api/pos/sale
     *
     * Борлуулалт хийнэ. UUID-г сервер тал үүсгэдэг тул POS нь UUID илгээх шаардлагагүй.
     * Offline үед SQLite-д хадгалагдаж, сервер буцахад auto-retry хийнэ.
     */
    @PostMapping("/sale")
    @Operation(
        summary = "POS борлуулалт хийх",
        description = "Офлайн үед SQLite-д хадгалаад, онлайн болмогц автоматаар sync хийнэ"
    )
    public ResponseEntity<PosSubmitResult> submitSale(
            @Valid @RequestBody PosSaleRequest request) {
        PosSubmitResult result = posService.submitSale(request);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/pos/status
     *
     * SQLite-д хүлээж буй (sync хийгдээгүй) борлуулалтын тоог харуулна.
     */
    @GetMapping("/status")
    @Operation(summary = "Offline queue байдал", description = "SQLite-д хүлээж буй борлуулалтын тоо")
    public ResponseEntity<Map<String, Object>> status() {
        int pending = posService.pendingCount();
        return ResponseEntity.ok(Map.of(
            "pendingOfflineSales", pending,
            "status", pending == 0 ? "all_synced" : "has_offline_queue"
        ));
    }

    /**
     * DELETE /api/pos/clean
     *
     * Sync хийгдсэн борлуулалтуудыг SQLite-аас устгана (хуучин мэдээлэл цэвэрлэх).
     */
    @DeleteMapping("/clean")
    @Operation(summary = "Sync хийгдсэн бичлэгүүд устгах")
    public ResponseEntity<Map<String, Object>> clean() {
        int deleted = posService.cleanSynced();
        return ResponseEntity.ok(Map.of("deletedCount", deleted));
    }
}