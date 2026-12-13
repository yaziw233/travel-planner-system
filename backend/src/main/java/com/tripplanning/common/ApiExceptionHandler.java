package com.tripplanning.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = switch (ex) {
            case ResponseStatusException expected when expected.getReason() != null -> expected.getReason();
            case MethodArgumentNotValidException invalid -> {
                FieldError field = invalid.getBindingResult().getFieldError();
                yield field == null ? "请求参数不合法" : field.getDefaultMessage();
            }
            case HttpMessageNotReadableException ignored -> "请求体格式不正确";
            default -> {
                HttpStatus knownStatus = HttpStatus.resolve(status.value());
                yield knownStatus == null ? "请求处理失败" : knownStatus.getReasonPhrase();
            }
        };
        return super.handleExceptionInternal(
                ex, ApiResponse.error(status.value(), message), headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> unexpected(Exception ex) {
        LOG.error("Unhandled API error", ex);
        return ResponseEntity.internalServerError()
                .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务器处理失败"));
    }
}
