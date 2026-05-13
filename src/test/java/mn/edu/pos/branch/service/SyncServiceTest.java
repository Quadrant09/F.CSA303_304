package mn.edu.pos.branch.service;

import mn.edu.pos.branch.dto.request.*;
import mn.edu.pos.branch.dto.response.*;
import mn.edu.pos.branch.entity.Branch;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.repository.BranchRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyncServiceTest {

  @Mock SaleService saleService;
  @Mock BranchRepository branchRepository;
  @InjectMocks SyncService syncService;

  Branch branch;

  @BeforeEach
  void setUp() {
    branch = new Branch();
    branch.setId(1); branch.setName("B1"); branch.setAddress("Addr");
  }

  CreateSaleRequest buildSaleReq() {
    SaleItemRequest item = new SaleItemRequest();
    item.setProductId(1); item.setQuantity(1); item.setPrice(new BigDecimal("2500"));

    CreateSaleRequest req = new CreateSaleRequest();
    req.setId(UUID.randomUUID()); req.setBranchId(1);
    req.setPosId(1); req.setPaymentTypeId(1);
    req.setItems(List.of(item)); req.setTotalAmount(new BigDecimal("2500"));
    return req;
  }

  // ── BRANCH 1: branch not found → throws ──────────────────────────────────
  @Test
  void sync_branchNotFound_throws() {
    SyncRequest req = new SyncRequest();
    req.setBranchId(99);
    req.setSales(List.of(buildSaleReq()));

    when(branchRepository.findById(99)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> syncService.sync(req))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("Branch not found");
  }

  // ── BRANCH 2: all sales stored successfully ───────────────────────────────
  @Test
  void sync_allSalesStored_returnsCorrectCounts() {
    UUID id = UUID.randomUUID();
    CreateSaleRequest saleReq = buildSaleReq();
    saleReq.setId(id);

    SyncRequest req = new SyncRequest();
    req.setBranchId(1);
    req.setSales(List.of(saleReq));

    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(saleService.createSale(any())).thenReturn(new CreateSaleResponse(id, "stored"));

    SyncResponse resp = syncService.sync(req);

    assertThat(resp.getSavedCount()).isEqualTo(1);
    assertThat(resp.getSkippedCount()).isEqualTo(0);
    assertThat(resp.getStatus()).isEqualTo("ok");
    assertThat(resp.getBranchId()).isEqualTo(1);
  }

  // ── BRANCH 3: duplicate sale → skipped ───────────────────────────────────
  @Test
  void sync_duplicateSale_countedAsSkipped() {
    UUID id = UUID.randomUUID();
    CreateSaleRequest saleReq = buildSaleReq();
    saleReq.setId(id);

    SyncRequest req = new SyncRequest();
    req.setBranchId(1);
    req.setSales(List.of(saleReq));

    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(saleService.createSale(any()))
        .thenReturn(new CreateSaleResponse(id, "already_stored"));

    SyncResponse resp = syncService.sync(req);

    assertThat(resp.getSavedCount()).isEqualTo(0);
    assertThat(resp.getSkippedCount()).isEqualTo(1);
  }

  // ── BRANCH 4: one sale throws exception → counted as skipped ─────────────
  @Test
  void sync_saleThrowsException_countedAsSkipped() {
    CreateSaleRequest saleReq = buildSaleReq();

    SyncRequest req = new SyncRequest();
    req.setBranchId(1);
    req.setSales(List.of(saleReq));

    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(saleService.createSale(any())).thenThrow(new RuntimeException("DB error"));

    SyncResponse resp = syncService.sync(req);

    assertThat(resp.getSavedCount()).isEqualTo(0);
    assertThat(resp.getSkippedCount()).isEqualTo(1);
    assertThat(resp.getStatus()).isEqualTo("ok"); // still returns ok overall
  }

  // ── BRANCH 5: mix of stored and skipped ──────────────────────────────────
  @Test
  void sync_mixedResults_correctCounts() {
    UUID id1 = UUID.randomUUID();
    UUID id2 = UUID.randomUUID();
    UUID id3 = UUID.randomUUID();

    CreateSaleRequest req1 = buildSaleReq(); req1.setId(id1);
    CreateSaleRequest req2 = buildSaleReq(); req2.setId(id2);
    CreateSaleRequest req3 = buildSaleReq(); req3.setId(id3);

    SyncRequest req = new SyncRequest();
    req.setBranchId(1);
    req.setSales(List.of(req1, req2, req3));

    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(saleService.createSale(req1)).thenReturn(new CreateSaleResponse(id1, "stored"));
    when(saleService.createSale(req2)).thenReturn(new CreateSaleResponse(id2, "already_stored"));
    when(saleService.createSale(req3)).thenThrow(new RuntimeException("timeout"));

    SyncResponse resp = syncService.sync(req);

    assertThat(resp.getSavedCount()).isEqualTo(1);
    assertThat(resp.getSkippedCount()).isEqualTo(2);
  }

  @Test
  void sync_emptySalesList_returnsZeroCounts() {
    SyncRequest req = new SyncRequest();
    req.setBranchId(1);
    req.setSales(Collections.emptyList());

    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));

    SyncResponse resp = syncService.sync(req);

    assertThat(resp.getSavedCount()).isEqualTo(0);
    assertThat(resp.getSkippedCount()).isEqualTo(0);
    assertThat(resp.getStatus()).isEqualTo("ok");
  }
}