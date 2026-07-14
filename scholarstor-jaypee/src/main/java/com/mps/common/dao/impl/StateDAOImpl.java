package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.dao.StateDAO;
import com.mps.common.model.StateDTO;

@Repository("stateDAO")
public class StateDAOImpl extends GenericDaoImpl<StateDTO, Long> implements StateDAO, RowMapper<StateDTO> {

	public StateDAOImpl() {
		super(StateDTO.class);
	}

	@Override
	public String getTableName() {
		return "state";
	}

	@Override
	public String getPrimaryKey() {
		return "state_id";
	}

	@Override
	public String getFields() {
		return "state_name,state_id,country_id";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public StateDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		StateDTO state = new StateDTO();
		state.setStateId(rs.getString("state_id"));
		state.setStateName(rs.getString("state_name"));
		//city.setCityCode(rs.getString("country_code"));
		state.setCountryId(rs.getInt("country_id"));
		return state;
	}

	@Override
	@Transactional
	public List<StateDTO> getStateDetail(Long stateId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM state WHERE state_id = ?");
		return getJDBC().query(sb.toString(), this, stateId);
	}

	@Override
	@Transactional
	public List<StateDTO> getCountryDetailBystateId(Integer countryId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM state WHERE country_id = ?");
		return getJDBC().query(sb.toString(), this, countryId);
	}

	@Override
	@Transactional
	public List<StateDTO> getStateDetailByName(String stateName) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM state WHERE state_name = ?");
		return getJDBC().query(sb.toString(), this, stateName);
	}

	@Override
	@Transactional
	public List<StateDTO> getStateDetail() throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM state ORDER BY state_name");
		return getJDBC().query(sb.toString(), this);
	}
// JAYPEE-1451 / JAYP-184	 
	@Override
	@Transactional
	public String getStateName(String stateID) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT state_name FROM state where state_id=? ORDER BY state_name");
		List<String> state = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(), stateID);
		
			return state.get(0);
	}
		
	@Override
	@Transactional
	public List<StateDTO> getInstituteStateDetail() throws DataAccessException {
	//	StringBuilder sb = new StringBuilder("SELECT DISTINCT cities * FROM ref_country INNER JOIN site_account ON site_account.country_id = ref_country.country_id and site_account.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY country_name");
	//	return getJDBC().query(sb.toString(), this);
		return null;
	}

	@Override
	@Transactional(readOnly = true)
	public List<StateDTO> getState() {
		return getAll();
	}

}
