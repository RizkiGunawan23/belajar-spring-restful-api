package rizkigunawan.spring.restful.model.request.address;

import org.hibernate.validator.constraints.UUID;

import jakarta.validation.constraints.NotBlank;
import rizkigunawan.spring.restful.validation.payload.InvalidUUIDPayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

public record AddressCommonPathParam(

    @NotBlank(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String contactId,
    
    @NotBlank(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String addressId

) {}
