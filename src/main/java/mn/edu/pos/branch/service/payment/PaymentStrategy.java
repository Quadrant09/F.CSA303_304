package mn.edu.pos.branch.service.payment;
import mn.edu.pos.branch.entity.Sale;
import java.math.BigDecimal;
/**
 * Strategy Pattern: all payment methods implement this interface.
 * New types (crypto, voucher) can be added without modifying existing code (OCP).
 */
public interface PaymentStrategy {
    String getPaymentTypeName();
    BigDecimal processPayment(Sale sale, BigDecimal amountPaid);
}