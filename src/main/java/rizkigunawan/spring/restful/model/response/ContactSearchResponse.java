package rizkigunawan.spring.restful.model.response;

import java.util.List;

import lombok.Builder;

@Builder
public record ContactSearchResponse(

    List<ContactResponse> elements,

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
