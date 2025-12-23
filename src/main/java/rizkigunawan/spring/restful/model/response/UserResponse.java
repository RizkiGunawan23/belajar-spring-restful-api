package rizkigunawan.spring.restful.model.response;

import lombok.Builder;

@Builder
public record UserResponse(

    String username,

    String name

) {}
