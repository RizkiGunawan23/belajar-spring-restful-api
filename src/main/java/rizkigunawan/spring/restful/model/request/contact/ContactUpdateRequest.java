package rizkigunawan.spring.restful.model.request.contact;

import org.hibernate.validator.constraints.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.With;
import rizkigunawan.spring.restful.validation.payload.InvalidPatternPayload;
import rizkigunawan.spring.restful.validation.payload.InvalidSizePayload;
import rizkigunawan.spring.restful.validation.payload.InvalidUUIDPayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
@With
public record ContactUpdateRequest(

    // Id tetap disimpan agar bisa dilakukan validasi secara serentak.
    @JsonIgnore
    @NotNull(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String contactId,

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
