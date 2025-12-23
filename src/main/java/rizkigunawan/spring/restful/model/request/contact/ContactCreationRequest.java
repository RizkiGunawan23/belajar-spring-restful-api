package rizkigunawan.spring.restful.model.request.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import rizkigunawan.spring.restful.validation.payload.InvalidPatternPayload;
import rizkigunawan.spring.restful.validation.payload.InvalidSizePayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
public record ContactCreationRequest(

    @NotBlank(payload = RequiredPayload.class)
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String firstName,
    
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String lastName,
    
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    @Email(payload = InvalidPatternPayload.class)
    String email,
    
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    @Pattern(
        regexp = "^(?:\\+62|62|0)(?:[0-9][ .-]?){7,14}[0-9]$",
        payload = InvalidPatternPayload.class
    )
    String phoneNumber

) {}
