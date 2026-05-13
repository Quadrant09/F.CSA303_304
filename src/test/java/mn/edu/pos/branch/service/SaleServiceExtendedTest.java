package mn.edu.pos.branch.service;

import mn.edu.pos.branch.dto.response.SaleResponse;
import mn.edu.pos.branch.entity.*;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.observer.SaleEventObserver;
import mn.edu.pos.branch.repository.*;
import mn.edu.pos.branch.service.payment.PaymentStrategyContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceExtendedTest {

  @Mock SaleRepository saleRepository;
  @Mock BranchRepository branchRepository;
  @Mock PosTerminalRepository posTerminalRepository;
  @Mock PaymentTypeRepository paymentTypeRepository;
  @Mock BranchInventoryRepository inventoryRepository;
  @Mock PaymentStrategyContext paymentStrategyContext;
  @Mock SaleEventObserver observer;

  SaleService saleService;

  @BeforeEach
  void setUp() {
    saleService = new SaleService(saleRepository, branchRepository,
        posTerminalRepository, paymentTypeRepository,
        inventoryRepository, paymentStrategyContext, List.of(observer));
  }

  @Test
  void getSale_returnsMappedResponse() {
    UUID id = UUID.randomUUID();

    Category cat = new Category(); cat.setId(1); cat.setName("Food");
    Product product = new Product(); product.setId(10); product.setName("Cola"); product.setCategory(cat);

    Branch branch = new Branch(); branch.setId(1); branch.setName("B1"); branch.setAddress("A");
    PosTerminal pos = new PosTerminal(); pos.setId(1); pos.setBranch(branch); pos.setName("POS-1");
    PaymentType pt = new PaymentType(); pt.setId(1); pt.setName("Cash");

    SaleItem item = new SaleItem();
    item.setProduct(product);
    item.setQuantity(2);
    item.setPrice(new BigDecimal("4500"));
    item.setDiscountAmount(BigDecimal.ZERO);

    Sale sale = new Sale();
    sale.setId(id);
    sale.setBranch(branch);
    sale.setPosTerminal(pos);
    sale.setPaymentType(pt);
    sale.setTotalAmount(new BigDecimal("9000"));
    sale.getItems().add(item);

    when(saleRepository.findById(id)).thenReturn(Optional.of(sale));

    SaleResponse resp = saleService.getSale(id);

    assertThat(resp.getId()).isEqualTo(id);
    assertThat(resp.getBranchId()).isEqualTo(1);
    assertThat(resp.getPosId()).isEqualTo(1);
    assertThat(resp.getPaymentType()).isEqualTo("Cash");
    assertThat(resp.getTotalAmount()).isEqualByComparingTo("9000");
    assertThat(resp.getItems()).hasSize(1);
    assertThat(resp.getItems().get(0).getProductName()).isEqualTo("Cola");
  }

  @Test
  void createSale_posNotFound_throws() {
    UUID id = UUID.randomUUID();
    mn.edu.pos.branch.dto.request.SaleItemRequest itemReq = new mn.edu.pos.branch.dto.request.SaleItemRequest();
    itemReq.setProductId(10); itemReq.setQuantity(1); itemReq.setPrice(new BigDecimal("1000"));
    mn.edu.pos.branch.dto.request.CreateSaleRequest req = new mn.edu.pos.branch.dto.request.CreateSaleRequest();
    req.setId(id); req.setBranchId(1); req.setPosId(99); req.setPaymentTypeId(1);
    req.setItems(List.of(itemReq)); req.setTotalAmount(new BigDecimal("1000"));

    Branch branch = new Branch(); branch.setId(1); branch.setName("B1"); branch.setAddress("A");
    when(saleRepository.existsById(id)).thenReturn(false);
    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(posTerminalRepository.findById(99)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> saleService.createSale(req))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("POS not found");
  }

  @Test
  void createSale_paymentTypeNotFound_throws() {
    UUID id = UUID.randomUUID();
    mn.edu.pos.branch.dto.request.SaleItemRequest itemReq = new mn.edu.pos.branch.dto.request.SaleItemRequest();
    itemReq.setProductId(10); itemReq.setQuantity(1); itemReq.setPrice(new BigDecimal("1000"));
    mn.edu.pos.branch.dto.request.CreateSaleRequest req = new mn.edu.pos.branch.dto.request.CreateSaleRequest();
    req.setId(id); req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(99);
    req.setItems(List.of(itemReq)); req.setTotalAmount(new BigDecimal("1000"));

    Branch branch = new Branch(); branch.setId(1); branch.setName("B1"); branch.setAddress("A");
    PosTerminal pos = new PosTerminal(); pos.setId(1); pos.setBranch(branch); pos.setName("POS-1");
    when(saleRepository.existsById(id)).thenReturn(false);
    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
    when(paymentTypeRepository.findById(99)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> saleService.createSale(req))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("PaymentType not found");
  }

  @Test
  void createSale_inventoryNotFound_throws() {
    UUID id = UUID.randomUUID();
    mn.edu.pos.branch.dto.request.SaleItemRequest itemReq = new mn.edu.pos.branch.dto.request.SaleItemRequest();
    itemReq.setProductId(999); itemReq.setQuantity(1); itemReq.setPrice(new BigDecimal("1000"));
    mn.edu.pos.branch.dto.request.CreateSaleRequest req = new mn.edu.pos.branch.dto.request.CreateSaleRequest();
    req.setId(id); req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(1);
    req.setItems(List.of(itemReq)); req.setTotalAmount(new BigDecimal("1000"));

    Branch branch = new Branch(); branch.setId(1); branch.setName("B1"); branch.setAddress("A");
    PosTerminal pos = new PosTerminal(); pos.setId(1); pos.setBranch(branch); pos.setName("POS-1");
    PaymentType pt = new PaymentType(); pt.setId(1); pt.setName("Cash");
    when(saleRepository.existsById(id)).thenReturn(false);
    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
    when(paymentTypeRepository.findById(1)).thenReturn(Optional.of(pt));
    when(inventoryRepository.findByBranchAndProductForUpdate(1, 999)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> saleService.createSale(req))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("Inventory not found");
  }
}