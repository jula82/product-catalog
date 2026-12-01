
package pl.jula.productcatalog.shared.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import pl.jula.productcatalog.product.application.PartialBulkUpdateException;

import pl.jula.productcatalog.shared.domain.ResourceNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldReturn404WhenResourceIsNotFound() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Product not found");

        var response = handler.handleNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Product not found", response.getBody().get("message"));
    }

    @Test
    void shouldReturn400WhenArgumentIsInvalid() {
        IllegalArgumentException exception =
                new IllegalArgumentException("Invalid argument");

        var response = handler.handleBadRequest(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid argument", response.getBody().get("message"));
    }

    @Test
    void shouldReturn409WhenOperationConflictsWithCurrentState() {
        IllegalStateException exception =
                new IllegalStateException("Product already exists");

        var response = handler.handleConflict(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Product already exists", response.getBody().get("message"));
    }

    @Test
    void shouldReturn409WhenDataIntegrityIsViolated() {
        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Duplicate key");

        var response = handler.handleDataIntegrityViolation(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "The operation conflicts with existing data.",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturn400WhenRequestValidationFails() {
        var bindingResult = new BeanPropertyBindingResult(
                new Object(),
                "request"
        );

        bindingResult.addError(
                new FieldError(
                        "request",
                        "name",
                        "must not be blank"
                )
        );

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        var response = handler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "name: must not be blank",
                response.getBody().get("message")
        );
    }

    @Test
        void shouldReturn409WhenBulkUpdateIsPartiallyCompleted() {
        PartialBulkUpdateException exception =
                new PartialBulkUpdateException(
                        500,
                        new RuntimeException("Database failure")
                );

        var response = handler.handlePartialBulkUpdate(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Bulk update partially completed.",
                response.getBody().get("message")
        );
        assertEquals(500, response.getBody().get("updatedCount"));
        assertEquals(
                "PARTIALLY_COMPLETED",
                response.getBody().get("status")
        );
        }
}
