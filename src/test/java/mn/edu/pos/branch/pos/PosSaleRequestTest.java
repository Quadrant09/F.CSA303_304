package mn.edu.pos.branch.pos;

import mn.edu.pos.branch.dto.request.SaleItemRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PosSaleRequestTest {

    @Test
    void gettersSetters_work() {
        SaleItemRequest item = new SaleItemRequest();
        item.setProductId(1);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("100"));

        PosSaleRequest req = new PosSaleRequest();
        req.setBranchId(1);
        req.setPosId(2);
        req.setPaymentTypeId(3);
        req.setItems(List.of(item));
        req.setTotalAmount(new BigDecimal("200"));

        assertThat(req.getBranchId()).isEqualTo(1);
        assertThat(req.getPosId()).isEqualTo(2);
        assertThat(req.getPaymentTypeId()).isEqualTo(3);
        assertThat(req.getItems()).hasSize(1);
        assertThat(req.getItems().get(0).getProductId()).isEqualTo(1);
        assertThat(req.getTotalAmount()).isEqualByComparingTo("200");
    }

    @Test
    void defaultConstructor_fieldsAreNull() {
        PosSaleRequest req = new PosSaleRequest();
        assertThat(req.getBranchId()).isNull();
        assertThat(req.getPosId()).isNull();
        assertThat(req.getPaymentTypeId()).isNull();
        assertThat(req.getItems()).isNull();
        assertThat(req.getTotalAmount()).isNull();
    }

    @Test
    void setItems_multipleItems() {
        SaleItemRequest item1 = new SaleItemRequest();
        item1.setProductId(1); item1.setQuantity(1); item1.setPrice(new BigDecimal("500"));

        SaleItemRequest item2 = new SaleItemRequest();
        item2.setProductId(2); item2.setQuantity(3); item2.setPrice(new BigDecimal("1500"));

        PosSaleRequest req = new PosSaleRequest();
        req.setItems(List.of(item1, item2));

        assertThat(req.getItems()).hasSize(2);
        assertThat(req.getItems().get(1).getQuantity()).isEqualTo(3);
    }
}
