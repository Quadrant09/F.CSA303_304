package mn.edu.pos.branch.pos;

import mn.edu.pos.branch.dto.request.SaleItemRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PosSimulatorControllerTest {

    @Mock PosSimulatorService posService;
    @InjectMocks PosSimulatorController controller;

    PosSaleRequest buildRequest() {
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(10); item.setQuantity(2); item.setPrice(new BigDecimal("4500"));

        PosSaleRequest req = new PosSaleRequest();
        req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(1);
        req.setItems(List.of(item));
        req.setTotalAmount(new BigDecimal("9000"));
        return req;
    }

    // ── POST /api/pos/sale ────────────────────────────────────────────────────
    @Test
    void submitSale_stored_returns200() {
        UUID id = UUID.randomUUID();
        PosSubmitResult result = PosSubmitResult.success(id, "stored", true);
        PosSaleRequest req = buildRequest();
        when(posService.submitSale(req)).thenReturn(result);

        var response = controller.submitSale(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getStatus()).isEqualTo("stored");
        assertThat(response.getBody().isSyncedNow()).isTrue();
    }

    @Test
    void submitSale_queuedOffline_returns200() {
        UUID id = UUID.randomUUID();
        PosSubmitResult result = PosSubmitResult.success(id, "queued_offline", false);
        PosSaleRequest req = buildRequest();
        when(posService.submitSale(req)).thenReturn(result);

        var response = controller.submitSale(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getStatus()).isEqualTo("queued_offline");
        assertThat(response.getBody().isSyncedNow()).isFalse();
    }

    @Test
    void submitSale_error_returns200WithErrorResult() {
        PosSubmitResult result = PosSubmitResult.error("JSON serialize алдаа");
        PosSaleRequest req = buildRequest();
        when(posService.submitSale(req)).thenReturn(result);

        var response = controller.submitSale(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getStatus()).isEqualTo("error");
        assertThat(response.getBody().getErrorMessage()).contains("JSON serialize алдаа");
    }

    // ── GET /api/pos/status ───────────────────────────────────────────────────
    @Test
    void status_pendingZero_allSynced() {
        when(posService.pendingCount()).thenReturn(0);

        var response = controller.status();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("pendingOfflineSales", 0);
        assertThat(response.getBody()).containsEntry("status", "all_synced");
    }

    @Test
    void status_hasPending_hasOfflineQueue() {
        when(posService.pendingCount()).thenReturn(5);

        var response = controller.status();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("pendingOfflineSales", 5);
        assertThat(response.getBody()).containsEntry("status", "has_offline_queue");
    }

    @Test
    void status_pendingOne_hasOfflineQueue() {
        when(posService.pendingCount()).thenReturn(1);

        var response = controller.status();

        assertThat(response.getBody()).containsEntry("status", "has_offline_queue");
    }

    // ── DELETE /api/pos/clean ─────────────────────────────────────────────────
    @Test
    void clean_returnsDeletedCount() {
        when(posService.cleanSynced()).thenReturn(7);

        var response = controller.clean();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("deletedCount", 7);
    }

    @Test
    void clean_nothingDeleted_returnsZero() {
        when(posService.cleanSynced()).thenReturn(0);

        var response = controller.clean();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("deletedCount", 0);
    }
}
