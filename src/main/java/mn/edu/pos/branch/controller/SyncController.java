package mn.edu.pos.branch.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mn.edu.pos.branch.dto.request.SyncRequest;
import mn.edu.pos.branch.dto.response.SyncResponse;
import mn.edu.pos.branch.service.SyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Sync", description = "Batch sync from branch to central server")
public class SyncController {
    private final SyncService syncService;
    public SyncController(SyncService syncService) { this.syncService = syncService; }

    @PostMapping("/sync")
    @Operation(summary = "Sync sales batch")
    public ResponseEntity<SyncResponse> sync(@Valid @RequestBody SyncRequest req) {
        return ResponseEntity.ok(syncService.sync(req));
    }
}