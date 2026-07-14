package com.mps.common.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.Contributor;

public class ContributorMapper implements RowMapper<Contributor> {

	@Override
	public Contributor mapRow(ResultSet rs, int rowNum) throws SQLException {
		Contributor contributor = new Contributor();

		contributor.setFirstName(rs.getString("first_name"));
		contributor.setMiddleName(rs.getString("middle_name"));
		contributor.setLastName(rs.getString("last_name"));
		return contributor;
	}

}