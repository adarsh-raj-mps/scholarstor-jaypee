package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Article;

public class JournalArticleMapper implements RowMapper<Article> {

	@Override
	public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
		Article article = new Article();
		article.setArticleType(rs.getString("article_type"));
		article.setTitle(rs.getString("title"));
		article.setArticleDoi(rs.getString("article_doi"));
		article.setArtVolume(rs.getInt("volume_no"));
		article.setJournalCode(rs.getString("journal_code"));
		article.setIssueNumber(rs.getString("number"));
		article.setArticleUrl(rs.getString("article_url"));
		return article;
	}

}
