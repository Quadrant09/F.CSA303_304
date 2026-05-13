package mn.edu.pos.branch.observer;
import mn.edu.pos.branch.entity.Product;

public interface PriceChangeObserver {
    void onPriceChanged(Product product);
}