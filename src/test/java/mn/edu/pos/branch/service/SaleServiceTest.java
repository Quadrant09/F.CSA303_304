package mn.edu.pos.branch.service;

import mn.edu.pos.branch.dto.request.*;
import mn.edu.pos.branch.dto.response.*;
import mn.edu.pos.branch.entity.*;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.observer.SaleEventObserver;
import mn.edu.pos.branch.repository.*;
import mn.edu.pos.branch.service.payment.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock SaleRepository saleRepository;
    @Mock BranchRepository branchRepository;
    @Mock PosTerminalRepository posTerminalRepository;
    @Mock PaymentTypeRepository paymentTypeRepository;
    @Mock BranchInventoryRepository inventoryRepository;
    @Mock PaymentStrategyContext paymentStrategyContext;
    @Mock PaymentStrategy paymentStrategy;
    @Mock SaleEventObserver observer;

    SaleService saleService;

    Branch branch;
    PosTerminal pos;
    PaymentType paymentType;
    Product product;
    BranchInventory inventory;

    @BeforeEach
    void setUp() {
        saleService = new SaleService(saleRepository, branchRepository,
            posTerminalRepository, paymentTypeRepository,
            inventoryRepository, paymentStrategyContext, List.of(observer));

        branch = new Branch();
        branch.setId(1); branch.setName("B1"); branch.setAddress("Addr");

        pos = new PosTerminal();
        pos.setId(1); pos.setBranch(branch); pos.setName("POS-1");

        paymentType = new PaymentType();
        paymentType.setId(1); paymentType.setName("Карт");

        Category cat = new Category();
        cat.setId(1); cat.setName("Drinks");

        product = new Product();
        product.setId(10); product.setName("Cola"); product.setCategory(cat);

        inventory = new BranchInventory();
        inventory.setId(1);
        inventory.setBranch(branch);
        inventory.setProduct(product);
        inventory.setQuantity(50);
    }

    // ── helper ────────────────────────────────────────────────────────────────
    CreateSaleRequest buildRequest(UUID id) {
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(10); item.setQuantity(2); item.setPrice(new BigDecimal("4500"));

        CreateSaleRequest req = new CreateSaleRequest();
        req.setId(id); req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(1);
        req.setItems(List.of(item)); req.setTotalAmount(new BigDecimal("9000"));
        return req;
    }

    Sale buildSavedSale(UUID id) {
        Sale saved = new Sale();
        saved.setId(id);
        saved.setBranch(branch);
        saved.setPosTerminal(pos);
        saved.setPaymentType(paymentType);
        saved.setTotalAmount(new BigDecimal("9000"));
        saved.setCreatedAt(LocalDateTime.now());
        return saved;
    }

    // ── BRANCH 1: idempotency – UUID already exists ───────────────────────────
    @Test
    void createSale_duplicate_returnsAlreadyStored() {
        UUID id = UUID.randomUUID();
        when(saleRepository.existsById(id)).thenReturn(true);

        CreateSaleResponse resp = saleService.createSale(buildRequest(id));

        assertThat(resp.getStatus()).isEqualTo("already_stored");
        assertThat(resp.getId()).isEqualTo(id);
        verify(saleRepository, never()).save(any());
    }

    // ── BRANCH 2: happy path – new sale stored ────────────────────────────────
    @Test
    void createSale_success_newSale() {
        UUID id = UUID.randomUUID();
        CreateSaleRequest req = buildRequest(id);
        Sale saved = buildSavedSale(id);

        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
        when(paymentTypeRepository.findById(1)).thenReturn(Optional.of(paymentType));
        when(inventoryRepository.findByBranchAndProductForUpdate(1, 10))
            .thenReturn(Optional.of(inventory));
        when(paymentStrategyContext.getStrategy("Карт")).thenReturn(paymentStrategy);
        when(paymentStrategy.processPayment(any(), any())).thenReturn(BigDecimal.ZERO);
        when(saleRepository.save(any())).thenReturn(saved);

        CreateSaleResponse resp = saleService.createSale(req);

        assertThat(resp.getStatus()).isEqualTo("stored");
        assertThat(resp.getId()).isEqualTo(id);
        verify(observer).onSaleCreated(saved);
        // inventory should be decremented
        assertThat(inventory.getQuantity()).isEqualTo(48); // 50 - 2
    }

    // ── BRANCH 3: branch not found ────────────────────────────────────────────
    @Test
    void createSale_branchNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.createSale(buildRequest(id)))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Branch not found");
    }

    // ── BRANCH 4: POS terminal not found ─────────────────────────────────────
    @Test
    void createSale_posNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.createSale(buildRequest(id)))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("POS not found");
    }

    // ── BRANCH 5: payment type not found ─────────────────────────────────────
    @Test
    void createSale_paymentTypeNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
        when(paymentTypeRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.createSale(buildRequest(id)))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("PaymentType not found");
    }

    // ── BRANCH 6: inventory not found for product ─────────────────────────────
    @Test
    void createSale_inventoryNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
        when(paymentTypeRepository.findById(1)).thenReturn(Optional.of(paymentType));
        when(inventoryRepository.findByBranchAndProductForUpdate(1, 10))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.createSale(buildRequest(id)))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Inventory not found");
    }

    // ── BRANCH 7: insufficient stock ──────────────────────────────────────────
    @Test
    void createSale_insufficientStock_throws() {
        UUID id = UUID.randomUUID();
        inventory.setQuantity(1); // only 1 left, request needs 2

        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
        when(paymentTypeRepository.findById(1)).thenReturn(Optional.of(paymentType));
        when(inventoryRepository.findByBranchAndProductForUpdate(1, 10))
            .thenReturn(Optional.of(inventory));

        assertThatThrownBy(() -> saleService.createSale(buildRequest(id)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Insufficient stock");
    }

    // ── BRANCH 8: exactly enough stock (boundary condition) ───────────────────
    @Test
    void createSale_exactStock_succeeds() {
        UUID id = UUID.randomUUID();
        inventory.setQuantity(2); // exactly 2, request needs 2
        Sale saved = buildSavedSale(id);

        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
        when(paymentTypeRepository.findById(1)).thenReturn(Optional.of(paymentType));
        when(inventoryRepository.findByBranchAndProductForUpdate(1, 10))
            .thenReturn(Optional.of(inventory));
        when(paymentStrategyContext.getStrategy("Карт")).thenReturn(paymentStrategy);
        when(paymentStrategy.processPayment(any(), any())).thenReturn(BigDecimal.ZERO);
        when(saleRepository.save(any())).thenReturn(saved);

        CreateSaleResponse resp = saleService.createSale(buildRequest(id));
        assertThat(resp.getStatus()).isEqualTo("stored");
        assertThat(inventory.getQuantity()).isEqualTo(0);
    }

    // ── BRANCH 9: getSale – found ─────────────────────────────────────────────
    @Test
    void getSale_found_returnsResponse() {
        UUID id = UUID.randomUUID();
        Sale sale = buildSavedSale(id);

        SaleItem item = new SaleItem();
        item.setProduct(product); item.setQuantity(2);
        item.setPrice(new BigDecimal("4500")); item.setDiscountAmount(BigDecimal.ZERO);
        sale.getItems().add(item);

        when(saleRepository.findById(id)).thenReturn(Optional.of(sale));

        SaleResponse resp = saleService.getSale(id);

        assertThat(resp.getId()).isEqualTo(id);
        assertThat(resp.getBranchId()).isEqualTo(1);
        assertThat(resp.getItems()).hasSize(1);
        assertThat(resp.getItems().get(0).getProductName()).isEqualTo("Cola");
    }

    // ── BRANCH 10: getSale – not found ────────────────────────────────────────
    @Test
    void getSale_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.getSale(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Sale not found");
    }

    // ── BRANCH 11: multiple items in one sale ─────────────────────────────────
    @Test
    void createSale_multipleItems_allSaved() {
        UUID id = UUID.randomUUID();

        // Second product
        Product product2 = new Product();
        product2.setId(11); product2.setName("Pepsi");
        product2.setCategory(product.getCategory());

        BranchInventory inv2 = new BranchInventory();
        inv2.setId(2); inv2.setBranch(branch);
        inv2.setProduct(product2); inv2.setQuantity(10);

        SaleItemRequest item1 = new SaleItemRequest();
        item1.setProductId(10); item1.setQuantity(2); item1.setPrice(new BigDecimal("4500"));

        SaleItemRequest item2 = new SaleItemRequest();
        item2.setProductId(11); item2.setQuantity(1); item2.setPrice(new BigDecimal("4200"));

        CreateSaleRequest req = new CreateSaleRequest();
        req.setId(id); req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(1);
        req.setItems(List.of(item1, item2));
        req.setTotalAmount(new BigDecimal("13200"));

        Sale saved = buildSavedSale(id);

        when(saleRepository.existsById(id)).thenReturn(false);
        when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(posTerminalRepository.findById(1)).thenReturn(Optional.of(pos));
        when(paymentTypeRepository.findById(1)).thenReturn(Optional.of(paymentType));
        when(inventoryRepository.findByBranchAndProductForUpdate(1, 10))
            .thenReturn(Optional.of(inventory));
        when(inventoryRepository.findByBranchAndProductForUpdate(1, 11))
            .thenReturn(Optional.of(inv2));
        when(paymentStrategyContext.getStrategy("Карт")).thenReturn(paymentStrategy);
        when(paymentStrategy.processPayment(any(), any())).thenReturn(BigDecimal.ZERO);
        when(saleRepository.save(any())).thenReturn(saved);

        CreateSaleResponse resp = saleService.createSale(req);
        assertThat(resp.getStatus()).isEqualTo("stored");
        assertThat(inventory.getQuantity()).isEqualTo(48);
        assertThat(inv2.getQuantity()).isEqualTo(9);
    }
}