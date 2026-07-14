package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.CityDTO;
import com.mps.common.model.StateDTO;

public interface StateDAO extends GenericDao<StateDTO, Long> {

	List<StateDTO> getState();

	List<StateDTO> getStateDetail(Long stateId);

	List<StateDTO> getStateDetailByName(String stateName);

	List<StateDTO> getCountryDetailBystateId(Integer countryId);

	List<StateDTO> getStateDetail();
	// JAYP-184
	String getStateName(String stateID) ;
	

	List<StateDTO> getInstituteStateDetail();

}
