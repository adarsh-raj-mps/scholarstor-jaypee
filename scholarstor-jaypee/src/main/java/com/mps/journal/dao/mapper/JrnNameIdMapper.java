package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.JrnNameAndId;

public class JrnNameIdMapper implements RowMapper<JrnNameAndId> {

	@Override
	public JrnNameAndId mapRow(ResultSet rset, int rowno) throws SQLException {
		JrnNameAndId jrnnameid = new JrnNameAndId();
		jrnnameid.setSettingName(rset.getString("journal_title"));
		jrnnameid.setJournalId(rset.getLong("journal_id"));
		jrnnameid.setJournalCode(rset.getString("journal_code"));
		jrnnameid.setPublisherCode(rset.getString("publisher_code"));
		jrnnameid.setPublisherId(Long.parseLong(rset.getString("publisher_id")));

		if (rset.getMetaData().getColumnCount() > 5) {
			jrnnameid.setJournalLogoPath(rset.getString("journal_logo"));
		}

		return jrnnameid;
	}

}
