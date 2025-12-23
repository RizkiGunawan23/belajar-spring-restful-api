package rizkigunawan.spring.restful.service;

import java.util.List;

import rizkigunawan.spring.restful.external.wilayah.model.WilayahResponse;

public interface WilayahService {
    
    List<WilayahResponse> getProvinces();

    List<WilayahResponse> getCities(String provinceCode);
    
    List<WilayahResponse> getDistricts(String cityCode);

    List<WilayahResponse> getSubdistricts(String districtCode);

}
