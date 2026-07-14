package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.LabelValue;
import com.mps.journal.model.Article;

public class ArticleMapper implements RowMapper<Article> {

	@Override
	public Article mapRow(ResultSet res, int rowNum) throws SQLException {
		Article article = new Article();
		article.setArticleDoi(res.getString("article_doi"));
		article.setTitle(res.getString("title"));
		article.setFirstPage(res.getString("first_page"));
		article.setLastPage(res.getString("last_page"));
		if (!StringUtils.isEmpty(res.getString("keywords"))) {
			article.setKeywords(res.getString("keywords").split(","));
		}

		article.setAbstractData(res.getString("abstract"));

		String recievedDate = res.getString("received_date");
		if (StringUtils.isNotBlank(recievedDate)) {
			article.setReceivedDate(recievedDate);
		} else {
			article.setReceivedDate("0000-00-00");
		}
		// Accepted Date
		String acceptedDate = res.getString("accepted_date");
		if (StringUtils.isNotBlank(acceptedDate)) {
			article.setAcceptedDate(acceptedDate);
		} else {
			article.setAcceptedDate("0000-00-00");
		}

		// Print Published Date
		String printPublishDate = res.getString("print_publish_date");
		if (StringUtils.isNotBlank(printPublishDate)) {
			article.setPubDate(printPublishDate);
		} else {
			article.setPubDate("0000-00-00");
		}

		// Online Published Date
		String onlinePublishDate = res.getString("online_publish_date");
		if (StringUtils.isNotBlank(onlinePublishDate)) {
			article.setOnlinePubDate(onlinePublishDate);
		} else {
			article.setOnlinePubDate("0000-00-00");
		}

		// AOP Date
		String aopDate = res.getString("aop_date");
		if (StringUtils.isNotBlank(aopDate)) {
			article.setAopDate(aopDate);
		} else {
			article.setAopDate("0000-00-00");
		}

		//		article.setRelatedDoi(res.getString("related_article_doi"));
		article.setCopyrightStmt(res.getString("copyright_stmt"));
		article.setCopyrightYear(res.getString("copyright_year"));
		article.setArticleAccessType(res.getString("access_type"));
		article.setLicenseType(res.getString("license_type"));
		article.setLicenseTypeUrl(res.getString("license_type_url"));
		article.setArticleType(res.getString("article_type"));
		article.setArticleUrl(res.getString("article_url"));
		article.setArtVolume(res.getInt("volume_no"));
		article.setIssueNumber(res.getString("number"));
		article.setIssueId(res.getLong("issue_id"));
		article.setJournalCode(res.getString("journal_code"));
		article.setjTitle(res.getString("journal_title"));
		article.setjCodeAlias(res.getString("jCodeAlias"));
		article.setSubject(new LabelValue(res.getString("subject"), res.getString("subject")));
		article.setArticleAccessUrl(res.getString("articleAccessUrl"));
		article.setSubtitle(res.getString("subtitle"));
		article.setPage(res.getInt("pages"));
		article.setFileNamePrefix(res.getString("article_file_name"));
		article.setFolderName(res.getString("article_folder_name"));
		return article;
	}

}
