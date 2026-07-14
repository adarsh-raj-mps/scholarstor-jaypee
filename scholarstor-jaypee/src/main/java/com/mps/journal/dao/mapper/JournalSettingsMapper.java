package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.JournalSetting;

public class JournalSettingsMapper implements RowMapper<JournalSetting> {

	@Override
	public JournalSetting mapRow(ResultSet rs, int rowNum) throws SQLException {
		JournalSetting journal = new JournalSetting();
		journal.setJournalId(rs.getLong("journal_id"));
		journal.setSettingName(rs.getString("setting_name"));
		journal.setSettingValue(rs.getString("setting_value"));
		return journal;
	}

}
