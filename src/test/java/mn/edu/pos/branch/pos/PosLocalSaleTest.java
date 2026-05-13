package mn.edu.pos.branch.pos;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class PosLocalSaleTest {

    @Test
    void defaultConstructor_createsEmptyObject() {
        PosLocalSale sale = new PosLocalSale();
        assertThat(sale.getId()).isNull();
        assertThat(sale.getBranchId()).isNull();
        assertThat(sale.getPosId()).isNull();
        assertThat(sale.getPaymentTypeId()).isNull();
        assertThat(sale.getTotalAmount()).isNull();
        assertThat(sale.getItemsJson()).isNull();
        assertThat(sale.getCreatedAt()).isNull();
        assertThat(sale.isSynced()).isFalse();
        assertThat(sale.getRetryCount()).isZero();
    }

    @Test
    void paramConstructor_setsAllFields() {
        UUID id = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("9000");

        PosLocalSale sale = new PosLocalSale(id, 1, 2, 3, amount, "[{}]");

        assertThat(sale.getId()).isEqualTo(id);
        assertThat(sale.getBranchId()).isEqualTo(1);
        assertThat(sale.getPosId()).isEqualTo(2);
        assertThat(sale.getPaymentTypeId()).isEqualTo(3);
        assertThat(sale.getTotalAmount()).isEqualByComparingTo("9000");
        assertThat(sale.getItemsJson()).isEqualTo("[{}]");
        assertThat(sale.getCreatedAt()).isNotNull();
        assertThat(sale.isSynced()).isFalse();
        assertThat(sale.getRetryCount()).isZero();
    }

    @Test
    void setters_updateAllFields() {
        PosLocalSale sale = new PosLocalSale();
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        sale.setId(id);
        sale.setBranchId(10);
        sale.setPosId(20);
        sale.setPaymentTypeId(30);
        sale.setTotalAmount(new BigDecimal("5000"));
        sale.setItemsJson("[{\"productId\":1}]");
        sale.setCreatedAt(now);
        sale.setSynced(true);
        sale.setRetryCount(3);

        assertThat(sale.getId()).isEqualTo(id);
        assertThat(sale.getBranchId()).isEqualTo(10);
        assertThat(sale.getPosId()).isEqualTo(20);
        assertThat(sale.getPaymentTypeId()).isEqualTo(30);
        assertThat(sale.getTotalAmount()).isEqualByComparingTo("5000");
        assertThat(sale.getItemsJson()).isEqualTo("[{\"productId\":1}]");
        assertThat(sale.getCreatedAt()).isEqualTo(now);
        assertThat(sale.isSynced()).isTrue();
        assertThat(sale.getRetryCount()).isEqualTo(3);
    }

    @Test
    void setSynced_false_afterTrue() {
        PosLocalSale sale = new PosLocalSale();
        sale.setSynced(true);
        sale.setSynced(false);
        assertThat(sale.isSynced()).isFalse();
    }

    @Test
    void setRetryCount_variousValues() {
        PosLocalSale sale = new PosLocalSale();
        sale.setRetryCount(0);
        assertThat(sale.getRetryCount()).isZero();

        sale.setRetryCount(5);
        assertThat(sale.getRetryCount()).isEqualTo(5);
    }
}
