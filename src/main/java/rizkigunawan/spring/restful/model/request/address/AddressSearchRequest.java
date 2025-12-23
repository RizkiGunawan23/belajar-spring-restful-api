package rizkigunawan.spring.restful.model.request.address;

import org.hibernate.validator.constraints.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.With;
import rizkigunawan.spring.restful.validation.payload.InvalidUUIDPayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
@With
public record AddressSearchRequest(

    @NotBlank(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String contactId,

    @NotNull(payload = RequiredPayload.class)
    Integer page,
    
    @NotNull(payload = RequiredPayload.class)
    Integer size

) {}
