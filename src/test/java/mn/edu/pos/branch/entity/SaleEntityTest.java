package mn.edu.pos.branch.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class SaleEntityTest {

  @Test
  void sale_gettersSetters() {
    Branch branch = new Branch();
    branch.setId(1); branch.setName("B1"); branch.setAddress("Addr");

    PosTerminal pos = new PosTerminal();
    pos.setId(1); pos.setName("POS-1"); pos.setBranch(branch);

    PaymentType pt = new PaymentType();
    pt.setId(1); pt.setName("Cash");

    UUID id = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();

    Sale sale = new Sale();
    sale.setId(id);
    sale.setBranch(branch);
    sale.setPosTerminal(pos);
    sale.setPaymentType(pt);
    sale.setTotalAmount(new BigDecimal("9000"));
    sale.setCreatedAt(now);
    sale.setSynced(false);

    assertThat(sale.getId()).isEqualTo(id);
    assertThat(sale.getBranch().getId()).isEqualTo(1);
    assertThat(sale.getPosTerminal().getName()).isEqualTo("POS-1");
    assertThat(sale.getPaymentType().getName()).isEqualTo("Cash");
    assertThat(sale.getTotalAmount()).isEqualByComparingTo("9000");
    assertThat(sale.getCreatedAt()).isEqualTo(now);
    assertThat(sale.getSynced()).isFalse();
    assertThat(sale.getItems()).isEmpty();
  }

  @Test
  void sale_setItems() {
    Sale sale = new Sale();
    SaleItem item = new SaleItem();
    item.setQuantity(2);
    item.setPrice(new BigDecimal("4500"));
    sale.setItems(new ArrayList<>(List.of(item)));
    assertThat(sale.getItems()).hasSize(1);
    assertThat(sale.getItems().get(0).getQuantity()).isEqualTo(2);
  }

  @Test
  void sale_syncedTrue() {
    Sale sale = new Sale();
    sale.setSynced(true);
    assertThat(sale.getSynced()).isTrue();
  }

  @Test
  void saleItem_gettersSetters() {
    Category cat = new Category(); cat.setId(1); cat.setName("Food");
    Product product = new Product();
    product.setId(10); product.setName("Cola"); product.setCategory(cat);

    Sale sale = new Sale();
    sale.setId(UUID.randomUUID());

    DiscountRule rule = new DiscountRule();
    rule.setId(1);

    SaleItem item = new SaleItem();
    item.setId(1);
    item.setSale(sale);
    item.setProduct(product);
    item.setDiscountRule(rule);
    item.setQuantity(3);
    item.setPrice(new BigDecimal("3200"));
    item.setDiscountAmount(new BigDecimal("100"));

    assertThat(item.getId()).isEqualTo(1);
    assertThat(item.getSale()).isEqualTo(sale);
    assertThat(item.getProduct().getName()).isEqualTo("Cola");
    assertThat(item.getDiscountRule().getId()).isEqualTo(1);
    assertThat(item.getQuantity()).isEqualTo(3);
    assertThat(item.getPrice()).isEqualByComparingTo("3200");
    assertThat(item.getDiscountAmount()).isEqualByComparingTo("100");
  }

  @Test
  void saleItem_defaultDiscountIsZero() {
    SaleItem item = new SaleItem();
    assertThat(item.getDiscountAmount()).isEqualByComparingTo(BigDecimal.ZERO);
  }
}