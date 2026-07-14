package com.mps.journal.dao.mapper;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.io.IOUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Article;

public class ArticleNoXmlMapper implements RowMapper<Article> {

	@Override
	public Article mapRow(ResultSet rs, int rowNum) throws SQLException {
		Article article = new Article();

		try {
			String recievedDate = IOUtils.toString(rs.getCharacterStream("received_date"));
			if (!recievedDate.equals("0000-00-00")) {
				article.setReceivedDate(recievedDate);
			}
		} catch (IOException e) {
			article.setReceivedDate("0000-00-00");
		}
		// Accepted Date
		try {
			String acceptedDate = IOUtils.toString(rs.getCharacterStream("accepted_date"));
			if (!acceptedDate.equals("0000-00-00")) {
				article.setAcceptedDate(acceptedDate);
			}
		} catch (IOException e) {
			article.setAcceptedDate("0000-00-00");
		}
		// Print Published Date
		try {
			String printPublishDate = IOUtils.toString(rs.getCharacterStream("print_publish_date"));
			if (!printPublishDate.equals("0000-00-00")) {
				article.setPubDate(printPublishDate);
			}
		} catch (IOException e) {
			article.setPubDate("0000-00-00");
		}
		// Online Published Date
		try {
			String onlinePublishDate = IOUtils.toString(rs.getCharacterStream("online_publish_date"));
			if (!onlinePublishDate.equals("0000-00-00")) {
				article.setOnlinePubDate(onlinePublishDate);
			}
		} catch (IOException e) {
			article.setOnlinePubDate("0000-00-00");
		}

		article.setArticleId(rs.getLong("article_id"));
		article.setJournalId(rs.getLong("journal_id"));
		article.setTitle(rs.getString("title"));
		article.setFirstPage((rs.getString("first_page")));
		article.setLastPage((rs.getString("last_page")));
		article.setXmlExists(rs.getString("xml_exists"));

		return article;
	}

}
