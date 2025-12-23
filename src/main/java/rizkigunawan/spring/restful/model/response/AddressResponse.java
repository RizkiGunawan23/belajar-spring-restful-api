package rizkigunawan.spring.restful.model.response;

import java.util.UUID;

import lombok.Builder;

@Builder
public record AddressResponse(

    UUID addressId,

    String street,

    String subdistrict,

    String district,

    String city,

    String province,

    String postalCode

) {}
