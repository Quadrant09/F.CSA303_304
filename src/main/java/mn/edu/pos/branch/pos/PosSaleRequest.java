package mn.edu.pos.branch.pos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import mn.edu.pos.branch.dto.request.SaleItemRequest;

import java.math.BigDecimal;
import java.util.List;

/** POS терминалаас ирэх борлуулалтын хүсэлт */
public class PosSaleRequest {

    @NotNull(message = "branch_id is required")
    private Integer branchId;

    @NotNull(message = "pos_id is required")
    private Integer posId;

    @NotNull(message = "payment_type_id is required")
    private Integer paymentTypeId;

    @NotEmpty(message = "items must not be empty")
    @Valid
    private List<SaleItemRequest> items;

    @NotNull @PositiveOrZero
    private BigDecimal totalAmount;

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