package rizkigunawan.spring.restful.model.request.address;

import org.hibernate.validator.constraints.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.With;
import rizkigunawan.spring.restful.validation.payload.InvalidSizePayload;
import rizkigunawan.spring.restful.validation.payload.InvalidUUIDPayload;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
@With
public record AddressUpdateRequest(

    @JsonIgnore
    @NotBlank(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String contactId,
    
    @JsonIgnore
    @NotBlank(payload = RequiredPayload.class)
    @UUID(payload = InvalidUUIDPayload.class)
    String addressId,

    @Size(
        max = 200,
        payload = InvalidSizePayload.class
    )
    String street,
    
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String subdistrict,
    
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String district,
    
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String city,
    
    @NotBlank(payload = RequiredPayload.class)
    @Size(
        max = 100,
        payload = InvalidSizePayload.class
    )
    String province,
    
    @Size(
        max = 10,
        payload = InvalidSizePayload.class
    )
    String postalCode

) {}
