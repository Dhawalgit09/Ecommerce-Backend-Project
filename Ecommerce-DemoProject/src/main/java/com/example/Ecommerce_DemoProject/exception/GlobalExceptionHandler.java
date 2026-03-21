package com.example.Ecommerce_DemoProject.exception;

import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.common.ErrorResponseDto;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageResolver messageResolver;

    public GlobalExceptionHandler(MessageResolver messageResolver) {
        this.messageResolver = messageResolver;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponseDto> handleBusinessException(
            BusinessException ex
    ) {
        logWarn(ex);
        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                HttpStatus.BAD_REQUEST.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        logger.warn(
                "Validation failed: fieldErrorCount={}",
                ex.getBindingResult().getFieldErrorCount()
        );

        Map<String, String> validationErrors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.put(
                        error.getField(),
                        error.getDefaultMessage()
                )
        );

        ErrorResponseDto response = new ErrorResponseDto(
                messageResolver.getMessage("error.validation.failed"),
                HttpStatus.BAD_REQUEST.value(),
                validationErrors,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidEmailException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidEmail(InvalidEmailException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.NOT_FOUND;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(AccountNotActivatedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountNotActivated(AccountNotActivatedException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.FORBIDDEN;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountLocked(AccountLockedException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.LOCKED;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidPassword(InvalidPasswordException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.UNAUTHORIZED;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(UnauthorizedRoleException.class)
    public ResponseEntity<ErrorResponseDto> handleUnauthorizedRole(UnauthorizedRoleException ex) {
        logWarn(ex);

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                HttpStatus.FORBIDDEN.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ResponseEntity<?> handleUnauthorized(AuthenticationCredentialsNotFoundException ex) {
        logWarn(ex);

        Map<String, Object> response = new HashMap<>();
        response.put("status", 401);
        response.put("message", messageResolver.getMessage("error.not.logged.in"));

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidToken(InvalidTokenException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.UNAUTHORIZED;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(TokenAlreadyLoggedOutException.class)
    public ResponseEntity<ErrorResponseDto> handleTokenAlreadyLoggedOut(TokenAlreadyLoggedOutException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.UNAUTHORIZED;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleCustomerNotFound(CustomerNotFoundException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.NOT_FOUND;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleTypeMismatch(Exception ex) {
        logWarn(ex);

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.getMessage("error.request.parameter.invalid"),
                HttpStatus.BAD_REQUEST.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(
            AccessDeniedException ex
    ) {

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.getMessage("error.access.denied"),
                HttpStatus.FORBIDDEN.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(SellerNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleSellerNotFound(SellerNotFoundException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.NOT_FOUND;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleAddressNotFound(AddressNotFoundException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.NOT_FOUND;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(CompanyContactAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleCompanyContactAlreadyExistsException(
            CompanyContactAlreadyExistsException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.CONFLICT;

        ErrorResponseDto errorResponse = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UserAlreadyDeletedException.class)
    public ResponseEntity<ErrorResponseDto> handleUserAlreadyDeletedException(
            UserAlreadyDeletedException ex
    ) {
        logWarn(ex);

        HttpStatus status = HttpStatus.GONE;

        ErrorResponseDto response = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.GONE);
    }

    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<ErrorResponseDto> handleunauthorizedAccess(
            UnauthorizedActionException ex
    ) {
        logWarn(ex);

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                HttpStatus.FORBIDDEN.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }


    @ExceptionHandler(ContactAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleContactAlreadyExistsException(
            ContactAlreadyExistsException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.CONFLICT;

        ErrorResponseDto errorResponse = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex
    ) {
        logger.error("Unhandled exception", ex);
        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.getMessage("error.generic"),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {
        logWarn(ex);

        ErrorResponseDto response = new ErrorResponseDto(
                messageResolver.getMessage("error.request.body.invalid"),
                400,
                null,
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidEmail(CategoryNotFoundException ex) {
        logWarn(ex);

        HttpStatus status = HttpStatus.NOT_FOUND;

        ErrorResponseDto error = new ErrorResponseDto(
                messageResolver.resolveExceptionMessage(ex),
                status.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponseDto> handleMissingParams(
            MissingServletRequestParameterException ex) {
        logger.warn("Missing request parameter: {}", ex.getParameterName());

        return new ResponseEntity<>(
                new ErrorResponseDto(
                        messageResolver.getMessage(
                                "error.request.parameter.required",
                                ex.getParameterName()
                        ),
                        400,
                        null,
                        LocalDateTime.now()
                ),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponseDto> handleNoResourceFoundException(
            NoResourceFoundException ex) {
        logger.warn("No resource found: {}", ex.getResourcePath());

        return ResponseEntity.status(400).body(
                new ApiResponseDto(
                        messageResolver.getMessage("error.endpoint.invalid"),
                        400,
                        LocalDateTime.now()
                )
        );
    }

    private void logWarn(Exception ex) {
        logger.warn(
                "Handled exception: type={} message={}",
                ex.getClass().getSimpleName(),
                ex.getMessage()
        );
    }


    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex
    ) {
        logWarn(ex);

        String message = "Method '" + ex.getMethod() + "' is not supported";

        ErrorResponseDto error = new ErrorResponseDto(
                message,
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                null,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.METHOD_NOT_ALLOWED);
    }
}
