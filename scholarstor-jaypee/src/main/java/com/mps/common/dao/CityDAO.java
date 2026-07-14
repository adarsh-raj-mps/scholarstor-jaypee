package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.CityDTO;

public interface CityDAO extends GenericDao<CityDTO, Long> {

	List<CityDTO> getCity();

	List<CityDTO> getCityDetail(Long countryId);

	List<CityDTO> getCityDetailByName(String countryName);

	List<CityDTO> getCityDetailBystateId(Integer stateId);

	List<CityDTO> getCityDetail();
	// JAYP-184
	String getCityName(String cityID) ;

	List<CityDTO> getInstituteCityDetail();

}
