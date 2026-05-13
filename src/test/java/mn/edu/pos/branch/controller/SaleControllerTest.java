package mn.edu.pos.branch.controller;

import mn.edu.pos.branch.dto.request.CreateSaleRequest;
import mn.edu.pos.branch.dto.request.SaleItemRequest;
import mn.edu.pos.branch.dto.response.CreateSaleResponse;
import mn.edu.pos.branch.dto.response.SaleResponse;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.service.SaleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleControllerTest {

  @Mock SaleService saleService;
  @InjectMocks SaleController saleController;

  CreateSaleRequest buildRequest(UUID id) {
    SaleItemRequest item = new SaleItemRequest();
    item.setProductId(10); item.setQuantity(2); item.setPrice(new BigDecimal("4500"));
    CreateSaleRequest req = new CreateSaleRequest();
    req.setId(id); req.setBranchId(1); req.setPosId(1); req.setPaymentTypeId(1);
    req.setItems(List.of(item)); req.setTotalAmount(new BigDecimal("9000"));
    return req;
  }

  @Test
  void createSale_stored_returns201() {
    UUID id = UUID.randomUUID();
    CreateSaleResponse resp = new CreateSaleResponse();
    resp.setId(id); resp.setStatus("stored");
    when(saleService.createSale(any())).thenReturn(resp);

    var result = saleController.createSale(buildRequest(id));

    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(result.getBody().getStatus()).isEqualTo("stored");
  }

  @Test
  void createSale_alreadyStored_returns200() {
    UUID id = UUID.randomUUID();
    CreateSaleResponse resp = new CreateSaleResponse();
    resp.setId(id); resp.setStatus("already_stored");
    when(saleService.createSale(any())).thenReturn(resp);

    var result = saleController.createSale(buildRequest(id));

    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
  }

  @Test
  void getSale_returnsOk() {
    UUID id = UUID.randomUUID();
    SaleResponse resp = new SaleResponse();
    resp.setId(id);
    when(saleService.getSale(id)).thenReturn(resp);

    var result = saleController.getSale(id);

    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(result.getBody().getId()).isEqualTo(id);
  }

  @Test
  void getSale_notFound_throws() {
    UUID id = UUID.randomUUID();
    when(saleService.getSale(id)).thenThrow(new ResourceNotFoundException("Not found"));
    assertThatThrownBy(() -> saleController.getSale(id))
        .isInstanceOf(ResourceNotFoundException.class);
  }
}