package mn.edu.pos.branch.observer;

import mn.edu.pos.branch.entity.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class PriceChangeLogObserverTest {

  @Test
  void onPriceChanged_doesNotThrow() {
    PriceChangeLogObserver observer = new PriceChangeLogObserver();

    Category cat = new Category();
    cat.setId(1); cat.setName("Food");

    Product product = new Product();
    product.setId(1); product.setName("Milk"); product.setCategory(cat);

    assertThatCode(() -> observer.onPriceChanged(product)).doesNotThrowAnyException();
  }
}