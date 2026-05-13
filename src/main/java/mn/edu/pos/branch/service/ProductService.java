package mn.edu.pos.branch.service;
import mn.edu.pos.branch.dto.response.ProductResponse;
import mn.edu.pos.branch.entity.Product;
import mn.edu.pos.branch.entity.ProductPrice;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.repository.ProductPriceRepository;
import mn.edu.pos.branch.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductPriceRepository priceRepository;

    public ProductService(ProductRepository productRepository,
                          ProductPriceRepository priceRepository) {
        this.productRepository = productRepository;
        this.priceRepository = priceRepository;
    }

    public ProductResponse findByBarcode(String barcodeCode) {
        Product product = productRepository.findActiveByBarcode(barcodeCode)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product not found for barcode: " + barcodeCode));
        BigDecimal price = priceRepository.findLatestByProductId(product.getId())
            .map(ProductPrice::getPrice)
            .orElse(BigDecimal.ZERO);
        return new ProductResponse(product.getId(), product.getName(), barcodeCode, price);
    }

    public Page<ProductResponse> search(String query, Integer categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.searchByNameAndCategory(query, categoryId, pageable)
            .map(p -> {
                BigDecimal price = priceRepository.findLatestByProductId(p.getId())
                    .map(ProductPrice::getPrice)
                    .orElse(BigDecimal.ZERO);
                String barcode = p.getBarcodes().isEmpty() ? "" : p.getBarcodes().get(0).getCode();
                return new ProductResponse(p.getId(), p.getName(), barcode, price);
            });
    }

    public Page<ProductResponse> getUpdatedSince(LocalDateTime since, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findByUpdatedAtAfterAndActiveTrue(since, pageable)
            .map(p -> {
                BigDecimal price = priceRepository.findLatestByProductId(p.getId())
                    .map(ProductPrice::getPrice)
                    .orElse(BigDecimal.ZERO);
                String barcode = p.getBarcodes().isEmpty() ? "" : p.getBarcodes().get(0).getCode();
                return new ProductResponse(p.getId(), p.getName(), barcode, price);
            });
    }
}