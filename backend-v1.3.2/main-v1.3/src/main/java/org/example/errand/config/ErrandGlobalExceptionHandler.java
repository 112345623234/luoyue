package org.example.errand.config;

import org.example.errand.common.ApiResult;
import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "org.example.errand.controller")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErrandGlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResult<Object>> handleBiz(BizException exception) {
        ApiResult<Object> body = ApiResult.fail(exception.getErrorCode(), exception.getMessage());
        return ResponseEntity.status(resolveHttpStatus(exception.getErrorCode())).body(body);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiResult<Object>> handleValid(Exception exception) {
        String msg = "INVALID_PARAM";
        if (exception instanceof MethodArgumentNotValidException) {
            FieldError fieldError = ((MethodArgumentNotValidException) exception).getBindingResult().getFieldError();
            if (fieldError != null) {
                msg = fieldError.getField() + " " + fieldError.getDefaultMessage();
            }
        }
        return ResponseEntity.badRequest().body(ApiResult.fail(ErrorCode.INVALID_PARAM, msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Object>> handleUnknown(Exception exception) {
        exception.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResult.fail(ErrorCode.INTERNAL_ERROR, exception.getMessage() != null ? exception.getMessage() : "INTERNAL_ERROR"));
    }

    private HttpStatus resolveHttpStatus(ErrorCode errorCode) {
        int code = errorCode.getCode();
        if (code >= 40100 && code < 40200) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (code >= 40300 && code < 40400) {
            return HttpStatus.FORBIDDEN;
        }
        if (code == ErrorCode.NOT_FOUND.getCode()) {
            return HttpStatus.NOT_FOUND;
        }
        if (code >= 40910 && code <= 40999) {
            return HttpStatus.CONFLICT;
        }
        if (code >= 42900 && code < 43000) {
            return HttpStatus.TOO_MANY_REQUESTS;
        }
        if (code >= 40000 && code < 50000) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
