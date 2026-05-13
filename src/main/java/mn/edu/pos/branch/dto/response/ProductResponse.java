package mn.edu.pos.branch.dto.response;
import java.math.BigDecimal;
public class ProductResponse {
    private Integer id;
    private String name;
    private String barcode;
    private BigDecimal price;
    public ProductResponse() {}
    public ProductResponse(Integer id, String name, String barcode, BigDecimal price) {
        this.id = id; this.name = name; this.barcode = barcode; this.price = price;
    }
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}