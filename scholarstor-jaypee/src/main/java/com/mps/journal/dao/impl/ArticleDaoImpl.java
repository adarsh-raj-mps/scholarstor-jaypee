package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.model.Author;
import com.mps.common.model.LabelValue;
import com.mps.journal.dao.ArticleDao;
import com.mps.journal.dao.mapper.ArticleBasicDBDataMapper;
import com.mps.journal.dao.mapper.ArticleCustomDataMapper;
import com.mps.journal.dao.mapper.ArticleFundingMapper;
import com.mps.journal.dao.mapper.ArticleMapper;
import com.mps.journal.dao.mapper.ArticleVersionMapper;
import com.mps.journal.dao.mapper.JournalArticleMapper;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticleCustomData;
import com.mps.journal.model.ArticleFundingData;
import com.mps.journal.model.ArticleStats;
import com.mps.journal.model.ArticleVersionDTO;
import com.mps.video.model.Video;

@Repository("articleDao")
public class ArticleDaoImpl extends GenericDaoImpl<Article, Long> implements ArticleDao, RowMapper<Article> {
	private static final Logger log = LogManager.getLogger(ArticleDaoImpl.class);

	public ArticleDaoImpl() {
		super(Article.class);
	}

	@Override
	public String getTableName() {
		return "article";
	}

	@Override
	public String getPrimaryKey() {
		return "article_id";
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
	public Article mapRow(ResultSet rs, int colm) throws SQLException {
		final int minLength = 5;
		Article article = new Article();

		ResultSetMetaData rsMetaData = rs.getMetaData();
		int numberOfColumns = rsMetaData.getColumnCount();

		article.setArticleId(rs.getLong("article_id"));
		article.setArticleDoi(rs.getString("article_doi"));
		article.setTitle(rs.getString("title"));
		article.setJournalId(rs.getLong("journal_id"));
		article.setJournalCode(rs.getString("journal_code"));

		/** article_id and issue_id would be set only for subscribed articles */

		if (numberOfColumns > minLength) {
			article.setIssueId(rs.getLong("issue_id"));
			article.setIssueNumber(rs.getString("number"));
			article.setArtVolume(rs.getInt("volume_no"));
			article.setFirstPage(rs.getString("first_page"));
			article.setLastPage(rs.getString("last_page"));
			article.setCopyrightYear(rs.getString("copyright_year"));
			String Fpage=article.getFirstPage();
			int FpageNo = Integer.parseInt(Fpage);
			String Lpage=article.getLastPage();
			int LpageNo = Integer.parseInt(Lpage);
			article.setPage((LpageNo - FpageNo) + 1);
		}
		return article;
	}

	@Override
	public int getArticleCountByJournal(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(art.article_id) FROM article art ");
		sb.append("INNER JOIN (journal jour, ref_article_status ras, ref_access_type refat) ");
		sb.append("ON (art.article_status_id = ras.article_status_id AND art.access_type_id = refat.access_type_id AND art.journal_id = jour.journal_id AND art.print_publish_date > (NOW() - INTERVAL 3 MONTH) AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "') ");
		sb.append("LEFT JOIN (issue iss) ON (iss.issue_id = art.issue_id AND iss.journal_id = art.journal_id AND iss.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "') ");
		sb.append("WHERE jour.journal_id = ? OR jour.changed_journal_id = ? AND jour.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ")");
		List<Integer> journalSettingValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalId, journalId);
		return journalSettingValue.get(0);
	}

	@Override
	public List<Article> getRecentArticleByJournalId(Long jId, int limit) {

		StringBuilder sb = new StringBuilder("SELECT art.article_id, art.article_doi, art.title, art.journal_id, jrn.journal_code FROM article art,ref_article_status ref, journal jrn ");
		sb.append("WHERE art.journal_id = jrn.journal_id AND art.journal_id = ? AND art.article_status_id = ref.article_status_id AND ref.article_status_name ");
		sb.append("IN (" + getPublishStatusByEnvironment() + ") AND art.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("ORDER BY art.online_publish_date DESC LIMIT ?");
		return getJDBC().query(sb.toString(), new Object[] { jId, limit }, this);
	}

	@Override
	public List<Article> getRelatedContentArticle(String commaSeparatedTaxomomyIds, String doi, int limit) {
		StringBuilder queryStr = new StringBuilder("");
		queryStr.append(" SELECT art.article_id, art.article_doi, art.title, art.journal_id, jrn.journal_code ");
		queryStr.append(" FROM article art,ref_article_status ref,volume vol,issue iss,ref_access_type raf, journal jrn");
		queryStr.append(" WHERE art.journal_id = jrn.journal_id ");
		queryStr.append(" AND art.article_id IN (select distinct(map.article_id) from map_article_taxonomy map WHERE map.taxonomy_id IN (?)) ");
		queryStr.append(" AND raf.access_type_id = art.access_type_id");
		queryStr.append(" AND art.issue_id=iss.issue_id");
		queryStr.append(" AND art.volume_id=vol.volume_id AND art.article_doi!= '?' ");
		queryStr.append(" AND art.article_status_id = ref.article_status_id ");
		queryStr.append(" AND ref.article_status_name='" + getPublishStatusByEnvironment() + "'");
		queryStr.append(" AND art.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		if (limit > 0) {
			queryStr.append(" LIMIT " + limit);
		}

		return getJDBC().query(queryStr.toString(), new Object[] { commaSeparatedTaxomomyIds, doi }, this);
	}

	@Override
	public List<Article> getSearchArticleDataByDoi(String articleId) {
		String[] article = articleId.split(",");

		StringBuilder sb = new StringBuilder("SELECT art.article_id, art.title, art.abstract, art.article_doi, art.article_url, art.online_publish_date, art.print_publish_date, js1.setting_value AS jCodeAlias, rat.access_type,js.journal_url ,");
		sb.append("CONCAT('/',js.journal_code,'/',art.article_url) AS articleAccessUrl ");
		sb.append("FROM article art, journal js, journal_settings js1, ref_article_status ref, ref_access_type rat ");
		sb.append("WHERE art.access_type_id = rat.access_type_id AND art.article_status_id = ref.article_status_id AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("AND js.journal_id = art.journal_id AND js.journal_id = js1.journal_id AND art.article_doi IN (:articleId) ");
		sb.append("AND art.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY volume_id DESC");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("articleId", Arrays.asList(article));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new ArticleBasicDBDataMapper());
	}

	
// JAYP-128 
	@Override
	public int getArticleId(String articledoi) {
		StringBuilder sb = new StringBuilder("SELECT article_id FROM article WHERE article_doi=?");
		List<Integer> articleList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), articledoi);
		if (articleList != null && !articleList.isEmpty()) {
			return articleList.get(0);
		}else {
			return 0;
		}
	}
	
	@Override
	@Transactional
	public List<Article> getArticleDoisByJournalIdIssueNo(Long journalId, String issueNumber, String volume) {
		StringBuilder sb = new StringBuilder("SELECT art.article_doi, art.article_url FROM article art");
		Object[] arguements;
		if (!StringUtils.isEmpty(issueNumber)) {
			sb.append("JOIN(issue iss, volume vol, journal jour) ON (art.volume_id = vol.volume_id AND art.issue_id = iss.issue_id AND art.journal_id = jour.journal_id) ");
			sb.append(",ref_article_status ref WHERE iss.number= ? AND vol.volume_no= ? ");
			sb.append("AND jour.journal_id = ? AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			sb.append("AND art.article_status_id = ref.article_status_id  AND ref.article_status_name  IN (" + getPublishStatusByEnvironment() + ")");
			arguements = new Object[] { issueNumber, volume, journalId };
		} else {
			sb.append("JOIN(volume vol, journal jour)  ON (art.volume_id = vol.volume_id AND art.journal_id = jour.journal_id), ref_article_status ref ");
			sb.append("WHERE vol.volume_no = '" + volume + "'AND jour.journal_id = '" + journalId + "' ");
			sb.append("AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'" + "AND art.article_status_id = ref.article_status_id  AND ");
			sb.append("ref.article_status_name  IN (" + getPublishStatusByEnvironment() + ")");
			arguements = new Object[] { volume, journalId };
		}
		return getJDBC().query(sb.toString(), arguements, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));
				return article;
			}
		});
	}

	@Override
	public List<Article> getFeaturedArticles(Integer limit) {
		StringBuilder queryStr = new StringBuilder("SELECT");
		queryStr.append(" art.article_id, art.article_doi, art.title, art.journal_id, jrn.journal_code");
		queryStr.append(" FROM article art,ref_article_status ref, journal jrn");
		queryStr.append(" WHERE art.journal_id = jrn.journal_id AND art.featured = '"+Constants.USED+"'");
		queryStr.append(" AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND art.article_status_id = ref.article_status_id  AND ref.article_status_name  IN (" + getPublishStatusByEnvironment() + ") ORDER BY art.updated_date DESC");

		if (limit != null && limit.intValue() != 0) {
			queryStr.append(" LIMIT " + limit);
		}
		return getJDBC().query(queryStr.toString(), this);
	}

	@Override
	public List<Article> getFeaturedArticlesByJournalId(Long journalId, Integer limit) {
		StringBuilder queryStr = new StringBuilder("SELECT");
		queryStr.append(" art.article_id, art.article_doi, art.title, art.journal_id, jrn.journal_code ");
		queryStr.append(" FROM article art, ref_article_status ref, journal jrn");
		queryStr.append(" WHERE art.journal_id = jrn.journal_id AND art.featured = '"+Constants.USED+"'");
		queryStr.append(" AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		queryStr.append("AND art.article_status_id = ref.article_status_id  AND ref.article_status_name  IN (" + getPublishStatusByEnvironment() + ")");
		queryStr.append(" AND art.journal_id = ? ORDER BY art.updated_date DESC");
		if (limit != null && limit.intValue() != 0) {
			queryStr.append(" LIMIT " + limit);
		}
		return getJDBC().query(queryStr.toString(), new Object[] { journalId }, this);
	}

	@Override
	public List<Article> getArticleDataByDois(String commaSeparatedDOIs, String jCode) {
		String[] commaSeparatedDOIsIds = commaSeparatedDOIs.split(",");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		StringBuilder sqlQuery = new StringBuilder(" SELECT art.article_id,jrn.journal_code, art.title,CAST(vol.volume_no AS SIGNED) AS volume_no, vol.year, iss.number as issue_no,  iss.month, iss.issue_title,  art.article_url, art.article_doi, art.online_publish_date, art.print_publish_date,art.pages, art.first_page, art.last_page, art.abstract, ");
		sqlQuery.append("(Select GROUP_CONCAT(TRIM(au.first_name),' ',TRIM(au.last_name) ORDER BY maa.seq_no SEPARATOR '~~~') AS author FROM author au, map_article_author maa WHERE maa.article_id = art.article_id AND maa.author_id = au.author_id) AS author, ");
		sqlQuery.append("CONCAT('/',jrn.journal_code,'/',art.article_url) AS articleAccessUrl, rat.access_type, at.article_type, ");
		sqlQuery.append("(SELECT GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS speciality FROM taxonomy tx, map_article_taxonomy mat WHERE tx.taxonomy_id = mat.taxonomy_id AND mat.article_id = art.article_id) AS subject_name");
		sqlQuery.append(" FROM article art INNER JOIN (journal jrn, volume vol, issue iss, ref_article_status ras, ref_access_type rat, ref_article_type at) ");
		sqlQuery.append("ON (ras.article_status_id = art.article_status_id AND rat.access_type_id = art.access_type_id AND art.journal_id = jrn.journal_id AND art.volume_id = vol.volume_id AND iss.issue_id = art.issue_id AND art.article_type_id = at.article_type_id ");
		sqlQuery.append("AND ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ")) ");
		//sqlQuery.append("LEFT JOIN (map_article_taxonomy mat, taxonomy tx) ON (art.article_id = mat.article_id AND mat.taxonomy_id = tx.taxonomy_id) ");
		sqlQuery.append("WHERE article_doi IN (:articleDOI) AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (!"all".equals(jCode)) {

			sqlQuery.append(" and jrn.journal_code=:journalCode ");
			parameters.addValue("journalCode", jCode);

		}

		sqlQuery.append("ORDER BY first_page");

		parameters.addValue("articleDOI", Arrays.asList(commaSeparatedDOIsIds));
		return namedParameterJdbcTemplate.query(sqlQuery.toString(), parameters, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleId(rs.getLong("article_id"));
				article.setTitle(rs.getString("title"));
				article.setJournalCode(rs.getString("journal_code"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));
				article.setSubject(new LabelValue(rs.getString("subject_name"), rs.getString("subject_name")));
				if (StringUtils.isNotEmpty(rs.getString("author"))) {
					article.setAuthors(rs.getString("author").split("~~~"));
				}
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setPage(rs.getInt("pages"));
				article.setFirstPage(rs.getString("first_page"));
				article.setLastPage(rs.getString("last_page"));
				article.setArtVolume(rs.getInt("volume_no"));
				article.setIssueNumber(rs.getString("issue_no"));
				article.setIssueMonth(rs.getString("month"));
				article.setIssueTitle(rs.getString("issue_title"));
				article.setVolYear(rs.getString("year"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setArticleAccessType(rs.getString("access_type"));
				article.setArticleType(rs.getString("article_type"));
				article.setAbstractData(rs.getString("abstract"));
				return article;
			}
		});
	}

	@Override
	public List<ArticleCustomData> getArticleCustomInformation(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT acd.custom_data_key, acd.custom_data_value, art.article_doi FROM article_custom_data acd, article art, map_article_version mav ");
		sb.append("WHERE mav.article_id = art.article_id AND mav.version_code = '" + Constants.ARTICLE_VERSION_VOR + "' ");
		sb.append("AND acd.article_id = art.article_id AND art.article_id = ? AND art.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new Object[] { articleId }, new ArticleCustomDataMapper());
	}

	@Override
	public int getArticleCustomInformationCount(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM article_custom_data acd, article art, map_article_version mav ");
		sb.append("WHERE mav.article_id = art.article_id AND mav.version_code = '" + Constants.ARTICLE_VERSION_VOR + "' ");
		sb.append("AND acd.article_id = art.article_id AND art.article_id = ? AND art.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), articleId);
	}

	@Override
	public List<ArticleFundingData> getOpenAccessFundingInfo(String articleId) {
		StringBuilder sb = new StringBuilder("SELECT artfd.funding_data, artfd.funding_data_url FROM article_funding_data artfd, article art ");
		sb.append("WHERE art.article_doi = ? AND art.article_id = artfd.article_id ORDER BY funding_data");
		return getJDBC().query(sb.toString(), new Object[] { articleId }, new ArticleFundingMapper());

	}

	@Override
	public List<Article> getRelatedArticleByKeywords(String[] keywords, String doi, int limit) {
		String[] articleKeywords = keywords;
		StringBuilder query = new StringBuilder("SELECT art.article_doi,art.title,jrn.journal_code FROM article art JOIN journal jrn ON art.journal_id = jrn.journal_id WHERE ");
		if (articleKeywords.length >= 1) {
			query.append("keywords REGEXP '[[:<:]]" + articleKeywords[0] + "[[:>:]]' ");
			if (articleKeywords.length > 1) {
				for (int j = 1; j < articleKeywords.length; j++) {
					query.append("OR keywords REGEXP '[[:<:]]" + articleKeywords[j] + "[[:>:]]' ");
				}
			}
		}
		query.append("AND art.article_doi!='" + doi + "' AND art.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		return getJDBC().query(query.toString(), new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setJournalCode(rs.getString("journal_code"));
				return article;
			}
		});

	}

	@Override
	public List<Article> getArticlesByJournalId(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT rat.article_type, art.article_doi, art.title, art.article_url, jrn.journal_code, v.volume_no, i.number FROM article art ");
		sb.append("JOIN journal jrn ON art.journal_id = jrn.journal_id JOIN ref_article_type rat ON art.article_type_id = rat.article_type_id ");
		sb.append("JOIN volume v ON v.volume_id = art.volume_id JOIN issue i ON i.issue_id = art.issue_id ");
		sb.append("JOIN ref_article_status ref ON art.article_status_id = ref.article_status_id WHERE art.title != '' AND art.journal_id = ? ");
		sb.append("AND ref.article_status_name  IN (" + getPublishStatusByEnvironment() + ") AND art.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY art.created_date DESC");
		return getJDBC().query(sb.toString(), new Object[] { journalId }, new JournalArticleMapper());
	}

	@Override
	public List<Article> getLatestArticle(int limit) {
		StringBuilder sb = new StringBuilder("SELECT art.article_id, art.article_doi, art.title, art.journal_id, jrn.journal_code FROM article art, ref_article_status ref, journal jrn ");
		sb.append("WHERE art.journal_id = jrn.journal_id AND art.article_status_id = ref.article_status_id AND ref.article_status_name ");
		sb.append("IN (" + getPublishStatusByEnvironment() + ") AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY art.created_date DESC LIMIT " + limit);
		return getJDBC().query(sb.toString(), this);
	}

	@Override
	public List<Article> getArticlesByJournalIdMenuId(Long journalId, int articleTypeMenuId) {
		StringBuilder sb = new StringBuilder("SELECT rat.article_type, art.article_url, art.article_doi, art.title, jrn.journal_code, v.volume_no, i.number ");
		sb.append("FROM article art JOIN journal jrn ON art.journal_id = jrn.journal_id JOIN ref_article_type rat ON art.article_type_id = rat.article_type_id");
		sb.append("JOIN volume v ON v.volume_id = art.volume_id JOIN issue i ON i.issue_id = art.issue_id  ");
		sb.append("JOIN ref_article_status ref ON art.article_status_id = ref.article_status_id WHERE art.title != '' AND art.journal_id = ? ");
		sb.append("AND art.article_type_id = ? AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ") AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY art.created_date DESC");
		return getJDBC().query(sb.toString(), new Object[] { journalId, articleTypeMenuId }, new JournalArticleMapper());
	}

	@Override
	public Article getCorrectionArticle(String doi) {

		StringBuilder sb = new StringBuilder("SELECT a.article_id, a.title, a.abstract, a.article_doi, a.article_url, a.online_publish_date, a.print_publish_date, js.setting_value AS jCodeAlias, rat.access_type, js.journal_url,");
		sb.append("CONCAT('/',js.journal_code,'/',a.article_url) AS articleAccessUrl ,js. ");
		sb.append("FROM article a, journal js, map_article_version mav, ref_access_type rat ");
		sb.append("WHERE a.access_type_id = rat.access_type_id AND js.journal_id = a.journal_id AND mav.article_id = a.article_id AND a.related_article_doi = ? AND mav.version_code = '" + Constants.ARTICLE_VERSION_VOR + "' ");
		sb.append("AND  a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<Article> articleList = getJDBC().query(sb.toString(), new Object[] { doi }, new ArticleBasicDBDataMapper());

		if (!CollectionUtils.isEmpty(articleList)) {
			return articleList.get(0);
		}
		return null;
	}

	@Override
	public List<String> getAllCurrentIssueArticleList(String url, String type) {
		StringBuilder sb;
		if ("url".equals(type)) {
			sb = new StringBuilder("SELECT CONCAT('/',js.setting_value,'/', a.article_url) FROM article a, journal_settings js WHERE js.journal_id = a.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS);
			sb.append("' AND issue_id IN (SELECT issue_id FROM article WHERE article_url = ? ) ");
			sb.append("AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		} else {
			sb = new StringBuilder("SELECT CONCAT('/doi/abs/',article_doi) FROM article WHERE issue_id IN (SELECT issue_id FROM article WHERE article_doi = ? ) ");
			sb.append("AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		}
		return getJDBC().query(sb.toString(), new Object[] { url }, new SingleColumnRowMapper<String>(String.class));
	}

	@Override
	public List<ArticleVersionDTO> getArticleVersionList(String doi, String version) {
		StringBuilder sb = new StringBuilder("SELECT art.article_url, mav.article_id, mav.article_version_id, mav.version_code ");
		sb.append("FROM map_article_version mav, article art, ref_article_status ras WHERE mav.article_version_id = art.article_id AND ras.article_status_id = art.article_status_id ");
		sb.append("AND ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ") AND art.article_doi = ? AND mav.version_code != ?");
		return getJDBC().query(sb.toString(), new Object[] { doi, version }, new ArticleVersionMapper());
	}

	@Override
	public Long getArticleId(String label, String type, String versionCode) {
		StringBuilder queryStr = new StringBuilder("SELECT ");
		List<Long> articleList = new ArrayList<>();
		if ("url".equals(type)) {
			queryStr.append("art.article_id FROM article art WHERE art.article_url = ?");
			articleList = getJDBC().query(queryStr.toString(), new Object[] { label }, new SingleColumnRowMapper<Long>(Long.class));
		} else if ("doi".equals(type)) {
			queryStr.append("mav.article_version_id FROM article art, map_article_version mav ");
			queryStr.append("WHERE mav.article_id = art.article_id AND art.article_doi = ? AND mav.version_code = ?");
			articleList = getJDBC().query(queryStr.toString(), new Object[] { label, versionCode }, new SingleColumnRowMapper<Long>(Long.class));
		}

		if (CollectionUtils.isNotEmpty(articleList)) {
			return articleList.get(0);
		}
		return null;
	}

	@Override
	public Article getArticleDetails(Long articleId) {
		StringBuilder queryStr = new StringBuilder("SELECT art.article_doi,art.article_folder_name,art.article_file_name, art.title, art.pages, art.first_page, art.last_page, art.abstract, art.aop_date, art.online_publish_date, art.print_publish_date, art.received_date, art.aop_date, art.subtitle, art.accepted_date, art.copyright_stmt, art.copyright_year, art.article_url,");
		queryStr.append(" rat.access_type, rlt.license_type, rlt.license_type_url, ratt.article_type, vol.volume_no, iss.number, jour.journal_code, jour.journal_title, js1.setting_value AS jCodeAlias, iss.issue_id, CONCAT('/',jour.journal_code,'/',art.article_url) AS articleAccessUrl,");
		queryStr.append(" (Select GROUP_CONCAT(akwds.keyword_value SEPARATOR ',') AS keywords FROM keywords akwds WHERE akwds.keyword_type = 'Article' AND akwds.generic_id =  art.article_id ) AS keywords, ");
		queryStr.append(" (Select GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject FROM taxonomy tx, map_article_taxonomy mat WHERE tx.taxonomy_id = mat.taxonomy_id AND mat.article_id = art.article_id) AS subject");
		queryStr.append(" FROM article art");
		queryStr.append(" JOIN (journal jour, ref_access_type rat, ref_article_type ratt,ref_article_status ras) ON (jour.journal_id = art.journal_id AND rat.access_type_id = art.access_type_id AND ratt.article_type_id = art.article_type_id AND ras.article_status_id = art.article_status_id) ");
		queryStr.append(" LEFT JOIN journal_settings js1 ON (js1.journal_id = jour.journal_id AND js1.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "')");
		queryStr.append(" LEFT JOIN ref_license_type rlt ON rlt.license_type_id = art.license_type_id ");
		queryStr.append(" LEFT JOIN volume vol ON vol.volume_id = art.volume_id LEFT JOIN issue iss ON art.issue_id = iss.issue_id ");
		queryStr.append(" WHERE ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ") ");
		queryStr.append(" AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND art.article_id = ?");

		List<Article> articleList = getJDBC().query(queryStr.toString(), new Object[] { articleId }, new ArticleMapper());
		if (CollectionUtils.isNotEmpty(articleList)) {
			return articleList.get(0);
		}
		return null;
	}

	@Override
	public List<Author> getArticleAuthor(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT au.author_id, au.first_name, au.last_name FROM author au, map_article_author mba ");
		sb.append("WHERE au.author_id = mba.author_id AND mba.article_id = ? ORDER BY mba.seq_no");
		List<Author> authorList = getJDBC().query(sb.toString(), new Object[] { articleId }, new RowMapper<Author>() {
			@Override
			public Author mapRow(ResultSet rs, int rownumber) throws SQLException {
				Author author = new Author();
				author.setAuthorId(rs.getLong("author_id"));
				if (StringUtils.isNotBlank(rs.getString("first_name")) && StringUtils.isNotBlank(rs.getString("last_name"))) {
					author.setAuthorName(rs.getString("first_name") + " " + rs.getString("last_name"));
				} else if (StringUtils.isNotBlank(rs.getString("first_name"))) {
					author.setAuthorName(rs.getString("first_name"));
				} else if (StringUtils.isNotBlank(rs.getString("last_name"))) {
					author.setAuthorName(rs.getString("last_name"));
				}
				return author;
			}
		});
		if (CollectionUtils.isNotEmpty(authorList)) {
			return authorList;
		}
		return null;
	}

	@Override
	public List<String> getAuthorSettings(Long authorId, String settingName) {
		StringBuilder sb = new StringBuilder("SELECT aus.setting_value FROM author_settings aus, author au ");
		sb.append("WHERE au.author_id = aus.author_id AND aus.setting_name = ? AND aus.author_id = ?");
		List<String> authorSettingsList = getJDBC().query(sb.toString(), new Object[] { settingName, authorId }, new SingleColumnRowMapper<String>(String.class));
		if (CollectionUtils.isNotEmpty(authorSettingsList)) {
			return authorSettingsList;
		}
		return null;
	}

	@Override
	public List<Article> getOnlineArticleDetailsByJournalId(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT art.article_doi, art.article_url, art.abstract, art.title, art.online_publish_date, art.print_publish_date, rat.access_type, txo.subject_name ");
		sb.append("FROM article art JOIN (ref_article_status ref, map_article_taxonomy mat, taxonomy txo, map_article_version mav, ref_access_type rat) ");
		sb.append("ON (art.article_status_id = ref.article_status_id AND art.article_id = mat.article_id AND mat.taxonomy_id=txo.taxonomy_id ");
		sb.append("AND art.article_id = mav.article_id AND rat.access_type_id = art.access_type_id) WHERE art.issue_id IS NULL AND art.volume_id IS NULL AND art.journal_id = ? ");
		sb.append("AND mav.article_id NOT IN (SELECT article_id FROM map_article_version WHERE version_code = '" + Constants.ARTICLE_VERSION_VOR + "') ");
		sb.append("AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ") AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new Object[] { journalId }, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));
				article.setAbstractData(rs.getString("abstract"));
				article.setTitle(rs.getString("title"));
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setArticleAccessType(rs.getString("access_type"));
				article.setSubject(new LabelValue(rs.getString("txo.subject_name"), rs.getString("txo.subject_name")));
				return article;
			}
		});
	}

	@Override
	public List<Article> getPublicationArticlesList(Long issueId) {

		// ✅ Optimized: explicit INNER JOINs, dead vol join removed, issue_id filter pushed to WHERE
		StringBuilder sqlQuery = new StringBuilder(
				"SELECT art.article_id, art.title, art.article_url, art.article_doi, art.online_publish_date, art.print_publish_date, art.first_page, art.last_page, art.pages, art.abstract, art.is_pdf_exist, ");
		sqlQuery.append(
				"(SELECT GROUP_CONCAT(TRIM(tx.subject_name) SEPARATOR '~~~') FROM map_article_taxonomy mat INNER JOIN taxonomy tx ON tx.taxonomy_id = mat.taxonomy_id WHERE mat.article_id = art.article_id) AS subject_name, ");
		sqlQuery.append(
				"(SELECT GROUP_CONCAT(TRIM(au.first_name),' ',TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)) ORDER BY maa.seq_no SEPARATOR '~~~') FROM map_article_author maa INNER JOIN author au ON au.author_id = maa.author_id WHERE maa.article_id = art.article_id) AS author, ");
		sqlQuery.append(
				"CONCAT('/',jrn.journal_code,'/',art.article_url) AS articleAccessUrl, rat.access_type, atr.article_type, art.article_file_name, art.article_folder_name, jrn.is_open_access ");
		// ✅ Start from article (filtered by issue_id), explicit JOINs, vol removed (unused)
		sqlQuery.append("FROM article art ");
		sqlQuery.append("INNER JOIN ref_article_status ras ON ras.article_status_id = art.article_status_id ");
		sqlQuery.append("INNER JOIN ref_access_type rat    ON rat.access_type_id    = art.access_type_id ");
		sqlQuery.append("INNER JOIN ref_article_type atr   ON atr.article_type_id   = art.article_type_id ");
		sqlQuery.append("INNER JOIN journal jrn             ON jrn.journal_id        = art.journal_id ");
		sqlQuery.append("WHERE art.issue_id = ? ");
		sqlQuery.append("AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sqlQuery.append("AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		// JAYPEE-1721 — ordering logic preserved exactly
		sqlQuery.append("ORDER BY ");
		sqlQuery.append("CASE ");
		sqlQuery.append("    WHEN art.first_page REGEXP '^[Ss][IVXLCDMivxlcdm]+$' THEN 0 ");
		sqlQuery.append("    WHEN art.first_page REGEXP '^[Ss]\\d+$'              THEN 1 ");
		sqlQuery.append("    WHEN art.first_page LIKE 'S%'                        THEN 2 ");
		sqlQuery.append("    WHEN art.first_page REGEXP '^\\d+$'                  THEN 3 ");
		sqlQuery.append("    WHEN art.first_page REGEXP '^[IVXLCDMivxlcdm]+$'    THEN 4 ");
		sqlQuery.append("    ELSE 5 ");
		sqlQuery.append("END, ");
		sqlQuery.append("CASE ");
		sqlQuery.append("    WHEN art.first_page LIKE 'S%' THEN CAST(SUBSTRING(art.first_page, 2) AS UNSIGNED) ");
		sqlQuery.append("    ELSE CAST(art.first_page AS UNSIGNED) ");
		sqlQuery.append("END, ");
		sqlQuery.append("art.first_page");
		
		return getJDBC().query(sqlQuery.toString(), new Object[] { issueId }, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleId(rs.getLong("article_id"));
//				JAYP-392
				String title = rs.getString("title");
				if (!title.isEmpty() && title != null && title.contains("&#39;")) {
					// Replace HTML entity "&#39;" with the apostrophe character "'"
					title = title.replace("&#39;", "'");
				}
				article.setTitle(title);
//				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));
				/*if (!StringUtils.isEmpty(rs.getString("keyword_value"))) {  //SCHOLARSTOR-1909
					article.setKeywords(rs.getString("keyword_value").split(","));
				}*/
				if (StringUtils.isNotEmpty(rs.getString("subject_name"))) {
					article.setSubjects(rs.getString("subject_name").split("~~~"));
				}

				if (StringUtils.isNotEmpty(rs.getString("author"))) {
					article.setAuthors(rs.getString("author").split("~~~"));
				}
				if ((StringUtils.isNotEmpty(rs.getString("is_pdf_exist")))
						&& ((rs.getString("is_pdf_exist").toString().equals("1")))) {
					article.setPdfExist(true);

				} else {
					article.setPdfExist(false);
				}
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setFirstPage(rs.getString("first_page"));
				article.setLastPage(rs.getString("last_page"));
				article.setPage(rs.getInt("pages"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setArticleAccessType(rs.getString("access_type"));
				article.setArticleType(rs.getString("article_type"));
				
				if (StringUtils.isNotEmpty(rs.getString("abstract"))) {
				article.setAbstractData(rs.getString("abstract"));
				}
				
				article.setFolderName(rs.getString("article_folder_name"));
				article.setFileNamePrefix(rs.getString("article_file_name"));
				article.setAccessible(rs.getString("is_open_access"));
				return article;
			}
		});
	}

	@Override
	public String getArticleSuccessUrl(long articleId) {
		StringBuilder sb = new StringBuilder("SELECT CONCAT('/',js.journal_code,'/',a.article_url) AS articleAccessUrl ");
		sb.append("FROM article a, journal js WHERE js.journal_id = a.journal_id AND a.article_id = ?");
		List<String> successUrls = getJDBC().query(sb.toString(), new Object[] { articleId }, new SingleColumnRowMapper<String>(String.class));
		if (successUrls != null && !successUrls.isEmpty()) {
			return successUrls.get(0);
		}
		return null;
	}

	@Override
	public List<Article> getArticleDataByArticleUrl(String topArticleDois) {
		String[] commaSeperatedDois = topArticleDois.split(",");
		StringBuilder sb = new StringBuilder("SELECT art.title, art.abstract, ");
		sb.append("CONCAT('/',js.journal_code,'/',art.article_url) AS articleAccessUrl ");
		sb.append("FROM article art, ref_article_status ref, journal js WHERE article_doi IN (:articleDOI) AND js.journal_id = art.journal_id AND ");
		sb.append("AND art.article_status_id = ref.article_status_id AND art.volume_id IS NOT NULL ");
		sb.append("AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ")");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("articleDOI", Arrays.asList(commaSeperatedDois));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setTitle(rs.getString("title"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setAbstractData(rs.getString("abstract"));
				return article;
			}
		});
	}

	@Override
	public List<Article> getRssArticleListForJournal(Long jId) {
		StringBuilder sb = new StringBuilder("SELECT a.article_doi, a.title, a.abstract, a.online_publish_date, ");
		sb.append(" CONCAT('/doi/abs/',a.article_doi) AS articleAccessUrl ");
		sb.append(" FROM article a, ref_article_status ref, journal jrn WHERE jrn.journal_id = a.journal_id AND a.article_status_id = ref.article_status_id");
		sb.append(" AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ") AND a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" AND (jrn.journal_id = ? OR jrn.changed_journal_id = ?)");
		return getJDBC().query(sb.toString(), new Object[] { jId, jId }, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setPubDate(rs.getString("online_publish_date"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setAbstractData(rs.getString("abstract"));
				return article;
			}
		});
	}

	@Override
	public List<String> getKbartArticleListForJournal(Long jId) {
		StringBuilder sb = new StringBuilder("SELECT CONCAT(j.journal_title,'\\t' ,j.print_issn,'\\t',j.e_issn,'\\t',v.year,'\\t', v.volume_no,'\\t',i.number,'\\t','','\\t','','\\t','','\\t','https://scholarstor.mpstechnologies.com/',j.journal_code,'/doi/',a.article_doi,'\\t','','\\t',a.article_doi,'','\\t','fulltext','\\t','','\\t','\\t',p.publisher_name,'\\t','serial','','\\t','','\\t','','\\t','','\\t','','\\t','','\\t','','\\t','F') ");
		sb.append("FROM article a JOIN journal j ON j.journal_id = a.journal_id ");
		sb.append("LEFT JOIN volume v ON v.volume_id = a.volume_id LEFT JOIN issue i ON i.issue_id = a.issue_id ");
		sb.append("LEFT JOIN publisher p ON p.publisher_id = a.publisher_id WHERE a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.journal_id = ?");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), jId);
	}

	@Override
	public Article getArticledetailForNodeCretaion(String doi) {
		StringBuilder sb = new StringBuilder("SELECT art.article_id AS article_id,jrn.journal_id,art.article_doi AS article_doi,art.title AS title,art.abstract AS abstract,jrn.journal_title AS  journal_name, ");
		sb.append("(SELECT GROUP_CONCAT(keyword_value  SEPARATOR ',') AS keyword_value FROM keywords WHERE keyword_type = '" + Constants.INFO_TYPE_ARTICLE + "' AND article_id = art.article_id) AS keyword_value, ");
		sb.append("(SELECT GROUP_CONCAT(TRIM(first_name),' ',TRIM(last_name) SEPARATOR ',') AS author FROM author WHERE article_id = art.article_id) AS author FROM article AS art ");
		sb.append("INNER JOIN journal jrn ON art.journal_id = jrn.journal_id ");
		sb.append("WHERE art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND art.article_doi= ? ");
		try {
			List<Article> articleList = getJDBC().query(sb.toString(), new Object[] { doi }, new RowMapper<Article>() {
				@Override
				public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
					Article article = new Article();
					article.setTitle(rs.getString("title"));
					article.setArticleDoi(rs.getString("article_doi"));
					article.setAbstractData(rs.getString("abstract"));
					if (!StringUtils.isEmpty(rs.getString("keyword_value"))) {
						article.setKeywords(rs.getString("keyword_value").split(","));
					}

					if (!StringUtils.isEmpty(rs.getString("author"))) {
						article.setAuthors(rs.getString("author").split(","));
					}
					article.setjTitle(rs.getString("journal_name"));
					return article;
				}
			});
			if (CollectionUtils.isNotEmpty(articleList)) {
				return articleList.get(0);
			}
		} catch (Exception e) {
			log.error("error in articleDaoImpl is " + e.getMessage());
		}
		return null;

	}

	@Override
	public Article getArticleDetailsForFavorite(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT a.title, a.article_doi, a.abstract, a.online_publish_date, a.print_publish_date, a.article_url, tx.subject_name, jrn.journal_code, j.journal_title FROM article a, map_article_taxonomy mat, taxonomy tx, journal jrn ");
		sb.append("WHERE jrn.journal_id = a.journal_id AND a.article_id = mat.article_id AND tx.taxonomy_id = mat.taxonomy_id AND a.article_id = ?");
		try {
			List<Article> articleList = getJDBC().query(sb.toString(), new Object[] { articleId }, new RowMapper<Article>() {
				@Override
				public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
					Article article = new Article();
					article.setTitle(rs.getString("title"));
					article.setArticleDoi(rs.getString("article_doi"));
					article.setAbstractData(rs.getString("abstract"));
					article.setArticleUrl(rs.getString("article_url"));
					article.setSubject(new LabelValue(rs.getString("subject_name"), rs.getString("subject_name")));
					article.setJournalCode(rs.getString("journal_code"));
					article.setjTitle(rs.getString("journal_title"));
					if (StringUtils.isNotEmpty(rs.getString("print_publish_date")) && !"0000-00-00".equals(rs.getString("print_publish_date"))) {
						article.setOnlinePubDate(rs.getString("print_publish_date"));
					} else {
						article.setOnlinePubDate(rs.getString("online_publish_date"));
					}
					return article;
				}
			});
			if (CollectionUtils.isNotEmpty(articleList)) {
				return articleList.get(0);
			}
		} catch (Exception e) {
			log.error("error in articleDaoImpl is " + e.getMessage());
		}
		return null;

	}

	@Override
	public String getArticleIdsFromDOI(String commaSeparatedDOis) {

		StringBuilder sqlQuery = new StringBuilder();
		sqlQuery.append("SELECT article_id FROM article WHERE volume_id IS NOT NULL AND article_doi IN (:articleId)");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		String[] articleIdsArr = commaSeparatedDOis.split(",");
		parameters.addValue("articleId", Arrays.asList(articleIdsArr));

		List<Long> articleIds = namedParameterJdbcTemplate.query(sqlQuery.toString(), parameters, new SingleColumnRowMapper<Long>(Long.class));
		StringBuffer sb = new StringBuffer();
		for (Long id : articleIds) {
			sb.append(id + ",");
		}

		return StringUtils.chop(sb.toString());

	}

	@Override
	public int getJournalArticleCount(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(a.article_id) FROM article a, ref_article_status ras ");
		sb.append("WHERE ras.article_status_id = a.article_status_id AND ras.article_status_name = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND journal_id = ?");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalId);
	}

	@Override
	public int getJournalArticleCount() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(a.article_id) FROM article a, ref_article_status ras ");
		sb.append("WHERE ras.article_status_id = a.article_status_id AND ras.article_status_name = '" + Constants.ARTIFACT_STATUS_LIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
	}
	
	@Override
	public int getarticleReadership(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT SUM(total_view) FROM article WHERE journal_id=? ");
		Integer articleReaderCount=getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalId);
		return articleReaderCount != null ? articleReaderCount : 0;
	}
	
	@Override
	public int getArticleReadership() {
		StringBuilder sb = new StringBuilder("SELECT SUM(total_view) FROM article");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
	}
	@Override
	public List<ArticleStats> getArchiveArticleStats(String jCode) {
		StringBuilder sb = new StringBuilder("SELECT a.article_id, a.article_doi,artstat.total_download, jour.journal_code, jour.doi FROM article a ");
		sb.append(" INNER JOIN  article_download_stats artstat on artstat.article_id = a.article_id ");
		sb.append(" INNER JOIN journal jour on jour.journal_id=a.journal_id ");
		sb.append(" INNER JOIN ref_article_status ras ON ras.article_status_id = a.article_status_id   AND ras.article_status_name = '" + Constants.ARTIFACT_STATUS_LIVE + "' ");
		Object[] arguments = new Object[] {};
		if (jCode != null && !("all".equals(jCode))) {

			sb.append(" and jour.journal_code=? order by total_download desc ");
			arguments = new Object[] { jCode };
		} else {
			int limit = 5000;
			sb.append("  order by total_download desc limit ? ");
			arguments = new Object[] { limit };
		}

		List<ArticleStats> articleList = getJDBC().query(sb.toString(), arguments, new RowMapper<ArticleStats>() {
			@Override
			public ArticleStats mapRow(ResultSet rs, int rownumber) throws SQLException {
				ArticleStats article = new ArticleStats();
				article.setArticleId(rs.getString("article_id"));
				article.setDoi(rs.getString("article_doi"));
				article.setTotal_download(rs.getInt("total_download"));
				article.setJournalCode(rs.getString("journal_code"));
				article.setJournalDoi(rs.getString("doi"));

				return article;
			}
		});
		if (CollectionUtils.isNotEmpty(articleList)) {
			return articleList;
		}
		return null;

	}

	@Override
	public List<Article> getCiplaSearchArticleDataByDoi(String articleId, String category) {
		String[] article = articleId.split(",");

		StringBuilder sb = new StringBuilder(" SELECT art.article_id ,art.title, art.abstract, art.article_doi, art.article_url, art.online_publish_date, art.print_publish_date, js1.setting_value AS jCodeAlias, rat.access_type,js.journal_url ");
		sb.append("CONCAT('/',js.journal_code,'/',art.article_url) AS articleAccessUrl ");
		sb.append(" FROM article art,  journal_settings js1, ref_article_status ref, ref_access_type rat ,journal js INNER JOIN  speciality_content specon  ON specon.generic_id=js.journal_id ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  WHERE art.access_type_id = rat.access_type_id AND art.article_status_id = ref.article_status_id AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append(" AND js.journal_id = art.journal_id AND js.journal_id = js1.journal_id AND art.article_doi IN (:articleId) AND spec.speciality_name= :category ");
		sb.append(" AND art.display_status =  '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY volume_id DESC");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("articleId", Arrays.asList(article));
		parameters.addValue("category", category);
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new ArticleBasicDBDataMapper());
	}

	@Override
	public List<ArticleStats> getArchiveArticleStatsForCipla(String speciality) {
		StringBuilder sb = new StringBuilder("SELECT a.article_id, a.article_doi,artstat.total_download FROM article a ");
		sb.append(" INNER JOIN  article_download_stats artstat on artstat.article_id = a.article_id ");
		sb.append(" INNER JOIN journal jour on jour.journal_id=a.journal_id ");
		sb.append(" INNER JOIN  speciality_content specon  ON specon.generic_id=jour.journal_id ");
		sb.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id");
		sb.append(" INNER JOIN ref_article_status ras ON ras.article_status_id = a.article_status_id  AND spec.speciality_name= ?  AND ras.article_status_name = '" + Constants.ARTIFACT_STATUS_LIVE + "' ");
		Object[] arguments = new Object[] { speciality };

		List<ArticleStats> articleList = getJDBC().query(sb.toString(), arguments, new RowMapper<ArticleStats>() {
			@Override
			public ArticleStats mapRow(ResultSet rs, int rownumber) throws SQLException {
				ArticleStats article = new ArticleStats();
				article.setArticleId(rs.getString("article_id"));
				article.setDoi(rs.getString("article_doi"));
				article.setTotal_download(rs.getInt("total_download"));

				return article;
			}
		});
		if (CollectionUtils.isNotEmpty(articleList)) {
			return articleList;
		}
		return null;

	}

	@Override
	public List<String> getArticleDoiById(String isbnCommaSeparated, String jCode) {
		StringBuilder sb = new StringBuilder("SELECT article_doi from article where article_id in ("+isbnCommaSeparated+")");
		if(!StringUtils.isEmpty(jCode)) {
			sb.append(" and journal_id="+jCode);
		}
		List<String> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class));
		if (countData != null && !countData.isEmpty()) {
			return countData;
		}
		return null;
	}

	/*Journal Videos at issue level*/
	@Override
	public List<Video> getJournalVideosDetail(Long issueId, String useAWSS3, String cloudfrontURL) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT v.video_id, v.thumbnail_name,v.file_name,v.description, v.title ");
		sb.append(" , v.file_size ,jrn.journal_code FROM article art");
		sb.append(" INNER JOIN (journal jrn, volume vol, issue iss, ref_article_status ras, ref_access_type rat, ref_article_type at )");
		sb.append(" ON (ras.article_status_id = art.article_status_id AND rat.access_type_id = art.access_type_id)");
		sb.append(" AND art.journal_id = jrn.journal_id AND art.volume_id = vol.volume_id AND iss.issue_id = art.issue_id ");
		sb.append(" AND art.article_type_id = at.article_type_id AND ras.article_status_name  ='" + Constants.ARTIFACT_STATUS_LIVE + "'");
		sb.append(" LEFT JOIN map_video_journal mvj ON (mvj.journal_id = iss.journal_id AND mvj.issue_id = iss.issue_id)");
		sb.append(" LEFT JOIN video v  ON (v.video_id= mvj.video_id) ");
		sb.append(" WHERE iss.issue_id = ? AND v.file_size >0 AND v.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		return getJDBC().query(sb.toString(), new Object[] { issueId }, new RowMapper<Video>() {
			@Override
			public Video mapRow(ResultSet rs, int rownumber) throws SQLException {
				Video video = new Video();
				video.setVideoId(rs.getLong("video_id"));
				video.setDescription(rs.getString("description"));
				video.setFileName(rs.getString("file_name"));
				video.setThumbnailName(rs.getString("thumbnail_name"));
				video.setTitle(rs.getString("title"));
				video.setFileSize(rs.getLong("file_size"));
				video.setIsbn(rs.getString("journal_code"));

				return video;
			}
		});
	}

	@Override
	public String getArticleAccessStatCount(Long articleId, int month, int year) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		/*
		 * sb.append(" SELECT count(page_id) as articleAccessCount from ( ");
		 * sb.append(" SELECT page_id  from  " + "page_tracking" + "_" + "0" + 1 + "_" +
		 * year + " "); sb.append(" WHERE page_type='" + Constants.INFO_TYPE_ARTICLE +
		 * "' AND ( YEAR(created_date) = YEAR(CURDATE()) )  AND page_id  = ? ");
		 * paramList.add(articleId); for (int i = 2; i <= month; i++) {
		 * sb.append(" UNION ALL "); if (i < 10) { sb.append("  SELECT page_id from  " +
		 * "page_tracking" + "_" + "0" + i + "_" + year + " "); } else {
		 * sb.append("  SELECT page_id from  " + "page_tracking" + "_" + i + "_" + year
		 * + " "); } sb.append(" WHERE page_type='" + Constants.INFO_TYPE_ARTICLE +
		 * "' AND ( YEAR(created_date) = YEAR(CURDATE()) )  AND page_id  = ? ");
		 * paramList.add(articleId); } sb.append(" ) as articleAccessCount ");
		 */
		sb.append("SELECT total_view FROM article WHERE article_id=?");
		arr = paramList.toArray();
		List<String> successUrls = getJDBC().query(sb.toString(), new Object[] { articleId }, new SingleColumnRowMapper<String>(String.class));
		if (successUrls != null && !successUrls.isEmpty()) {
			return successUrls.get(0);
		}
		return null;
	}

	@Override
	public String getArticleAccessStatCount(Long articleId) {
		Object[] arr = new Object[0];
		ArrayList<Object> paramList = new ArrayList<Object>();
		StringBuilder sb = new StringBuilder();
		
		sb.append("SELECT total_view FROM article WHERE article_id=?");
		arr = paramList.toArray();
		List<String> successUrls = getJDBC().query(sb.toString(), new Object[] { articleId }, new SingleColumnRowMapper<String>(String.class));
		if (successUrls != null && !successUrls.isEmpty()) {
			return successUrls.get(0);
		}
		return null;
	}
//	@Override
//	public List<Article> getMostViewedArticleDetails(String infoType, String jCode, List<String> prevTwelveMonths) {
//
//		StringBuilder queryString = new StringBuilder();
//		StringBuilder getArticleListQuery =  new StringBuilder();
//		if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
//			Iterator<String> stringIterator = prevTwelveMonths.iterator();
//			while (stringIterator.hasNext()) {
//					queryString.append("select page_id from page_tracking_" + stringIterator.next() + " where page_type='article'");
//					if (stringIterator.hasNext()) {
//						queryString.append(" union all ");
//					}
//			}
//		}
//		getArticleListQuery.append("select art.article_doi,id.page_id,count(id.page_id) as count from (");
//		getArticleListQuery.append(queryString);
//		getArticleListQuery.append(") as id inner join article art on art.article_id=id.page_id where art.journal_id="+jCode+" group by id.page_id");
//		List<Article> articleList = getJDBC().query(getArticleListQuery.toString(), new RowMapper<Article>() {
//			@Override
//			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
//				Article articleDetail = new Article();
//				articleDetail.setArticleDoi(rs.getString("article_doi"));
//				articleDetail.setJournalId(rs.getLong("page_id"));
//				articleDetail.setCount(rs.getInt("count"));
//				return articleDetail;
//			}
//		});
//
//		if (articleList != null && !articleList.isEmpty()) {
//			return articleList;
//		}
//		return null;
//	}
	
	@Override
	public List<Article> getMostViewedArticleDetails(String infoType, String jCode, List<String> prevTwelveMonths) {
	    
	    // 1. Build the UNION ALL subquery for tracking tables
	    StringBuilder queryString = new StringBuilder();
	    StringBuilder getArticleListQuery = new StringBuilder();
	    
	    if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
	        Iterator<String> stringIterator = prevTwelveMonths.iterator();
	        while (stringIterator.hasNext()) {
	            // Add index hint and select only needed columns
	            queryString.append("SELECT /*+ INDEX(pt idx_page_tracking_type) */ page_id ");
	            queryString.append("FROM page_tracking_" + stringIterator.next() + " pt ");
	            queryString.append("WHERE page_type='article'");
	            
	            if (stringIterator.hasNext()) {
	                queryString.append(" UNION ALL ");
	            }
	        }
	    }
	    
	    // 2. Add index hints and optimize JOIN
	    getArticleListQuery.append("SELECT /*+ INDEX(art idx_article_journal_composite) */ ");
	    getArticleListQuery.append("art.article_doi, id.page_id, COUNT(*) as count ");
	    getArticleListQuery.append("FROM (");
	    getArticleListQuery.append(queryString);
	    getArticleListQuery.append(") as id ");
	    getArticleListQuery.append("INNER JOIN article art FORCE INDEX (idx_article_journal_composite) ");
	    getArticleListQuery.append("ON art.article_id = id.page_id ");
	    getArticleListQuery.append("WHERE art.journal_id = ? ");  // Parameterized
	    getArticleListQuery.append("GROUP BY id.page_id, art.article_doi ");  // Added article_doi to GROUP BY
	    getArticleListQuery.append("ORDER BY count DESC ");  // ORDER BY - want most viewed first
	    getArticleListQuery.append("LIMIT 1000");  //  limit results
	    
	    // 3. Use parameterized query to prevent SQL injection
	    List<Article> articleList = getJDBC().query(
	        getArticleListQuery.toString(), 
	        new Object[]{Long.parseLong(jCode)},  // journal_id is Long
	        new RowMapper<Article>() {
	            @Override
	            public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
	                Article articleDetail = new Article();
	                articleDetail.setArticleDoi(rs.getString("article_doi"));
	                articleDetail.setArticleId(rs.getLong("page_id"));  // page_id is article_id
	                articleDetail.setCount(rs.getInt("count"));
	                return articleDetail;
	            }
	        }
	    );
	    
	    return CollectionUtils.isNotEmpty(articleList) ? articleList : Collections.emptyList();
	}
	
	@Override
	public List<Article> fetchArticleDetails(Long journalId, String volumeNo, String issueNo) {
		StringBuilder sqlQuery = new StringBuilder("SELECT art.article_id, art.title, art.article_url, art.article_doi, art.online_publish_date, art.print_publish_date, art.first_page, art.last_page, art.pages, art.abstract,art.downloadable,vol.volume_no,iss.number,jrn.journal_id, ");
		sqlQuery.append("(Select GROUP_CONCAT(TRIM(tx.subject_name) SEPARATOR '~~~') AS subject_name FROM map_article_taxonomy mat, taxonomy tx WHERE art.article_id = mat.article_id AND mat.taxonomy_id = tx.taxonomy_id) AS subject_name, ");
		sqlQuery.append("(Select GROUP_CONCAT(TRIM(au.first_name),' ',TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)) order by maa.seq_no SEPARATOR '~~~') AS author FROM author au, map_article_author maa WHERE maa.article_id = art.article_id AND maa.author_id = au.author_id ) AS author, ");
		sqlQuery.append("CONCAT('/',jrn.journal_code,'/',art.article_url) AS articleAccessUrl, rat.access_type, at.article_type, art.article_file_name, art.article_folder_name ");
		sqlQuery.append("FROM article art INNER JOIN (journal jrn, volume vol, issue iss, ref_article_status ras, ref_access_type rat, ref_article_type at) ");
		sqlQuery.append("ON (ras.article_status_id = art.article_status_id AND rat.access_type_id = art.access_type_id AND art.journal_id = jrn.journal_id AND art.volume_id = vol.volume_id AND iss.issue_id = art.issue_id AND art.article_type_id = at.article_type_id ");
		sqlQuery.append("AND ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ")) ");
		sqlQuery.append("WHERE jrn.journal_id=? and vol.volume_no=? and iss.number=? AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sqlQuery.append("ORDER BY first_page");
		List<Article> articleList = getJDBC().query(sqlQuery.toString(), new RowMapper<Article>() {

			@Override
			public Article mapRow(ResultSet rs, int rowNum) throws SQLException {
				Article article = new Article();
				article.setArticleId(rs.getLong("article_id"));
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));

				if (StringUtils.isNotEmpty(rs.getString("subject_name"))) {
					article.setSubjects(rs.getString("subject_name").split("~~~"));
				}

				if (StringUtils.isNotEmpty(rs.getString("author"))) {
					article.setAuthors(rs.getString("author").split("~~~"));
				}
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setFirstPage(rs.getString("first_page"));
				article.setLastPage(rs.getString("last_page"));
				article.setPage(rs.getInt("pages"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setArticleAccessType(rs.getString("access_type"));
				article.setArticleType(rs.getString("article_type"));
				article.setAbstractData(rs.getString("abstract"));
				article.setFolderName(rs.getString("article_folder_name"));
				article.setFileNamePrefix(rs.getString("article_file_name"));
				article.setDownloadable(rs.getString("downloadable"));
				article.setArtVolume(rs.getInt("volume_no"));
				article.setIssueNumber(rs.getString("number"));
				if(String.valueOf(rs.getLong("journal_id")) != null) {
				article.setJournalId(rs.getLong("journal_id"));
				}
				return article;
			}
			
		},journalId, volumeNo, issueNo );
		
		return articleList;
	}
	
		@Override
	public List<Article> getSubscribeContentArticlesList(String articleDoi) {

		StringBuilder sqlQuery = new StringBuilder("SELECT art.article_id, art.title, art.article_url, art.article_doi, art.online_publish_date, art.print_publish_date, art.first_page, art.last_page, art.pages, art.abstract, ");
		sqlQuery.append("(Select GROUP_CONCAT(TRIM(tx.subject_name) SEPARATOR '~~~') AS subject_name FROM map_article_taxonomy mat, taxonomy tx WHERE art.article_id = mat.article_id AND mat.taxonomy_id = tx.taxonomy_id) AS subject_name, ");
		sqlQuery.append("(Select GROUP_CONCAT(TRIM(au.first_name),' ',TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)) order by maa.seq_no SEPARATOR '~~~') AS author FROM author au, map_article_author maa WHERE maa.article_id = art.article_id AND maa.author_id = au.author_id ) AS author, ");
		sqlQuery.append("CONCAT('/',jrn.journal_code,'/',art.article_url) AS articleAccessUrl, rat.access_type, at.article_type, art.article_file_name, art.article_folder_name,jrn.journal_code ");
		sqlQuery.append("FROM article art INNER JOIN (journal jrn, volume vol, issue iss, ref_article_status ras, ref_access_type rat, ref_article_type at) ");
		sqlQuery.append("ON (ras.article_status_id = art.article_status_id AND rat.access_type_id = art.access_type_id AND art.journal_id = jrn.journal_id AND art.volume_id = vol.volume_id AND iss.issue_id = art.issue_id AND art.article_type_id = at.article_type_id ");
		sqlQuery.append("AND ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ")) ");
		sqlQuery.append("WHERE art.article_doi = ? AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sqlQuery.append("ORDER BY first_page");

		return getJDBC().query(sqlQuery.toString(), new Object[] { articleDoi }, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleId(rs.getLong("article_id"));
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));

				if (StringUtils.isNotEmpty(rs.getString("subject_name"))) {
					article.setSubjects(rs.getString("subject_name").split("~~~"));
				}

				if (StringUtils.isNotEmpty(rs.getString("author"))) {
					article.setAuthors(rs.getString("author").split("~~~"));
				}
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setFirstPage(rs.getString("first_page"));
				article.setLastPage(rs.getString("last_page"));
				article.setPage(rs.getInt("pages"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setArticleAccessType(rs.getString("access_type"));
				article.setArticleType(rs.getString("article_type"));
				article.setAbstractData(rs.getString("abstract"));
				article.setFolderName(rs.getString("article_folder_name"));
				article.setFileNamePrefix(rs.getString("article_file_name"));
				article.setJournalCode(rs.getString("journal_code"));
				return article;
			}
		});
	}

	@Override
	public String getArticlePdf(String articleDoi) {
		StringBuilder sb = new StringBuilder("SELECT CONCAT(jour.journal_code,'/', vol.volume_no, '/', iss.number, '/"+articleDoi.replace("/", "_")+"/', art.article_file_name ) AS filePath FROM article art, journal jour, volume vol, issue iss ");
		sb.append("where jour.journal_id = art.journal_id and vol.volume_id =art.volume_id and iss.issue_id = art.issue_id and art.article_doi=?");

		List<String> pdfPaths = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), articleDoi);
		
		if (CollectionUtils.isNotEmpty(pdfPaths)) {
			return pdfPaths.get(0);
		}

		return null;
	}
	@Override
	public Object updateArticleViewCount(String articleDOI) {
		int articleCount = getJDBC().queryForObject("SELECT total_view FROM article WHERE article_doi=?", new String[] { articleDOI}, Integer.class);
		int updatedCount = articleCount+Constants.LOOP_INT_1;
		StringBuilder sb = new StringBuilder();
		sb.append("update article ").append("set total_view=? where article_doi=?");
		return getJDBC().update(sb.toString(), updatedCount, articleDOI);
	}

	@Override
	public Long getArticledetailsByDOI(String jCode, String doi) {
		StringBuilder sb = new StringBuilder("select distinct(article_id) from article art, journal jr where art.article_doi=? and jr.journal_code=?");

		List<Long> articleId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class),jCode, doi);
		
		if (CollectionUtils.isNotEmpty(articleId)) {
			return articleId.get(0);
		}

		return null;
	}
	
	// get Article Keywords behalf of Article Id 
	@Override
	public List<Article> getArticleKewords(String articleId) {
		String[] article = articleId.split(",");
		StringBuilder sb = new StringBuilder("SELECT GROUP_CONCAT(distinct k.keyword_value ORDER BY k.keyword_id ASC SEPARATOR ','  ) AS keyword_value, article_id FROM keywords k inner join article art  WHERE keyword_type = '" + Constants.INFO_TYPE_ARTICLE + "' ");
		sb.append(" AND k.generic_id = art.article_id  AND art.article_id  IN (:articleId)  GROUP BY article_id ");

		
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("articleId", Arrays.asList(article));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters,new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rowNum) throws SQLException {
				Article article = new Article();
				article.setArticleId(rs.getLong("article_id"));
				article.setArticleKeywords(rs.getString("keyword_value"));
				return article;
			}
		});
	}
	
	 @Override public Integer getTotalDownloadArticleListByDOI(String articleDoi)
	  { StringBuilder sb = new
	  StringBuilder("SELECT artstat.total_download FROM article a "); sb.
	  append("INNER JOIN  article_download_stats artstat ON artstat.article_id = a.article_id AND a.article_doi= ?"
	  );
	  
	  List<Integer> total_download = getJDBC().query(sb.toString(), new
	  SingleColumnRowMapper<Integer>(Integer.class),articleDoi);
	  
	  if (CollectionUtils.isNotEmpty(total_download)) { 
		  return total_download.get(0); }
	  else {
	      return 0;
	  }
	  
	  
	  }
}
