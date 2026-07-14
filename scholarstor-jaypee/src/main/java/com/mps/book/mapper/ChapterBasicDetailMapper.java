package com.mps.book.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.book.model.Chapter;

public class ChapterBasicDetailMapper implements RowMapper<Chapter> {

	@Override
	public Chapter mapRow(ResultSet rs, int rowNum) throws SQLException {
		Chapter chapter = new Chapter();
		chapter.setBookId(rs.getLong("book_id"));
		chapter.setChapterId(rs.getLong("chapter_id"));
		chapter.setTitle(rs.getString("chaptertitle"));
		chapter.setDescription(rs.getString("description"));
		chapter.setChapterDoi(rs.getString("doi"));
		chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
		chapter.setChapterAccessType(rs.getString("access_type"));
		return chapter;
	}
}
