package mn.edu.pos.branch.pos;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import mn.edu.pos.branch.dto.request.SaleItemRequest;
import mn.edu.pos.branch.dto.response.CreateSaleResponse;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.service.SaleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PosSimulatorServiceTest {

    @Mock SqlitePosRepository sqliteRepo;
    @Mock SaleService saleService;

    ObjectMapper objectMapper = new ObjectMapper();
    PosSimulatorService posService;

    @BeforeEach
    void setUp() {
        posService = new PosSimulatorService(sqliteRepo, saleService, objectMapper);
    }

    PosSaleRequest buildRequest() {
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(10); item.setQuantity(2); item.setPrice(new BigDecimal("4500"));

        PosSaleRequest req = new PosSaleRequest();
        req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(1);
        req.setItems(List.of(item));
        req.setTotalAmount(new BigDecimal("9000"));
        return req;
    }

    // ── submitSale: амжилттай, тэр дороо sync ────────────────────────────────
    @Test
    void submitSale_success_syncedNow() {
        UUID id = UUID.randomUUID();
        CreateSaleResponse resp = new CreateSaleResponse(id, "stored");
        when(saleService.createSale(any())).thenReturn(resp);

        PosSubmitResult result = posService.submitSale(buildRequest());

        assertThat(result.getStatus()).isEqualTo("stored");
        assertThat(result.isSyncedNow()).isTrue();
        assertThat(result.getSaleId()).isNotNull();
        verify(sqliteRepo).save(any());
        verify(sqliteRepo).markSynced(any());
    }

    // ── submitSale: сервер унтарсан → queued_offline ──────────────────────────
    @Test
    void submitSale_serverDown_queuedOffline() {
        when(saleService.createSale(any())).thenThrow(new RuntimeException("Connection refused"));

        PosSubmitResult result = posService.submitSale(buildRequest());

        assertThat(result.getStatus()).isEqualTo("queued_offline");
        assertThat(result.isSyncedNow()).isFalse();
        verify(sqliteRepo).save(any());
        verify(sqliteRepo, never()).markSynced(any());
    }

    // ── submitSale: ResourceNotFoundException → error (retry хийхгүй) ────────
    @Test
    void submitSale_resourceNotFound_returnsError() {
        when(saleService.createSale(any()))
            .thenThrow(new ResourceNotFoundException("Branch not found: 99"));

        PosSubmitResult result = posService.submitSale(buildRequest());

        assertThat(result.getStatus()).isEqualTo("error");
        assertThat(result.getErrorMessage()).contains("Branch not found");
        verify(sqliteRepo, never()).markSynced(any());
    }

    // ── submitSale: IllegalArgumentException → error (retry хийхгүй) ─────────
    @Test
    void submitSale_illegalArgument_returnsError() {
        when(saleService.createSale(any()))
            .thenThrow(new IllegalArgumentException("Insufficient stock for product 10"));

        PosSubmitResult result = posService.submitSale(buildRequest());

        assertThat(result.getStatus()).isEqualTo("error");
        assertThat(result.getErrorMessage()).contains("Insufficient stock");
    }

    // ── submitSale: JSON serialize алдаа ─────────────────────────────────────
    @Test
    void submitSale_jsonSerializeError_returnsError() throws Exception {
        ObjectMapper spyMapper = spy(new ObjectMapper());
        doThrow(new JsonProcessingException("JSON error") {})
            .when(spyMapper).writeValueAsString(any());

        PosSimulatorService svc = new PosSimulatorService(sqliteRepo, saleService, spyMapper);

        PosSubmitResult result = svc.submitSale(buildRequest());

        assertThat(result.getStatus()).isEqualTo("error");
        assertThat(result.getErrorMessage()).startsWith("JSON serialize алдаа");
        verify(sqliteRepo, never()).save(any());
    }

    // ── retryUnsynced: хоосон жагсаалт ───────────────────────────────────────
    @Test
    void retryUnsynced_emptyList_doesNothing() {
        when(sqliteRepo.findUnsynced()).thenReturn(List.of());

        posService.retryUnsynced();

        verify(saleService, never()).createSale(any());
    }

    // ── retryUnsynced: MAX_RETRY хүрсэн тохиолдолд алгасна ──────────────────
    @Test
    void retryUnsynced_maxRetryExceeded_skips() {
        UUID id = UUID.randomUUID();
        PosLocalSale local = new PosLocalSale(id, 1, 1, 1, new BigDecimal("9000"), "[]");
        local.setRetryCount(5); // MAX_RETRY = 5, тэнцүү тул алгасна

        when(sqliteRepo.findUnsynced()).thenReturn(List.of(local));

        posService.retryUnsynced();

        verify(saleService, never()).createSale(any());
        verify(sqliteRepo, never()).markSynced(any());
        verify(sqliteRepo, never()).incrementRetry(any());
    }

    // ── retryUnsynced: амжилттай sync ────────────────────────────────────────
    @Test
    void retryUnsynced_success_marksSynced() throws Exception {
        UUID id = UUID.randomUUID();
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(10); item.setQuantity(2); item.setPrice(new BigDecimal("4500"));
        String itemsJson = objectMapper.writeValueAsString(List.of(item));

        PosLocalSale local = new PosLocalSale(id, 1, 1, 1, new BigDecimal("9000"), itemsJson);
        local.setRetryCount(1);

        CreateSaleResponse resp = new CreateSaleResponse(id, "stored");
        when(sqliteRepo.findUnsynced()).thenReturn(List.of(local));
        when(saleService.createSale(any())).thenReturn(resp);

        posService.retryUnsynced();

        verify(saleService).createSale(any());
        verify(sqliteRepo).markSynced(id);
        verify(sqliteRepo, never()).incrementRetry(any());
    }

    // ── retryUnsynced: sync амжилтгүй → retry тоо нэмэгдэнэ ─────────────────
    @Test
    void retryUnsynced_failure_incrementsRetry() throws Exception {
        UUID id = UUID.randomUUID();
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(10); item.setQuantity(2); item.setPrice(new BigDecimal("4500"));
        String itemsJson = objectMapper.writeValueAsString(List.of(item));

        PosLocalSale local = new PosLocalSale(id, 1, 1, 1, new BigDecimal("9000"), itemsJson);
        local.setRetryCount(2);

        when(sqliteRepo.findUnsynced()).thenReturn(List.of(local));
        when(saleService.createSale(any())).thenThrow(new RuntimeException("Server down"));

        posService.retryUnsynced();

        verify(sqliteRepo).incrementRetry(id);
        verify(sqliteRepo, never()).markSynced(any());
    }

    // ── retryUnsynced: буруу JSON → incrementRetry дуудагдана ────────────────
    @Test
    void retryUnsynced_badItemsJson_incrementsRetry() {
        UUID id = UUID.randomUUID();
        PosLocalSale local = new PosLocalSale(id, 1, 1, 1, new BigDecimal("500"), "INVALID_JSON");
        local.setRetryCount(0);

        when(sqliteRepo.findUnsynced()).thenReturn(List.of(local));

        posService.retryUnsynced();

        verify(sqliteRepo).incrementRetry(id);
        verify(saleService, never()).createSale(any());
    }

    // ── retryUnsynced: олон бичлэг, retry < MAX ───────────────────────────────
    @Test
    void retryUnsynced_multipleItems_processesAll() throws Exception {
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(10); item.setQuantity(1); item.setPrice(new BigDecimal("1000"));
        String json = objectMapper.writeValueAsString(List.of(item));

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        PosLocalSale local1 = new PosLocalSale(id1, 1, 1, 1, new BigDecimal("1000"), json);
        PosLocalSale local2 = new PosLocalSale(id2, 1, 1, 1, new BigDecimal("1000"), json);

        CreateSaleResponse resp = new CreateSaleResponse(id1, "stored");
        when(sqliteRepo.findUnsynced()).thenReturn(List.of(local1, local2));
        when(saleService.createSale(any())).thenReturn(resp);

        posService.retryUnsynced();

        verify(saleService, times(2)).createSale(any());
        verify(sqliteRepo).markSynced(id1);
        verify(sqliteRepo).markSynced(id2);
    }

    // ── cleanSynced ───────────────────────────────────────────────────────────
    @Test
    void cleanSynced_returnsDeletedCount() {
        when(sqliteRepo.deleteSynced()).thenReturn(3);

        int result = posService.cleanSynced();

        assertThat(result).isEqualTo(3);
        verify(sqliteRepo).deleteSynced();
    }

    @Test
    void cleanSynced_nothingToDelete_returnsZero() {
        when(sqliteRepo.deleteSynced()).thenReturn(0);

        assertThat(posService.cleanSynced()).isZero();
    }

    // ── pendingCount ──────────────────────────────────────────────────────────
    @Test
    void pendingCount_returnsSizeOfUnsyncedList() {
        PosLocalSale s1 = new PosLocalSale();
        PosLocalSale s2 = new PosLocalSale();
        when(sqliteRepo.findUnsynced()).thenReturn(List.of(s1, s2));

        assertThat(posService.pendingCount()).isEqualTo(2);
    }

    @Test
    void pendingCount_empty_returnsZero() {
        when(sqliteRepo.findUnsynced()).thenReturn(List.of());

        assertThat(posService.pendingCount()).isZero();
    }
}
