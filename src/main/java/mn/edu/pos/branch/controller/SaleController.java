package mn.edu.pos.branch.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mn.edu.pos.branch.dto.request.CreateSaleRequest;
import mn.edu.pos.branch.dto.response.CreateSaleResponse;
import mn.edu.pos.branch.dto.response.SaleResponse;
import mn.edu.pos.branch.service.SaleService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales")
@Tag(name = "Sales", description = "Record sales from POS terminals")
public class SaleController {
    private final SaleService saleService;
    public SaleController(SaleService saleService) { this.saleService = saleService; }

    @PostMapping
    @Operation(summary = "Create sale (idempotent)")
    public ResponseEntity<CreateSaleResponse> createSale(@Valid @RequestBody CreateSaleRequest req) {
        CreateSaleResponse resp = saleService.createSale(req);
        HttpStatus status = "stored".equals(resp.getStatus()) ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(resp);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sale by UUID")
    public ResponseEntity<SaleResponse> getSale(@PathVariable UUID id) {
        return ResponseEntity.ok(saleService.getSale(id));
    }
}