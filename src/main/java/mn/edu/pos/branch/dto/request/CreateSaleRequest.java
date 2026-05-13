package mn.edu.pos.branch.dto.request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateSaleRequest {
    @NotNull(message = "id is required")
    private UUID id;

    @JsonProperty("branch_id")
    @NotNull(message = "branch_id is required")
    private Integer branchId;

    @JsonProperty("pos_id")
    @NotNull(message = "pos_id is required")
    private Integer posId;

    @JsonProperty("payment_type_id")
    @NotNull(message = "payment_type_id is required")
    private Integer paymentTypeId;

    @NotEmpty(message = "items must not be empty") @Valid
    private List<SaleItemRequest> items;

    @JsonProperty("total_amount")
    @NotNull @PositiveOrZero
    private BigDecimal totalAmount;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integer getBranchId() { return branchId; }
    public void setBranchId(Integer branchId) { this.branchId = branchId; }
    public Integer getPosId() { return posId; }
    public void setPosId(Integer posId) { this.posId = posId; }
    public Integer getPaymentTypeId() { return paymentTypeId; }
    public void setPaymentTypeId(Integer paymentTypeId) { this.paymentTypeId = paymentTypeId; }
    public List<SaleItemRequest> getItems() { return items; }
    public void setItems(List<SaleItemRequest> items) { this.items = items; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}