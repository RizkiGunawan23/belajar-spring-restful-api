package rizkigunawan.spring.restful.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import rizkigunawan.spring.restful.common.error.ErrorCode;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.InvalidInputDetail;
import rizkigunawan.spring.restful.model.response.InvalidInputResponse;
import rizkigunawan.spring.restful.utils.ConstraintViolationUtils;

@RestControllerAdvice
public class ErrorController {
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> constraintViolationException(ConstraintViolationException exception) {
        InvalidInputResponse fieldErrors = new InvalidInputResponse();

        exception.getConstraintViolations().forEach(violation -> {
            String field = violation.getPropertyPath().toString();

            ErrorCode code = ConstraintViolationUtils.resolvePayloadErrorCode(violation);

            TreeMap<String,Object> details = ConstraintViolationUtils.extractDetails(violation);

            fieldErrors.computeIfAbsent(
                field,
                (_) -> new ArrayList<>()
            ).add(InvalidInputDetail.builder()
                    .code(code.name())
                    .details(details)
                    .build()
            );
        });

        return ResponseEntity.badRequest().body(
                ApiResponse.<Void>builder()
                        .message("INVALID_INPUT")
                        .errors(fieldErrors)
                        .build()
                );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> noResourceFoundException(NoResourceFoundException exception) {
        String methodName = exception.getHttpMethod().name();
        String resourcePath = exception.getResourcePath();

        String message = "HTTP method " + methodName + " with path " + resourcePath + " doesn't exists.";

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse.<Void>builder()
                        .message(message)
                        .build()
                );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> httpRequestMethodNotSupportedException(
        HttpRequestMethodNotSupportedException exception,
        HttpServletRequest request
    ) {
        String notSupportedMethod = exception.getMessage();
        String[] supportedMethods = exception.getSupportedMethods();
        String path = request.getRequestURI();

        StringBuilder builder = new StringBuilder();

        builder.append(notSupportedMethod)
            .append(" with path ")
            .append("'")
            .append(path)
            .append("'")
            .append(".")
            .append(" Please use ");
        
        List.of(supportedMethods).forEach(supportedMethod -> {
            builder.append("'")
                .append(supportedMethod)
                .append("'")
                .append(" ");
        });

        String message = builder.append("instead.").toString();

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(
                ApiResponse.<Void>builder()
                        .message(message)
                        .build()
                );
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> httpMediaTypeNotSupportedException(
        HttpMediaTypeNotSupportedException exception,
        HttpServletRequest request
    ) {
        String notSupportedMediaType = exception.getMessage().replace(".", "");
        List<MediaType> supportedMediaTypes = exception.getSupportedMediaTypes();
        String path = request.getRequestURI();

        StringBuilder builder = new StringBuilder();

        builder.append(notSupportedMediaType)
            .append(" with path ")
            .append("'")
            .append(path)
            .append("'")
            .append(".")
            .append(" Please use ");
        
        supportedMediaTypes.forEach(supportedMediaType -> {
            builder.append("'")
                .append(supportedMediaType)
                .append("'")
                .append(" ");
        });

        String message = builder.append("instead.").toString();

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(
                ApiResponse.<Void>builder()
                        .message(message)
                        .build()
                );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> responseStatusException(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(
                ApiResponse.<Void>builder()
                        .message(exception.getReason())
                        .build()
                );
    }

}
