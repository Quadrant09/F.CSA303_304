package mn.edu.pos.branch.dto.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class DtoResponseTest {

  @Test
  void createSaleResponse_gettersSetters() {
    UUID id = UUID.randomUUID();
    CreateSaleResponse r = new CreateSaleResponse(id, "stored");
    assertThat(r.getId()).isEqualTo(id);
    assertThat(r.getStatus()).isEqualTo("stored");

    UUID id2 = UUID.randomUUID();
    r.setId(id2);
    r.setStatus("already_stored");
    assertThat(r.getId()).isEqualTo(id2);
    assertThat(r.getStatus()).isEqualTo("already_stored");

    CreateSaleResponse empty = new CreateSaleResponse();
    assertThat(empty.getId()).isNull();
  }

  @Test
  void errorResponse_gettersSetters() {
    ErrorResponse r = new ErrorResponse("Something went wrong");
    assertThat(r.getError()).isEqualTo("Something went wrong");
    assertThat(r.getTimestamp()).isNotNull();

    r.setError("Updated error");
    LocalDateTime ts = LocalDateTime.now();
    r.setTimestamp(ts);
    assertThat(r.getError()).isEqualTo("Updated error");
    assertThat(r.getTimestamp()).isEqualTo(ts);
  }

  @Test
  void saleResponse_gettersSetters() {
    UUID id = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();
    SaleItemResponse item = new SaleItemResponse(1, "Cola", 2, new BigDecimal("4500"), BigDecimal.ZERO);
    SaleResponse r = new SaleResponse(id, 1, 1, "Cash", new BigDecimal("9000"), now, List.of(item));

    assertThat(r.getId()).isEqualTo(id);
    assertThat(r.getBranchId()).isEqualTo(1);
    assertThat(r.getPosId()).isEqualTo(1);
    assertThat(r.getPaymentType()).isEqualTo("Cash");
    assertThat(r.getTotalAmount()).isEqualByComparingTo("9000");
    assertThat(r.getCreatedAt()).isEqualTo(now);
    assertThat(r.getItems()).hasSize(1);

    SaleResponse empty = new SaleResponse();
    UUID id2 = UUID.randomUUID();
    empty.setId(id2);
    empty.setBranchId(2);
    empty.setPosId(3);
    empty.setPaymentType("Card");
    empty.setTotalAmount(new BigDecimal("5000"));
    empty.setCreatedAt(now);
    empty.setItems(List.of());
    assertThat(empty.getId()).isEqualTo(id2);
    assertThat(empty.getBranchId()).isEqualTo(2);
    assertThat(empty.getPosId()).isEqualTo(3);
  }

  @Test
  void saleItemResponse_gettersSetters() {
    SaleItemResponse r = new SaleItemResponse(10, "Milk", 3, new BigDecimal("3200"), new BigDecimal("100"));
    assertThat(r.getProductId()).isEqualTo(10);
    assertThat(r.getProductName()).isEqualTo("Milk");
    assertThat(r.getQuantity()).isEqualTo(3);
    assertThat(r.getPrice()).isEqualByComparingTo("3200");
    assertThat(r.getDiscountAmount()).isEqualByComparingTo("100");
  }

  @Test
  void productResponse_gettersSetters() {
    ProductResponse r = new ProductResponse();
    r.setId(5);
    r.setName("Water");
    r.setBarcode("1234567890");
    r.setPrice(new BigDecimal("1500"));
    assertThat(r.getId()).isEqualTo(5);
    assertThat(r.getName()).isEqualTo("Water");
    assertThat(r.getBarcode()).isEqualTo("1234567890");
    assertThat(r.getPrice()).isEqualByComparingTo("1500");

    ProductResponse r2 = new ProductResponse(6, "Juice", "9876543210", new BigDecimal("2000"));
    assertThat(r2.getId()).isEqualTo(6);
    assertThat(r2.getBarcode()).isEqualTo("9876543210");
  }
}