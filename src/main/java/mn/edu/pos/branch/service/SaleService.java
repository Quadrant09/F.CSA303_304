package mn.edu.pos.branch.service;
import mn.edu.pos.branch.dto.request.CreateSaleRequest;
import mn.edu.pos.branch.dto.request.SaleItemRequest;
import mn.edu.pos.branch.dto.response.CreateSaleResponse;
import mn.edu.pos.branch.dto.response.SaleItemResponse;
import mn.edu.pos.branch.dto.response.SaleResponse;
import mn.edu.pos.branch.entity.*;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.observer.SaleEventObserver;
import mn.edu.pos.branch.repository.*;
import mn.edu.pos.branch.service.payment.PaymentStrategyContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SaleService {
    private final SaleRepository saleRepository;
    private final BranchRepository branchRepository;
    private final PosTerminalRepository posTerminalRepository;
    private final PaymentTypeRepository paymentTypeRepository;
    private final BranchInventoryRepository inventoryRepository;
    private final PaymentStrategyContext paymentStrategyContext;
    private final List<SaleEventObserver> observers;

    public SaleService(SaleRepository saleRepository,
               BranchRepository branchRepository,
               PosTerminalRepository posTerminalRepository,
               PaymentTypeRepository paymentTypeRepository,
               BranchInventoryRepository inventoryRepository,
               PaymentStrategyContext paymentStrategyContext,
               List<SaleEventObserver> observers) {
        this.saleRepository = saleRepository;
        this.branchRepository = branchRepository;
        this.posTerminalRepository = posTerminalRepository;
        this.paymentTypeRepository = paymentTypeRepository;
        this.inventoryRepository = inventoryRepository;
        this.paymentStrategyContext = paymentStrategyContext;
        this.observers = observers;
    }

    /**
     * Idempotent: if same UUID received again, return the stored record (no duplicate).
     * Concurrency: @Transactional + SELECT FOR UPDATE on inventory rows.
     */
    @Transactional
    public CreateSaleResponse createSale(CreateSaleRequest req) {
        if (saleRepository.existsById(req.getId())) {
            return new CreateSaleResponse(req.getId(), "already_stored");
        }

        Branch branch = branchRepository.findById(req.getBranchId())
            .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + req.getBranchId()));
        PosTerminal pos = posTerminalRepository.findById(req.getPosId())
            .orElseThrow(() -> new ResourceNotFoundException("POS not found: " + req.getPosId()));
        PaymentType paymentType = paymentTypeRepository.findById(req.getPaymentTypeId())
            .orElseThrow(() -> new ResourceNotFoundException("PaymentType not found: " + req.getPaymentTypeId()));

        Sale sale = new Sale();
        sale.setId(req.getId());
        sale.setBranch(branch);
        sale.setPosTerminal(pos);
        sale.setPaymentType(paymentType);
        sale.setTotalAmount(req.getTotalAmount());

        for (SaleItemRequest itemReq : req.getItems()) {
            // SELECT FOR UPDATE: prevents race condition with concurrent POS terminals
            BranchInventory inv = inventoryRepository
                .findByBranchAndProductForUpdate(branch.getId(), itemReq.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Inventory not found for product: " + itemReq.getProductId()));

            if (inv.getQuantity() < itemReq.getQuantity()) {
                throw new IllegalArgumentException(
                    "Insufficient stock for product: " + itemReq.getProductId());
            }
            inv.setQuantity(inv.getQuantity() - itemReq.getQuantity());
            inventoryRepository.save(inv);

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setProduct(inv.getProduct());
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(itemReq.getPrice());
            item.setDiscountAmount(BigDecimal.ZERO);
            sale.getItems().add(item);
        }

        // Strategy pattern: delegate payment processing
        paymentStrategyContext.getStrategy(paymentType.getName())
            .processPayment(sale, req.getTotalAmount());

        Sale saved = saleRepository.save(sale);

        // Observer pattern: notify all listeners
        observers.forEach(obs -> obs.onSaleCreated(saved));

        return new CreateSaleResponse(saved.getId(), "stored");
    }

    @Transactional(readOnly = true)
    public SaleResponse getSale(UUID id) {
        Sale sale = saleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + id));
        return toResponse(sale);
    }

    SaleResponse toResponse(Sale sale) {
        List<SaleItemResponse> itemResponses = sale.getItems().stream()
            .map(i -> new SaleItemResponse(
                i.getProduct().getId(),
                i.getProduct().getName(),
                i.getQuantity(),
                i.getPrice(),
                i.getDiscountAmount()))
            .collect(Collectors.toList());
        return new SaleResponse(
            sale.getId(),
            sale.getBranch().getId(),
            sale.getPosTerminal().getId(),
            sale.getPaymentType().getName(),
            sale.getTotalAmount(),
            sale.getCreatedAt(),
            itemResponses);
    }
}