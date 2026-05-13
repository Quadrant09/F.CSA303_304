package mn.edu.pos.branch.dto.response;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
public class SaleResponse {
    private UUID id;
    private Integer branchId;
    private Integer posId;
    private String paymentType;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private List<SaleItemResponse> items;
    public SaleResponse() {}
    public SaleResponse(UUID id, Integer branchId, Integer posId, String paymentType,
                        BigDecimal totalAmount, LocalDateTime createdAt, List<SaleItemResponse> items) {
        this.id = id; this.branchId = branchId; this.posId = posId;
        this.paymentType = paymentType; this.totalAmount = totalAmount;
        this.createdAt = createdAt; this.items = items;
    }
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integer getBranchId() { return branchId; }
    public void setBranchId(Integer branchId) { this.branchId = branchId; }
    public Integer getPosId() { return posId; }
    public void setPosId(Integer posId) { this.posId = posId; }
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<SaleItemResponse> getItems() { return items; }
    public void setItems(List<SaleItemResponse> items) { this.items = items; }
}