package mn.edu.pos.branch.service.payment;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentStrategyContext {
    private final Map<String, PaymentStrategy> strategies;

    public PaymentStrategyContext(List<PaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
            .collect(Collectors.toMap(PaymentStrategy::getPaymentTypeName, Function.identity()));
    }

    public PaymentStrategy getStrategy(String paymentTypeName) {
        PaymentStrategy strategy = strategies.get(paymentTypeName);
        if (strategy == null)
            throw new IllegalArgumentException("Unknown payment type: " + paymentTypeName);
        return strategy;
    }
}