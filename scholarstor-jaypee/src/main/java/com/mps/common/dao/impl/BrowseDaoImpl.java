package com.mps.common.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.mps.book.model.Book;
import com.mps.common.Constants;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.model.Advertisement;
import com.mps.common.model.AdvertisementDTO;
import com.mps.common.model.Author;
import com.mps.common.model.AuthorNotes;
import com.mps.common.model.ContactUs;
import com.mps.common.model.FreeTrialDTO;
import com.mps.common.model.LabelValue;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.ReferrerDetails;
import com.mps.common.model.SocialMediaShare;
import com.mps.common.model.StaticPages;
import com.mps.common.model.SubjectCategoryData;
import com.mps.journal.dao.mapper.MenuDetailMapper;
import com.mps.journal.model.Article;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalMetrics;
import com.mps.journal.model.JournalOrder;

@Repository("iBrowseDao")
public class BrowseDaoImpl extends GenericDaoImpl<String, Long> implements IBrowseDao, RowMapper<String> {

	public BrowseDaoImpl() {
		super(String.class);
	}

	@Value("${home.page.url}")
	private String appStaticUrl;

	@Override
	public String mapRow(ResultSet rs, int rowNum) throws SQLException {
		return null;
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
	public List<Integer> getTaxonomyFromArticle(String doi) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT taxonomy_id FROM map_article_taxonomy mat,article art WHERE art.article_id = mat.article_id AND ");
		sb.append("art.article_doi = ? AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), doi);
	}

	@Override
	public List<Issue> getAllIssue(Long jid, String vol) throws DataAccessException {

		StringBuilder sqlQuery = new StringBuilder("SELECT i.number,i.issue_title FROM issue i,journal j ");
		sqlQuery.append("WHERE i.journal_id = j.journal_id AND i.volume_id IN (SELECT v.volume_id FROM volume v WHERE v.volume_no = " + vol + ") ");
		sqlQuery.append("AND j.journal_id=" + jid + " AND i.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sqlQuery.append("AND i.issue_id IN (SELECT i.issue_id FROM issue i , article art , ref_article_status ref ");
		sqlQuery.append("WHERE i.issue_id = art.issue_id AND ref.article_status_id = art.article_status_id AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' " + "AND ref.article_status_name  IN (" + getPublishStatusByEnvironment() + ")) ORDER BY i.number DESC");
		return getJDBC().query(sqlQuery.toString(), new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issueData = new Issue();
				issueData.setNumber(rs.getString("number"));
				issueData.setTitle(rs.getString("issue_title"));
				return issueData;
			}
		});
	}

	@Override
	public String getVolumeYearByVolumeNo(String volumeNo) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT v.year FROM volume v WHERE v.volume_no = ? AND v.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<String> volume = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), volumeNo);
		return volume.get(0);
	}

	@Override
	public List<Author> getCorrespAuthor(Long articleId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT au.first_name,au.last_name,au.email FROM author au,article ar WHERE au.corresp_author = '" + Constants.CORRESP_AUTHOR + "' ");
		sb.append("AND au.article_id = ar.article_id AND ar.article_id = ?");
		return getJDBC().query(sb.toString(), new Object[] { articleId }, new RowMapper<Author>() {
			@Override
			public Author mapRow(ResultSet rs, int rownumber) throws SQLException {
				Author author = new Author();
				author.setFname(rs.getString("first_name"));
				author.setLname(rs.getString("last_name"));
				author.setEmail(rs.getString("email"));
				return author;
			}
		});
	}

	@Override
	public String getSubjectParentCatCode(String subjectCatCode) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT subject_code FROM taxonomy WHERE taxonomy_id IN (SELECT parent_id FROM taxonomy WHERE subject_code = ?");
		List<String> parentCatCode = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), subjectCatCode);
		return parentCatCode.get(0);
	}

	@Override
	public List<Author> getAuthorDetails(String articleId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT au.author_id, corresp_author, CONCAT(COALESCE(au.first_name,''),' ',COALESCE(au.last_name,'')  ) as author_name, ");
		sb.append("au.orcid,au.email, as1.setting_value AS affiliation, as2.setting_value AS role FROM author au ");
		sb.append("JOIN article ar ON au.article_id = ar.article_id LEFT JOIN author_settings as1 ON au.author_id = as1.author_id AND ");
		sb.append("as1.setting_name='" + Constants.AUTHOR_SETTINGS_AFFILIATION + "' LEFT JOIN author_settings as2 ON au.author_id = as2.author_id AND as2.setting_name='" + Constants.AUTHOR_SETTINGS_ROLE + "' ");
		sb.append("WHERE ar.article_doi = ?");
		return getJDBC().query(sb.toString(), new Object[] { articleId }, new RowMapper<Author>() {
			@Override
			public Author mapRow(ResultSet rs, int rownumber) throws SQLException {
				Author author = new Author();
				author.setAuthorId(rs.getLong("author_id"));
				author.setAuthorName(rs.getString("author_name"));
				author.setOrcid(rs.getString("orcid"));
				author.setEmail(rs.getString("email"));
				author.setCorresp(rs.getString("corresp_author"));
				author.setAff(rs.getString("affiliation"));
				author.setRole(rs.getString("role"));
				return author;
			}
		});
	}

	@Override
	public String getOpenAccessContent() {
		StringBuilder sb = new StringBuilder("SELECT page_content FROM static_page WHERE page_title = '" + Constants.STATIC_PAGE_KEY_OPEN_ACCESS + "'");
		List<String> openAccessContents = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class));
		if (CollectionUtils.isNotEmpty(openAccessContents)) {
			return openAccessContents.get(0);
		}
		return null;
	}

	@Override
	public List<SubjectCategoryData> getSubjectCategoryList() {
		StringBuilder sb = new StringBuilder("SELECT subject_code, subject_name FROM taxonomy WHERE level = 0 AND parent_id = 0");
		return getJDBC().query(sb.toString(), new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatCode(rs.getString("subject_code"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				return subjectCategoryData;
			}
		});
	}

	@Override
	public String getIssueCovePage(Long issueId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT isset2.setting_value as image FROM issue iss LEFT JOIN issue_settings isset1 ON isset1.issue_id = iss.issue_id AND ");
		sb.append("isset1.setting_value = '" + Constants.ISSUE_SHOW_COVER_PAGE_VALUE + "' AND isset1.setting_name='" + Constants.ISSUE_SHOW_COVER_PAGE + "' ");
		sb.append("LEFT JOIN issue_settings isset2 ON isset2.issue_id = iss.issue_id AND isset2.setting_name = '" + Constants.COVER_PAGE_FILENAME + "' ");
		sb.append("WHERE iss.issue_id = ? AND iss.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<String> coverPageImage = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), issueId);
		if (CollectionUtils.isNotEmpty(coverPageImage)) {
			return coverPageImage.get(0);
		}
		return null;
	}

	@Override
	public Advertisement getAdvertisements(AdvertisementDTO advertisementDTO) {
		StringBuilder queryString = new StringBuilder("SELECT ");
		queryString.append("adword_id, adword_filename, adword_url, show_popup, show_on_article FROM adword WHERE ");

		if (advertisementDTO.getJournalId() != 0) {
			if (StringUtils.isNotEmpty(advertisementDTO.getShowOnArticle())) {
				queryString.append(" journal_id = " + advertisementDTO.getJournalId() + " AND show_on_article = '" + advertisementDTO.getShowOnArticle() + "' ");
			} else {
				queryString.append(" journal_id = " + advertisementDTO.getJournalId());
			}
		} else {
			queryString.append(" journal_id IS NULL ");
		}
		queryString.append(" AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		String sqlQuery = queryString.toString();
		List<Advertisement> advertismentImageName = getJDBC().query(sqlQuery, new RowMapper<Advertisement>() {
			@Override
			public Advertisement mapRow(ResultSet rs, int rownumber) throws SQLException {
				Advertisement adData = new Advertisement();
				adData.setAdwordId(rs.getLong("adword_id"));
				adData.setAdvertismentImage(rs.getString("adword_filename"));
				adData.setAdvertismentUrl(rs.getString("adword_url"));
				adData.setShowPopup(rs.getString("show_popup"));
				adData.setShowOnArticle(rs.getString("show_on_article"));
				return adData;
			}
		});

		if (CollectionUtils.isNotEmpty(advertismentImageName)) {
			return advertismentImageName.get(0);
		} else {
			return null;
		}

	}

	@Override
	public int insertArticleReprintData(String doi, String addressOfDelivery, String customerEmail, String noOfCopies) {
		StringBuilder sb = new StringBuilder("INSERT INTO article_reprint_track (article_doi, customer_address, customer_email, no_of_copies) VALUES (?,?,?,?)");
		return getJDBC().update(sb.toString(), doi, addressOfDelivery, customerEmail, noOfCopies);
	}

	@Override
	public String getArticleTitle(String doi) {
		StringBuilder sb = new StringBuilder("SELECT title FROM article WHERE article_doi = ?");
		List<String> title = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), doi);
		return title.get(0);
	}

	@Override
	public JournalMetrics getJournalPlatformData(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(DISTINCT hf.figure_id) AS graphicsCount, COUNT(DISTINCT ard.article_ref_data_id) AS referenceCount, COUNT(DISTINCT a.article_id) AS articleCount, ");
		sb.append("COUNT(DISTINCT v.volume_id) AS volumeCount, COUNT(DISTINCT i.issue_id) AS issueCount FROM issue i, volume v ,journal j ");
		sb.append("LEFT JOIN article a ON a.journal_id = j.journal_id LEFT JOIN highlighted_figure hf ON a.article_doi = hf.doi ");
		sb.append("LEFT JOIN article_ref_data ard ON a.article_id = ard.article_id WHERE i.journal_id = j.journal_id AND v.journal_id = j.journal_id AND j.journal_id = ? AND a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("AND i.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<JournalMetrics> platformData = getJDBC().query(sb.toString(), new RowMapper<JournalMetrics>() {
			@Override
			public JournalMetrics mapRow(ResultSet rs, int rownumber) throws SQLException {
				JournalMetrics journal = new JournalMetrics();
				journal.setArticleCount(rs.getInt("articleCount"));
				journal.setVolumeCount(rs.getInt("volumeCount"));
				journal.setIssueCount(rs.getInt("issueCount"));
				journal.setReferenceCount(rs.getInt("referenceCount"));
				journal.setGraphicsCount(rs.getInt("graphicsCount"));
				return journal;
			}
		}, journalId);
		return platformData.get(0);
	}

	@Override
	public List<String> getarticleDoi(Long jId) {
		return getJDBC().query("SELECT art.article_doi from article art where art.journal_id = ? AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'", new SingleColumnRowMapper<String>(String.class), jId);
	}

	@Override
	public Article getLatestArticleByJournalId(Long jId) throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT art.title, art.article_url, art.article_doi, art.online_publish_date, art.print_publish_date FROM article art, ref_article_status ras ");
		sb.append("WHERE art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND art.title != '' AND art.volume_id IS NOT NULL ");
		sb.append("AND art.issue_id IS NOT NULL AND ras.article_status_id =  art.article_status_id AND ras.article_status_name ");
		sb.append("IN (" + getPublishStatusByEnvironment() + ") AND art.journal_id = ? ORDER BY art.created_date DESC LIMIT 1");
		List<Article> articleData = getJDBC().query(sb.toString(), new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleUrl(rs.getString("article_url"));
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				return article;
			}
		}, jId);
		if (!CollectionUtils.isEmpty(articleData)) {
			return articleData.get(0);
		}
		return null;
	}

	@Override
	public List<AuthorNotes> getAuthorNoteWithCorros(Long articleId) {
		List<AuthorNotes> authorNoteWithCorros;
		StringBuilder sb = new StringBuilder("SELECT setting_name, setting_value FROM author_notes_data WHERE article_id = ?");
		authorNoteWithCorros = getJDBC().query(sb.toString(), new RowMapper<AuthorNotes>() {
			@Override
			public AuthorNotes mapRow(ResultSet rs, int rownumber) throws SQLException {
				AuthorNotes authorNote = new AuthorNotes();
				authorNote.setSettingName(rs.getString("setting_name"));
				authorNote.setSettingValue(rs.getString("setting_value"));
				return authorNote;
			}
		}, articleId);
		if (authorNoteWithCorros != null && !authorNoteWithCorros.isEmpty()) {
			return authorNoteWithCorros;
		}
		return authorNoteWithCorros;
	}

	@Override
	public List<MenuDetail> getMenuList(Long journalId) {
		StringBuilder sqlQuery = new StringBuilder("SELECT menu_id, menu_title, static_page_id, taxonomy_id, parent_menu_id, menu_status, menu_url, menu_order, menu_type, menu_category FROM menu_setting");
		sqlQuery.append(" WHERE journal_id = ? AND menu_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sqlQuery.append(" ORDER BY parent_menu_id, menu_order, menu_title");
		return getJDBC().query(sqlQuery.toString(), new MenuDetailMapper(), journalId);
	}

	@Override
	public int getArticleTypeId(String articleType) {
		StringBuilder sb = new StringBuilder("SELECT article_type_id FROM ref_article_type WHERE article_type = ?");
		List<Integer> articleTypeId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), articleType);
		if (!CollectionUtils.isEmpty(articleTypeId)) {
			return articleTypeId.get(0);
		}
		return 0;
	}

	@Override
	public String getArticleDoiByArticleUrl(String articleUrl) {
		StringBuilder sb = new StringBuilder("SELECT art.article_doi FROM article art, ref_article_status ras WHERE article_url = ? ");
		sb.append("AND art.article_status_id = ras.article_status_id AND ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<String> articleDoi = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), articleUrl);
		if (!CollectionUtils.isEmpty(articleDoi)) {
			return articleDoi.get(0);
		}
		return null;
	}

	@Override
	public List<String> getAllVolumeYearByJournalId(String journalIds) {
		List<String> volumeYears;
		StringBuilder sb = new StringBuilder("SELECT DISTINCT(year) FROM volume WHERE journal_id IN (?) ORDER BY year DESC");
		volumeYears = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), journalIds);
		if (!CollectionUtils.isEmpty(volumeYears)) {
			return volumeYears;
		}
		return volumeYears;
	}

	@Override
	public List<String> getAllVolumeNoByJournalId(String journalIds) {
		String[] journalId = journalIds.split(",");
		List<String> volumeNos;
		StringBuilder sb = new StringBuilder("SELECT DISTINCT(volume_no) FROM volume WHERE journal_id IN (:jId) ORDER BY volume_no DESC");
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("jId", Arrays.asList(journalId));
		volumeNos = namedParameterJdbcTemplate.query(sb.toString(), parameters, new SingleColumnRowMapper<String>(String.class));
		if (!CollectionUtils.isEmpty(volumeNos)) {
			return volumeNos;
		}
		return volumeNos;
	}

	@Override
	public List<Issue> getVolumeNoIssueNoList(String journalIds, String volumeNo) {
		String[] journalId = journalIds.split(",");
		StringBuilder sb = new StringBuilder("SELECT j.journal_code, v.volume_no, i.number, i.issue_id, i.issue_title, i.publish_date, is1.setting_value AS fileName, is2.setting_value AS showCoverPage, ");
		sb.append("(SELECT COUNT(1) FROM article a, ref_article_status rat WHERE a.article_status_id = rat.article_status_id AND rat.article_status_name IN (" + getPublishStatusByEnvironment() + ") AND a.issue_id = i.issue_id) AS countArt ");
		sb.append("FROM volume v JOIN journal j ON j.journal_id = v.journal_id ");
		sb.append("JOIN issue i ON i.volume_id = v.volume_id ");
		sb.append("LEFT JOIN issue_settings is1 ON i.issue_id = is1.issue_id AND is1.setting_name = '" + Constants.COVER_PAGE_FILENAME + "' ");
		sb.append("LEFT JOIN issue_settings is2 ON i.issue_id = is2.issue_id AND is2.setting_name = '" + Constants.ISSUE_SHOW_COVER_PAGE + "' WHERE ");
		sb.append("v.volume_no = :volNo AND v.journal_id IN (:jId)");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("volNo", volumeNo);
		parameters.addValue("jId", Arrays.asList(journalId));
		return namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issueVolumeList = new Issue();
				issueVolumeList.setJournalCode(rs.getString("journal_code"));
				issueVolumeList.setNumber(rs.getString("number"));
				issueVolumeList.setVolumeNumber(rs.getString("volume_no"));
				issueVolumeList.setIssueId(rs.getLong("issue_id"));
				issueVolumeList.setTitle(rs.getString("issue_title"));
				/*
				 * if (rs.getDate("publish_date") != null) {
				 * issueVolumeList.setPublishDate(rs.getObject("publish_date",
				 * LocalDate.class)); issueVolumeList.setFormattedPublishDate(new
				 * SimpleDateFormat("dd MMMM yyyy").format(rs.getDate("publish_date"))); }
				 */
				if (rs.getInt("showCoverPage") == 1) {
					issueVolumeList.setShowCoverPage(true);
				} else {
					issueVolumeList.setShowCoverPage(false);
				}
				issueVolumeList.setCoverPageImage(rs.getString("fileName"));
				issueVolumeList.setArticleCount(rs.getInt("countArt"));
				return issueVolumeList;
			}
		});
	}

	@Override
	public List<StaticPages> getStaticPagesMap() {
		StringBuilder sb = new StringBuilder("SELECT page_title, page_url, page_status FROM static_page WHERE display_status != '" + Constants.DISPLAY_STATUS_DELETED + "' ORDER BY static_page_id");
		return getJDBC().query(sb.toString(), new RowMapper<StaticPages>() {
			@Override
			public StaticPages mapRow(ResultSet rs, int rownumber) throws SQLException {
				StaticPages staticPage = new StaticPages();
				staticPage.setPageUrl(rs.getString("page_url"));
				staticPage.setPageTitle(rs.getString("page_title"));
				staticPage.setPageStatus(rs.getString("page_status"));
				return staticPage;
			}
		});
	}

	@Override
	public Issue getLatestVolumeIssue(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT CAST(vol.volume_no AS SIGNED) AS volume_no, vol.year, iss.number, iss.issue_id, iss.month, iss.issue_title, COUNT(art.article_id), ");
		sb.append(
				"(CASE iss.month WHEN 'January' THEN 1 WHEN 'February' THEN 2 WHEN 'March' THEN 3 WHEN 'April' THEN 4 WHEN 'May' THEN 5 WHEN 'June' THEN 6 WHEN 'July' THEN 7 WHEN 'August' THEN 8 WHEN 'September' THEN 9 WHEN 'October' THEN 10 WHEN 'November' THEN 11 WHEN 'December' THEN 12 END) AS iss_month ");
		sb.append("FROM volume vol, issue iss, article art, ref_article_status ras ");
		sb.append("WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id AND art.journal_id = ? AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no DESC, iss_month DESC LIMIT 1");
		List<Issue> issueList = getJDBC().query(sb.toString(), new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issue = new Issue();
				issue.setVolumeNumber(rs.getString("volume_no"));
				issue.setYear(rs.getString("year"));
				issue.setNumber(rs.getString("number"));
				issue.setIssueId(rs.getLong("issue_id"));
				/*if (rs.getDate("publish_date") != null) {
					issue.setPublishDate(rs.getObject("publish_date", LocalDate.class));
				}*/
				issue.setMonth(rs.getString("month"));
				issue.setTitle(rs.getString("issue_title"));
				return issue;
			}
		}, journalId);
		if (issueList != null && !issueList.isEmpty()) {
			return issueList.get(0);
		}
		return null;
	}

	@Override
	public List<Journal> getJournalSideList() {
		List<Journal> journalList;
		StringBuilder sb = new StringBuilder("SELECT j.journal_id, j.journal_code, j.journal_title, js.setting_value AS jCodeAlias FROM journal j");
		sb.append(" INNER JOIN journal_settings js ON (j.journal_id = js.journal_id ) ");
		sb.append(" WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND js.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' ");
		sb.append(" AND j.changed_journal_id = " + Constants.CHANGED_JOURNAL_ID + " AND j.show_on_ui = '" + Constants.SHOW_ON_UI_JOURNAL + "' ORDER BY journal_title");
		journalList = getJDBC().query(sb.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journal = new Journal();
				journal.setJournalId(rs.getLong("journal_id"));
				journal.setJournalCode(rs.getString("journal_code"));
				journal.setJournalTitle(rs.getString("journal_title"));
				journal.setJournalCodeAlias(rs.getString("jCodeAlias"));
				return journal;
			}
		});
		if (CollectionUtils.isNotEmpty(journalList)) {
			return journalList;
		}
		return journalList;
	}

	@Override
	public String getStaticPageDetails(String pageType, String key) {
		StringBuilder sb = new StringBuilder("SELECT rpn.page_name FROM ref_page_name rpn JOIN static_page sp WHERE sp.page_id = rpn.page_id ");
		sb.append("AND sp.page_for = ? AND rpn.page_code = ? AND sp.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<String>(String.class), pageType, key);

	}

	@Override
	public List<Article> getRelatedArticles(Long articleId) {
		List<Article> relatedArticleList;
		StringBuilder sb = new StringBuilder("SELECT a.title, a.article_doi, j.journal_code AS jCodeAlias, a.abstract, a.online_publish_date, a.print_publish_date, a.article_url, ");
		sb.append("(CONCAT('/doi/abs/',a.article_doi)) AS articleAccessUrl ");
		sb.append("FROM article a, journal j WHERE a.journal_id = j.journal_id ");
		sb.append("AND a.article_id != ? AND a.article_id IN ");
		sb.append("(SELECT DISTINCT generic_id FROM keywords WHERE keyword_type = '" + Constants.INFO_TYPE_ARTICLE + "' AND keyword_value IN ");
		sb.append("(SELECT ak.keyword_value FROM keywords ak, article art WHERE art.article_id = ? AND (ak.keyword_type = '" + Constants.INFO_TYPE_ARTICLE + "' AND ak.generic_id = art.article_id) )) LIMIT 5");
		relatedArticleList = getJDBC().query(sb.toString(), new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setjCodeAlias(rs.getString("jCodeAlias"));
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setArticleUrl(rs.getString("article_url"));
				article.setAbstractData(rs.getString("abstract"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				return article;
			}
		}, new Object[] { articleId, articleId });
		if (relatedArticleList != null && !relatedArticleList.isEmpty()) {
			return relatedArticleList;
		}
		return relatedArticleList;
	}

	@Override
	public LabelValue getJournalCodeArticleUrl(Long articleId) {
		List<LabelValue> lblValue;
		StringBuilder sb = new StringBuilder("SELECT js.journal_code, a.article_url FROM article a, journal js ");
		sb.append(" WHERE js.journal_id = a.journal_id AND a.article_id = ? AND a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		lblValue = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("journal_code"));
				labelValue.setValue(rs.getString("article_url"));
				return labelValue;
			}
		}, articleId);

		if (lblValue != null && !lblValue.isEmpty()) {
			return lblValue.get(0);
		}
		return null;
	}

	@Override
	public void insertOrUpdateSocialShareCount(List<SocialMediaShare> sharesCount, Long articleId) {

		int currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1;

		String sql1 = "SELECT COUNT(1) FROM article_social_count WHERE article_id = ? AND month = ?";
		int count1 = getJDBC().queryForObject(sql1, new Object[] { articleId, currentMonth }, new SingleColumnRowMapper<Integer>(Integer.class));

		if (count1 == 0) {
			for (SocialMediaShare shareCount : sharesCount) {
				StringBuilder sb = new StringBuilder("INSERT INTO article_social_count (article_id, service_code, count, month) VALUES (?,?,?,?)");
				getJDBC().update(sb.toString(), new Object[] { articleId, shareCount.getService(), shareCount.getShares(), currentMonth });
			}
		} else {
			for (SocialMediaShare shareCount : sharesCount) {
				String sql = "SELECT count FROM article_social_count WHERE service_code = ? AND article_id = ? AND month = ?";
				int count = getJDBC().queryForObject(sql, new Object[] { shareCount.getService(), articleId, currentMonth }, new SingleColumnRowMapper<Integer>(Integer.class));
				if (count == 0) {
					getJDBC().update("INSERT INTO article_social_count (article_id, service_code, count, month) VALUES (?,?,?,?)", new Object[] { articleId, shareCount.getService(), shareCount.getShares(), currentMonth });
				} else {
					getJDBC().update("UPDATE article_social_count SET count = ? WHERE article_id = ? AND service_code = ? AND month = ?", new Object[] { shareCount.getShares(), articleId, shareCount.getService(), currentMonth });
				}
			}
		}
	}

	@Override
	public List<SocialMediaShare> getTotalSocialShareCount(Long articleId) {
		List<SocialMediaShare> lblValue;
		StringBuilder sb = new StringBuilder("SELECT service_code, SUM(count) AS social_count FROM article_social_count WHERE article_id = ? AND YEAR(created_date) = YEAR(CURDATE()) GROUP BY service_code");
		lblValue = getJDBC().query(sb.toString(), new RowMapper<SocialMediaShare>() {
			@Override
			public SocialMediaShare mapRow(ResultSet rs, int rownumber) throws SQLException {
				SocialMediaShare socialMediaShare = new SocialMediaShare();
				socialMediaShare.setService(rs.getString("service_code"));
				socialMediaShare.setShares(rs.getString("social_count"));
				return socialMediaShare;
			}
		}, new Object[] { articleId });

		return lblValue;
	}

	@Override
	public List<Article> getArticleDetailForOpenUrl(String doi) {
		List<Article> articleList;
		String[] commaSeperatedDoi = doi.split(",");
		StringBuilder sb = new StringBuilder("SELECT a.article_doi, a.print_publish_date, CONCAT('/',j.setting_value,'/',a.article_url) AS articleAccessUrl ");
		sb.append("FROM article a, ref_article_status ref, journal_settings j WHERE a.article_status_id = ref.article_status_id AND ");
		sb.append("j.journal_id = a.journal_id AND ref.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("AND j.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' AND a.article_doi IN (:commaSeperatedDoi)");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("commaSeperatedDoi", Arrays.asList(commaSeperatedDoi));
		articleList = namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleDoi(rs.getString("article_doi"));
				article.setPubDate(rs.getString("print_publish_date"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				return article;
			}
		});
		if (!CollectionUtils.isEmpty(articleList)) {
			return articleList;
		}
		return null;
	}

	@Override
	public Advertisement getAdvertisement(Long journalId) {
		List<Advertisement> advertisementData;
		StringBuilder sb = new StringBuilder("SELECT header_adword_content, footer_adword_content, mpu_adword_content, crawler_content, job_widget  FROM adword WHERE journal_id = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		advertisementData = getJDBC().query(sb.toString(), new RowMapper<Advertisement>() {
			@Override
			public Advertisement mapRow(ResultSet rs, int rownumber) throws SQLException {
				Advertisement advertisement = new Advertisement();
				advertisement.setAdwordHeaderContent(rs.getString("header_adword_content"));
				advertisement.setAdwordFooterContent(rs.getString("footer_adword_content"));
				advertisement.setAdwordMpuContent(rs.getString("mpu_adword_content"));
				advertisement.setCrawlerContent(rs.getString("crawler_content"));
				advertisement.setJobWidget(rs.getString("job_widget"));
				return advertisement;
			}
		}, new Object[] { journalId });

		if (advertisementData != null && !advertisementData.isEmpty()) {
			return advertisementData.get(0);
		}
		return null;
	}

	@Override
	public List<String> getAllVolumeDetailByJournalId(Long journalId, String volumeNo) {
		StringBuilder sb = new StringBuilder("SELECT v.volume_no FROM volume v, article art, journal j, ref_article_status ras ");
		sb.append("WHERE art.volume_id = v.volume_id AND j.journal_id = v.journal_id AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("AND (j.journal_id = ? OR j.changed_journal_id = ?) AND v.volume_no != ? ");
		sb.append("AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY v.volume_no HAVING count(art.article_id) > 0");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), journalId, journalId, volumeNo);
	}

	@Override
	public List<LabelValue> getVolumeYearMap(String journalIds) {
		List<LabelValue> labelValueList = null;
		String[] commaSeperatedJournalIds = journalIds.split(",");
		StringBuilder sb = new StringBuilder("SELECT group_concat(DISTINCT date_format(i.publish_date, '%Y') SEPARATOR '-') AS mergedYear, v.volume_no ");
		sb.append("FROM volume v JOIN journal j ON j.journal_id = v.journal_id JOIN issue i ON i.volume_id = v.volume_id ");
		sb.append("WHERE v.journal_id IN (:jId) AND v.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY v.volume_no ORDER BY v.volume_no DESC ");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("jId", Arrays.asList(commaSeperatedJournalIds));
		labelValueList = namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("volume_no"));
				labelValue.setValue(rs.getString("mergedYear"));
				return labelValue;
			}
		});
		if (!CollectionUtils.isEmpty(labelValueList)) {
			return labelValueList;
		}
		return labelValueList;
	}

	@Override
	public List<Article> getPurchasedArticleData(String customerOrderNo) {
		StringBuilder sb = new StringBuilder("SELECT a.title , a.article_doi, ");
		sb.append("CONCAT('/',js.setting_value,'/',a.article_url) AS articleAccessUrl ");
		sb.append("FROM article a, journal_settings js, user_article_purchase uap, customer_order co ");
		sb.append("WHERE js.journal_id = a.journal_id AND js.setting_name = 'jCodeAlias' AND a.article_id = uap.article_id AND ");
		sb.append("uap.order_id = co.order_id AND co.order_number = ?");
		return getJDBC().query(sb.toString(), new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setTitle(rs.getString("title"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setArticleAccessUrl(appStaticUrl + rs.getString("articleAccessUrl"));
				return article;
			}
		}, new Object[] { customerOrderNo });
	}

	@Override
	public String getArticleUrlForQuickLink(Long journalId, String volume, String issue, int page) {

		StringBuilder sb = new StringBuilder("SELECT CONCAT('/',j.setting_value,'/',a.article_url) AS articleAccessUrl ");
		sb.append("FROM article a, journal_settings j, volume v, issue i, ref_article_status ras ");
		sb.append("WHERE a.journal_id = j.journal_id AND a.volume_id = v.volume_id AND a.issue_id = i.issue_id AND a.article_status_id = ras.article_status_id ");
		sb.append("AND j.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' AND j.journal_id = ? AND v.volume_no = ? AND i.number = ? ");
		sb.append("AND a.first_page = ? AND a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("ORDER BY a.created_date DESC LIMIT 1");

		List<String> articleUrls = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), journalId, volume, issue, page);

		if (articleUrls != null && !articleUrls.isEmpty()) {
			return articleUrls.get(0);
		}

		return null;
	}

	@Override
	public List<LabelValue> getNextPreviousIssueList(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT CONCAT('/toc/',j.journal_code, '/',v.volume_no, '/' ,i.number) AS toc, ");
		sb.append("(SELECT COUNT(1) FROM article a, ref_article_status rat WHERE a.article_status_id = rat.article_status_id AND rat.article_status_name IN (" + getPublishStatusByEnvironment() + ") AND a.issue_id = i.issue_id) AS countArt ");
		sb.append("FROM issue i INNER JOIN(volume v, journal j) ON (i.volume_id = v.volume_id AND i.journal_id = j.journal_id) ");
		sb.append("WHERE (j.journal_id = ? OR j.changed_journal_id = ?) ORDER BY publish_date DESC ");
		List<LabelValue> lblValue = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("toc"));
				labelValue.setValue(rs.getString("countArt"));
				return labelValue;
			}
		}, new Object[] { journalId, journalId });

		if (lblValue != null && !lblValue.isEmpty()) {
			return lblValue;
		}
		return null;
	}

	@Override
	public List<Article> getAopArticles(Long journalId, int startPage, int total) {
		StringBuilder sb = new StringBuilder("SELECT a.article_id, a.article_doi, a.abstract, a.title, a.aop_date, a.online_publish_date, CONCAT('/',j.setting_value,'/',a.article_url) AS articleAccessUrl, rat.access_type, ratt.article_type, a.first_page, a.last_page, a.article_file_name, a.article_folder_name, ");
		sb.append("(Select GROUP_CONCAT(TRIM(au.first_name),' ',TRIM(CONCAT_WS(' ',au.middle_name,au.last_name)) SEPARATOR '~~~') AS author FROM author au, map_article_author maa WHERE maa.article_id = a.article_id AND maa.author_id = au.author_id) AS author ");
		sb.append("FROM article a, journal_settings j, ref_article_status ras, ref_access_type rat, ref_article_type ratt WHERE j.journal_id = a.journal_id AND j.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' AND a.journal_id = ? ");
		sb.append("AND ras.article_status_id = a.article_status_id AND a.volume_id IS NULL AND a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("AND rat.access_type_id = a.access_type_id AND ratt.article_type_id = a.article_type_id ORDER BY online_publish_date DESC ");

		if ("yes".equals(getPublishStatusByEnvironment())) {
			sb.append(", article_id DESC ");
		}

		/*if (total == 0) {
			sb.append("LIMIT 4");
		} else {
			sb.append("LIMIT " + (startPage) + "," + total);
		}*/

		List<Article> lblValue = getJDBC().query(sb.toString(), new RowMapper<Article>() {
			@Override
			public Article mapRow(ResultSet rs, int rownumber) throws SQLException {
				Article article = new Article();
				article.setArticleId(rs.getLong("article_id"));
				article.setArticleDoi(rs.getString("article_doi"));
				article.setTitle(rs.getString("title"));
				article.setAopDate(rs.getString("aop_date"));
				article.setOnlinePubDate(rs.getString("online_publish_date"));
				article.setArticleAccessUrl(rs.getString("articleAccessUrl"));
				article.setAbstractData(rs.getString("abstract"));
				article.setArticleAccessType(rs.getString("access_type"));
				article.setArticleType(rs.getString("article_type"));
				article.setFirstPage(rs.getString("first_page"));
				article.setLastPage(rs.getString("last_page"));
				article.setFileNamePrefix(rs.getString("article_file_name"));
				article.setFolderName(rs.getString("article_folder_name"));
				if (StringUtils.isNotEmpty(rs.getString("author"))) {
					article.setAuthors(rs.getString("author").split("~~~"));
				}
				return article;
			}
		}, new Object[] { journalId });

		if (lblValue != null && !lblValue.isEmpty()) {
			return lblValue;
		}
		return null;
	}

	@Override
	public String getTileImagePath(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT CONCAT(hf.image_path, hf.image_name) AS imagePath FROM highlighted_figure hf WHERE hf.highlighted_status = '1' AND hf.article_id = ?");

		List<String> img = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), articleId);

		if (img != null && !img.isEmpty()) {
			return img.get(0);
		}

		return "";
	}

	@Override
	public int getAopArticlesCount(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(1) FROM article a, journal j, ref_article_status ras WHERE j.journal_id = a.journal_id AND a.journal_id = ? ");
		sb.append("AND ras.article_status_id = a.article_status_id AND volume_id IS NULL AND a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalId);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public LabelValue getArticleIdVersion(String value, String type) {

		Object[] objectArray;

		StringBuilder sb = new StringBuilder("SELECT mav.article_version_id, mav.version_code FROM article art, map_article_version mav WHERE mav.article_version_id = art.article_id ");

		if ("url".equals(type)) {
			sb.append("AND art.article_url = ?");
			objectArray = new Object[] { value };
		} else {
			sb.append("AND art.article_doi = ? AND mav.version_code = ?");
			objectArray = new Object[] { value, "final" };
		}

		List<LabelValue> lblValue = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("article_version_id"));
				labelValue.setValue(rs.getString("version_code"));
				return labelValue;
			}
		}, objectArray);

		if (lblValue != null && !lblValue.isEmpty()) {
			return lblValue.get(0);
		}
		return null;
	}

	@Override
	public String getOnlinePubDateByArticleId(Long articleId) {
		StringBuilder sb = new StringBuilder("SELECT a.online_publish_date, a.print_publish_date FROM article a WHERE a.article_id = ?");
		List<LabelValue> lblValue = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("online_publish_date"));
				labelValue.setValue(rs.getString("print_publish_date"));
				return labelValue;
			}
		}, articleId);

		if (lblValue != null && !lblValue.isEmpty()) {
			LabelValue abc = lblValue.get(0);

			if (StringUtils.isNotEmpty(abc.getLabel()) && !"0000-00-00".equals(abc.getLabel())) {
				return abc.getLabel();
			} else {
				return abc.getValue();
			}

		}

		return null;
	}

	@Override
	public String getVORArticleUrl(String url) {
		StringBuilder sb = new StringBuilder("SELECT a.article_url FROM article a WHERE a.article_id IN ");
		sb.append("(SELECT mav.article_id FROM map_article_version mav, article art WHERE art.article_id = mav.article_version_id AND mav.version_code = '" + Constants.ARTICLE_VERSION_PRINT + "' AND art.article_url = ?)");
		List<String> lblValue = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), url);

		if (lblValue != null && !lblValue.isEmpty()) {
			return lblValue.get(0);
		}

		return null;
	}

	@Override
	public List<String> getVolumeYears(String journalCode) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT v.year FROM volume v, journal j, article art, ref_article_status ras ");
		sb.append("WHERE v.journal_id = j.journal_id AND art.volume_id = v.volume_id AND ras.article_status_id = art.article_status_id AND ");
		sb.append("ras.article_status_name  IN (" + getPublishStatusByEnvironment() + ") AND art.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.journal_code = ? ORDER BY v.year DESC");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), journalCode);
	}

	@Override
	public List<PublisherDTO> getPublisherLocationMap(String publisherCode, String journalCode) {
		
		StringBuilder sb = new StringBuilder("SELECT DISTINCT pl.office_type, pl.location_name, pl.publisher_description, pl.email, pl.city, pl.address, pl.contact_no, pl.fax, ");
		sb.append("pl.pin_code, pl.state, pl.website FROM publisher_location pl, publisher p, journal jr WHERE p.publisher_id = pl.publisher_id AND p.publisher_code = jr.publisher_code ");
		if(StringUtils.isNotBlank(journalCode) && (journalCode.trim().equals("JDRAS") || journalCode.trim().equals("JRAS") )) {
			sb.append("AND p.publisher_code = ? AND pl.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND jr.journal_code = '"+journalCode+"' AND pl.office_type in ('Editorial Office(CCRAS)', 'Printer Office') ");	
		}else {
			sb.append("AND p.publisher_code = ? AND pl.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND pl.office_type not in ('Editorial Office(CCRAS)', 'Printer Office') ");
	
		}
		
		List<PublisherDTO> publisherDTOList = getJDBC().query(sb.toString(), new RowMapper<PublisherDTO>() {
			@Override
			public PublisherDTO mapRow(ResultSet rs, int rownumber) throws SQLException {
				PublisherDTO publisherDTO = new PublisherDTO();
				if((journalCode.equals("JOJS")) && (rs.getString("office_type").equals("Journals Office"))) {
					publisherDTO.setPublisherOfficeType("Publisher Office");
				}else {
				publisherDTO.setPublisherOfficeType(rs.getString("office_type"));
				}
				publisherDTO.setPublisherLocationName(rs.getString("location_name"));
				publisherDTO.setPublisherDescription(rs.getString("publisher_description"));
				publisherDTO.setPublisherEmail(rs.getString("email"));
				publisherDTO.setPublisherCity(rs.getString("city"));
				publisherDTO.setPublisherAddress(rs.getString("address"));
				publisherDTO.setPublisherContact(rs.getString("contact_no"));
				publisherDTO.setPublisherFaxno(rs.getString("fax"));
				publisherDTO.setPublisherPincode(rs.getString("pin_code"));
				publisherDTO.setPublisherState(rs.getString("state"));
				publisherDTO.setPublisherWebsite(rs.getString("website"));
				return publisherDTO;
			}
		}, publisherCode);

		if (publisherDTOList != null && !publisherDTOList.isEmpty()) {
			return publisherDTOList;
		}
		return null;
	}

	@Override
	public long saveTrackOrder(JournalOrder journalOrder, String trackType) {

		if ("RIGHTS".equals(trackType)) {
			StringBuilder sb = new StringBuilder("INSERT INTO rights_track (name, email, year, journal_id, issue, article_title, author_name, purpose, phone_no, address_1, address_2, remarks, track_type) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)");
			/*	return getJDBC().update(sb.toString(), new Object[] { 
			 * journalOrder.getName(), journalOrder.getEmail(), journalOrder.getVolume(), journalOrder.getIssue(),
			 *  journalOrder.getArticleTitle(), journalOrder.getAuthorName(), journalOrder.getPurpose(), journalOrder.getPhoneNumber(),
						journalOrder.getAddress1(), journalOrder.getAddress2(), journalOrder.getRemarks(), journalOrder.getTrackType() }); */
			final PreparedStatementCreator psc = new PreparedStatementCreator() {
				@Override
				public PreparedStatement createPreparedStatement(final Connection connection) throws SQLException {
					final PreparedStatement ps = connection.prepareStatement(sb.toString(), Statement.RETURN_GENERATED_KEYS);
					ps.setString(1, journalOrder.getName());
					ps.setString(2, journalOrder.getEmail());
					ps.setString(3, journalOrder.getVolume());
					ps.setLong(4, journalOrder.getJournalOrderId());
					ps.setString(5, journalOrder.getIssue());
					ps.setString(6, journalOrder.getArticleTitle());
					ps.setString(7, journalOrder.getAuthorName());
					ps.setString(8, journalOrder.getPurpose());
					ps.setString(9, journalOrder.getPhoneNumber());
					ps.setString(10, journalOrder.getAddress1());
					ps.setString(11, journalOrder.getAddress2());
					ps.setString(12, journalOrder.getRemarks());
					ps.setString(13, journalOrder.getTrackType());
					return ps;
				}
			};

			// The newly generated key will be saved in this object
			final KeyHolder holder = new GeneratedKeyHolder();

			getJDBC().update(psc, holder);

			final long newNameId = holder.getKey().longValue();
			return newNameId;

		} else {
			StringBuilder sb = new StringBuilder("INSERT INTO rights_track (name, email, year, journal_id,  issue, no_of_copies, phone_no, address_1, address_2, remarks, track_type) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
			/*	return getJDBC().update(sb.toString(), new Object[] 
			 * { journalOrder.getName(), journalOrder.getEmail(), journalOrder.getVolume(), journalOrder.getIssue(), 
			 * journalOrder.getNoOfCopies(), journalOrder.getPhoneNumber(), journalOrder.getAddress1(), journalOrder.getAddress2(),
						journalOrder.getRemarks(), journalOrder.getTrackType() });*/
			final PreparedStatementCreator psc = new PreparedStatementCreator() {
				@Override
				public PreparedStatement createPreparedStatement(final Connection connection) throws SQLException {
					final PreparedStatement ps = connection.prepareStatement(sb.toString(), Statement.RETURN_GENERATED_KEYS);
					ps.setString(1, journalOrder.getName());
					ps.setString(2, journalOrder.getEmail());
					ps.setString(3, journalOrder.getVolume());
					ps.setLong(4, journalOrder.getJournalOrderId());
					ps.setString(5, journalOrder.getIssue());
					ps.setString(6, journalOrder.getNoOfCopies());
					ps.setString(7, journalOrder.getPhoneNumber());
					ps.setString(8, journalOrder.getAddress1());
					ps.setString(9, journalOrder.getAddress2());
					ps.setString(10, journalOrder.getRemarks());
					ps.setString(11, journalOrder.getTrackType());
					return ps;
				}
			};

			// The newly generated key will be saved in this object
			final KeyHolder holder = new GeneratedKeyHolder();

			getJDBC().update(psc, holder);

			final long newNameId = holder.getKey().longValue();
			return newNameId;

		}

	}

	@Override
	public int saveFreeTrial(FreeTrialDTO freeTrialDTO) {
		StringBuilder sb = new StringBuilder("INSERT INTO free_trial (name, job_title, institution, street_number, street_name, town, state, postal_code, country, telephone, ");
		sb.append("fax, email, ins_website, inst_type, inst_total, ip_address, admin_name, admin_telephone, admin_email, comments) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
		return getJDBC().update(sb.toString(),
				new Object[] { freeTrialDTO.getName(), freeTrialDTO.getJobTitle(), freeTrialDTO.getInstitution(), freeTrialDTO.getStreetNumber(), freeTrialDTO.getStreetName(), freeTrialDTO.getTown(), freeTrialDTO.getState(), freeTrialDTO.getPostalCode(), freeTrialDTO.getCountry(),
						freeTrialDTO.getTelephone(), freeTrialDTO.getFax(), freeTrialDTO.getEmailId(), freeTrialDTO.getInstitutionWebsite(), freeTrialDTO.getInstituteType(), freeTrialDTO.getInstituteTotalStudent(), freeTrialDTO.getIpAddress(), freeTrialDTO.getAdminName(),
						freeTrialDTO.getTelephone(), freeTrialDTO.getAdminEmail(), freeTrialDTO.getComments() });
	}

	@Override
	public int saveContactUsTrack(ContactUs contactUs) {
		StringBuilder sb = new StringBuilder("INSERT INTO contactus_track(publisher_id, name, email, contact, company, message, contactus_type) VALUES (?,?,?,?,?,?,?)");
		return getJDBC().update(sb.toString(), new Object[] { contactUs.getPublisherId(), contactUs.getName(), contactUs.getEmail(), contactUs.getPhoneNumber(), contactUs.getCompany(), contactUs.getMessage(), contactUs.getContactUsType() });
	}

	@Override
	public List<Book> getMARCRecordsbySpeciality(String[] selectedValues) {
		StringBuilder sb = new StringBuilder(" SELECT j.journal_id as id ,j.e_issn as isbn,j.journal_title as title,j.doi as doi,j.pub_type as type FROM journal j ");
		sb.append(" JOIN map_journal_taxonomy mt ON j.journal_id= mt.journal_id ");
		sb.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id ");
		sb.append(" JOIN taxonomy pt ON  mt.parent_taxonomy_id = pt.taxonomy_id ");
		sb.append(" where t.subject_name IN (:subjctName) AND j.publisher_id='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" UNION ");
		sb.append(" SELECT b.book_id as id,b.isbn as isbn,b.book_title as title,b.doi as doi,b.content_type as type FROM book b ");
		sb.append(" JOIN map_book_taxonomy mt  ON b.book_id =  mt.book_id ");
		sb.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id ");
		sb.append(" JOIN taxonomy pt ON  mt.parent_taxonomy_id = pt.taxonomy_id ");
		sb.append(" where t.subject_name IN (:subjctName) AND b.publisher_id='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND b.publish_status='" + Constants.ARTIFACT_STATUS_LIVE + "' AND b.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		Object[] arr = new Object[] { selectedValues, selectedValues };

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("subjctName", Arrays.asList(selectedValues));
		List<Book> marcRecordsbySpecialityList = namedParameterJdbcTemplate.query(sb.toString(), parameters, new RowMapper<Book>() {
			@Override
			public Book mapRow(ResultSet rs, int rownumber) throws SQLException {
				Book books = new Book();
				books.setBookId(rs.getLong("id"));
				books.setIsbn(rs.getString("isbn"));
				books.setBookTitle(rs.getString("title"));
				books.setDoi(rs.getString("doi"));
				books.setContentType(rs.getString("type"));
				return books;
			}
		});

		if (CollectionUtils.isNotEmpty(marcRecordsbySpecialityList)) {
			return marcRecordsbySpecialityList;
		}
		return null;
	}

	@Override
	public String getUserSpeciality(Long userId) {
		StringBuilder sb = new StringBuilder("SELECT s.speciality_name FROM speciality s, map_user_speciality mus ");
		sb.append(" WHERE mus.speciality_id = s.speciality_id AND mus.user_id = ?");
		List<String> specialities = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), userId);

		if (CollectionUtils.isNotEmpty(specialities)) {
			return specialities.get(0);
		}
		return null;
	}
	/**
	 * Get Subscribe Content Latest Volume behalf of Joutrnal Id
	 */
	@Override
	public Issue getSubscribeContentLatestVolumeIssue(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT CAST(vol.volume_no AS SIGNED) AS volume_no,art.article_doi, vol.year, iss.number, iss.issue_id, iss.month, iss.issue_title, COUNT(art.article_id) ");
		sb.append("FROM volume vol, issue iss, article art, ref_article_status ras ");
		sb.append("WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id AND art.journal_id = ? AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("GROUP BY vol.volume_no, iss.number, vol.year,art.article_doi, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no DESC, volume_no DESC LIMIT 1");
		List<Issue> issueList = getJDBC().query(sb.toString(), new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issue = new Issue();
				issue.setVolumeNumber(rs.getString("volume_no"));
				issue.setYear(rs.getString("year"));
				issue.setNumber(rs.getString("number"));
				issue.setIssueId(rs.getLong("issue_id"));
				issue.setDoi(rs.getString("article_doi"));
				/*if (rs.getDate("publish_date") != null) {
					issue.setPublishDate(rs.getObject("publish_date", LocalDate.class));
				}*/
				issue.setMonth(rs.getString("month"));
				issue.setTitle(rs.getString("issue_title"));
				return issue;
			}
		}, journalId);
		if (issueList != null && !issueList.isEmpty()) {
			return issueList.get(0);
		}
		return null;
	}
	
	// get Latest Volume Issue Id for Base Url And journal Code
	@Override
	public Issue getLatestIssue(Journal journal) {
		Journal journals=null;
		StringBuilder sb1 = new StringBuilder(" SELECT j.journal_id, j.journal_code from journal j  where j.journal_url like  binary '%"+journal.getJournalUrl()+"%' ");

		List<Journal> journalDetails = getJDBC().query(sb1.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journal = new Journal();
				journal.setJournalId(rs.getLong("journal_id"));
				journal.setJournalCode(rs.getString("journal_code"));
				return journal;
			}
		});
		if (journalDetails != null && !journalDetails.isEmpty()) {
			journals= journalDetails.get(0);
		}
	
		StringBuilder sb = new StringBuilder("SELECT CAST(vol.volume_no AS SIGNED) AS volume_no, vol.year, iss.number, iss.issue_id, iss.month, iss.issue_title, COUNT(art.article_id), ");
		sb.append(
				"(CASE iss.month WHEN 'January' THEN 1 WHEN 'February' THEN 2 WHEN 'March' THEN 3 WHEN 'April' THEN 4 WHEN 'May' THEN 5 WHEN 'June' THEN 6 WHEN 'July' THEN 7 WHEN 'August' THEN 8 WHEN 'September' THEN 9 WHEN 'October' THEN 10 WHEN 'November' THEN 11 WHEN 'December' THEN 12 END) AS iss_month ");
		sb.append("FROM volume vol, issue iss, article art, ref_article_status ras,journal j ");
		sb.append("WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id AND art.journal_id = ? AND j.Journal_url like  binary '%"+journal.getJournalUrl()+"%'  AND j.journal_code = ? AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN (" + getPublishStatusByEnvironment() + ") ");
		sb.append("GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no DESC, iss_month DESC LIMIT 1");
		List<Issue> issueList = getJDBC().query(sb.toString(), new RowMapper<Issue>() {
			@Override
			public Issue mapRow(ResultSet rs, int rownumber) throws SQLException {
				Issue issue = new Issue();
				issue.setVolumeNumber(rs.getString("volume_no"));
				issue.setYear(rs.getString("year"));
				issue.setNumber(rs.getString("number"));
				issue.setIssueId(rs.getLong("issue_id"));
				issue.setMonth(rs.getString("month"));
				issue.setTitle(rs.getString("issue_title"));
				return issue;
			}
		}, journals.getJournalId(),journals.getJournalCode());
		if (issueList != null && !issueList.isEmpty()) {
			return issueList.get(0);
		}
		return null;
	}
	
	@Override
	public String getArticleDoiByArticleId(long articleId){
		StringBuilder sb = new StringBuilder("SELECT art.article_doi from article art where art.article_id= ? ");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<String>(String.class), articleId);
	}
	
	@Override
	public  boolean insertrefrrerDetails(ReferrerDetails referrerDetails) {
		ReferrerDetails ref= null;
		try {
			StringBuilder insertQuery = new StringBuilder();
			insertQuery.append("INSERT INTO referrer_map ").append("(ref_key,ref_value,baseUrl,journalCode,display_status)").append("values(?,?,?,?,?)");

			Object[] arguments = new Object[] { referrerDetails.getRefKey(),referrerDetails.getRefValue(),referrerDetails.getBaseUrl(),referrerDetails.getCode(),referrerDetails.getDisplayStatus()};

			int x  = getJDBC().update(insertQuery.toString(), arguments);
			if (x > 0) {
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			return false;
		}
	}
	
	@Override
	public ReferrerDetails getReferrerDetails(String key) {
			StringBuilder sb = new StringBuilder("select rm.ref_value , rm.baseUrl , rm.journalCode ,access_site , rm.display_status from referrer_map rm where rm.ref_key= ? ");
			List<ReferrerDetails> referrerDetails = getJDBC().query(sb.toString(), new Object[] { key }, new RowMapper<ReferrerDetails>() {
				@Override
				public ReferrerDetails mapRow(ResultSet rs, int rownumber) throws SQLException {
					ReferrerDetails referrerDetails = new ReferrerDetails();
					//referrerDetails.setRefKey(rs.getString("ref_key"));
					referrerDetails.setRefValue(rs.getString("ref_value"));
					referrerDetails.setBaseUrl(rs.getString("baseUrl"));
					referrerDetails.setCode(rs.getString("journalCode"));
					referrerDetails.setAccessSiteName(rs.getString("access_site"));
					referrerDetails.setDisplayStatus(rs.getString("display_status"));					
					return referrerDetails;
				}
			});


			if (CollectionUtils.isNotEmpty(referrerDetails)) {
				return referrerDetails.get(0);
			}

			return null;
		}
}
