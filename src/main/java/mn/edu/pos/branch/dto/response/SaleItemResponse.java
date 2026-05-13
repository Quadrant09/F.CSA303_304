package mn.edu.pos.branch.dto.response;
import java.math.BigDecimal;
public class SaleItemResponse {
    private Integer productId;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal discountAmount;
    public SaleItemResponse() {}
    public SaleItemResponse(Integer productId, String productName, Integer quantity, BigDecimal price, BigDecimal discountAmount) {
        this.productId = productId; this.productName = productName;
        this.quantity = quantity; this.price = price; this.discountAmount = discountAmount;
    }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
}