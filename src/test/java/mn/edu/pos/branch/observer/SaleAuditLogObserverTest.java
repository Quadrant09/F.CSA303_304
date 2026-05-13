package mn.edu.pos.branch.observer;

import mn.edu.pos.branch.entity.Branch;
import mn.edu.pos.branch.entity.PosTerminal;
import mn.edu.pos.branch.entity.Sale;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class SaleAuditLogObserverTest {

  @Test
  void onSaleCreated_doesNotThrow() {
    SaleAuditLogObserver observer = new SaleAuditLogObserver();

    Branch branch = new Branch();
    branch.setId(1); branch.setName("B1"); branch.setAddress("Addr");

    PosTerminal pos = new PosTerminal();
    pos.setId(1); pos.setBranch(branch); pos.setName("POS-1");

    Sale sale = new Sale();
    sale.setId(UUID.randomUUID());
    sale.setBranch(branch);
    sale.setPosTerminal(pos);
    sale.setTotalAmount(new BigDecimal("9000"));

    assertThatCode(() -> observer.onSaleCreated(sale)).doesNotThrowAnyException();
  }

}