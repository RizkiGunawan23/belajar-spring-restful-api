package rizkigunawan.spring.restful.model.request.contact;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import rizkigunawan.spring.restful.validation.payload.RequiredPayload;

@Builder
public record ContactSearchRequest(

    String name,

    String email,

    String phoneNumber,

    @NotNull(payload = RequiredPayload.class)
    Integer page,
    
    @NotNull(payload = RequiredPayload.class)
    Integer size

) {}
