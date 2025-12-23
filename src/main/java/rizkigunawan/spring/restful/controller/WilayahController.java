package rizkigunawan.spring.restful.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.external.wilayah.model.WilayahResponse;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.service.WilayahService;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/wilayah")
@RequiredArgsConstructor
public class WilayahController {

    private final WilayahService wilayahService;

    @GetMapping(
        path = "/provinces",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ApiResponse<List<WilayahResponse>> getProvinces(User user) {
        List<WilayahResponse> response = wilayahService.getProvinces();

        return ApiResponse.<List<WilayahResponse>>builder()
                .message("Provinces received successfully.")
                .data(response)
                .build();
    }

    @GetMapping(
        path = "/cities/{provinceCode}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ApiResponse<List<WilayahResponse>> getCities(
        User user, 
        @PathVariable String provinceCode
    ) {
        List<WilayahResponse> response = wilayahService.getCities(provinceCode);

        return ApiResponse.<List<WilayahResponse>>builder()
                .message("Cities received successfully.")
                .data(response)
                .build();
    }

    @GetMapping(
        path = "/districts/{cityCode}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ApiResponse<List<WilayahResponse>> getDistricts(
        User user, 
        @PathVariable String cityCode
    ) {
        List<WilayahResponse> response = wilayahService.getDistricts(cityCode);

        return ApiResponse.<List<WilayahResponse>>builder()
                .message("Districts received successfully.")
                .data(response)
                .build();
    }

    @GetMapping(
        path = "/subdistricts/{districtCode}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ApiResponse<List<WilayahResponse>> getSubdistricts(
        User user, 
        @PathVariable String districtCode
    ) {
        List<WilayahResponse> response = wilayahService.getSubdistricts(districtCode);
        
        return ApiResponse.<List<WilayahResponse>>builder()
                .message("Subdistricts received successfully.")
                .data(response)
                .build();
    }
    
}
