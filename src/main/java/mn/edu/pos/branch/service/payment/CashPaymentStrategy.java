package mn.edu.pos.branch.service.payment;
import mn.edu.pos.branch.entity.Sale;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component
public class CashPaymentStrategy implements PaymentStrategy {
    @Override public String getPaymentTypeName() { return "Бэлэн мөнгө"; }
    @Override
    public BigDecimal processPayment(Sale sale, BigDecimal amountPaid) {
        if (amountPaid.compareTo(sale.getTotalAmount()) < 0)
            throw new IllegalArgumentException("Insufficient cash tendered");
        return amountPaid.subtract(sale.getTotalAmount());
    }
}