package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.CountryDTO;

public interface ICountryDAO extends GenericDao<CountryDTO, Long> {

	List<CountryDTO> getCountry();

	List<CountryDTO> getCountryDetail(Long countryId);

	List<CountryDTO> getCountryDetailByName(String countryName);

	List<CountryDTO> getCountryDetailByCode(String countryCode);

	List<CountryDTO> getCountryDetail();

	List<CountryDTO> getInstituteCountryDetail();

}
