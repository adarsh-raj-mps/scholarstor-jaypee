package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;

import org.springframework.jdbc.core.RowMapper;

import com.mps.journal.model.Article;

public class ArticleRssMapper implements RowMapper<Article> {

	@Override
	public Article mapRow(ResultSet resSet, int paramInt) throws SQLException {

		Article articleDTO = new Article();

		articleDTO.setjTitle(resSet.getString("journal_code"));
		articleDTO.setArticleId(resSet.getLong("article_id"));
		articleDTO.setJournalId(resSet.getLong("journal_id"));
		articleDTO.setIssueId(resSet.getLong("issue_id"));
		articleDTO.setArticleDoi(resSet.getString("article_doi"));
		articleDTO.setTitle(resSet.getString("title"));
		articleDTO.setOnlinePubDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(resSet.getDate("online_publish_date")));

		return articleDTO;
	}

}
