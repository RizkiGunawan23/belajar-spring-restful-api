package rizkigunawan.spring.restful.external.wilayah.client;

import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.external.wilayah.model.WilayahResponse;

@Component
@RequiredArgsConstructor
public class WilayahRestClient {
    
    private final RestClient wilayahApiRestClient;

    private record WilayahResponseWrapper(

        List<WilayahResponse> data,

        Map<String, Object> meta

    ) {}

    public List<WilayahResponse> getProvinces() {
        WilayahResponseWrapper responseWrapper = wilayahApiRestClient.get()
                .uri("/provinces.json")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return responseWrapper.data;
    }

    public List<WilayahResponse> getCities(String provinceCode) {
        WilayahResponseWrapper responseWrapper = wilayahApiRestClient.get()
                .uri("/regencies/{code}.json", provinceCode)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return responseWrapper.data;
    }

    public List<WilayahResponse> getDistricts(String cityCode) {
        WilayahResponseWrapper responseWrapper = wilayahApiRestClient.get()
                .uri("/districts/{code}.json", cityCode)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return responseWrapper.data;
    }

    public List<WilayahResponse> getSubDistricts(String districtCode) {
        WilayahResponseWrapper responseWrapper = wilayahApiRestClient.get()
                .uri("/villages/{code}.json", districtCode)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return responseWrapper.data;
    }

}
