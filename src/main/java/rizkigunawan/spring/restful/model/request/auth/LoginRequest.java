package rizkigunawan.spring.restful.model.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import rizkigunawan.spring.restful.validation.payload.InvalidSizePayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
public record LoginRequest(

    @NotBlank(payload = RequiredPayload.class)
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String username,
    
    @NotBlank(payload = RequiredPayload.class)
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String password

) {}
