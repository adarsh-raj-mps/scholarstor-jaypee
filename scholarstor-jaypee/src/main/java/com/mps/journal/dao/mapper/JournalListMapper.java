package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Journal;

public class JournalListMapper implements RowMapper<Journal> {

	@Override
	public Journal mapRow(ResultSet rset, int rowno) throws SQLException {
		Journal journal = new Journal();
		journal.setJournalCode(rset.getString("journal_code"));
		journal.setJournalTitle(rset.getString("journal_title"));
		journal.setJournalLogo(rset.getString("journal_logo"));
		journal.setIssn(rset.getString("print_issn"));
		journal.setEditorInChiefList(rset.getString("editors"));
		journal.setDescription(rset.getString("description"));
		journal.setReaderShip(rset.getString("readership"));
		journal.setPublisherCode(rset.getString("publisher_code"));
		journal.setJournalUrl(rset.getString("journal_url"));
		journal.setJournalSubjects(rset.getString("subjects"));
		journal.setRating(rset.getString("rating"));

		return journal;
	}
}
