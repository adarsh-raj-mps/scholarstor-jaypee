package com.mps.mcq.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.mcq.model.MCQExamQuestion;

public class MCQExamQuestionMapper implements RowMapper<MCQExamQuestion> {

	@Override
	public MCQExamQuestion mapRow(ResultSet rs, int rowNum) throws SQLException {
		MCQExamQuestion mcqExamResult = new MCQExamQuestion();
		mcqExamResult.setExamResultId(rs.getLong("mcq_id"));
		mcqExamResult.setMcqId(rs.getLong("mcq_id"));
		mcqExamResult.setGivenAnswer(rs.getString("given_answer"));
		return mcqExamResult;
	}

}
