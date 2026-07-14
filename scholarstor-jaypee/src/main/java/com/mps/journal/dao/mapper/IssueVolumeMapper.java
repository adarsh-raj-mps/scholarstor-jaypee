package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Issue;

public class IssueVolumeMapper implements RowMapper<Issue> {

	@Override
	public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
		Issue volumeData = new Issue();
		volumeData.setVolumeNumber(rs.getString("volume_no"));
		volumeData.setYear(String.valueOf(rs.getInt("year")));
		volumeData.setTitle((rs.getString("volume_name")));
		return volumeData;
	}

}
