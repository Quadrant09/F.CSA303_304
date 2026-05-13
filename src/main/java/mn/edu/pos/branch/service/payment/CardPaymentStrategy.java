package mn.edu.pos.branch.service.payment;
import mn.edu.pos.branch.entity.Sale;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component
public class CardPaymentStrategy implements PaymentStrategy {
    @Override public String getPaymentTypeName() { return "Карт"; }
    @Override
    public BigDecimal processPayment(Sale sale, BigDecimal amountPaid) {
        return BigDecimal.ZERO;
    }
}