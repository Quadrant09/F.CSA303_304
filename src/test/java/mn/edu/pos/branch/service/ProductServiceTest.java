package mn.edu.pos.branch.service;

import mn.edu.pos.branch.dto.response.ProductResponse;
import mn.edu.pos.branch.entity.*;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.repository.ProductPriceRepository;
import mn.edu.pos.branch.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @Mock ProductPriceRepository priceRepository;
    @InjectMocks ProductService productService;

    Product product;
    Barcode barcode;
    ProductPrice price;

    @BeforeEach
    void setUp() {
        Category cat = new Category();
        cat.setId(1); cat.setName("Food");

        product = new Product();
        product.setId(1); product.setName("Milk 1L");
        product.setCategory(cat); product.setActive(true);

        barcode = new Barcode();
        barcode.setId(1); barcode.setCode("1234567890123");
        barcode.setProduct(product);
        product.getBarcodes().add(barcode);

        price = new ProductPrice();
        price.setId(1); price.setProduct(product);
        price.setPrice(new BigDecimal("3200.00"));
    }

    @Test
    void findByBarcode_found_withPrice() {
        when(productRepository.findActiveByBarcode("1234567890123")).thenReturn(Optional.of(product));
        when(priceRepository.findLatestByProductId(1)).thenReturn(Optional.of(price));

        ProductResponse resp = productService.findByBarcode("1234567890123");

        assertThat(resp.getId()).isEqualTo(1);
        assertThat(resp.getName()).isEqualTo("Milk 1L");
        assertThat(resp.getBarcode()).isEqualTo("1234567890123");
        assertThat(resp.getPrice()).isEqualByComparingTo("3200.00");
    }

    @Test
    void findByBarcode_notFound_throwsResourceNotFound() {
        when(productRepository.findActiveByBarcode("9999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findByBarcode("9999999999999"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("9999999999999");
    }

    @Test
    void findByBarcode_found_noPriceYet_returnsZero() {
        when(productRepository.findActiveByBarcode("1234567890123")).thenReturn(Optional.of(product));
        when(priceRepository.findLatestByProductId(1)).thenReturn(Optional.empty());

        ProductResponse resp = productService.findByBarcode("1234567890123");

        assertThat(resp.getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void search_withResults_hasBarcodes() {
        Page<Product> page = new PageImpl<>(List.of(product));
        when(productRepository.searchByNameAndCategory("milk", null, PageRequest.of(0, 20)))
            .thenReturn(page);
        when(priceRepository.findLatestByProductId(1)).thenReturn(Optional.of(price));

        Page<ProductResponse> result = productService.search("milk", null, 0, 20);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Milk 1L");
        assertThat(result.getContent().get(0).getBarcode()).isEqualTo("1234567890123");
    }

    @Test
    void search_productWithNoBarcodes_returnsEmptyString() {
        product.getBarcodes().clear(); // product exists but no barcode assigned
        Page<Product> page = new PageImpl<>(List.of(product));
        when(productRepository.searchByNameAndCategory(null, null, PageRequest.of(0, 20)))
            .thenReturn(page);
        when(priceRepository.findLatestByProductId(1)).thenReturn(Optional.of(price));

        Page<ProductResponse> result = productService.search(null, null, 0, 20);

        assertThat(result.getContent().get(0).getBarcode()).isEmpty();
    }

    @Test
    void search_noResults_returnsEmptyPage() {
        Page<Product> emptyPage = new PageImpl<>(Collections.emptyList());
        when(productRepository.searchByNameAndCategory("xyz", 5, PageRequest.of(0, 10)))
            .thenReturn(emptyPage);

        Page<ProductResponse> result = productService.search("xyz", 5, 0, 10);

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void search_withCategoryFilter() {
        Page<Product> page = new PageImpl<>(List.of(product));
        when(productRepository.searchByNameAndCategory("milk", 1, PageRequest.of(0, 20)))
            .thenReturn(page);
        when(priceRepository.findLatestByProductId(1)).thenReturn(Optional.empty());

        Page<ProductResponse> result = productService.search("milk", 1, 0, 20);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}