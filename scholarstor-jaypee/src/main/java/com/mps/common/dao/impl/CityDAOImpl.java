package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.dao.CityDAO;
import com.mps.common.model.CityDTO;

@Repository("cityDAO")
public class CityDAOImpl extends GenericDaoImpl<CityDTO, Long> implements CityDAO, RowMapper<CityDTO> {

	public CityDAOImpl() {
		super(CityDTO.class);
	}

	@Override
	public String getTableName() {
		return "cities";
	}

	@Override
	public String getPrimaryKey() {
		return "city_id";
	}

	@Override
	public String getFields() {
		return "city_name,city_id,state_id";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public CityDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		CityDTO city = new CityDTO();
		city.setCityId(rs.getString("city_id"));
		city.setCityName(rs.getString("city_name"));
		//city.setCityCode(rs.getString("country_code"));
		return city;
	}

	@Override
	@Transactional
	public List<CityDTO> getCityDetail(Long cityId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM cities WHERE city_id = ?");
		return getJDBC().query(sb.toString(), this, cityId);
	}

	@Override
	@Transactional
	public List<CityDTO> getCityDetailBystateId(Integer stateId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM cities WHERE state_id = ? ORDER BY city_name ASC");
		return getJDBC().query(sb.toString(), this, stateId);
	}

	@Override
	@Transactional
	public List<CityDTO> getCityDetailByName(String countryName) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM cities WHERE city_name = ?");
		return getJDBC().query(sb.toString(), this, countryName);
	}

	@Override
	@Transactional
	public List<CityDTO> getCityDetail() throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM cities ORDER BY city_name");
		return getJDBC().query(sb.toString(), this);
	}

	//  JAYP-184
		@Override
		@Transactional
		public String getCityName(String cityID) throws DataAccessException {
			StringBuilder sb = new StringBuilder("SELECT city_name FROM cities where city_id=? ORDER BY city_name");
			List<String> cities = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(), cityID);
			
				return cities.get(0);
			
			//return getJDBC().query(sb.toString(), this);
		}
	
	
	@Override
	@Transactional
	public List<CityDTO> getInstituteCityDetail() throws DataAccessException {
	//	StringBuilder sb = new StringBuilder("SELECT DISTINCT cities * FROM ref_country INNER JOIN site_account ON site_account.country_id = ref_country.country_id and site_account.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY country_name");
	//	return getJDBC().query(sb.toString(), this);
		return null;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CityDTO> getCity() {
		return getAll();
	}

}
