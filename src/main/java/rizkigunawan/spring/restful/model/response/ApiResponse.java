package rizkigunawan.spring.restful.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Builder;

@Builder
@JsonInclude(Include.NON_NULL)
public record ApiResponse<T>(

    String message,

    T data,

    InvalidInputResponse errors

) {}
