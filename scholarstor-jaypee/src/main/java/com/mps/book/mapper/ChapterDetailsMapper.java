package com.mps.book.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.book.model.Chapter;

public class ChapterDetailsMapper implements RowMapper<Chapter> {

	@Override
	public Chapter mapRow(ResultSet rs, int rowNum) throws SQLException {
		Chapter chapter = new Chapter();
		chapter.setBookId(rs.getLong("book_id"));
		chapter.setChapterId(rs.getLong("chapter_id"));
		chapter.setChapterDoi(rs.getString("doi"));
		chapter.setChapterNo(rs.getString("chapter_no"));
		chapter.setTitle(rs.getString("chapter_title"));
		chapter.setFirstPage(rs.getString("first_page"));
		chapter.setLastPage(rs.getString("last_page"));
		chapter.setPageNo(rs.getInt("page_no"));
		chapter.setDescription(rs.getString("description"));
		chapter.setFileNamePrefix(rs.getString("chapter_file_name"));
		chapter.setChapterAccessType(rs.getString("access_type"));
		chapter.setKeywords(StringUtils.isNotBlank(rs.getString("keywords")) ? rs.getString("keywords").split("~~") : null);
		chapter.setSubjectTaxonomy(StringUtils.isNotBlank(rs.getString("subject")) ? rs.getString("subject").split("~~") : null);
		return chapter;
	}

}
