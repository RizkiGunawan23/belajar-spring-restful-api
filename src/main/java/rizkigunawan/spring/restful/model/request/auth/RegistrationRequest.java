package rizkigunawan.spring.restful.model.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import rizkigunawan.spring.restful.validation.payload.InvalidPatternPayload;
import rizkigunawan.spring.restful.validation.payload.InvalidSizePayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
public record RegistrationRequest(

    @NotBlank(payload = RequiredPayload.class)
    @Size(   
        max = 100,
        payload = InvalidSizePayload.class
    )
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d@$!%*?&]{8,100}$",
        payload = InvalidPatternPayload.class
    )
    String username,
    
    @NotBlank(payload = RequiredPayload.class)
    @Size(   
        max = 100,
        payload = InvalidSizePayload.class
    )
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,100}$",
        payload = InvalidPatternPayload.class
    )
    String password,
    
    @NotBlank(payload = RequiredPayload.class)
    @Size(   
        max = 100,
        payload = InvalidSizePayload.class
    )
    String name

) {}
