package rizkigunawan.spring.restful.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.external.wilayah.client.WilayahRestClient;
import rizkigunawan.spring.restful.external.wilayah.model.WilayahResponse;

@Service
@RequiredArgsConstructor
public class WilayahServiceImpl implements WilayahService {
    
    private final WilayahRestClient wilayahRestClient;

    @Override
    public List<WilayahResponse> getProvinces() {
        return wilayahRestClient.getProvinces();
    }

    @Override
    public List<WilayahResponse> getCities(String provinceCode) {
        return wilayahRestClient.getCities(provinceCode);
    }

    @Override
    public List<WilayahResponse> getDistricts(String cityCode) {
        return wilayahRestClient.getDistricts(cityCode);
    }

    @Override
    public List<WilayahResponse> getSubdistricts(String districtCode) {
        return wilayahRestClient.getSubDistricts(districtCode);
    }

}
