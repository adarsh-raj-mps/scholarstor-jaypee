package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Article;

public class ArticleBasicDBDataMapper implements RowMapper<Article> {

	@Override
	public Article mapRow(ResultSet rs, int rowNum) throws SQLException {
		Article article = new Article();

		article.setArticleId(rs.getLong("article_id"));
		article.setTitle(rs.getString("title"));
		article.setArticleDoi(rs.getString("article_doi"));
		article.setArticleUrl(rs.getString("article_url"));
		article.setAbstractData(rs.getString("abstract"));
		article.setOnlinePubDate(rs.getString("online_publish_date"));
		article.setPubDate(rs.getString("print_publish_date"));
		article.setjCodeAlias(rs.getString("jCodeAlias"));
		article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
		article.setArticleAccessType(rs.getString("access_type"));
		article.setJournalUrl(rs.getString("journal_url"));
		return article;
	}

}
