package rizkigunawan.spring.restful.external.wilayah.model;

import lombok.Builder;

@Builder
public record WilayahResponse(

    String code,

    String name

) {}
