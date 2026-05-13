package mn.edu.pos.branch.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public class SyncRequest {
    @JsonProperty("branch_id")
    @NotNull(message = "branch_id is required")
    private Integer branchId;
    @NotEmpty(message = "sales must not be empty") @Valid
    private List<CreateSaleRequest> sales;

    public Integer getBranchId() { return branchId; }
    public void setBranchId(Integer branchId) { this.branchId = branchId; }
    public List<CreateSaleRequest> getSales() { return sales; }
    public void setSales(List<CreateSaleRequest> sales) { this.sales = sales; }
}