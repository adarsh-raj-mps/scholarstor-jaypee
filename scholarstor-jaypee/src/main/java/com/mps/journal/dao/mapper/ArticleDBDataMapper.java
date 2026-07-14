package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Article;

public class ArticleDBDataMapper implements RowMapper<Article> {

	@Override
	public Article mapRow(ResultSet rs, int rowNum) throws SQLException {
		Article article = new Article();
		String recievedDate = rs.getString("received_date");
		if (StringUtils.isNotBlank(recievedDate)) {
			article.setReceivedDate(recievedDate);
		} else {
			article.setReceivedDate("0000-00-00");
		}
		// Accepted Date
		String acceptedDate = rs.getString("accepted_date");
		if (StringUtils.isNotBlank(acceptedDate)) {
			article.setAcceptedDate(acceptedDate);
		} else {
			article.setAcceptedDate("0000-00-00");
		}

		// Print Published Date
		String printPublishDate = rs.getString("print_publish_date");
		if (StringUtils.isNotBlank(printPublishDate)) {
			article.setPubDate(printPublishDate);
		} else {
			article.setPubDate("0000-00-00");
		}

		// Online Published Date
		String onlinePublishDate = rs.getString("online_publish_date");
		if (StringUtils.isNotBlank(onlinePublishDate)) {
			article.setOnlinePubDate(onlinePublishDate);
		} else {
			article.setOnlinePubDate("0000-00-00");
		}

		article.setCopyrightYear(rs.getString("copyright_year"));
		article.setCopyrightStmt(rs.getString("copyright_stmt"));
		article.setXmlExists(rs.getString("xml_exists"));
		article.setArticleType(rs.getString("article_type"));
		article.setRelatedDoi(rs.getString("related_article_doi"));
		article.setArticleDoi(rs.getString("article_doi"));
		article.setArticleUrl(rs.getString("article_url"));
		article.setjCodeAlias(rs.getString("jCodeAlias"));
		article.setTitle(rs.getString("title"));
		return article;
	}

}
