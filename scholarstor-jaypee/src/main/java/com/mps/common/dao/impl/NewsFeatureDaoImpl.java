package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.IBrowseNewsFeatureDao;
import com.mps.common.model.NewsFeature;
import com.mps.common.model.NewsFeatureDTO;

@Repository("ibrowseNewsFeatureDao")
public class NewsFeatureDaoImpl extends GenericDaoImpl<NewsFeature, Long> implements IBrowseNewsFeatureDao, RowMapper<NewsFeature> {

	@Value("${publisher.code}")
	private String publisherCode;

	public NewsFeatureDaoImpl() {
		super(NewsFeature.class);
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return null;
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return null;
	}

	@Override
	public NewsFeature mapRow(ResultSet rs, int arg1) throws SQLException {
		NewsFeature newsfeature = new NewsFeature();
		newsfeature.setNewsFeatureId(rs.getInt("news_feature_id"));
		newsfeature.setUrl(rs.getString("url"));
		newsfeature.setPublishedDate(rs.getObject("news_date", LocalDate.class));
		newsfeature.setImage(rs.getString("image_name"));
		newsfeature.setAuthor(rs.getString("author"));
		newsfeature.setDescription(rs.getString("description"));
		newsfeature.setTitle(rs.getString("title"));
		newsfeature.setJournalName(rs.getString("journalname"));
		newsfeature.setPublisherId(String.valueOf(rs.getLong("publisher_id")));
		newsfeature.setPressRoom(rs.getString("publish_in"));
		return newsfeature;

	}

	public List<NewsFeature> getNews(int limit) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT news_feature_id, url, news_date, title, description, image_name, author, publisher_id, publish_in, null AS journalname ");
		sb.append("FROM news_feature WHERE journal_id IS NULL AND display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY news_date DESC");
		if (limit != 0) {
			sb.append(" LIMIT " + limit);
		}
		return getJDBC().query(sb.toString(), this);
	}

	@Override
	public NewsFeature getCurrentNews(Long newsId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT news_feature_id, url, news_date, title, description, image_name, author, publisher_id, null AS journalname ");
		sb.append("FROM news_feature WHERE news_feature_id = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<NewsFeature> newsFeatureList = getJDBC().query(sb.toString(), this, newsId);
		if (CollectionUtils.isNotEmpty(newsFeatureList)) {
			return newsFeatureList.get(0);
		}
		return null;
	}

	@Override
	public List<NewsFeature> getJournalNews(Long jid, int limit) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT news_feature_id, url, news_date, title, description, image_name, author, publisher_id, j.journal_title as journalname ");
		sb.append("FROM news_feature n,journal j WHERE n.journal_id = j.journal_id ");
		sb.append("AND j.journal_id = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY news_date DESC");
		if (limit != 0) {
			sb.append(" LIMIT " + limit);
		}
		return getJDBC().query(sb.toString(), this, jid);
	}

	@Override
	public List<NewsFeature> getNewsFeatureAction(NewsFeatureDTO newsFeatureDTO, int limit) {

		Object[] arguements;
		StringBuilder sb = new StringBuilder("SELECT ");
		String newsDateCondition = "";
		String jCode = newsFeatureDTO.getjCode();
		String newsPublishedDate = newsFeatureDTO.getPublishedDate();
		String newsFeatureId = newsFeatureDTO.getNewsFeatureId();
		if (StringUtils.isNotEmpty(newsPublishedDate)) {
			newsDateCondition = " AND news_date LIKE '%" + newsPublishedDate + "%'";
		}

		if (!StringUtils.isNotEmpty(newsFeatureId)) {
			if (StringUtils.isBlank(jCode)) {
				sb.append("n.news_feature_id, n.url, n.news_date, n.title, n.description, n.image_name, n.author, n.publisher_id, n.publish_in, null AS journalname ");
				sb.append("FROM news_feature n WHERE journal_id IS NULL AND n.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' " + newsDateCondition);
				arguements = new Object[] { newsPublishedDate };
			} else {
				sb.append("n.news_feature_id, n.url, n.news_date, n.title, n.description, n.image_name, n.author, n.publisher_id, n.publish_in, j.journal_title as journalname ");
				sb.append("FROM news_feature n,journal j ");
				sb.append("WHERE n.journal_id = j.journal_id AND j.journal_code = ? " + newsDateCondition + " ");
				sb.append("AND n.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
				arguements = StringUtils.isNotBlank(newsPublishedDate) ? new Object[] { jCode, newsPublishedDate } : new Object[] { jCode };
			}
		} else {
			if (StringUtils.isBlank(jCode)) {
				sb.append("n.news_feature_id, n.url, n.news_date, n.title, n.description, n.image_name, n.author, n.publisher_id, n.publish_in, null as journalname ");
				sb.append("FROM news_feature n WHERE journal_id IS NULL AND n.news_feature_id = ? ");
				sb.append("AND n.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' " + newsDateCondition);
				arguements = StringUtils.isNotBlank(newsPublishedDate) ? new Object[] { jCode, newsPublishedDate } : new Object[] { jCode };
			} else {
				sb.append("n.news_feature_id, n.url, n.news_date, n.title, n.description, n.image_name, n.author, n.publisher_id, n.publish_in, j.journal_title as journalname ");
				sb.append("FROM news_feature n,journal j WHERE n.news_feature_id = ? ");
				sb.append("AND n.journal_id = j.journal_id AND j.journal_code = ? " + newsDateCondition + " AND n.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
				arguements = StringUtils.isNotBlank(newsPublishedDate) ? new Object[] { jCode, newsPublishedDate } : new Object[] { jCode };
			}
		}
		sb.append(" ORDER BY n.news_date DESC");

		if (limit != 0) {
			sb.append(" LIMIT " + limit);
		}
		List<NewsFeature> newsFeatureList = getJDBC().query(sb.toString(), arguements, this);
		if (CollectionUtils.isNotEmpty(newsFeatureList)) {
			return newsFeatureList;
		}
		return null;
	}

	@Override
	public List<NewsFeatureDTO> getNewsArchive(String jCode) {

		StringBuilder sb = new StringBuilder("SELECT DISTINCT ");
		Object[] arguements;

		if (StringUtils.isEmpty(jCode) || jCode.startsWith(Constants.NEWS_FEATURE_COMPANY)) {
			sb.append("date_format(news_date, '%m%Y') AS published_date,date_format(news_date, '%M, %Y') AS published_date_string ");
			sb.append("FROM news_feature WHERE journal_id IS NULL AND month(curdate()) != month(news_date) ");
			sb.append("AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY published_date DESC");
			arguements = new Object[] {};
		} else {
			sb.append("date_format(n.news_date, '%m%Y') AS published_date,date_format(n.news_date, '%M, %Y') AS published_date_string ");
			sb.append("FROM news_feature n,journal j WHERE j.journal_id = n.journal_id AND j.journal_code = ? ");
			sb.append("AND month(curdate()) != month(news_date) AND n.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY published_date DESC");
			arguements = new Object[] { jCode };
		}

		List<NewsFeatureDTO> newsFeatureList = getJDBC().query(sb.toString(), arguements, new RowMapper<NewsFeatureDTO>() {
			public NewsFeatureDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				NewsFeatureDTO newsFeatureData = new NewsFeatureDTO();
				newsFeatureData.setArchivekey(rs.getString("published_date"));
				newsFeatureData.setArchiveValue(rs.getString("published_date_string"));
				return newsFeatureData;
			}
		});

		if (CollectionUtils.isNotEmpty(newsFeatureList)) {
			return newsFeatureList;
		}

		return null;
	}
}