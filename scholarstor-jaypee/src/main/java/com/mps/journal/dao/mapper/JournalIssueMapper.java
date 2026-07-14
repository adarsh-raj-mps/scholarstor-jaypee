package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.Constants;
import com.mps.journal.model.Journal;

public class JournalIssueMapper implements RowMapper<Journal> {

	public JournalIssueMapper() {
	}

	@Override
	public Journal mapRow(ResultSet resSet, int paramInt) throws SQLException {
		final int COLMAXLEN = 13;
		Journal jrnlIssueDTO = new Journal();
		jrnlIssueDTO.setJournalId(resSet.getLong("journal_id"));
		jrnlIssueDTO.setJournalCode(resSet.getString("journal_code"));
		jrnlIssueDTO.setJournalTitle(resSet.getString("journal_title"));
		jrnlIssueDTO.setPublisherId(resSet.getLong("publisher_id"));
		jrnlIssueDTO.setPublisherCode(resSet.getString("publisher_code"));
		jrnlIssueDTO.setIssn(resSet.getString("print_issn"));
		jrnlIssueDTO.setEissn(resSet.getString("e_issn"));
		jrnlIssueDTO.setVolume(resSet.getString("volume_no"));
		jrnlIssueDTO.setIssueId(resSet.getLong("issue_id"));
		jrnlIssueDTO.setIssueTitle(resSet.getString("issue_title"));
		jrnlIssueDTO.setRating(resSet.getString("rating"));
		jrnlIssueDTO.setIssueDescription(resSet.getString(Constants.SETTING_NAME_DESC) != null ? resSet.getString(Constants.SETTING_NAME_DESC) : "Description not available");
		jrnlIssueDTO.setNumber(resSet.getString("number"));

		if (resSet.getMetaData().getColumnCount() > COLMAXLEN) {
			jrnlIssueDTO.setStartPage(resSet.getString("first_page") == null ? "" : resSet.getString("first_page"));
			jrnlIssueDTO.setEndPage(resSet.getString("last_page") == null ? "" : resSet.getString("last_page"));
		}

		return jrnlIssueDTO;
	}

}
