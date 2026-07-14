package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Journal;

public class JournalBasicMapper implements RowMapper<Journal> {

	@Override
	public Journal mapRow(ResultSet rset, int rowno) throws SQLException {
		Journal basicDetails = new Journal();
		basicDetails.setPublisherId(Long.parseLong(rset.getString("publisher_id")));
		basicDetails.setPublisherCode(rset.getString("publisher_code"));
		basicDetails.setJournalTitle(rset.getString("journal_title"));
		basicDetails.setJournalId(rset.getLong("journal_id"));
		basicDetails.setJournalCode(rset.getString("journal_code"));
		basicDetails.setFeatured(rset.getString("featured"));
		basicDetails.setRating(rset.getString("rating"));
//		JAYP-338
		basicDetails.setLens_url(rset.getString("lens_url"));

		if (rset.getMetaData().getColumnCount() > 7) {
			basicDetails.setJournalLogo(rset.getString("journal_logo"));
		}

		return basicDetails;
	}

}
