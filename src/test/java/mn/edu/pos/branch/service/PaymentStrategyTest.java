package mn.edu.pos.branch.service;

import mn.edu.pos.branch.entity.Sale;
import mn.edu.pos.branch.service.payment.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PaymentStrategyTest {

    Sale buildSale(BigDecimal total) {
        Sale sale = new Sale();
        sale.setTotalAmount(total);
        return sale;
    }

    @Test
    void cash_sufficientAmount_returnsChange() {
        CashPaymentStrategy s = new CashPaymentStrategy();
        BigDecimal change = s.processPayment(buildSale(new BigDecimal("9000")), new BigDecimal("10000"));
        assertThat(change).isEqualByComparingTo("1000");
    }

    @Test
    void cash_exactAmount_returnsZeroChange() {
        CashPaymentStrategy s = new CashPaymentStrategy();
        BigDecimal change = s.processPayment(buildSale(new BigDecimal("9000")), new BigDecimal("9000"));
        assertThat(change).isEqualByComparingTo("0");
    }

    @Test
    void cash_insufficientAmount_throws() {
        CashPaymentStrategy s = new CashPaymentStrategy();
        assertThatThrownBy(() -> s.processPayment(buildSale(new BigDecimal("9000")), new BigDecimal("5000")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Insufficient cash");
    }

    @Test
    void card_alwaysReturnsZero() {
        CardPaymentStrategy s = new CardPaymentStrategy();
        assertThat(s.processPayment(buildSale(new BigDecimal("9000")), BigDecimal.ZERO))
            .isEqualByComparingTo("0");
    }

    @Test
    void qr_alwaysReturnsZero() {
        QrPaymentStrategy s = new QrPaymentStrategy();
        assertThat(s.processPayment(buildSale(new BigDecimal("9000")), BigDecimal.ZERO))
            .isEqualByComparingTo("0");
    }

    @Test
    void context_selectsCorrectStrategy() {
        PaymentStrategyContext ctx = new PaymentStrategyContext(
            List.of(new CashPaymentStrategy(), new CardPaymentStrategy(), new QrPaymentStrategy()));
        assertThat(ctx.getStrategy("Бэлэн мөнгө")).isInstanceOf(CashPaymentStrategy.class);
        assertThat(ctx.getStrategy("Карт")).isInstanceOf(CardPaymentStrategy.class);
        assertThat(ctx.getStrategy("QR код")).isInstanceOf(QrPaymentStrategy.class);
    }

    @Test
    void context_unknownType_throws() {
        PaymentStrategyContext ctx = new PaymentStrategyContext(List.of(new CashPaymentStrategy()));
        assertThatThrownBy(() -> ctx.getStrategy("Bitcoin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Unknown payment type");
    }

    @Test
    void strategyNames_areCorrect() {
        assertThat(new CashPaymentStrategy().getPaymentTypeName()).isEqualTo("Бэлэн мөнгө");
        assertThat(new CardPaymentStrategy().getPaymentTypeName()).isEqualTo("Карт");
        assertThat(new QrPaymentStrategy().getPaymentTypeName()).isEqualTo("QR код");
    }
}