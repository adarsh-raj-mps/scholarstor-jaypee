package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.LabelValue;

public class ChangedJournalMapper implements RowMapper<LabelValue> {

	@Override
	public LabelValue mapRow(ResultSet res, int len) throws SQLException {
		LabelValue changedJournalDetail = new LabelValue();
		changedJournalDetail.setLabel(res.getString("journal_id"));
		changedJournalDetail.setValue(res.getString("changed_journal_id"));
		return changedJournalDetail;
	}

}
