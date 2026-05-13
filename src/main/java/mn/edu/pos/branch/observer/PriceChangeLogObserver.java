package mn.edu.pos.branch.observer;
import mn.edu.pos.branch.entity.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
@Component
public class PriceChangeLogObserver implements PriceChangeObserver {
    private static final Logger log = LoggerFactory.getLogger(PriceChangeLogObserver.class);
    @Override
    public void onPriceChanged(Product product) {
        log.info("[PRICE UPDATE] Product id={} name={} price synced",
            product.getId(), product.getName());
    }
}