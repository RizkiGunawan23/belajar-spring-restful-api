package rizkigunawan.spring.restful.model.response;

import java.util.List;

import lombok.Builder;

@Builder
public record AddressSearchResponse(

    List<AddressResponse> elements,

    long totalPages,

    long totalElements,

    long numberOfElements,

    long pageNumber,

    long pageSize,

    Boolean isFirst,

    Boolean isLast,

    Boolean hasPrevious,

    Boolean hasNext

) {}
