package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Contributor;
import com.mps.common.model.Editor;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.dao.mapper.ChangedJournalMapper;
import com.mps.journal.dao.mapper.JournalBasicMapper;
import com.mps.journal.dao.mapper.JournalIssueMapper;
import com.mps.journal.dao.mapper.JournalListMapper;
import com.mps.journal.dao.mapper.JournalSettingsMapper;
import com.mps.journal.dao.mapper.PublicationListMapper;
import com.mps.journal.model.InvoiceDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalSetting;
import com.mps.journal.model.JournalStats;
import com.mps.journal.model.PlaceOrder;
import com.mps.journal.model.TopArtifactSearchResult;

@Repository("journalDao")
public class JournalDaoImpl extends GenericDaoImpl<Journal, Long> implements JournalDao, RowMapper<Journal> {

	private static final Logger log = LogManager.getLogger(JournalDaoImpl.class);

	public JournalDaoImpl() {
		super(Journal.class);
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
	public Journal mapRow(ResultSet rs, int arg1) throws SQLException {
		Journal journal = new Journal();
		journal.setJournalId(rs.getLong("journal_id"));
		journal.setJournalCode(rs.getString("journal_code"));
		journal.setJournalDOI(rs.getString("doi"));
		journal.setJournalTitle(rs.getString("journal_title"));
		journal.setJournalUrl(rs.getString("journal_url"));
		journal.setPublisherId(rs.getLong("publisher_id"));
		journal.setPublisherCode(rs.getString("publisher_code"));
		journal.setPublisherName(rs.getString("publisher_name"));
		journal.setJournalSubject(rs.getString("taxonomy_id"));
		journal.setJournalSubjectName(rs.getString("subject_name"));
		journal.setIssn(rs.getString("print_issn"));
		journal.setEissn(rs.getString("e_issn"));
		journal.setJournalLogo(rs.getString("journal_logo"));
		journal.setLicense(rs.getString("license_type"));
		journal.setLicenseLogo(rs.getString("license_logo"));
		journal.setLicenseURL(rs.getString("license_type_url"));
		journal.setNoOfIssues(rs.getString("no_of_issues"));
		journal.setAccessType(rs.getString("access_type"));
		journal.setSocietyTitle(rs.getString("society"));
		journal.setFeatured(rs.getString("featured"));
		journal.setEditorInChiefList(rs.getString("editors"));
		journal.setDescription(rs.getString("description"));
		journal.setRating(rs.getString("rating"));
		journal.setPopupTimer(rs.getInt("popup_slide_time"));
		journal.setJournal_short_name(rs.getString("journal_short_name"));
		
		return journal;
	}

	@Override
	public long getJournalCount() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(j.journal_id) AS no_of_journals FROM journal j WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class));
	}

	@Override
	public List<Journal> getAllPublications(String... pubType) {
		StringBuilder queryString = new StringBuilder("SELECT jour.journal_id, jour.journal_code,jour.doi, jour.journal_title, jour.featured,jour.journal_short_name, jour.rating,jour.popup_slide_time, js.setting_value AS description, jour.journal_url, ");
		queryString.append("jour.publisher_id, jour.publisher_code, pub.publisher_name, jour.print_issn, jour.e_issn, jour.journal_logo, ");
		queryString.append("(Select GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
		queryString.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		queryString.append("WHERE mjet.journal_id = jour.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors, ");
		queryString.append("GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject_name, ");
		queryString.append("(Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = jour.journal_id) AS society, ");
		queryString.append("refer.license_type,refer.license_logo,refer.license_type_url,jour.no_of_issues, rat.access_type FROM journal jour ");
		queryString.append("INNER JOIN (publisher pub, ref_access_type rat) ON (pub.publisher_id = jour.publisher_id AND rat.access_type_id = jour.access_type_id) ");
		queryString.append("LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
		queryString.append("LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id ");
		queryString.append("LEFT JOIN ref_license_type refer ON jour.license_type_id = refer.license_type_id ");
		queryString.append("LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		queryString.append("WHERE jour.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		queryString.append("AND jour.pub_type = ? ");
		queryString.append("GROUP BY jour.journal_id, jour.journal_title, js.setting_value ORDER BY jour.journal_title");

		String pubTypeParam = Constants.PUB_TYPE_JOURNAL;
		if (pubType.length > 0) {
			pubTypeParam = Constants.PUB_TYPE_PROCEEDING;
		}

		return getJDBC().query(queryString.toString(), this, pubTypeParam);
	}

	@Override
	public List<Journal> getRecentJournalByPubCode(String publisherCode, Integer count, boolean featured, String catagoryName,SessionTrackingObject sto, String... pubType) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		
		StringBuilder queryString = new StringBuilder(" SELECT distinct jrn.journal_id,jrn.created_date, jrn.journal_title, jrn.journal_code, jrn.publisher_id, jrn.publisher_code, jrn.journal_logo, jrn.featured, jrn.rating, js.setting_value AS description, jrn.journal_url, ");
		queryString.append("( SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ',') AS editors ");
		queryString.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		queryString.append(" WHERE mjet.journal_id = jrn.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		if (catagoryName.isEmpty()) {
			queryString.append(" FROM journal jrn ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryString.append("  JOIN map_offer_journal moj ON (jrn.journal_id = moj.journal_id)  ");
				queryString.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id )  ");
				queryString.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
				queryString.append(" JOIN ref_access_type rat ON jrn.access_type_id = rat.access_type_id ");
				
			}
			queryString.append(" LEFT JOIN journal_settings js ON js.journal_id = jrn.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
			queryString.append(" WHERE jrn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			queryString.append(" AND jrn.publisher_code = ? ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryString.append(" AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE ");
				queryString.append(" WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END");
				queryString.append("  AND mus.site_id ='"+ sto.getInstitutes().get(0).getInstituteId()+"' ");
			}
			queryString.append(" AND jrn.pub_type = ? ");
		} else {
			queryString.append(" FROM journal jrn ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryString.append("  JOIN map_offer_journal moj ON (jrn.journal_id = moj.journal_id)  ");
				queryString.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id )  ");
				queryString.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
				queryString.append(" JOIN ref_access_type rat ON jrn.access_type_id = rat.access_type_id ");
			}
			queryString.append(" LEFT JOIN journal_settings js ON js.journal_id = jrn.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "'");
			queryString.append(" WHERE jrn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			queryString.append("AND jrn.publisher_code = ? ");
			if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryString.append(" AND DATEDIFF(mus.license_start_date, CURRENT_DATE()) <= 0 AND CASE ");
				queryString.append(" WHEN mus.license_end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.license_end_date,CURRENT_DATE()) >= 0 END");
				queryString.append("  AND mus.site_id ='"+ sto.getInstitutes().get(0).getInstituteId()+"' ");
			}	
			queryString.append("AND jrn.pub_type = ? ");
		}
		if (featured) {
			queryString.append(" AND jrn.featured = 'Y' ");
		}
		else {
			queryString.append(" AND jrn.featured = 'N' ");
		}

		if (!catagoryName.isEmpty()) {
			queryString.append(" AND EXISTS (SELECT 1 FROM map_journal_taxonomy mtx2, taxonomy tx2 WHERE mtx2.journal_id = jrn.journal_id AND tx2.taxonomy_id = mtx2.parent_taxonomy_id AND tx2.subject_name = ?) ");
		}

		queryString.append(" ORDER BY jrn.created_date DESC ");
		if (count != null && count.intValue() != 0) {
			queryString.append(" LIMIT " + count);
		}

		String pubTypeParam = Constants.PUB_TYPE_JOURNAL;

		if (pubType.length > 0) {
			pubTypeParam = Constants.PUB_TYPE_PROCEEDING;
		}
		Object[] arr = new Object[] { publisherCode, pubTypeParam };
		if (!catagoryName.isEmpty()) {
			arr = new Object[] { publisherCode, pubTypeParam, catagoryName };
		}
		return getJDBC().query(queryString.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journalDetail = new Journal();
				journalDetail.setJournalId(rs.getLong("journal_id"));
				journalDetail.setJournalTitle(rs.getString("journal_title"));
				journalDetail.setJournalCode(rs.getString("journal_code"));
				journalDetail.setPublisherId(rs.getLong("publisher_id"));
				journalDetail.setPublisherCode(rs.getString("publisher_code"));
				journalDetail.setJournalLogo(rs.getString("journal_logo"));
				journalDetail.setFeatured(rs.getString("featured"));
				journalDetail.setEditorInChiefList(rs.getString("editors"));
				journalDetail.setDescription(rs.getString("description"));
				journalDetail.setJournalUrl(rs.getString("journal_url"));
				journalDetail.setRating(rs.getString("rating"));
				
				return journalDetail;
			}
		}, arr);
	}

	@Override
	public String getJournalSettingValues(String settingName, Long jid) {
		StringBuilder sb = new StringBuilder("SELECT setting_value FROM journal_settings WHERE setting_name = ? AND journal_id = ?");
		List<String> journalSettingValue = getJDBC().query(sb.toString(), new Object[] { settingName, jid }, new SingleColumnRowMapper<String>(String.class));
		return journalSettingValue.get(0);
	}

	@Override
	public List<Journal> getJournalDetailsByTitle() {
		StringBuilder sb = new StringBuilder("SELECT jrnl.journal_title, jrnl.journal_id, jrnl.journal_code, jrnl.publisher_code, jrnl.rating, jrnl.publisher_id, 'N' AS featured ");
		sb.append(" FROM journal jrnl WHERE jrnl.changed_journal_id = " + Constants.CHANGED_JOURNAL_ID);
		sb.append(" AND jrnl.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND jrnl.show_on_ui = '" + Constants.SHOW_ON_UI_JOURNAL + "' ORDER BY jrnl.journal_title");
		return getJDBC().query(sb.toString(), new JournalBasicMapper());
	}

	@Override
	@Transactional
	public List<Journal> getJournalInfoByJournalId(String journalIds) {
		StringBuilder sb = new StringBuilder("SELECT jour.journal_id, jour.journal_code, jour.publisher_id,jour.publisher_code,jour.journal_short_name, jour.print_issn, jour.e_issn, jour.journal_title, jour.rating,jour.popup_slide_time, ");
		sb.append("vol.volume_no, iss.issue_id, iss.issue_title, iss.description, iss.number FROM journal jour ");
		sb.append("INNER JOIN volume vol ON (jour.journal_id = vol.journal_id AND jour.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "') ");
		sb.append("LEFT JOIN issue iss ON (iss.journal_id=jour.journal_id AND vol.volume_id=iss.volume_id AND iss.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "') ");
		sb.append("WHERE jour.journal_id IN(?) ORDER BY  jour.journal_code");
		return getJDBC().query(sb.toString(), new JournalIssueMapper(), journalIds);
	}

	@Override
	public List<JournalSetting> getJournalSettings(Long jid) {
		StringBuilder sb = new StringBuilder("SELECT journal_id,setting_name,setting_value FROM journal_settings WHERE journal_id = ?");
		return getJDBC().query(sb.toString(), new JournalSettingsMapper(), jid);
	}
	
	@Override
	public String getDisclimerValue(Long jid) {
		StringBuilder sb = new StringBuilder("SELECT setting_value from journal_settings where setting_name='disclaimer' and journal_id= ?");
		List<String> disclimerValue =getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), jid);
		 String disclimer = null;
		if(!disclimerValue.isEmpty()) {
	       disclimer = disclimerValue.get(0);			
	    }
		return disclimer;
	}

	@Override
	public String getJournalCodeByArtId(String doi) {
		StringBuilder sb = new StringBuilder("SELECT jrn.journal_code FROM journal jrn, article art WHERE art.article_doi = ? AND art.journal_id = jrn.journal_id AND jrn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<String> jCode = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), doi);
		if (!CollectionUtils.isEmpty(jCode)) {
			return jCode.get(0);
		}
		return null;
	}

	@Override
	public LabelValue getJournalCodeAliasArticleUrlByDoi(String articleDoi) {
		List<LabelValue> lblValue;
		StringBuilder sb = new StringBuilder("SELECT js.setting_value AS jCodeAlias , a.article_url FROM article a, journal_settings js WHERE js.journal_id = a.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' AND a.article_doi = ? AND a.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY volume_id DESC");
		lblValue = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("jCodeAlias"));
				labelValue.setValue(rs.getString("article_url"));
				return labelValue;
			}
		}, articleDoi);

		if (lblValue != null && !lblValue.isEmpty()) {
			return lblValue.get(0);
		}
		return null;
	}

	@Override
	public Journal getJournalDetailInfoByCode(String jCode, String... pubType) {
		StringBuilder queryString = new StringBuilder();
		// SELECT columns
		queryString.append("SELECT jour.journal_id, jour.journal_code, jour.doi, jour.journal_title, ");
		queryString.append("jour.rating, jour.featured, js.setting_value AS description, jour.journal_url, ");
		queryString.append("jour.publisher_id, jour.publisher_code, jour.popup_slide_time, jour.journal_short_name, ");
		queryString.append("pub.publisher_name, jour.print_issn, jour.e_issn, jour.journal_logo, ");
		queryString.append("ed.editors, ");
		queryString.append("GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, ");
		queryString.append("GROUP_CONCAT(tx.subject_name SEPARATOR ', ') AS subject_name, ");
		queryString.append("soc.society, ");
		queryString.append("refer.license_type, refer.license_logo, refer.license_type_url, ");
		queryString.append("jour.no_of_issues, rat.access_type ");
		// Main table
		queryString.append("FROM journal jour ");
		// Explicit JOINs (replaces non-standard comma syntax)
		queryString.append("INNER JOIN publisher pub ON pub.publisher_id = jour.publisher_id ");
		queryString.append("INNER JOIN ref_access_type rat ON rat.access_type_id = jour.access_type_id ");
		// Taxonomy JOINs
		queryString.append("LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
		queryString.append("LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id ");
		// License JOIN
		queryString.append("LEFT JOIN ref_license_type refer ON refer.license_type_id = jour.license_type_id ");
		// Settings JOIN
		queryString.append("LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id ");
		queryString.append("AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		// Pre-aggregated editors subquery (replaces correlated subquery — runs once)
		queryString.append("LEFT JOIN ( ");
		queryString.append("    SELECT mjet.journal_id, ");
		queryString.append("    GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name, TRIM(CONCAT_WS(' ', e.middle_name, e.last_name)))) ");
		queryString.append("    ORDER BY mje.seq_no SEPARATOR ',') AS editors ");
		queryString.append("    FROM map_journal_editor_type mjet ");
		queryString.append("    INNER JOIN map_journal_editor mje ON mje.journal_editor_type_id = mjet.journal_editor_type_id ");
		queryString.append("    INNER JOIN editor e ON e.editor_id = mje.editor_id ");
		queryString.append("    INNER JOIN ref_editor_type ret ON ret.editor_type_id = mjet.editor_type_id ");
		queryString.append("    WHERE ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "' ");
		queryString.append("    GROUP BY mjet.journal_id ");
		queryString.append(") ed ON ed.journal_id = jour.journal_id ");
		// Pre-aggregated society subquery (replaces correlated subquery — runs once)
		queryString.append("LEFT JOIN ( ");
		queryString.append("    SELECT mjs.journal_id, ");
		queryString.append("    GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society ");
		queryString.append("    FROM map_journal_society mjs ");
		queryString.append("    INNER JOIN society st ON st.society_id = mjs.society_id ");
		queryString.append("    GROUP BY mjs.journal_id ");
		queryString.append(") soc ON soc.journal_id = jour.journal_id ");
		// WHERE filters
		queryString.append("WHERE jour.journal_code = ? ");
		queryString.append("AND jour.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		queryString.append("AND jour.pub_type = ? ");
		// journal_title and setting_value are functionally dependent on journal_id
		queryString.append("GROUP BY jour.journal_id ");
		queryString.append("ORDER BY jour.journal_title ");

		String pubTypeParam = Constants.PUB_TYPE_JOURNAL;
		if (pubType.length > 0) {
			pubTypeParam = Constants.PUB_TYPE_PROCEEDING;
		}

		List<Journal> journalList = getJDBC().query(queryString.toString(), this, jCode, pubTypeParam);

		if (journalList != null && !journalList.isEmpty()) {
			return journalList.get(0);
		}

		return null;
	}

//	JAYP-338
	public Journal getLens_url(String jCode) {
		StringBuilder sb = new StringBuilder("SELECT * FROM journal WHERE journal_code=?");
		List<Journal> journalLenseUrl = getJDBC().query(sb.toString(), new JournalBasicMapper(), jCode);
		System.out.println("Lense_URL_DATA----->" + journalLenseUrl.toString());
		return journalLenseUrl.get(0);

	}

	@Override
	public List<Journal> getJournalIdCode() {
		StringBuilder sb = new StringBuilder("SELECT publisher_id, publisher_code, journal_id, journal_title, journal_code, featured  FROM journal WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new JournalBasicMapper());
	}

	@Override
	public Journal getJournalDataForRssFeeds(String jCode) {
		StringBuilder sb = new StringBuilder("SELECT publisher_id, publisher_code, j.journal_id, j.journal_code, j.journal_title, j.featured FROM journal j ");
		sb.append("WHERE journal_code = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<Journal> journalIdAndOverview = getJDBC().query(sb.toString(), new JournalBasicMapper(), jCode);

		return journalIdAndOverview.get(0);
	}

	@Override
	public List<Long> getChangedJournalId(Long jId) {
		List<Long> changedJournalIdList;
		StringBuilder sb = new StringBuilder("SELECT changed_journal_id FROM journal WHERE journal_id = ?");
		changedJournalIdList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), jId);
		if (!CollectionUtils.isEmpty(changedJournalIdList)) {
			return changedJournalIdList;
		}
		return changedJournalIdList;
	}

	@Override
	public LabelValue getJournalIdList(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT GROUP_CONCAT(journal_id) AS ids, GROUP_CONCAT(CONCAT('\"',journal_code,'\"') SEPARATOR ' ') AS codes FROM journal WHERE journal_id = ? OR changed_journal_id = ?");
		List<LabelValue> journalList = getJDBC().query(sb.toString(), new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("ids"));
				labelValue.setValue(rs.getString("codes"));
				return labelValue;
			}
		}, journalId, journalId);
		if (journalList != null && !journalList.isEmpty()) {
			return journalList.get(0);
		}
		return null;
	}

	@Override
	public LabelValue getChangedJournalIdByTitle(String jCode) {
		StringBuilder sb = new StringBuilder("SELECT jrn.changed_journal_id, jrn.journal_id FROM journal jrn");
		sb.append(" WHERE jrn.journal_code = ? ");
		sb.append(" AND jrn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<LabelValue> journalList = getJDBC().query(sb.toString(), new ChangedJournalMapper(), jCode);

		if (journalList != null && !journalList.isEmpty()) {
			return journalList.get(0);
		}

		return null;
	}

	@Override
	public LabelValue getChangedJournalIdByCode(String jCode) {
		StringBuilder sb = new StringBuilder("SELECT jrn.changed_journal_id, jrn.journal_id FROM journal jrn");
		sb.append(" WHERE jrn.journal_code = ? ");
		sb.append(" AND jrn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<LabelValue> journalList = getJDBC().query(sb.toString(), new ChangedJournalMapper(), jCode);

		if (journalList != null && !journalList.isEmpty()) {
			return journalList.get(0);
		}

		return null;
	}

	@Override
	public List<String> getRelatedJournalTitles(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT j.journal_title FROM journal jrn ");
		sb.append(" WHERE jrn.journal_id = ? OR jrn.changed_journal_id = ? ");

		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), journalId, journalId);
	}

	@Override
	public String getParentJournalCode(String journalCode) {
		StringBuilder sb = new StringBuilder("SELECT journal_code FROM journal ");
		sb.append("WHERE journal_id IN (SELECT changed_journal_id FROM journal WHERE journal_code = ?)");

		List<String> journalCodeList = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), journalCode);
		if (journalCodeList != null && !journalCodeList.isEmpty()) {
			return journalCodeList.get(0);
		}
		return journalCode;
	}

	@Override
	public Journal getJournalCodeByIssn(String issn) {
		StringBuilder queryString = new StringBuilder("SELECT j.journal_id, j.journal_code, js.setting_value AS jCodeAlias FROM journal j, journal_settings js ");
		queryString.append("WHERE j.journal_id = js.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' AND (print_issn = ? OR e_issn = ?)");
		List<Journal> lblVal = getJDBC().query(queryString.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal labelValue = new Journal();
				labelValue.setJournalId(rs.getLong("journal_id"));
				labelValue.setJournalCode(rs.getString("journal_code"));
				labelValue.setJournalCodeAlias(rs.getString("jCodeAlias"));
				return labelValue;
			}
		}, issn, issn);

		if (lblVal != null && !lblVal.isEmpty()) {
			return lblVal.get(0);
		}
		return null;
	}

	@Override
	public Journal getJournalDetailsByJournalTitle(String jTitle) {
		StringBuilder queryString = new StringBuilder("SELECT j.journal_id, j.journal_code, js.setting_value AS jCodeAlias FROM journal j, journal_settings js, journal_settings js1 ");
		queryString.append("WHERE j.journal_id = js.journal_id AND j.journal_id = js1.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_JCODEALIAS + "' AND js1.setting_value = ?");
		List<Journal> lblVal = getJDBC().query(queryString.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal labelValue = new Journal();
				labelValue.setJournalId(rs.getLong("journal_id"));
				labelValue.setJournalCode(rs.getString("journal_code"));
				labelValue.setJournalCodeAlias(rs.getString("jCodeAlias"));
				return labelValue;
			}
		}, jTitle);

		if (lblVal != null && !lblVal.isEmpty()) {
			return lblVal.get(0);
		}
		return null;
	}

	@Override
	public List<Journal> getJournalByCollection(Long collectionId, String[] pubType) {
		StringBuilder sb = new StringBuilder("SELECT j.journal_id, j.journal_code, j.journal_title, j.publisher_id, j.featured, j.journal_logo, p.publisher_code ");
		sb.append("FROM map_collection_content mcc ");
		sb.append("JOIN journal j ON (mcc.artifact_id = j.journal_id AND mcc.artifact_type = ?) ");
		sb.append("JOIN publisher p ON p.publisher_id = j.publisher_id ");
		sb.append("WHERE mcc.artifact_collection_id = ? ");

		String pubTypeParam = Constants.PUB_TYPE_JOURNAL;
		if (pubType.length > 0) {
			pubTypeParam = Constants.PUB_TYPE_PROCEEDING;
		}

		return getJDBC().query(sb.toString(), new JournalBasicMapper(), pubTypeParam, collectionId);
	}

	@Override
	public List<Journal> getJournalListByCategory(String category, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType, SessionTrackingObject sto ) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if(sortType ==null ||sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
			sortType ="asc";
		}
		StringBuilder sb = new StringBuilder("SELECT distinct j.journal_code, j.journal_title, j.journal_logo, j.print_issn, j.rating, j.updated_date, js.setting_value as description, js1.setting_value as readership, j.publisher_code, ");
		sb.append(" j.journal_url, (Select GROUP_CONCAT(tx.subject_name SEPARATOR ', ') AS subject FROM taxonomy tx, map_journal_taxonomy mjt WHERE tx.taxonomy_id = mjt.taxonomy_id AND mjt.journal_id = j.journal_id) AS subjects, ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		sb.append(" WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append(" FROM journal j LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
			sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			
		}
		
		sb.append(" LEFT JOIN (journal_settings js1) ON (js1.journal_id = j.journal_id AND js1.setting_name = '" + Constants.SETTING_NAME_READERSHIP + "') ");

		sb.append(" WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) |customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
			sb.append(" AND DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
			sb.append("  AND  mus.site_id ="+ sto.getInstitutes().get(0).getInstituteId() +"  AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		
		Object[] arr = null;
		if (!"all".equalsIgnoreCase(category)) {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx, taxonomy tx1 WHERE (mjt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) AND (mjt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
				arr = new Object[] { category, childCategory };
			} else {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				arr = new Object[] { category };
			}
		} else {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				arr = new Object[] { childCategory };
			}
		}

		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("j.journal_title " +sortType);
		} else {
			sb.append("editors " +sortType);
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
			sb.append("," +"updated_date"+ " " +"DESC");	
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), new JournalListMapper(), arr);
	}

	@Override
	public int getJournalListByCategoryCount(String category, String childCategory,SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT count(*) from (SELECT  distinct j.journal_code, j.journal_title, j.journal_logo, j.print_issn, js.setting_value as description, js1.setting_value as readership, j.publisher_code, ");
		sb.append(" j.journal_url, (Select GROUP_CONCAT(tx.subject_name SEPARATOR ', ') AS subject FROM taxonomy tx, map_journal_taxonomy mjt WHERE tx.taxonomy_id = mjt.taxonomy_id AND mjt.journal_id = j.journal_id) AS subjects, ");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name, e.last_name))) AS editors ");
		sb.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		sb.append(" WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append(" FROM journal j LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString())||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
			sb.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
			sb.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
			sb.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			
		}
		sb.append(" LEFT JOIN (journal_settings js1) ON (js1.journal_id = j.journal_id AND js1.setting_name = '" + Constants.SETTING_NAME_READERSHIP + "') ");
		sb.append(" WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" AND DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mus.end_date IS NULL THEN 1=1 ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END ");
			sb.append("  AND mus.site_id ="+ sto.getInstitutes().get(0).getInstituteId() +"  AND mus.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		Object[] arr = null;
		if (!"all".equalsIgnoreCase(category)) {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx, taxonomy tx1 WHERE (mjt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) AND (mjt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
				arr = new Object[] { category, childCategory };
			} else {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				arr = new Object[] { category };
			}
		} else {
			if (!"all".equalsIgnoreCase(childCategory)) {
				sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
				arr = new Object[] { childCategory };
			}
		}
		sb.append(" ) src ");

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arr);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}

	@Override
	public List<Journal> getJournalListBySpeciality(String category, int startCount, int total) {
		StringBuilder sb = new StringBuilder("SELECT j.journal_code, j.journal_title, j.journal_logo, js.setting_value as description, j.publisher_code, j.rating, ");
		sb.append("j.journal_url, (SELECT CONCAT(vol.volume_no, '~~~',iss.number, '~~~', iss.issue_title ,  '~~~', vol.year) AS current_issue ");
		sb.append("FROM volume vol, issue iss, article art, ref_article_status ras WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id ");
		sb.append("AND ras.article_status_id = art.article_status_id AND ras.article_status_name IN ('" + Constants.ARTIFACT_STATUS_LIVE + "') AND art.journal_id = j.journal_id ");
		sb.append("GROUP BY vol.year, iss.number, current_issue HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, CAST(iss.number as UNSIGNED) DESC LIMIT 1) AS current_issue, ");
		sb.append("(SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
		sb.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		sb.append("WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append("FROM journal j LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append("WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (!"all".equals(category)) {
			sb.append("AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
			sb.append("ORDER BY j.journal_title ");
			sb.append("LIMIT " + (startCount) + "," + total);
			return getJDBC().query(sb.toString(), new PublicationListMapper(), category);
		} else {
			sb.append("ORDER BY j.journal_title ");
			sb.append("LIMIT " + (startCount) + "," + total);
			return getJDBC().query(sb.toString(), new PublicationListMapper());
		}
	}

	@Override
	public int getJournalListBySpecialityCount(String category) {
		StringBuilder sb = new StringBuilder("SELECT ");
		if (!"all".equals(category)) {
			sb.append("COUNT(DISTINCT j.journal_id) AS no_of_journals FROM journal j, map_journal_taxonomy mat, taxonomy tx WHERE ");
			sb.append("j.journal_id = mat.journal_id AND mat.taxonomy_id = tx.taxonomy_id AND tx.subject_name = ? AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), category);
		} else {
			sb.append("COUNT(DISTINCT j.journal_id) AS no_of_journals FROM journal j WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
		}
	}

	@Override
	public JournalStats getAllJournalStats() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(DISTINCT(author_id)) AS author_count, COUNT(DISTINCT(a.article_id)) AS article_count, SUM(a.pages) AS total_pages, ");
		sb.append("(SELECT COUNT(DISTINCT(j.journal_id)) FROM journal j LEFT JOIN article a ON (a.journal_id = j.journal_id AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'))  AS journal_count ");
		sb.append("FROM article a JOIN ref_article_status ras ON ((ras.article_status_id = a.article_status_id AND ras.article_status_name = '" + Constants.ARTIFACT_STATUS_LIVE + "')) ");
		sb.append("LEFT JOIN map_article_author maa ON (maa.article_id = a.article_id) WHERE a.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		List<JournalStats> journalStatsList = getJDBC().query(sb.toString(), new RowMapper<JournalStats>() {
			@Override
			public JournalStats mapRow(ResultSet rs, int rownumber) throws SQLException {
				JournalStats journalStats = new JournalStats();
				journalStats.setJournalCount(rs.getInt("journal_count"));
				journalStats.setArticleCount(rs.getInt("article_count"));
				journalStats.setAuthorCount(rs.getInt("author_count"));
				journalStats.setPagesCount(rs.getInt("total_pages"));
				return journalStats;
			}
		});

		if (journalStatsList != null && !journalStatsList.isEmpty()) {
			return journalStatsList.get(0);
		}
		return null;
	}

	@Override
	public List<JournalSetting> getJournalMetricsSettings(Long jid) {
		StringBuilder sb = new StringBuilder("SELECT journal_id,setting_name,setting_value FROM journal_metrics_settings WHERE journal_id = ?");
		return getJDBC().query(sb.toString(), new JournalSettingsMapper(), jid);
	}

	@Override
	public LabelValue createInvoiceNo(InvoiceDTO invoice) {

		StringBuilder sb = new StringBuilder("INSERT INTO proforma_invoice_no(invoice_no, name, address, category_id, country) ");
		sb.append("SELECT CONCAT('JP', DATE_FORMAT(CURDATE(), '%Y%m%d'), ((CASE WHEN MAX(invoice_id) IS NULL THEN 1 ELSE (MAX(invoice_id) + 1) END ))), ?, ?, ?, ? FROM proforma_invoice_no");
		getJDBC().update(sb.toString(), invoice.getName(), invoice.getAddress(), invoice.getCategoryId(), invoice.getCountry());

		String selectQuery = "SELECT invoice_id, invoice_no FROM proforma_invoice_no ORDER BY invoice_id DESC LIMIT 1";
		List<LabelValue> invoiceNoList = getJDBC().query(selectQuery, new RowMapper<LabelValue>() {
			@Override
			public LabelValue mapRow(ResultSet rs, int rownumber) throws SQLException {
				LabelValue labelValue = new LabelValue();
				labelValue.setLabel(rs.getString("invoice_id"));
				labelValue.setValue(rs.getString("invoice_no"));
				return labelValue;
			}
		});

		if (invoiceNoList != null && !invoiceNoList.isEmpty()) {
			return invoiceNoList.get(0);
		}

		return null;
	}

	public Long getInvoiceNo(String no) {
		StringBuilder sb = new StringBuilder("SELECT invoice_id FROM proforma_invoice_no where invoice_no = ?");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), no);
	}

	@Override
	public void saveProformaInvoice(InvoiceDTO invoice) {
		Long invId = getInvoiceNo(invoice.getInvoiceNo());
		StringBuilder sb = new StringBuilder("INSERT INTO proforma_invoice(journal_id, year, issue, quantity, proforma_invoice_id) VALUES (?,?,?,?,?)");
		getJDBC().update(sb.toString(), invoice.getJournalId(), invoice.getYear(), invoice.getIssue(), invoice.getQuantity(), invId);
	}

	@Override
	public List<Journal> getJournalDetailsByJournalCodes(String commaSeparatedJournalCodes) {
		String[] journalCode = commaSeparatedJournalCodes.split(",");
		StringBuilder queryString = new StringBuilder("SELECT jour.journal_id, jour.journal_code,jour.doi, jour.journal_title, jour.featured,jour.journal_short_name, jour.rating, js.setting_value AS description, jour.journal_url, ");
		queryString.append("jour.publisher_id, jour.publisher_code, pub.publisher_name, ");
		queryString.append("jour.print_issn, jour.e_issn, jour.journal_logo,jour.popup_slide_time, ");
		queryString.append("(SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ',') AS editors ");
		queryString.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		queryString.append("WHERE mjet.journal_id = jour.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors, ");
		queryString.append("GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject_name, ");
		queryString.append("(Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = jour.journal_id) AS society, ");
		queryString.append("refer.license_type,refer.license_logo,refer.license_type_url,jour.no_of_issues, rat.access_type FROM journal jour ");
		queryString.append("INNER JOIN (publisher pub, ref_access_type rat) ON (pub.publisher_id = jour.publisher_id AND rat.access_type_id = jour.access_type_id) ");
		queryString.append("LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
		queryString.append("LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id ");
		queryString.append("LEFT JOIN ref_license_type refer ON jour.license_type_id = refer.license_type_id ");
		queryString.append("LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		queryString.append("WHERE jour.journal_code in (:jCode) AND jour.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		queryString.append("GROUP BY jour.journal_id, journal_title, js.setting_value ORDER BY journal_title");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("jCode", Arrays.asList(journalCode));
		return namedParameterJdbcTemplate.query(queryString.toString(), parameters, this);

	}

	@Override
	public List<Journal> getRecentJournalByPubCodeCIPLA(String publisherCode, String specialtyGroup, Integer count, String categoryName, boolean featured) {
		StringBuilder queryString = new StringBuilder("SELECT jrn.journal_id, jrn.journal_title, jrn.journal_code, jrn.publisher_id, jrn.publisher_code, jrn.journal_logo, jrn.featured, jrn.rating, js.setting_value AS description, jrn.journal_url, ");
		queryString.append("(SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ', ') AS editors ");
		queryString.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		queryString.append(" WHERE mjet.journal_id = jrn.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		if (categoryName.isEmpty()) {
			queryString.append(" FROM journal jrn ");
		}else {
			queryString.append(", (SELECT DISTINCT tx.subject_name AS taxonomy FROM map_journal_taxonomy mtx, taxonomy tx WHERE mtx.journal_id = jrn.journal_id AND tx.taxonomy_id = mtx.parent_taxonomy_id) AS taxonomy ");
			queryString.append(" FROM journal jrn ");
		}
		
		queryString.append(" LEFT JOIN journal_settings js ON (js.journal_id = jrn.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')");
		queryString.append(" LEFT JOIN speciality_content sc ON (jrn.journal_id = sc.generic_id AND sc.content_type = '" + Constants.INFO_TYPE_JOURNAL + "') ");
		queryString.append(" JOIN speciality s ON sc.speciality_id = s.speciality_id ");
		queryString.append(" WHERE jrn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		queryString.append(" AND jrn.publisher_code = ? ");
		queryString.append(" AND s.speciality_name = ? ");
		queryString.append(" AND jrn.pub_type = '" + Constants.PUB_TYPE_JOURNAL + "'");

		if (featured) {
			queryString.append("AND jrn.featured = 'Y' ");
		}
		else {
		queryString.append(" AND jrn.featured='N' ");
		}
		if (!categoryName.isEmpty()) {
			queryString.append(" HAVING taxonomy = ? ");
		}
		queryString.append("ORDER BY jrn.created_date DESC ");
		if (count != null && count.intValue() != 0) {
			queryString.append(" LIMIT " + count);
		}
		Object[] arr = new Object[] { publisherCode,specialtyGroup };
		if (!categoryName.isEmpty()) {
			arr = new Object[] { publisherCode,specialtyGroup, categoryName };
		}
		return getJDBC().query(queryString.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journalDetail = new Journal();
				journalDetail.setJournalId(rs.getLong("journal_id"));
				journalDetail.setJournalTitle(rs.getString("journal_title"));
				journalDetail.setJournalCode(rs.getString("journal_code"));
				journalDetail.setPublisherId(rs.getLong("publisher_id"));
				journalDetail.setPublisherCode(rs.getString("publisher_code"));
				journalDetail.setJournalLogo(rs.getString("journal_logo"));
				journalDetail.setFeatured(rs.getString("featured"));
				journalDetail.setEditorInChiefList(rs.getString("editors"));
				journalDetail.setDescription(rs.getString("description"));
				journalDetail.setJournalUrl(rs.getString("journal_url"));
				journalDetail.setRating(rs.getString("rating"));
				return journalDetail;
			}
		},arr);
	}

	@Override
	public List<Journal> getCiplaJournalListByCategory(String category, int startCount, int itemPerPage, String sortByColumn, String childCategory, String sortType) {
//	 	SCHOLARSTOR-1350 	
		if(sortType ==null ||sortType.equals("") || sortType.equalsIgnoreCase("undefined")) {
			sortType ="asc";
		}

		StringBuilder sb = new StringBuilder(" SELECT DISTINCT j.journal_code, j.journal_title, j.journal_logo, j.print_issn, j.rating, js.setting_value as description, js1.setting_value as readership, j.publisher_code, ");
		sb.append(" j.journal_url, (Select GROUP_CONCAT(tx.subject_name SEPARATOR ', ') AS subject FROM taxonomy tx, map_journal_taxonomy mjt WHERE tx.taxonomy_id = mjt.taxonomy_id AND mjt.journal_id = j.journal_id) AS subjects,");
		sb.append(" (SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name))))) AS editors  FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		sb.append(" WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors ");
		sb.append(" FROM journal j LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "') ");
		sb.append(" LEFT JOIN (journal_settings js1) ON (js1.journal_id = j.journal_id AND js1.setting_name = '" + Constants.SETTING_NAME_READERSHIP + "') ");
		sb.append(" INNER JOIN speciality_content specon  ON specon.generic_id=j.journal_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  ");
		sb.append(" WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'   and  spec.speciality_name= ?  AND specon.content_type='" + Constants.ALERT_TYPE_JOURNAL + "' ");

		Object[] arr = new Object[] { category };
		if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx, taxonomy tx1 WHERE  (mjt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name = ? )) ");
			arr = new Object[] { category, childCategory };
		} /*else {
			sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
			arr = new Object[] { category,category };
			}*/
		sb.append(" ORDER BY ");
		if ("Title".equals(sortByColumn)) {
			sb.append("j.journal_title " +sortType);
		} else {
			sb.append("editors " +sortType);
		}

		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), new JournalListMapper(), arr);
	}

	@Override
	public int getCiplaJournalListByCategoryCount(String category, String childCategory) {
		StringBuilder sb = new StringBuilder("SELECT count(DISTINCT j.journal_code) FROM journal j LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "')  ");
		sb.append(" INNER JOIN speciality_content specon  ON specon.generic_id=j.journal_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  ");
		sb.append("  WHERE j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'   and  spec.speciality_name=? AND specon.content_type='" + Constants.ALERT_TYPE_JOURNAL + "' ");

		Object[] arr = new Object[] { category };

		if (!"all".equalsIgnoreCase(childCategory)) {
			sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx, taxonomy tx1 WHERE  (mjt.taxonomy_id = tx1.taxonomy_id AND tx1.subject_name =? ))  ");
			arr = new Object[] { category, childCategory };
		} /*else {
			sb.append(" AND j.journal_id IN (SELECT DISTINCT mjt.journal_id FROM map_journal_taxonomy mjt, taxonomy tx WHERE mjt.parent_taxonomy_id = tx.taxonomy_id AND tx.subject_name = ?) ");
			arr = new Object[] { category,category };
			}*/

		List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), arr);

		if (count != null && !count.isEmpty()) {
			return count.get(0);
		}
		return 0;
	}
	
	@Override
	public List<Journal> getCiplaJournalDetailsByJournalCodes(String commaSeparatedJournalCodes, String category) {
		String[] journalCode = commaSeparatedJournalCodes.split(",");
		StringBuilder queryString = new StringBuilder("SELECT jour.journal_id, jour.journal_code,jour.doi, jour.journal_title, jour.featured, js.setting_value AS description, jour.journal_url, ");
		queryString.append("jour.publisher_id, jour.publisher_code, jour.rating, pub.publisher_name, ");
		queryString.append("jour.print_issn, jour.e_issn, jour.journal_logo, ");
		queryString.append("(SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ',') AS editors ");
		queryString.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		queryString.append("WHERE mjet.journal_id = jour.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors, ");
		queryString.append("GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject_name, ");
		queryString.append("(Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = jour.journal_id) AS society, ");
		queryString.append("refer.license_type,refer.license_logo,refer.license_type_url,jour.no_of_issues, rat.access_type FROM journal jour ");
		queryString.append("INNER JOIN (publisher pub, ref_access_type rat) ON (pub.publisher_id = jour.publisher_id AND rat.access_type_id = jour.access_type_id) ");
		queryString.append(" INNER JOIN  speciality_content specon  ON specon.generic_id=jour.journal_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		queryString.append("LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
		queryString.append("LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id ");
		queryString.append("LEFT JOIN ref_license_type refer ON jour.license_type_id = refer.license_type_id ");
		queryString.append("LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		queryString.append("WHERE jour.journal_code in (:jCode) AND spec.speciality_name=:speciality AND jour.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		queryString.append("GROUP BY jour.journal_id, journal_title, js.setting_value ORDER BY journal_title");

		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("speciality", category);
		parameters.addValue("jCode", Arrays.asList(journalCode));
		return namedParameterJdbcTemplate.query(queryString.toString(), parameters, this);

	}

	@Override
	public Journal getCiplaJournalDetailInfoByCode(String jCode, String category, String... pubType) {
		StringBuilder queryString = new StringBuilder("SELECT jour.journal_id, jour.journal_code,jour.doi, jour.journal_title, jour.featured, jour.rating, js.setting_value AS description, jour.journal_url, ");
		queryString.append("jour.publisher_id, jour.publisher_code, pub.publisher_name, ");
		queryString.append("jour.print_issn, jour.e_issn, jour.journal_logo, ");
		queryString.append("(SELECT GROUP_CONCAT(TRIM(CONCAT_WS(' ', e.first_name,TRIM(CONCAT_WS(' ',e.middle_name,e.last_name)))) SEPARATOR ', ') AS editors ");
		queryString.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		queryString.append("WHERE mjet.journal_id = jour.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors, ");
		queryString.append("GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject_name, ");
		queryString.append("(Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = jour.journal_id) AS society, ");
		queryString.append("refer.license_type,refer.license_logo,refer.license_type_url,jour.no_of_issues, rat.access_type FROM journal jour ");
		queryString.append("INNER JOIN (publisher pub, ref_access_type rat) ON (pub.publisher_id = jour.publisher_id AND rat.access_type_id = jour.access_type_id) ");
		queryString.append("INNER JOIN  speciality_content specon  ON specon.generic_id=jour.journal_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		queryString.append("LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
		queryString.append("LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id ");
		queryString.append("LEFT JOIN ref_license_type refer ON jour.license_type_id = refer.license_type_id ");
		queryString.append("LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
		queryString.append("WHERE jour.journal_code = ? AND spec.speciality_name=? AND jour.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		queryString.append("AND jour.pub_type = ? ");
		queryString.append("GROUP BY jour.journal_id, journal_title, js.setting_value ORDER BY journal_title");

		String pubTypeParam = Constants.PUB_TYPE_JOURNAL;
		if (pubType.length > 0) {
			pubTypeParam = Constants.PUB_TYPE_PROCEEDING;
		}

		List<Journal> journalList = getJDBC().query(queryString.toString(), this, jCode, category, pubTypeParam);

		if (journalList != null && !journalList.isEmpty()) {
			return journalList.get(0);
		}

		return null;
	}

	@Override
	public Integer getCommonRatingDetails(Long artifactId, String artifactType) {
		StringBuilder sb = null;
		if (artifactType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb = new StringBuilder(" SELECT rating from book where book_id=? AND content_type=?");
		} else if (artifactType.equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
			sb = new StringBuilder(" select rating from journal where journal_id =? and pub_type=?");
		} else if (artifactType.equalsIgnoreCase(Constants.INFO_TYPE_VDOATLAS)) {
			artifactType = Constants.INFO_TYPE_VIDEOATLAS;
			sb = new StringBuilder(" SELECT rating from book where book_id=? AND content_type=?");
		} else if (artifactType.equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
			sb = new StringBuilder(" SELECT rating from book where book_id=? AND content_type=?");
		}
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), artifactId, artifactType);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public Integer getJournalRatingDetails(Long artifactId, String artifactType) {
		StringBuilder sb = new StringBuilder("select rating from journal where journal_id =? and pub_type=?");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), artifactId, artifactType);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public Integer getNewReleasesRatingDetails(Long artifactId, String artifactType) {
		StringBuilder sb = null;
		if (artifactType.equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			sb = new StringBuilder(" SELECT rating from book where book_id=? AND content_type=?");
		} else if (artifactType.equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
			sb = new StringBuilder(" select rating from journal where journal_id =? and pub_type=?");
		}
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), artifactId, artifactType);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public Integer getIssuePageNumber(Long issueId) {
		/*StringBuilder sb = new StringBuilder("SELECT SUM((last_page - first_page)+1) AS PageNumber from article where issue_id=?");*/
		StringBuilder sb = new StringBuilder("SELECT SUM(pages) AS PageNumber from article where issue_id=?");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), issueId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public long getBookIdFromChapterId(Long chapterId) {
		StringBuilder sb = new StringBuilder("SELECT book_id from chapter where chapter_id=?");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), chapterId);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}
	@Override
	public List<Journal> getMostViewedJournalDetails(String type, String jCode, List<String> prevTwelveMonths, SessionTrackingObject sto) {

		StringBuilder queryString = new StringBuilder();
		StringBuilder getJournalListQuery = new StringBuilder();
		/*if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
			Iterator<String> stringIterator = prevTwelveMonths.iterator();
			while (stringIterator.hasNext()) {
				queryString.append("select art.journal_id as page_id, pt.user_id from page_tracking_" + stringIterator.next() + " pt inner join article art on (art.article_id=pt.page_id) where pt.page_type='article'");
				queryString.append("union all select mvj.journal_id as page_id, pt.user_id from page_tracking_" + stringIterator.next() + " pt INNER JOIN map_video_journal mvj ON mvj.video_id=pt.page_id where page_type='video'");
				if (stringIterator.hasNext()) {
					queryString.append(" union all ");
				}
			}
		}
		getJournalListQuery.append("select jr.doi,id.page_id,count(id.page_id) as count from (");
		getJournalListQuery.append(queryString);
		getJournalListQuery.append(") as id inner join journal jr on jr.journal_id=id.page_id group by id.page_id");
		*/
		
		if(sto!=null && sto.getUser()!=null && (sto.getUser().getCustomerType()!=null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()) ))) {
			getJournalListQuery.append(" SELECT  DISTINCT j.journal_code,j.doi, mv.generic_id, mv.total_view from most_view mv INNER JOIN journal j ON (j.journal_id = mv.generic_id) ");
			getJournalListQuery.append(" INNER JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
			getJournalListQuery.append(" INNER JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) INNER JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id ");
			getJournalListQuery.append(" WHERE mv.content_type='Journal' and mus.site_id='"+ sto.getInstitutes().get(0).getInstituteId()+"' and j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			getJournalListQuery.append(" AND mus.display_status= '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND s.display_status= '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND rat.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' order by total_view desc ");
		}
  else  {
		getJournalListQuery.append("select j.journal_code, j.doi, mv.generic_id, mv.total_view from most_view mv, journal j where mv.generic_id=j.journal_id AND mv.content_type='"+Constants.INFO_TYPE_JOURNAL+"' order by total_view desc");
		}
		List<Journal> articleList = getJDBC().query(getJournalListQuery.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journalDetail = new Journal();
				journalDetail.setJournalId(rs.getLong("generic_id"));
				journalDetail.setJournalDOI(rs.getString("doi"));
				journalDetail.setCount(rs.getInt("total_view"));
				journalDetail.setJournalCode(rs.getString("journal_code"));   //SCHOLARSTOR-1781
				return journalDetail;
			}
		});

		if (articleList != null && !articleList.isEmpty()) {
			return articleList;
		}
		return null;

	}

	@Override
	public List<Journal> getJournalDetailsByDoiCodes(List<TopArtifactSearchResult> topCountMostVisitedArtifact, SessionTrackingObject sto) {
		List<String> articleId = new ArrayList<String>();
		if(sto!=null && sto.getUser()!=null && sto.getUser().getCustomerType()!=null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
	
			topCountMostVisitedArtifact.stream().forEach(id -> {
				if (StringUtils.isNotBlank(id.getJournalCode())) {
					articleId.add(id.getJournalCode());
				}
			});
			if (CollectionUtils.isNotEmpty(articleId)) {
				StringBuilder queryString = new StringBuilder("SELECT jour.journal_id, jour.journal_code,jour.doi, jour.journal_title, jour.featured,jour.journal_short_name, jour.rating, ");
				queryString.append(" js.setting_value AS description, jour.journal_url, jour.publisher_id, jour.publisher_code, pub.publisher_name, ");
				queryString.append(" jour.print_issn, jour.e_issn, jour.journal_logo,jour.popup_slide_time, (SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ',') AS editors ");
				queryString.append(" FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret WHERE mjet.journal_id = jour.journal_id ");
				queryString.append(" AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = 'Editor-in-Chief') AS editors, ");
				queryString.append(" GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject_name, ");
				queryString.append(" (Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society FROM society st, map_journal_society mjs ");
				queryString.append(" WHERE mjs.society_id = st.society_id AND mjs.journal_id = jour.journal_id) AS society, refer.license_type, refer.license_logo,refer.license_type_url,jour.no_of_issues, rat.access_type FROM journal jour ");
				queryString.append(" INNER JOIN (publisher pub, ref_access_type rat) ON (pub.publisher_id = jour.publisher_id AND rat.access_type_id = jour.access_type_id) LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
				queryString.append(" LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id LEFT JOIN ref_license_type refer ON jour.license_type_id = refer.license_type_id LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id AND js.setting_name = 'overview' ");
				queryString.append(" WHERE jour.journal_code in (:journal_code) AND jour.display_status='1' GROUP BY jour.journal_id, journal_title, js.setting_value ORDER BY journal_title ");
								
				NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
				MapSqlParameterSource parameters = new MapSqlParameterSource();
				parameters.addValue("journal_code", articleId);
				return namedParameterJdbcTemplate.query(queryString.toString(), parameters, this);
			}
		 }
		else {	
				topCountMostVisitedArtifact.stream().forEach(id -> {
				if (StringUtils.isNotBlank(id.getDoi())) {
					articleId.add(id.getDoi());
				}
		});
		if (CollectionUtils.isNotEmpty(articleId)) {
			StringBuilder queryString = new StringBuilder("SELECT jour.journal_id, jour.journal_code,jour.doi, jour.journal_title, jour.featured,jour.journal_short_name, jour.rating, js.setting_value AS description, jour.journal_url, ");
			queryString.append("jour.publisher_id, jour.publisher_code, pub.publisher_name, ");
			queryString.append("jour.print_issn, jour.e_issn, jour.journal_logo,jour.popup_slide_time, ");
			queryString.append("(SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ',') AS editors ");
			queryString.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
			queryString.append("WHERE mjet.journal_id = jour.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') AS editors, ");
			queryString.append("GROUP_CONCAT(tx.taxonomy_id SEPARATOR ',') AS taxonomy_id, GROUP_CONCAT(tx.subject_name SEPARATOR ',') AS subject_name, ");
			queryString.append("(Select GROUP_CONCAT(TRIM(st.society_title) SEPARATOR ', ') AS society FROM society st, map_journal_society mjs WHERE mjs.society_id = st.society_id AND mjs.journal_id = jour.journal_id) AS society, ");
			queryString.append("refer.license_type,refer.license_logo,refer.license_type_url,jour.no_of_issues, rat.access_type FROM journal jour ");
			queryString.append("INNER JOIN (publisher pub, ref_access_type rat) ON (pub.publisher_id = jour.publisher_id AND rat.access_type_id = jour.access_type_id) ");
			queryString.append("LEFT JOIN map_journal_taxonomy mjt ON mjt.journal_id = jour.journal_id ");
			queryString.append("LEFT JOIN taxonomy tx ON tx.taxonomy_id = mjt.taxonomy_id ");
			queryString.append("LEFT JOIN ref_license_type refer ON jour.license_type_id = refer.license_type_id ");
			queryString.append("LEFT JOIN journal_settings js ON js.journal_id = jour.journal_id AND js.setting_name = '" + Constants.SETTING_NAME_OVERVIEW + "' ");
			queryString.append("WHERE jour.doi in (:doi) AND jour.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			queryString.append("GROUP BY jour.journal_id, journal_title, js.setting_value ORDER BY journal_title");

			NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
			MapSqlParameterSource parameters = new MapSqlParameterSource();
			parameters.addValue("doi", articleId);
			return namedParameterJdbcTemplate.query(queryString.toString(), parameters, this);
		}}
		return null;
	}

	@Override
	public List<Journal> getMostViewedCiplaJournalDetails(String infoType, String jCode, List<String> prevTwelveMonths, String specialityGroup) {

		StringBuilder queryString = new StringBuilder();
		StringBuilder ciplaQueryString = new StringBuilder();
		
	/*	if (CollectionUtils.isNotEmpty(prevTwelveMonths)) {
			Iterator<String> stringIterator = prevTwelveMonths.iterator();
			while (stringIterator.hasNext()) {
				String month = stringIterator.next();
				queryString.append("select art.journal_id as page_id, pt.user_id from page_tracking_" + month + " pt inner join article art on (art.article_id=pt.page_id) where pt.page_type='article'");
				queryString.append(" union all select mvj.journal_id as page_id, pt.user_id from page_tracking_" + month + " pt INNER JOIN map_video_journal mvj ON mvj.video_id=pt.page_id where page_type='video'");
				if (stringIterator.hasNext()) {
					queryString.append(" union all ");
				}
			}
		} */
		if (!StringUtils.isEmpty(specialityGroup)) {
			ciplaQueryString.append("select id.doi,id.generic_id,id.total_view from (");
			ciplaQueryString.append(" select  j.doi, mv.generic_id, mv.total_view from most_view mv, journal j where mv.generic_id=j.journal_id AND mv.content_type='"+Constants.INFO_TYPE_JOURNAL+"'");
			ciplaQueryString.append(") as id inner join (speciality_content sc,speciality sp) on (sc.generic_id=id.generic_id and sp.speciality_id=sc.speciality_id ) where sc.content_type in ('"+Constants.INFO_TYPE_JOURNAL+"') and sp.speciality_name='"+specialityGroup+"' group by id.doi,id.generic_id,id.total_view");
		}
		List<Journal> journalList = getJDBC().query(ciplaQueryString.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journalDetail = new Journal();
				journalDetail.setJournalId(rs.getLong("generic_id"));
				journalDetail.setJournalDOI(rs.getString("doi"));
				journalDetail.setCount(rs.getInt("total_view"));
				return journalDetail;
			}
		});

		if (journalList != null && !journalList.isEmpty()) {
			return journalList;
		}
		return null;
	}

	@Override
	public List<String> getJournalDoiById(String doiCommaSeparated, String jCode) {
		StringBuilder sb = new StringBuilder("SELECT doi from journal where journal_id in (" + doiCommaSeparated + ")");
		if (!StringUtils.isEmpty(jCode)) {
			sb.append(" and journal_id=" + jCode);
		}
		List<String> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class));
		if (countData != null && !countData.isEmpty()) {
			return countData;
		}
		return null;
	}

	@Override
	public String getJournalDomainDetail(String jCode, String url, SessionTrackingObject sto) {
		String journalId = null;
		log.info("getJournalDomainDetail Check : ------->"+url);
		//SCHOLARSTOR-1142(Check Url with JCode) with sensitive
		StringBuilder sb  = new StringBuilder("SELECT journal_id FROM journal WHERE binary journal_code= ? and journal_url like binary '%"+url+"%' ");
		List<String> journalDetail = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), jCode);
		log.info("getJournalDomainDetail Mahi--> Check Query : ------->"+sb.toString());
		if (!CollectionUtils.isEmpty(journalDetail)) {
			journalId = journalDetail.get(0);
			log.info("getJournalDomainDetail Check  return Id : ------->"+journalId);
		}

		return journalId;
		}
		

	//get all editors list
	@Override
	public List<Editor> getEditorsList(String jCode) {
		StringBuilder sb = new StringBuilder();
		long journalId = getJDBC().queryForObject("select journal_id from journal where journal_code= ?",  new String[] { jCode}, long.class );
		
		sb.append("SELECT mje.journal_id, ed.first_name, ed.middle_name, ed.last_name, ed.email, ed.institute AS affs ");
		sb.append("FROM editor ed, map_journal_editor mje WHERE mje.editor_id = ed.editor_id AND mje.journal_id = ? order by mje.seq_no ");
		List<Editor> editorList = getJDBC().query(sb.toString(),new RowMapper<Editor>() {
			@Override
			public Editor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Editor editor = new Editor();
				editor.setJournalId(rs.getLong("journal_id"));
				editor.setFirstName(rs.getString("first_name"));
				editor.setMiddleName(rs.getString("middle_name"));
				editor.setLastName(rs.getString("last_name"));
				editor.setEmail(rs.getString("email"));
				editor.setInstituteListAffs(StringUtils.isNotBlank(rs.getString("affs")) ? Arrays.asList(rs.getString("affs").split("~~~")) : null);
				return editor;
			}
		}, journalId);
		return editorList;
	}

	@Override
	public List<Journal> getJournalDetailsForSubscription() {
		StringBuilder sb = new StringBuilder("SELECT distinct j.journal_id, journal_code, j.journal_title,(SELECT GROUP_CONCAT(CONCAT(e.first_name, ' ', e.last_name) SEPARATOR ',') AS editors ");
		sb.append("FROM map_journal_editor_type mjet, map_journal_editor mje, editor e, ref_editor_type ret ");
		sb.append("WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id ");
		sb.append("AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') as Editor,");
		sb.append("j.e_issn, j.print_issn,'12' as freq , '345' as instlistprice,j.journal_url ");
		sb.append(",s.speciality_name,( SELECT CAST(vol.volume_no AS SIGNED) AS volume_no ");
		sb.append("FROM volume vol, issue iss, article art ");
		sb.append("WHERE art.issue_id = iss.issue_id AND iss.volume_id = vol.volume_id AND art.journal_id = j.journal_id ");
		sb.append("GROUP BY vol.volume_no, iss.number, vol.year, iss.issue_id HAVING count(art.article_id) > 0 ORDER BY vol.year DESC, volume_no DESC, volume_no DESC LIMIT 1) as volume_no ");
		sb.append("from journal j , speciality_content sc , speciality s ,volume vol where sc.generic_id = j.journal_id  and s.speciality_id = sc.speciality_id AND j.journal_id = vol.journal_id and sc.content_type='Journal' ");
		sb.append("WHERE mjet.journal_id = j.journal_id AND mjet.journal_editor_type_id = mje.journal_editor_type_id AND mje.editor_id = e.editor_id ");
		sb.append("AND mjet.editor_type_id = ret.editor_type_id AND ret.editor_type = '" + Constants.EDITOR_IN_CHIEF + "') as Editor,j.e_issn, j.print_issn,'12' as freq, '2' as curentvolumn,'345' as instlistprice,j.journal_url ,s.speciality_name ,vol.volume_no");
		sb.append("from journal j , speciality_content sc , speciality s ,volume vol where sc.generic_id = j.journal_id  and s.speciality_id = sc.speciality_id and sc.content_type= '" + Constants.INFO_TYPE_JOURNAL + "' "); 

		List<Journal> journalList = getJDBC().query(sb.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {

				Journal journalDetail = new Journal();
				journalDetail.setJournalCode(rs.getString("journal_code"));
				journalDetail.setJournalTitle(rs.getString("journal_title"));
				journalDetail.setEditorInChiefList(rs.getString("Editor"));
				journalDetail.setEissn(rs.getString("e_issn"));
				journalDetail.setIssn(rs.getString("print_issn"));
				journalDetail.setJournalId(rs.getLong("freq"));
				journalDetail.setVolume(rs.getString("volume_no"));
				journalDetail.setInstListPrice(rs.getString("instlistprice"));
				journalDetail.setJournalUrl(rs.getString("journal_url"));
				journalDetail.setSpeciality(rs.getString("speciality_name"));

				return journalDetail;
			}
		});
		if (journalList != null && !journalList.isEmpty()) {
			return journalList;
		}
		return null;
	}
	/* Scholarstor-1109 */
	@Override
	public List<Journal> getJournalImagePopUp(Long journalId, String journalCode,String useAWSS3, String cloudfrontURL) {
		StringBuffer sb=new StringBuffer(" SELECT jrn.journal_id,jrn.journal_code,jm.journal_image, jm.url_link, jm.popup_text,jm.seq_no from journal jrn INNER JOIN journal_image jm ON ");
		sb.append(" jm.journal_id=jrn.journal_id  where jm.journal_id= ? AND jrn.journal_code= ? ");		
		return getJDBC().query(sb.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journalDTOs = new Journal();
				journalDTOs.setJournalId(rs.getLong("journal_id"));
				journalDTOs.setJournalCode(rs.getString("journal_code"));
				journalDTOs.setJournalLogo(rs.getString("journal_image"));
				journalDTOs.setJournalTitle(rs.getString("popup_text"));
				journalDTOs.setJournalId(rs.getLong("seq_no"));
				journalDTOs.setUrlLink(rs.getString("url_link"));
				
	
				return journalDTOs;
			}
		}, journalId,journalCode);
	}

	@Override
	public List<Journal> getJournalHomeImagePopUp(String useAWSS3, String cloudfrontURL) {
		StringBuffer sb = new StringBuffer(
			" SELECT jm.journal_image, jm.url_link, jm.popup_text, jm.seq_no " +
			" FROM journal_image jm " +
			" WHERE jm.journal_id IS NULL OR jm.journal_id = 0 " +
			" ORDER BY jm.seq_no ASC "
		);
		return getJDBC().query(sb.toString(), new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {
				Journal journalDTO = new Journal();
				journalDTO.setJournalLogo(rs.getString("journal_image"));
				journalDTO.setJournalTitle(rs.getString("popup_text"));
				journalDTO.setJournalId(rs.getLong("seq_no"));
				journalDTO.setUrlLink(rs.getString("url_link"));
				if (StringUtils.isNotBlank(journalDTO.getJournalLogo())) {
					StringBuilder imgUrl = new StringBuilder();
					if (StringUtils.isNotBlank(cloudfrontURL)) {
						imgUrl.append(cloudfrontURL);
					}
					imgUrl.append("/").append(journalDTO.getJournalLogo());
					journalDTO.setJournalLogo(imgUrl.toString());
				}
				return journalDTO;
			}
		});
	}

	/*End Scholarstor-1109 */
	//SCHOLARSTOR-1115
	/**
	 * 
	 * @param Article Doi 
	 * @param category
	 * @return
	 */
	@Override
	public Integer getArticleAccessCheck(String articleDoi, String category) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(art.article_id) from article art ");
		sb.append(" JOIN journal j ON (art.journal_id = j.journal_id) ");
		sb.append(" LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"+Constants.SETTING_NAME_OVERVIEW+"') "); 
		sb.append(" JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) ");
		sb.append(" JOIN subscription s ON (moj.subscription_id= s.subscription_id )");
		sb.append(" JOIN speciality_content sc  ON sc.generic_id=j.journal_id AND sc.content_type = '"+Constants.ALERT_TYPE_JOURNAL+"' ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		sb.append(" WHERE art.article_doi= ? ");
		
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), category, articleDoi);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public Integer getJournalAccessCheck(String jCode, String speciality) {
		StringBuilder sb = new StringBuilder();
		sb.append(" SELECT count(j.journal_code) from journal j ");
		sb.append(" LEFT JOIN journal_settings js1 ON (j.journal_id = js1.journal_id AND js1.setting_name ='"+Constants.SETTING_NAME_OVERVIEW+"') "); 
		sb.append(" JOIN map_offer_journal moj ON (moj.journal_id = j.journal_id ) ");
		sb.append(" JOIN subscription s ON (moj.subscription_id= s.subscription_id )");
		sb.append(" JOIN speciality_content sc  ON sc.generic_id=j.journal_id AND sc.content_type = '"+Constants.ALERT_TYPE_JOURNAL+"' ");
		sb.append(" JOIN  speciality spec ON (sc.speciality_id = spec.speciality_id AND spec.speciality_name= ? )");
		sb.append(" WHERE j.journal_code= ? ");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), speciality, jCode);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}
	//SCHOLARSTOR-1164
	@Override
	public int savePlaceOrderRegistration(PlaceOrder placeOrder) {
	StringBuilder sb = new StringBuilder("INSERT INTO user_order_registration_details(user_id,customer_type, invoice_code,order_id,title,first_name, last_name,address, city,zip,state,country,email,"
			+ "contact_number, delv_address,delv_city,delv_zip,delv_state,"
			+" delv_country,delv_email,delv_contact_number, delv_mobile,order_expired, updated_by, del_name)VALUES (?, ?,?, ?,?, ?,?, ?,?, ?,?, ?,?, ?,?,?, ?,?, ?,?, ?, ?,?,?, ?)");
	
	int i=getJDBC().update(sb.toString(),placeOrder.getUserId(), placeOrder.getCustomerType(), placeOrder.getInvoiceCode(), placeOrder.getOrderId(),
			placeOrder.getTitle(),placeOrder.getFirstName(),placeOrder.getLastName(),placeOrder.getAddress(),
			placeOrder.getCity(),placeOrder.getZip(),placeOrder.getState(),placeOrder.getCountry(),placeOrder.getEmail(),placeOrder.getContactNumber(),
			placeOrder.getDelvAddress(),placeOrder.getDelvCity(),placeOrder.getDelvZip(),placeOrder.getDelvState(),
			placeOrder.getDelvCountry(),placeOrder.getDelvEmail(),placeOrder.getDelvContactNumber(),placeOrder.getDelvMobile(),placeOrder.getOrderExpired(),placeOrder.getUserId(),placeOrder.getDeliveryPersonname());
	
	
	return i;
	}
	@Override
	public int deleteOrderButton(String shoppingCartId) {
		String deleteSQL ="DELETE FROM shopping_cart WHERE shopping_cart_id = ? ";
		int result = getJDBC().update(deleteSQL, shoppingCartId);
		return result;
	}
	
	@Override
	public int updateShoppingCart(String sessionId) {
		String updateSQL ="update shopping_cart set status='Y' WHERE session_id = ? ";
		int result = getJDBC().update(updateSQL, sessionId);
		return result;
	}
	
	@Override
	public PlaceOrder getPlaceOrderDetails(String sessionId) {
		
		StringBuilder sb = new StringBuilder(" select registration_id, order_id,title,first_name,last_name,email,address,city,zip,state,country,delv_email ,");
		sb.append(" contact_number,delv_address,delv_city,delv_zip,delv_state,delv_country,delv_contact_number,delv_mobile, del_name");
		sb.append(" from user_order_registration_details where order_id=? order by registration_id desc ");
		

		List<PlaceOrder> authorList = getJDBC().query(sb.toString(), new Object[] { sessionId }, new RowMapper<PlaceOrder>() {
			@Override
			public PlaceOrder mapRow(ResultSet rs, int rownumber) throws SQLException {
				PlaceOrder placeOrder = new PlaceOrder();
				
				
				placeOrder.setRegistrationId(rs.getString("registration_id"));
				placeOrder.setOrderId(rs.getString("order_id"));
				placeOrder.setTitle(rs.getString("title"));
				placeOrder.setFirstName(rs.getString("first_name"));
				placeOrder.setLastName(rs.getString("last_name"));
				placeOrder.setEmail(rs.getString("email"));
				placeOrder.setAddress(rs.getString("address"));
				placeOrder.setCity(rs.getString("city"));
				placeOrder.setZip(rs.getString("zip"));
				placeOrder.setState(rs.getString("state"));
				placeOrder.setCountry(rs.getString("country"));
				placeOrder.setDelvEmail(rs.getString("delv_email"));
				
				placeOrder.setContactNumber(rs.getString("contact_number"));
				placeOrder.setDelvAddress(rs.getString("delv_address"));
				placeOrder.setDelvCity(rs.getString("delv_city"));
				placeOrder.setDelvZip(rs.getString("delv_zip"));
				placeOrder.setDelvState(rs.getString("delv_state"));
				placeOrder.setDelvCountry(rs.getString("delv_country"));
				placeOrder.setDelvContactNumber(rs.getString("delv_contact_number"));
				placeOrder.setDelvMobile(rs.getString("delv_mobile"));
				placeOrder.setDeliveryPersonname(rs.getString("del_name"));
				
				return placeOrder;
			}
		});
		if (CollectionUtils.isNotEmpty(authorList)) {
			return authorList.get(0);
		}
		
		return null;
	}

	@Override
	public int updateShoppingCartNew(String sessionId, String paymentId,String orderId, String status) {
		String updateSQL ="update shopping_cart set status='Y',pay_id = ?,order_id = ?,payment_status = ? WHERE session_id = ? ";
		int result = getJDBC().update(updateSQL,paymentId,orderId,status, sessionId);
		return result;
	}
	
	@Override
	public String getJournalDomainCode(String url) {
		String journalCode = null;
		log.info("getJournalDomainCode Check : ------->"+url);
		//SCHOLARSTOR-1142(Check Url with JCode) with sensitive
		StringBuilder sb = new StringBuilder("SELECT journal_code FROM journal WHERE  journal_url like binary '%"+url+"%' ");

		List<String> journalDetail = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class));
		log.info("getJournalDomainDetail Check Query : ------->"+sb.toString());
		if (!CollectionUtils.isEmpty(journalDetail)) {
			journalCode = journalDetail.get(0);
			log.info("getJournalDomainDetail Check  return Id : ------->"+journalCode);
		}

		return journalCode;

	}
	/*SCHOLARSTOR-1372*/
	@Override
	public List<Contributor> getAuthorAffiliationsDetails(Long articleId) {
		StringBuilder sb=new StringBuilder(" SELECT mau.article_id, ");
		sb.append(" group_concat(aus.setting_value SEPARATOR '~~') AS affs FROM author au ");
		sb.append(" LEFT JOIN author_settings aus ON (au.author_id = aus.author_id AND aus.setting_name = 'affiliation') ");
		sb.append(" JOIN map_article_author mau ON mau.author_id = au.author_id WHERE mau.article_id =?");
		sb.append(" GROUP BY au.author_id ORDER BY mau.seq_no");
		List<Contributor> contributors = getJDBC().query(sb.toString(), new Object[] { articleId }, new RowMapper<Contributor>() {
			@Override
			public Contributor mapRow(ResultSet rs, int rownumber) throws SQLException {
				Contributor chapterContributor = new Contributor();
   				chapterContributor.setChapterId(rs.getLong("article_id"));
				
				chapterContributor.setAffiliations(StringUtils.isNotBlank(rs.getString("affs")) ? Arrays.asList(rs.getString("affs").split("~~")) : null);
				 
				return chapterContributor;
			}
		});

		if (CollectionUtils.isNotEmpty(contributors)) {
			return contributors;
		}
		return Collections.emptyList();
	}
	/**
	 * @author Maheshwar.Prasad
	 * @param get journal Banner by journal Id  
	 */
	@Override
	public Journal getJournalBannerById(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT jour.journal_id, jour.journal_code, jour.journal_title,  jour.journal_url, jour.publisher_code,jb.img_name,jb.url_link,jb.banner_text,jb.banner_title ");
		sb.append(" FROM journal_banner jb , journal jour WHERE jb.journal_id = jour.journal_id AND jb.journal_id=?");
		sb.append(" AND jb.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		
		List<Journal> journalList = getJDBC().query(sb.toString(),new Object[] { journalId }, new RowMapper<Journal>() {
			@Override
			public Journal mapRow(ResultSet rs, int rownumber) throws SQLException {

				Journal journalDetail = new Journal();
				journalDetail.setJournalId(rs.getLong("journal_id"));
				journalDetail.setJournalCode(rs.getString("journal_code"));
				journalDetail.setJournalTitle(rs.getString("journal_title"));
				journalDetail.setJournalUrl(rs.getString("journal_url"));
				journalDetail.setPublisherCode(rs.getString("publisher_code"));
				journalDetail.setJournalLogo(rs.getString("img_name"));
				journalDetail.setJournal_banner(rs.getString("img_name"));
				journalDetail.setJournal_banner_text(rs.getString("banner_text"));
				journalDetail.setJournal_banner_title(rs.getString("banner_title"));
				journalDetail.setJournal_banner_url(rs.getString("url_link"));
				
				return journalDetail;
			}
		});
		if (journalList != null && !journalList.isEmpty()) {
			return journalList.get(0);
		}
		return null;
	}

	@Override
	public List<String> getJournalTitleByJournalCode(String journalCode) {
		System.out.println("getJournalTitleByJournalCode");
		if(journalCode!=null) {
			return	getJDBC().queryForList("SELECT journal_title FROM journal WHERE  journal_code=?",  new String[] { journalCode}, String.class );
		}
		else {
			return	getJDBC().queryForList("SELECT journal_title FROM journal", String.class);
		}
	}

	@Override
	public Integer getCitationCount(String journalCode) {
		StringBuilder sb = new StringBuilder("SELECT citation_count from journal where journal_code=?");
		List<Integer> countData = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), journalCode);
		if (countData != null && !countData.isEmpty()) {
			return countData.get(0);
		}
		return 0;
	}

	@Override
	public void updateCitationCount(Integer citationCount, String journalCode) {
	    String sql = "UPDATE journal SET citation_count = ? WHERE journal_code = ?";
	    getJDBC().update(sql, citationCount, journalCode);
	}

	@Override
	public String getBDomainUrlByJournalCode(String journalCode) {
	    String sql = "SELECT journal_url FROM journal WHERE journal_code = ?";

	    List<String> result = getJDBC().query(sql, new SingleColumnRowMapper<>(String.class), journalCode);

	    if (result != null && !result.isEmpty()) {
	        return result.get(0);
	    }

	    return null; 
	}



 }

