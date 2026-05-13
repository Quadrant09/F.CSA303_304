package mn.edu.pos.branch.observer;
import mn.edu.pos.branch.entity.Sale;
/**
 * Observer Pattern: components interested in sale events implement this interface.
 */
public interface SaleEventObserver {
    void onSaleCreated(Sale sale);
}