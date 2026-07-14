package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.Institute;

@Repository("instituteDAO")
public class InstituteDAOImpl extends GenericDaoImpl<Institute, Long> implements InstituteDAO, RowMapper<Institute> {

	public InstituteDAOImpl() {
		super(Institute.class);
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
	public Institute mapRow(ResultSet rs, int rowNum) throws SQLException {
		Institute institute = new Institute();
		institute.setInstituteId(rs.getString("site_id"));
		institute.setInstituteName(rs.getString("institute_name"));
		institute.setInstituteCode(rs.getString("institute_code"));
		institute.setInstituteLogo(rs.getString("site_logo"));
		institute.setShibbolethEntityId(rs.getString("shibboleth_entity_id"));
		institute.setOpenAthensId(rs.getString("athens_org_entity_id"));
		institute.setOpenUrl(rs.getString("openurl"));
		institute.setOpenUrlLogo(rs.getString("openurl_logo"));
		institute.setBelongsConsortia(rs.getString("belongs_consortia"));
		institute.setDisplayName(rs.getString("display_name"));
		return institute;
	}

	@Override
	@Transactional
	public List<Institute> getInstituteDetail(String ipAddress) {
		StringBuilder sb = new StringBuilder("SELECT mpsins.* FROM site_account mpsins JOIN map_site_ip_address mpsinsip ON mpsins.site_id = mpsinsip.site_id ");
		sb.append("JOIN ref_ip_status ref ON mpsinsip.status_id = ref.status_id WHERE HEX(INET6_ATON(?)) BETWEEN HEX(mpsinsip.valid_from_inet) AND HEX(mpsinsip.valid_to_inet) ");
		sb.append("AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND mpsinsip.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		sb.append("AND ref.status_value = '" + Constants.REF_IP_STATUS_APPROVED + "'");
		return getJDBC().query(sb.toString(), this, ipAddress);
	}

	@Override
	public List<Institute> getInstituteDetailByHttpReferrer(String httpReferrer) {
		StringBuilder sb = new StringBuilder("SELECT sa.site_id, sa.institute_name, sa.site_logo, sa.openurl, sa.openurl_logo,sa.institute_code FROM site_account sa JOIN map_institute_http_referer mihr ON mihr.site_id = sa.site_id ");
		sb.append("WHERE mihr.host = ? OR POSITION(REPLACE(mihr.host,'/*','') IN ?)>0 AND (mihr.host IS NOT NULL AND mihr.host!='')   AND ((CURDATE() BETWEEN mihr.valid_from  AND mihr.valid_to) OR mihr.valid_to IS NULL OR mihr.valid_to ='0000-00-00') AND mihr.display_status = '"
				+ Constants.DISPLAY_STATUS_ACTIVE + "'" + " AND sa.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new RowMapper<Institute>() {
			@Override
			public Institute mapRow(ResultSet rs, int rownumber) throws SQLException {
				Institute institute = new Institute();
				institute.setInstituteId(rs.getString("site_id"));
				institute.setInstituteName(rs.getString("institute_name"));
				institute.setInstituteCode(rs.getString("institute_code"));
				institute.setInstituteLogo(rs.getString("site_logo"));
				return institute;
			}
		}, httpReferrer, httpReferrer);
	}

	@Override
	public List<String> getAllContentBundle(String instituteId, String userId, int subsCount) {
		List<String> articleBundleList = new ArrayList<>();
		StringBuilder sql;
		if (instituteId != null) {
			sql = new StringBuilder("SELECT art.article_doi FROM article art, map_article_bundle mab , content_bundle cb WHERE mab.bundle_id = cb.bundle_id AND art.article_id = mab.article_id AND DATEDIFF(cb.start_date,CURRENT_DATE()) <= 0 AND DATEDIFF(cb.end_date,CURRENT_DATE()) >= 0 ");
			if (userId != null && subsCount != 0) {
				sql.append("AND ((cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_SUBSCRIBED + " AND cb.content_type_id = " + Constants.CONTENT_BUNDLE_CONTENT_TYPE_ID_INDIVIDUAL + ")");
				sql.append(" OR (cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_REGISTERED + " AND cb.content_type_id = " + Constants.CONTENT_BUNDLE_CONTENT_TYPE_ID_INSTITUTIONAL + "))");
			} else if (userId != null) {
				sql.append("AND ((cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_REGISTERED + " AND cb.content_type_id = " + Constants.CONTENT_BUNDLE_CONTENT_TYPE_ID_INDIVIDUAL + ")");
				sql.append(" OR (cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_REGISTERED + " AND cb.content_type_id = " + Constants.CONTENT_BUNDLE_CONTENT_TYPE_ID_INSTITUTIONAL + "))");
			} else {
				sql.append("AND cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_REGISTERED + " AND cb.content_type_id = " + Constants.CONTENT_BUNDLE_CONTENT_TYPE_ID_INSTITUTIONAL);
			}
		} else {
			sql = new StringBuilder("SELECT art.article_doi FROM article art, map_article_bundle mab , content_bundle cb WHERE mab.bundle_id = cb.bundle_id AND art.article_id = mab.article_id AND DATEDIFF(cb.start_date,CURRENT_DATE()) <= 0 AND DATEDIFF(cb.end_date,CURRENT_DATE()) >= 0 ");
			if (userId != null && subsCount != 0) {
				sql.append("AND cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_SUBSCRIBED);
			} else if (userId != null) {
				sql.append("AND cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_REGISTERED);
			} else {
				sql.append("AND cb.user_type_id = " + Constants.CONTENT_BUNDLE_USER_TYPE_ID_ANONYMOUS);
			}
			sql.append(" AND cb.content_type_id = " + Constants.CONTENT_BUNDLE_CONTENT_TYPE_ID_INDIVIDUAL);
		}
		sql.append(" AND cb.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		articleBundleList = getJDBC().query(sql.toString(), new SingleColumnRowMapper<String>(String.class));
		if (!articleBundleList.isEmpty()) {
			return articleBundleList;
		}
		return Collections.emptyList();
	}

	@Override
	public List<Institute> getAllInstituteDetail(int countryid) {

		StringBuilder sb = new StringBuilder("SELECT institute_code,UPPER(institute_name) as institute_name ,shibboleth_entity_id , openurl, openurl_logo FROM site_account mpsins ");
		sb.append("WHERE NULLIF(shibboleth_entity_id,'') IS NOT NULL AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND mpsins.sys_record = 'N' ORDER BY institute_name");
		return getJDBC().query(sb.toString(), new RowMapper<Institute>() {
			@Override
			public Institute mapRow(ResultSet rs, int rownumber) throws SQLException {
				Institute institute = new Institute();
				institute.setInstituteId(rs.getString("institute_code"));
				institute.setInstituteName(rs.getString("institute_name"));
				institute.setInstituteCode(rs.getString("institute_code"));
				institute.setShibbolethEntityId(rs.getString("shibboleth_entity_id"));
				institute.setOpenUrl(rs.getString("openurl"));
				institute.setOpenUrlLogo(rs.getString("openurl_logo"));
				return institute;

			}
		});
	}

	@Override
	@Transactional
	public List<Institute> getInstituteDetailByShibbolethid(String shibdId) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT mpsins.* FROM site_account mpsins WHERE shibboleth_entity_id = ? AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		return getJDBC().query(sb.toString(), this, shibdId);
	}

	@Override
	@Transactional
	public List<Institute> getInstituteDetailByOpenAthens(String openAthensId) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT mpsins.* FROM site_account mpsins WHERE  athens_org_id = ? AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		return getJDBC().query(sb.toString(), this, openAthensId);
	}

	@Override
	@Transactional
	public List<Institute> getInstituteDetailByAccessToken(String token) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT mpsins.* FROM site_account mpsins INNER JOIN map_institute_token instoken ON  mpsins.site_id=instoken.site_id ");
		sb.append("WHERE instoken.token = ?  AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'  AND  instoken.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" AND CURDATE() BETWEEN instoken.start_date  AND instoken.end_date");

		return getJDBC().query(sb.toString(), this, token);
	}

	@Override
	public List<Institute> getAllInstituteDetailByKeyword(String instituteName) {
		StringBuilder sb = new StringBuilder("SELECT institute_code, institute_name, shibboleth_entity_id, openurl, openurl_logo FROM site_account mpsins ");
		sb.append("WHERE institute_name LIKE ? AND NULLIF(shibboleth_entity_id,'') IS NOT NULL AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND mpsins.sys_record = 'N'");
		return getJDBC().query(sb.toString(), new Object[] { "%" + instituteName + "%" }, new RowMapper<Institute>() {
			@Override
			public Institute mapRow(ResultSet rs, int rownumber) throws SQLException {
				Institute institute = new Institute();
				institute.setInstituteId(rs.getString("institute_code"));
				institute.setInstituteName(rs.getString("institute_name"));
				institute.setShibbolethEntityId(rs.getString("shibboleth_entity_id"));
				institute.setInstituteCode(rs.getString("institute_code"));
				institute.setOpenUrl(rs.getString("openurl"));
				institute.setOpenUrlLogo(rs.getString("openurl_logo"));
				return institute;
			}
		});
	}

	@Override
	public Long getSiteIdByInstituteAdmin(Long userId) {
		StringBuilder sb = new StringBuilder("SELECT site_id FROM map_site_account_user WHERE user_id = ?");

		try {
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), userId);
		} catch (EmptyResultDataAccessException e) {
			return 0l;
		}

	}

	@Override
	@Transactional
	public List<Institute> getInstituteDetailByInstituteUser(Long userid) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT mpsins.* FROM site_account mpsins INNER JOIN map_site_account_user insuser ON  mpsins.site_id=insuser.site_id ");
		sb.append("WHERE insuser.user_id = ?  AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		return getJDBC().query(sb.toString(), this, userid);
	}
	@Override //JAYP-393
	@Transactional
	public List<Institute> getInstituteDetailByInstituteId(Long instituteId) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT mpsins.* FROM site_account mpsins INNER JOIN map_site_account_user insuser ON  mpsins.site_id=insuser.site_id ");
		sb.append("WHERE mpsins.site_id = ?  AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		return getJDBC().query(sb.toString(), this, instituteId);
	}


	@Override
	public List<Institute> getSelfRegisteredInstitute() {
		
		StringBuilder sb = new StringBuilder("SELECT institute_code,UPPER(institute_name) as institute_name ,shibboleth_entity_id , openurl, openurl_logo FROM site_account mpsins ");
		sb.append("WHERE IFNULL(shibboleth_entity_id,'') IS NOT NULL AND mpsins.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND mpsins.sys_record = 'N' AND mpsins.self_registration = 'Y'  ORDER BY institute_name");
		return getJDBC().query(sb.toString(), new RowMapper<Institute>() {
			@Override
			public Institute mapRow(ResultSet rs, int rownumber) throws SQLException {
				Institute institute = new Institute();
				institute.setInstituteId(rs.getString("institute_code"));
				institute.setInstituteName(rs.getString("institute_name"));
				institute.setInstituteCode(rs.getString("institute_code"));
				institute.setShibbolethEntityId(rs.getString("shibboleth_entity_id"));
				institute.setOpenUrl(rs.getString("openurl"));
				institute.setOpenUrlLogo(rs.getString("openurl_logo"));
				return institute;

			}
		});

	}
	
	
	@Override
	public List<String> getInstituteAdminMailId(String instCode) {
		List<String> adminMailId = new ArrayList<>();
		StringBuilder sb = new StringBuilder("select user.email from user join map_site_account_user msap on (user.user_id= msap.user_id)");
		sb.append("join site_account sa on (sa.site_id = msap.site_id) join map_user_role mur  on (mur.user_id = user.user_id)");
		sb.append("join role on (role.role_id = mur.role_id) where role.role_id =7 and sa.institute_code= ?");
	
		adminMailId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class),instCode);
		if (!adminMailId.isEmpty()) {
			return adminMailId;
		}
		return Collections.emptyList();

	}
	
	
	
	
	@Override //Scholarstor-1363
	public String getInstitutenameByInstCode(String insCode)  {
		return getJDBC().queryForObject("SELECT institute_name FROM site_account WHERE institute_code= ?", String.class, insCode);
	}
	
	@Override //Scholarstor-1363
	public String getInstituteIdByInstCode(String insCode)  {
		return getJDBC().queryForObject("SELECT site_id FROM site_account WHERE institute_code= ?", String.class, insCode);
	}

	@Override //Schoalrstor-1363
	public String getMCQStatusByInstituteId(long instituteId) {
		return getJDBC().queryForObject("SELECT mcq_status FROM site_account WHERE site_id= ?", String.class, instituteId);
	}

}
