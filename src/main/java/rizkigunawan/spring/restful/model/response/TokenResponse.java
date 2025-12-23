package rizkigunawan.spring.restful.model.response;

import lombok.Builder;

@Builder
public record TokenResponse(

    String token,

    Long expiredAt

) {}
