package mn.edu.pos.branch.dto.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class SaleItemResponseTest {

  @Test
  void saleItemResponse_setters() {
    SaleItemResponse r = new SaleItemResponse();
    r.setProductId(10);
    r.setProductName("Cola");
    r.setQuantity(2);
    r.setPrice(new BigDecimal("4500"));
    r.setDiscountAmount(new BigDecimal("200"));

    assertThat(r.getProductId()).isEqualTo(10);
    assertThat(r.getProductName()).isEqualTo("Cola");
    assertThat(r.getQuantity()).isEqualTo(2);
    assertThat(r.getPrice()).isEqualByComparingTo("4500");
    assertThat(r.getDiscountAmount()).isEqualByComparingTo("200");
  }

  @Test
  void saleItemResponse_allArgsConstructor() {
    SaleItemResponse r = new SaleItemResponse(5, "Milk", 3, new BigDecimal("3200"), BigDecimal.ZERO);
    assertThat(r.getProductId()).isEqualTo(5);
    assertThat(r.getProductName()).isEqualTo("Milk");
    assertThat(r.getQuantity()).isEqualTo(3);
    assertThat(r.getPrice()).isEqualByComparingTo("3200");
    assertThat(r.getDiscountAmount()).isEqualByComparingTo("0");
  }
}