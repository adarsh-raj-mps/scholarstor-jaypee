package com.mps.mcq.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.mcq.model.MCQ;

public class MCQMapper implements RowMapper<MCQ> {

	@Override
	public MCQ mapRow(ResultSet rs, int rowNum) throws SQLException {
		MCQ mcq = new MCQ();
		mcq.setMcqId(rs.getLong("mcq_id"));
		mcq.setQuestionTitle(rs.getString("mcq_description"));
		return mcq;
	}

}
