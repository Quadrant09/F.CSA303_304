package mn.edu.pos.branch.observer;
import mn.edu.pos.branch.entity.Sale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
@Component
public class SaleAuditLogObserver implements SaleEventObserver {
    private static final Logger log = LoggerFactory.getLogger(SaleAuditLogObserver.class);
    @Override
    public void onSaleCreated(Sale sale) {
        log.info("[AUDIT] Sale id={} branch={} pos={} total={}",
            sale.getId(),
            sale.getBranch().getId(),
            sale.getPosTerminal().getId(),
            sale.getTotalAmount());
    }
}