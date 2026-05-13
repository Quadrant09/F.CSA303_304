package mn.edu.pos.branch.controller;

import mn.edu.pos.branch.dto.response.ProductResponse;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

  @Mock ProductService productService;
  @InjectMocks ProductController productController;

  ProductResponse buildProductResponse() {
    ProductResponse r = new ProductResponse();
    r.setId(1);
    r.setName("Milk 1L");
    r.setPrice(new BigDecimal("3200.00"));
    return r;
  }

  @Test
  void getByBarcode_returnsOk() {
    when(productService.findByBarcode("123")).thenReturn(buildProductResponse());
    var resp = productController.getByBarcode("123");
    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(resp.getBody().getName()).isEqualTo("Milk 1L");
  }

  @Test
  void getByBarcode_notFound_throws() {
    when(productService.findByBarcode("000")).thenThrow(new ResourceNotFoundException("Not found"));
    assertThatThrownBy(() -> productController.getByBarcode("000"))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void search_returnsPage() {
    Page<ProductResponse> page = new PageImpl<>(List.of(buildProductResponse()));
    when(productService.search("milk", null, 0, 20)).thenReturn(page);
    var resp = productController.search("milk", null, 0, 20);
    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(resp.getBody().getContent()).hasSize(1);
  }

  @Test
  void search_emptyResult_returnsEmptyPage() {
    Page<ProductResponse> page = new PageImpl<>(List.of());
    when(productService.search(null, null, 0, 20)).thenReturn(page);
    var resp = productController.search(null, null, 0, 20);
    assertThat(resp.getBody().getContent()).isEmpty();
  }
}