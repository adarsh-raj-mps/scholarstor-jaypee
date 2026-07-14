package com.mps.book.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.book.model.BookSettings;

public class BookSettingsMapper implements RowMapper<BookSettings> {

	@Override
	public BookSettings mapRow(ResultSet rs, int rowNum) throws SQLException {
		BookSettings bookSetting = new BookSettings();
		bookSetting.setBookId(rs.getLong("book_id"));
		bookSetting.setSettingName(rs.getString("setting_name"));
		bookSetting.setSettingValue(rs.getString("setting_value"));
		return bookSetting;
	}

}
