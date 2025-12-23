package rizkigunawan.spring.restful.model.response;

import java.util.TreeMap;

import lombok.Builder;

@Builder
public record InvalidInputDetail (

    String code,

    TreeMap<String, Object> details

){}