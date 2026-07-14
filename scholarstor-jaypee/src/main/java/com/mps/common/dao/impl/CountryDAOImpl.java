package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.ICountryDAO;
import com.mps.common.model.CountryDTO;

@Repository("countryDAO")
public class CountryDAOImpl extends GenericDaoImpl<CountryDTO, Long> implements ICountryDAO, RowMapper<CountryDTO> {

	public CountryDAOImpl() {
		super(CountryDTO.class);
	}

	@Override
	public String getTableName() {
		return "ref_country";
	}

	@Override
	public String getPrimaryKey() {
		return "country_id";
	}

	@Override
	public String getFields() {
		return "country_name,country_code";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public CountryDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		CountryDTO country = new CountryDTO();
		country.setCountryId(rs.getString("country_id"));
		country.setCountryName(rs.getString("country_name"));
		country.setCountryCode(rs.getString("country_code"));
		return country;
	}

	@Override
	@Transactional
	public List<CountryDTO> getCountryDetail(Long countryId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM ref_country WHERE country_id = ?");
		return getJDBC().query(sb.toString(), this, countryId);
	}

	@Override
	@Transactional
	public List<CountryDTO> getCountryDetailByCode(String countryCode) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM ref_country WHERE country_code = ?");
		return getJDBC().query(sb.toString(), this, countryCode);
	}

	@Override
	@Transactional
	public List<CountryDTO> getCountryDetailByName(String countryName) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM ref_country WHERE country_name = ?");
		return getJDBC().query(sb.toString(), this, countryName);
	}

	@Override
	@Transactional
	public List<CountryDTO> getCountryDetail() throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM ref_country ORDER BY country_name");
		return getJDBC().query(sb.toString(), this);
	}

	@Override
	@Transactional
	public List<CountryDTO> getInstituteCountryDetail() throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT ref_country.* FROM ref_country INNER JOIN site_account ON site_account.country_id = ref_country.country_id and site_account.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY country_name");
		return getJDBC().query(sb.toString(), this);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CountryDTO> getCountry() {
		return getAll();
	}

}
