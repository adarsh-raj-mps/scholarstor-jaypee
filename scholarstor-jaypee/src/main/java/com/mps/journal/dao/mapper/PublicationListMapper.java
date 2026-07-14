package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Journal;

public class PublicationListMapper implements RowMapper<Journal> {

	@Override
	public Journal mapRow(ResultSet rset, int rowno) throws SQLException {
		Journal journal = new Journal();
		journal.setJournalCode(rset.getString("journal_code"));
		journal.setJournalTitle(rset.getString("journal_title"));
		journal.setJournalLogo(rset.getString("journal_logo"));
		journal.setEditorInChiefList(rset.getString("editors"));
		journal.setDescription(rset.getString("description"));
		journal.setPublisherCode(rset.getString("publisher_code"));
		journal.setJournalUrl(rset.getString("journal_url"));
		journal.setRating(rset.getString("rating"));

		if (StringUtils.isNotBlank(rset.getString("current_issue"))) {
			String[] currentIssue = rset.getString("current_issue").split("~~~");
			journal.setVolume(currentIssue[0]);
			journal.setNumber(currentIssue[1]);
			journal.setIssueTitle(currentIssue[2]);
			journal.setVolumeYear(currentIssue[3]);
		}
		return journal;
	}
}
