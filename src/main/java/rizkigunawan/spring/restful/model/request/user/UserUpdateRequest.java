package rizkigunawan.spring.restful.model.request.user;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import rizkigunawan.spring.restful.validation.payload.InvalidPatternPayload;
import rizkigunawan.spring.restful.validation.payload.InvalidSizePayload;

@Builder
public record UserUpdateRequest(
    
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,100}$",
        payload = InvalidPatternPayload.class
    )
    String password,

    @Size(  
        min = 1,
        max = 100,
        payload = InvalidSizePayload.class
    )   
    String name

) {}