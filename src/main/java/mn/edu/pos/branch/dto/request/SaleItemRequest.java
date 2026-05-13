package mn.edu.pos.branch.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class SaleItemRequest {
    @JsonProperty("product_id")
    @NotNull(message = "product_id is required")
    private Integer productId;
    @NotNull @Min(value = 1, message = "quantity must be >= 1")
    private Integer quantity;
    @NotNull @PositiveOrZero(message = "price must be >= 0")
    private BigDecimal price;
    @JsonProperty("discount_rule_id")
    private Integer discountRuleId;

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getDiscountRuleId() { return discountRuleId; }
    public void setDiscountRuleId(Integer discountRuleId) { this.discountRuleId = discountRuleId; }
}