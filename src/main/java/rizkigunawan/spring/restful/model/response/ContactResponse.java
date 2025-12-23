package rizkigunawan.spring.restful.model.response;

import java.util.UUID;

import lombok.Builder;

@Builder
public record ContactResponse(

    UUID contactId,

    String firstName,
    
    String lastName,
    
    String email,
    
    String phoneNumber

) {}
