package mn.edu.pos.branch.exception;

import mn.edu.pos.branch.dto.response.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

  @InjectMocks
  GlobalExceptionHandler handler;

  // ── BRANCH 1: ResourceNotFoundException → 404 ────────────────────────────
  @Test
  void handleNotFound_returns404() {
    ResponseEntity<ErrorResponse> resp =
        handler.handleNotFound(new ResourceNotFoundException("Sale not found: abc"));

    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(resp.getBody()).isNotNull();
    assertThat(resp.getBody().getError()).contains("Sale not found");
    assertThat(resp.getBody().getTimestamp()).isNotNull();
  }

  // ── BRANCH 2: DuplicateSaleException → 409 ───────────────────────────────
  @Test
  void handleDuplicate_returns409() {
    ResponseEntity<ErrorResponse> resp =
        handler.handleDuplicate(new DuplicateSaleException("Duplicate: abc-123"));

    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(resp.getBody().getError()).contains("Duplicate");
  }

  // ── BRANCH 3: MethodArgumentNotValidException → 400 ─────────────────────
  @Test
  void handleValidation_returns400_withFieldMessages() {
    MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
    BindingResult bindingResult = mock(BindingResult.class);
    FieldError fieldError = new FieldError("req", "branchId", "branch_id is required");

    when(ex.getBindingResult()).thenReturn(bindingResult);
    when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

    ResponseEntity<ErrorResponse> resp = handler.handleValidation(ex);

    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(resp.getBody().getError()).contains("branchId");
    assertThat(resp.getBody().getError()).contains("branch_id is required");
  }

  // ── BRANCH 4: multiple validation errors concatenated ────────────────────
  @Test
  void handleValidation_multipleErrors_concatenated() {
    MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
    BindingResult bindingResult = mock(BindingResult.class);
    FieldError err1 = new FieldError("req", "branchId", "must not be null");
    FieldError err2 = new FieldError("req", "posId", "must not be null");

    when(ex.getBindingResult()).thenReturn(bindingResult);
    when(bindingResult.getFieldErrors()).thenReturn(List.of(err1, err2));

    ResponseEntity<ErrorResponse> resp = handler.handleValidation(ex);

    assertThat(resp.getBody().getError()).contains("branchId");
    assertThat(resp.getBody().getError()).contains("posId");
  }

  // ── BRANCH 5: IllegalArgumentException → 400 ─────────────────────────────
  @Test
  void handleIllegal_returns400() {
    ResponseEntity<ErrorResponse> resp =
        handler.handleIllegal(new IllegalArgumentException("Insufficient cash"));

    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(resp.getBody().getError()).contains("Insufficient cash");
  }

  // ── BRANCH 6: generic Exception → 500 ────────────────────────────────────
  @Test
  void handleGeneric_returns500() {
    ResponseEntity<ErrorResponse> resp =
        handler.handleGeneric(new RuntimeException("Unexpected DB failure"));

    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(resp.getBody().getError()).isEqualTo("Internal server error");
  }
}