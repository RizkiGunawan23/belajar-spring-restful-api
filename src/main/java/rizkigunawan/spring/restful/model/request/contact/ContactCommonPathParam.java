package rizkigunawan.spring.restful.model.request.contact;

import org.hibernate.validator.constraints.UUID;

import jakarta.validation.constraints.NotBlank;
import rizkigunawan.spring.restful.validation.payload.InvalidUUIDPayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

public record ContactCommonPathParam(

    @NotBlank(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String contactId

) {}
