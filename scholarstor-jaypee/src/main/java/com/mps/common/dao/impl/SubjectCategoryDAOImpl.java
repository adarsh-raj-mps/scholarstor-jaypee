package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;

@Repository("iSubjectCategoryDAO")
public class SubjectCategoryDAOImpl extends GenericDaoImpl<SubjectCategoryData, Long> implements ISubjectCategoryDAO, RowMapper<SubjectCategoryData> {

	public SubjectCategoryDAOImpl() {
		super(SubjectCategoryData.class);
	}

	@Override
	public String getTableName() {
		return "taxonomy";
	}

	@Override
	public String getPrimaryKey() {
		return "taxonomy_id";
	}

	@Override
	public String getFields() {
		return "publisher_id,level,subject_name,subject_code";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public SubjectCategoryData mapRow(ResultSet rs, int arg1) throws SQLException {
		SubjectCategoryData subCategory = new SubjectCategoryData();
		subCategory.setSubCatId(rs.getInt("taxonomy_id"));
		subCategory.setPublisherId(rs.getLong("publisher_id"));
		subCategory.setLevel(rs.getInt("level"));
		subCategory.setSubCatName(rs.getString("subject_name"));
		subCategory.setSubCatCode(rs.getString("subject_code"));

		return subCategory;

	}

	@Override
	@Transactional
	public List<SubjectCategoryData> getSubjectCategoryData(String subCatCode) throws DataAccessException {
		StringBuilder queryStr = new StringBuilder("SELECT * FROM taxonomy WHERE subject_code IN (?) AND display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' order by subject_name");
		return getJDBC().query(queryStr.toString(), this, subCatCode);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SubjectCategoryData> getAllSubjectCategories() throws DataAccessException {
		return getAll();
	}

	@Override
	@Transactional
	public List<SubjectCategoryData> getFirstLevelSubjectCategories() throws DataAccessException {
		StringBuilder sb = new StringBuilder("SELECT * FROM taxonomy WHERE level = 0 AND display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY subject_name");
		return getJDBC().query(sb.toString(), this);
	}

	@Override
	public List<SubjectCategoryData> getSecondLevelSubjectCategories() throws DataAccessException {
		StringBuilder queryStr = new StringBuilder("SELECT * FROM taxonomy WHERE level = 1 AND display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' order by subject_name");
		return getJDBC().query(queryStr.toString(), this);
	}

	@Override
	@Transactional
	public List<SubjectCategoryData> getSubjectCategories(boolean featured) {
		StringBuilder queryStr = new StringBuilder("SELECT mt.taxonomy_id, t.subject_name, pt.subject_name as parent_subject FROM map_book_taxonomy mt");
		queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id");
		queryStr.append(" JOIN taxonomy pt ON mt.parent_taxonomy_id = pt.taxonomy_id");
		if (featured) {
			queryStr.append(" AND t.is_featured = 'Y'");
		}
		queryStr.append(" UNION ");
		queryStr.append(" SELECT mt.taxonomy_id, t.subject_name, pt.subject_name as parent_subject FROM map_journal_taxonomy mt");
		queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id");
		queryStr.append(" JOIN taxonomy pt ON mt.parent_taxonomy_id = pt.taxonomy_id");
		if (featured) {
			queryStr.append(" AND t.is_featured = 'Y'");
		}

		return getJDBC().query(queryStr.toString(), new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				subjectCategoryData.setParentSubject(rs.getString("parent_subject"));
				return subjectCategoryData;
			}
		});
	}

	@Override
	@Transactional
	public List<SubjectCategoryData> getSpecialities(boolean featured) {
		StringBuilder queryStr = new StringBuilder("SELECT mt.taxonomy_id, t.subject_name FROM map_book_taxonomy mt");
		queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id ");
		if (featured) {
			queryStr.append(" AND t.is_featured = 'Y'");
		}
		queryStr.append(" UNION ");
		queryStr.append(" SELECT mt.taxonomy_id, t.subject_name FROM map_journal_taxonomy mt");
		queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id");
		if (featured) {
			queryStr.append(" AND t.is_featured = 'Y'");
		}

		return getJDBC().query(queryStr.toString(), new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				return subjectCategoryData;
			}
		});
	}

	@Override
	@Transactional
	public List<String> getAllBookSubjects(String category, SessionTrackingObject sto) {
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (!"all".equals(category)) {
			queryStr.append("DISTINCT ct.subject_name FROM taxonomy pt, map_book_taxonomy mbt,  taxonomy ct ,book bk ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryStr.append(" INNER JOIN map_institution_purchase mip on (bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
			}
			queryStr.append("WHERE mbt.parent_taxonomy_id = pt.taxonomy_id AND mbt.taxonomy_id = ct.taxonomy_id AND bk.book_id = mbt.book_id ");
			queryStr.append("AND pt.subject_name = ? AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			}
			queryStr.append(" ORDER BY ct.subject_name ");
			parameter = new Object[] { category };
		} else {
			queryStr.append("DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, book bk ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryStr.append(" INNER JOIN map_institution_purchase mip on (bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "') ");
			}
			queryStr.append("WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			}
			queryStr.append(" ORDER BY t.subject_name");
		}

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Override
	@Transactional
	public List<String> getAllVideoSubjects(String category, SessionTrackingObject sto) {
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			if ("Book".equalsIgnoreCase(category)) {
				queryStr.append(" DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, map_book_video mbv , video v,book bk ");
				queryStr.append(" INNER JOIN map_institution_purchase mip on ( bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "' ) ");
				queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.book_id = mbv.book_id AND v.video_id = mbv.video_id ");
				queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
				queryStr.append(" AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 AND bk.content_type= ?  ORDER BY t.subject_name ");
				parameter = new Object[] { category };
			}else if("Journal".equalsIgnoreCase(category)) {
				queryStr.append(" DISTINCT tx.subject_name FROM taxonomy tx, map_journal_taxonomy mjt,journal j  ");
				queryStr.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
				queryStr.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
				queryStr.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
				queryStr.append(" where tx.taxonomy_id IN(select mjt.taxonomy_id where mjt.taxonomy_id = tx.taxonomy_id ) and mjt.journal_id ");
				queryStr.append(" IN( select mvj.journal_id from map_video_journal mvj where mvj.journal_id = j.journal_id )");
				queryStr.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");
				queryStr.append("  order by tx.subject_name ");
				
			}else {
				queryStr = new StringBuilder("SELECT DISTINCT * from  ( ");
				queryStr.append(" SELECT DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, map_book_video mbv , video v,book bk ");
				queryStr.append(" INNER JOIN map_institution_purchase mip on ( bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "' ) ");
				queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.book_id = mbv.book_id AND v.video_id = mbv.video_id ");
				queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
				queryStr.append(" AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 AND bk.content_type= ? ");
				
				if(customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString())) {
					queryStr.append(" UNION ");
					queryStr.append(" SELECT DISTINCT tx.subject_name FROM taxonomy tx, map_journal_taxonomy mjt,journal j  ");
					queryStr.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id) ");
					queryStr.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
					queryStr.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id) ");
					queryStr.append(" where tx.taxonomy_id IN(select mjt.taxonomy_id where mjt.taxonomy_id = tx.taxonomy_id ) and mjt.journal_id ");
					queryStr.append(" IN( select mvj.journal_id from map_video_journal mvj where mvj.journal_id = j.journal_id )");
					queryStr.append(" AND mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+" ");
					queryStr.append(" ) as subject_name  ORDER BY subject_name  ");	
				}else {
					queryStr.append(" ) as subject_name  ORDER BY subject_name  ");		
				}
				
				parameter = new Object[] { Constants.INFO_TYPE_BOOK };
			}
		}else if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			if ("Book".equalsIgnoreCase(category)) {
				queryStr.append(" DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, map_book_video mbv , video v,book bk ");
				queryStr.append(" INNER JOIN map_institution_purchase mip on ( bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "' ) ");
				queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.book_id = mbv.book_id AND v.video_id = mbv.video_id ");
				queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
				queryStr.append(" AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 AND bk.content_type= ?  ORDER BY t.subject_name ");
				parameter = new Object[] { category };
			} else if("Journal".equalsIgnoreCase(category)) {
				queryStr.append("DISTINCT t.subject_name FROM taxonomy t, map_journal_taxonomy mjt,journal j  ");
				queryStr.append("where t.taxonomy_id IN(select mjt.taxonomy_id where mjt.taxonomy_id = t.taxonomy_id ) and mjt.journal_id ");
				queryStr.append("IN( select mvj.journal_id from map_video_journal mvj where mvj.journal_id = j.journal_id ) order by t.subject_name ");
			} 
			else {
				queryStr.append(" DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, map_book_video mbv , video v,book bk ");
				queryStr.append(" INNER JOIN map_institution_purchase mip on ( bk.book_id=mip.artifact_id and artifact_type='" + Constants.INFO_TYPE_BOOK + "' ) ");
				queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.book_id = mbv.book_id AND v.video_id = mbv.video_id ");
				queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
				queryStr.append(" AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 AND bk.content_type= ?  ORDER BY t.subject_name ");
				parameter = new Object[] { Constants.INFO_TYPE_BOOK };
			}
		}
		else {
			if ("Journal".equalsIgnoreCase(category)) {
				queryStr.append("DISTINCT tx.subject_name FROM taxonomy tx, map_journal_taxonomy mjt,journal j  ");
				queryStr.append("where tx.taxonomy_id IN(select mjt.taxonomy_id where mjt.taxonomy_id = tx.taxonomy_id ) and mjt.journal_id ");
				queryStr.append("IN( select mvj.journal_id from map_video_journal mvj where mvj.journal_id = j.journal_id ) order by tx.subject_name ");

			} else if ("Book".equalsIgnoreCase(category) || "Video Atlas".equalsIgnoreCase(category)) {
				queryStr.append("DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, book bk,map_book_video mbv , video v ");
				queryStr.append("WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.book_id = mbv.book_id AND v.video_id = mbv.video_id ");
				queryStr.append("AND bk.publish_status = 'Live' AND v.file_size > 0 And (bk.content_type= ?)  ORDER BY t.subject_name ");
				parameter = new Object[] { category };
			} else if (!"all".equals(category) && !"Journal".equalsIgnoreCase(category) && !"Book".equalsIgnoreCase(category)) {
				queryStr.append(" DISTINCT ct.subject_name FROM taxonomy pt, map_book_taxonomy mbt, book bk, taxonomy ct ");
				queryStr.append(" WHERE mbt.parent_taxonomy_id = pt.taxonomy_id AND mbt.taxonomy_id = ct.taxonomy_id AND bk.book_id = mbt.book_id ");
				queryStr.append(" AND pt.subject_name = ? AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' ORDER BY ct.subject_name");
				parameter = new Object[] { category };
			} else {
				queryStr.append("DISTINCT t.subject_name FROM taxonomy t, map_book_taxonomy mbt, book bk,map_book_video mbv , video v ");
				queryStr.append("WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.book_id = mbv.book_id  AND v.video_id = mbv.video_id  AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size > 0 ORDER BY t.subject_name");
			}
		}

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Override
	public String getSubjectNameById(String subId) {
		StringBuilder sb = new StringBuilder("SELECT subject_name FROM taxonomy WHERE taxonomy_id = ? AND display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<String> subjectName = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), subId);

		if (CollectionUtils.isNotEmpty(subjectName)) {
			return subjectName.get(0);
		}
		return null;

	}

	@Override
	@Transactional
	public List<SubjectCategoryData> getJournalspecialities() {
		StringBuilder queryStr = new StringBuilder("SELECT distinct t.* FROM taxonomy t, map_journal_taxonomy mt ");
		queryStr.append(" WHERE mt.taxonomy_id = t.taxonomy_id");
		queryStr.append(" AND t.level = 1 AND t.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY t.subject_name;");
		return getJDBC().query(queryStr.toString(), this);
	}

	@Override
	public List<SubjectCategoryData> getCategoriesForCase(SessionTrackingObject sto) {
		StringBuilder queryStr = new StringBuilder();
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" SELECT DISTINCT tx.taxonomy_id, tx.subject_name, tx.subject_code,  count(mtx.book_case_id)as case_count  FROM taxonomy tx, map_case_taxonomy mtx,book_case bc ");
			queryStr.append(" JOIN map_book_case mbc  ON mbc.book_case_id = bc.book_case_id ");
			queryStr.append(" INNER JOIN map_institution_purchase mip ON (mbc.book_id=mip.artifact_id )");
			queryStr.append(" JOIN book b ON b.book_id = mbc.book_id WHERE  mtx.taxonomy_id = tx.taxonomy_id  AND bc.book_case_id = mtx.book_case_id ");
			queryStr.append(" AND bc.book_case_id = mtx.book_case_id ");
			queryStr.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			queryStr.append(" AND  b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY tx.taxonomy_id, tx.subject_name ORDER BY tx.subject_name asc ");
			
		}else {
			queryStr.append(" SELECT tx.taxonomy_id, tx.subject_name, tx.subject_code,  count(mtx.book_case_id)as case_count  FROM taxonomy tx, map_case_taxonomy mtx,book_case bc ");
			queryStr.append(" JOIN map_book_case mbc  ON mbc.book_case_id = bc.book_case_id ");
			queryStr.append(" JOIN book b ON b.book_id = mbc.book_id WHERE  mtx.taxonomy_id = tx.taxonomy_id  AND bc.book_case_id = mtx.book_case_id ");
			queryStr.append(" AND  b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bc.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY tx.taxonomy_id, tx.subject_name ORDER BY tx.subject_name asc ");
		}
		return getJDBC().query(queryStr.toString(), new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				subjectCategoryData.setSubCatCode(rs.getString("subject_code"));
				subjectCategoryData.setCount(rs.getInt("case_count"));
				return subjectCategoryData;
			}
		});
	}

	@Override
	@Transactional
	public List<String> getAllBookCaseSubjects(String category) throws DataAccessException {
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};
		if (!"all".equals(category)) {
			queryStr.append(" DISTINCT ct.subject_name FROM taxonomy pt, map_case_taxonomy mbt, book_case bk, taxonomy ct  ");
			queryStr.append(" WHERE mbt.parent_taxonomy_id = pt.taxonomy_id AND mbt.taxonomy_id = pt.taxonomy_id AND bk.book_case_id = mbt.book_case_id ");
			queryStr.append(" AND  ct.subject_name = ? ORDER BY ct.subject_name");
			parameter = new Object[] { category };
		} else {
			queryStr.append(" DISTINCT t.subject_name FROM taxonomy t, map_case_taxonomy mbt, book_case bk ");
			queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_case_id = mbt.book_case_id  ORDER BY t.subject_name ");
		}

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Override
	@Transactional
	public List<String> getAllJournalSubjects(String category,SessionTrackingObject sto ) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};
		if (!"all".equals(category)) {
			queryStr.append("DISTINCT ct.subject_name FROM taxonomy pt, map_journal_taxonomy mjt,  taxonomy ct ,journal j ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '"+Constants.SETTING_NAME_OVERVIEW+"')  ");
			queryStr.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
			queryStr.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
			queryStr.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id)   ");
			queryStr.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");
			queryStr.append(" LEFT JOIN (journal_settings js1) ON (js1.journal_id = j.journal_id AND js1.setting_name = '"+Constants.SETTING_NAME_READERSHIP+"') ");
			}
			queryStr.append("WHERE mjt.parent_taxonomy_id = pt.taxonomy_id AND mjt.taxonomy_id = ct.taxonomy_id AND j.journal_id = mjt.journal_id ");
			queryStr.append("AND pt.subject_name = ? AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" AND DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mus.end_date IS NULL THEN 1=1 ");
			queryStr.append(" ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END   AND  mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+"  AND mus.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			}
			queryStr.append(" ORDER BY ct.subject_name ");
			parameter = new Object[] { category };
		} else {
			queryStr.append("DISTINCT t.subject_name FROM taxonomy t, map_journal_taxonomy mjt, journal j ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '"+Constants.SETTING_NAME_OVERVIEW+"')  ");
			queryStr.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)  ");
			queryStr.append(" LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id ) ");
			queryStr.append(" JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id)   ");
			queryStr.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id  ");
			queryStr.append(" LEFT JOIN (journal_settings js1) ON (js1.journal_id = j.journal_id AND js1.setting_name = '"+Constants.SETTING_NAME_READERSHIP+"') ");
			}
			queryStr.append("WHERE mjt.taxonomy_id = t.taxonomy_id AND j.journal_id = mjt.journal_id AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" AND DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND   CASE WHEN mus.end_date IS NULL THEN 1=1 ");
			queryStr.append(" ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END   AND  mus.site_id ="+sto.getInstitutes().get(0).getInstituteId()+"  AND mus.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			}
			queryStr.append(" ORDER BY t.subject_name ");
			
		}

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Transactional
	public List<String> getAllCiplaBookSubjects(String category) {
		StringBuilder queryStr = new StringBuilder();
		queryStr.append(" SELECT  DISTINCT t.subject_name  FROM taxonomy t JOIN  map_book_taxonomy mbt  ON mbt.taxonomy_id=t.taxonomy_id ");
		queryStr.append("  INNER JOIN book bk  ON mbt.book_id=bk.book_id  INNER JOIN speciality_content specon  ON specon.generic_id=bk.book_id  ");
		queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  WHERE spec.speciality_name=? AND specon.content_type='" + Constants.INFO_TYPE_BOOK + "' AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' ORDER BY t.subject_name");

		return getJDBC().query(queryStr.toString(), new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		}, category);
	}

	
	@Override
	@Transactional
	public List<String> getAllCiplaJournalSubjects(String category) {
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};

		queryStr.append(" DISTINCT t.subject_name  FROM taxonomy t JOIN  map_journal_taxonomy mjt  ON mjt.taxonomy_id=t.taxonomy_id ");
		queryStr.append(" INNER JOIN journal j  ON j.journal_id = mjt.journal_id   INNER JOIN speciality_content specon  ON specon.generic_id=j.journal_id  ");
		queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  WHERE spec.speciality_name=? ");
		queryStr.append(" AND specon.content_type='" + Constants.INFO_TYPE_JOURNAL + "' AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY t.subject_name ");
		parameter = new Object[] { category };
		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Override
	@Transactional
	public List<String> getAllCiplaVideoSubjects(String category, String ciplaSpeciality) {
		StringBuilder queryStr = new StringBuilder();
		Object[] parameter = new Object[] {};
		if (category.equals(Constants.INFO_TYPE_BOOK) || category.equals(Constants.INFO_TYPE_VIDEOATLAS)) {
			queryStr.append(" SELECT  DISTINCT t.subject_name  FROM taxonomy t JOIN  map_book_taxonomy mbt  ON mbt.taxonomy_id=t.taxonomy_id ");
			queryStr.append(" INNER JOIN book bk  ON mbt.book_id=bk.book_id  INNER JOIN speciality_content specon  ON specon.generic_id=bk.book_id  ");
			queryStr.append(" INNER JOIN  map_book_video mbv ON bk.book_id = mbv.book_id ");
			queryStr.append(" INNER JOIN video v on (v.video_id = mbv.video_id) ");
			queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  WHERE spec.speciality_name=? AND bk.content_type=? AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size >0 ORDER BY t.subject_name ");
			parameter = new Object[] { ciplaSpeciality, category };
		} else if (category.equals(Constants.INFO_TYPE_JOURNAL)) {

			queryStr.append(" SELECT  DISTINCT jt.subject_name ");
			queryStr.append(" FROM taxonomy jt ");
			queryStr.append(" JOIN  map_journal_taxonomy mjt  ON mjt.taxonomy_id=jt.taxonomy_id  ");
			queryStr.append(" INNER JOIN journal j  ON mjt.journal_id=j.journal_id ");
			queryStr.append(" INNER JOIN speciality_content specon  ON (specon.generic_id=j.journal_id  AND specon.content_type='" + Constants.ALERT_TYPE_JOURNAL + "') ");
			queryStr.append(" INNER JOIN  map_video_journal mvj ON j.journal_id  = mvj.journal_id ");
			queryStr.append(" INNER JOIN video v on (v.video_id = mvj.video_id)  ");
			queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			queryStr.append(" WHERE spec.speciality_name=?  AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' ");
			queryStr.append("  AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size >0 ");
			queryStr.append(" ORDER BY subject_name ");
			parameter = new Object[] { ciplaSpeciality };
		} else {
			queryStr.append(" SELECT  DISTINCT t.subject_name  FROM taxonomy t JOIN  map_book_taxonomy mbt  ON mbt.taxonomy_id=t.taxonomy_id ");
			queryStr.append(" INNER JOIN book bk  ON mbt.book_id=bk.book_id  INNER JOIN speciality_content specon  ON specon.generic_id=bk.book_id  ");
			queryStr.append(" INNER JOIN  map_book_video mbv ON bk.book_id = mbv.book_id ");
			queryStr.append(" INNER JOIN video v on (v.video_id = mbv.video_id) ");
			queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  WHERE spec.speciality_name=? AND (specon.content_type='" + Constants.INFO_TYPE_BOOK + "' OR specon.content_type='" + Constants.INFO_TYPE_VIDEOATLAS + "' ) AND bk.publish_status = '"
					+ Constants.ARTIFACT_STATUS_LIVE + "' AND v.file_size >0 ");
			queryStr.append(" UNION ALL ");
			queryStr.append(" SELECT  DISTINCT jt.subject_name ");
			queryStr.append(" FROM taxonomy jt ");
			queryStr.append(" JOIN  map_journal_taxonomy mjt  ON mjt.taxonomy_id=jt.taxonomy_id  ");
			queryStr.append(" INNER JOIN journal j  ON mjt.journal_id=j.journal_id ");
			queryStr.append(" INNER JOIN speciality_content specon  ON (specon.generic_id=j.journal_id AND specon.content_type='" + Constants.ALERT_TYPE_JOURNAL + "')");
			queryStr.append(" INNER JOIN  map_video_journal mvj ON j.journal_id  = mvj.journal_id ");
			queryStr.append(" INNER JOIN video v on (v.video_id = mvj.video_id)  ");
			queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
			queryStr.append(" WHERE spec.speciality_name=? ");
			queryStr.append(" AND j.pub_type = '" + Constants.INFO_TYPE_JOURNAL + "' AND j.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND v.file_size >0 ");
			queryStr.append(" ORDER BY subject_name ");
			parameter = new Object[] { ciplaSpeciality, ciplaSpeciality };

		}

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Override
	public List<SubjectCategoryData> getCiplaCategoriesForCase(String category) {
		Object[] parameter = new Object[] {};
		StringBuilder queryStr = new StringBuilder(" SELECT DISTINCT tx.taxonomy_id, tx.subject_name, tx.subject_code, COUNT(mtx.book_case_id)AS case_count  FROM taxonomy tx INNER JOIN  map_case_taxonomy mtx ON  mtx.taxonomy_id = tx.taxonomy_id  ");
		queryStr.append(" INNER JOIN map_book_case AS mbc ON mbc.book_case_id=mtx.book_case_id  INNER JOIN speciality_content specon ON specon.generic_id=mbc.book_id  ");
		queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  AND specon.content_type= '" + Constants.INFO_TYPE_BOOK + "' AND spec.speciality_name= ? GROUP BY tx.taxonomy_id,tx.subject_name ORDER BY tx.subject_name ASC");
		parameter = new Object[] { category };
		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				subjectCategoryData.setSubCatCode(rs.getString("subject_code"));
				subjectCategoryData.setCount(rs.getInt("case_count"));
				return subjectCategoryData;
			}
		});
	}

	@Override
	@Transactional
	public List<SubjectCategoryData> getAllCiplaSpecialities(boolean featured, String category) {
		Object[] parameter = new Object[] {};
		StringBuilder queryStr = new StringBuilder("SELECT  DISTINCT mt.taxonomy_id, t.subject_name FROM map_book_taxonomy mt");
		queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id ");
		queryStr.append(" INNER JOIN book bk  ON mt.book_id=bk.book_id  INNER JOIN speciality_content specon  ON specon.generic_id=bk.book_id ");
		queryStr.append(" INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id  WHERE spec.speciality_name=? AND  ");
		queryStr.append(" specon.content_type='" + Constants.INFO_TYPE_BOOK + "' AND bk.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND t.level='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");

		if (featured) {
			queryStr.append(" AND t.is_featured = 'Y'");
		}
		queryStr.append(" UNION ");
		queryStr.append(" SELECT  DISTINCT mt.taxonomy_id, t.subject_name FROM map_journal_taxonomy mt");
		queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id");
		queryStr.append(" INNER JOIN journal j  ON j.journal_id = mt.journal_id   INNER JOIN speciality_content specon  ON ");
		queryStr.append(" specon.generic_id=j.journal_id INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id    ");
		queryStr.append(" WHERE spec.speciality_name=? AND specon.content_type='" + Constants.INFO_TYPE_JOURNAL + "' AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND t.level='" + Constants.DISPLAY_STATUS_ACTIVE + "'  ");
		if (featured) {
			queryStr.append(" AND t.is_featured = 'Y'");
		}
		parameter = new Object[] { category, category };
		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				return subjectCategoryData;
			}
		});
	}

	@Override
	public List<String> getAllBookSeriesSubjects(Long categoryId, SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};

		queryStr.append("DISTINCT ct.subject_name FROM taxonomy pt, map_book_taxonomy mbt, book bk, taxonomy ct, map_collection_content mcc ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(", map_institution_purchase mip  ");
		}
		queryStr.append("WHERE mbt.parent_taxonomy_id = pt.taxonomy_id AND mbt.taxonomy_id = ct.taxonomy_id AND bk.book_id = mbt.book_id ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" AND bk.book_id=mip.artifact_id and mip.artifact_type='" + Constants.INFO_TYPE_BOOK + "' and mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		}
		queryStr.append("AND (bk.book_id = mcc.artifact_id AND mcc.artifact_type = 'Book') AND mcc.artifact_collection_id = ? AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' ORDER BY ct.subject_name");
		parameter = new Object[] { categoryId };

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	@Override
	public List<String> getAllCiplaBookSeriesSubjects(Long categoryId, String category) {
		StringBuilder queryStr = new StringBuilder("SELECT ");
		Object[] parameter = new Object[] {};

		queryStr.append("DISTINCT ct.subject_name FROM taxonomy pt, map_book_taxonomy mbt, book bk, taxonomy ct, map_collection_content mcc, ");
		queryStr.append("speciality_content specon, speciality spec   WHERE mbt.parent_taxonomy_id = pt.taxonomy_id AND mbt.taxonomy_id = ct.taxonomy_id AND bk.book_id = mbt.book_id ");
		queryStr.append("AND specon.generic_id=bk.book_id and spec.speciality_id=specon.speciality_id AND (bk.book_id = mcc.artifact_id AND mcc.artifact_type = '" + Constants.INFO_TYPE_BOOK + "') ");
		queryStr.append("AND mcc.artifact_collection_id = ? AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "' and  specon.content_type= '" + Constants.INFO_TYPE_BOOK + "' AND spec.speciality_name= ?");

		parameter = new Object[] { categoryId, category };

		return getJDBC().query(queryStr.toString(), parameter, new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("subject_name");
			}
		});
	}

	public List<SubjectCategoryData> getSunPharmaSpecialities(boolean featured, String category, SessionTrackingObject sto) {
		StringBuilder queryStr = new StringBuilder(" SELECT  ");
		Object[] parameter = new Object[] {};
		String customerType = "";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString()))) {
			queryStr.append(" DISTINCT mbt.taxonomy_id, t.subject_name FROM taxonomy t, map_book_taxonomy mbt, book bk ");
			queryStr.append(" INNER JOIN map_institution_purchase mip on (bk.book_id=mip.artifact_id ) ");
			queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'");
			queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			if (featured) {
				queryStr.append(" AND t.is_featured = 'Y'");
			}
			queryStr.append(" ORDER BY mbt.taxonomy_id,t.subject_name");
		}
		else if(customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))){
			queryStr.append(" DISTINCT mbt.taxonomy_id, t.subject_name  FROM taxonomy t, map_book_taxonomy mbt, book bk ");
			queryStr.append(" INNER JOIN map_institution_purchase mip ON (bk.book_id=mip.artifact_id AND artifact_type='Book') ");
			queryStr.append(" WHERE mbt.taxonomy_id = t.taxonomy_id AND bk.book_id = mbt.book_id AND bk.publish_status = '" + Constants.ARTIFACT_STATUS_LIVE + "'");
			queryStr.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			queryStr.append(" UNION SELECT * FROM (SELECT DISTINCT mjt.taxonomy_id, t.subject_name FROM taxonomy t, map_journal_taxonomy mjt, journal j ");
			queryStr.append(" LEFT JOIN (journal_settings js) ON (js.journal_id = j.journal_id AND js.setting_name = '"+Constants.SETTING_NAME_OVERVIEW+"')  ");
			queryStr.append(" JOIN map_offer_journal moj ON (j.journal_id = moj.journal_id)   LEFT JOIN subscription s ON (moj.subscription_id = s.subscription_id )  JOIN map_institute_subscription mus ON  (s.subscription_id= mus.subscription_id)  ");
			queryStr.append(" JOIN ref_access_type rat ON j.access_type_id = rat.access_type_id   LEFT JOIN (journal_settings js1) ON (js1.journal_id = j.journal_id AND js1.setting_name = '"+Constants.SETTING_NAME_READERSHIP+"')  ");
			queryStr.append(" WHERE mjt.taxonomy_id = t.taxonomy_id AND j.journal_id = mjt.journal_id AND j.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			queryStr.append(" AND DATEDIFF(mus.start_date, CURRENT_DATE()) <= 0 AND CASE WHEN mus.end_date IS NULL THEN 1=1  ELSE DATEDIFF(mus.end_date,CURRENT_DATE()) >= 0 END  ");
			queryStr.append(" AND  mus.site_id = "  + sto.getInstitutes().get(0).getInstituteId() + "  ");
			queryStr.append(" AND mus.display_status= '" + Constants.DISPLAY_STATUS_ACTIVE + "') AS  subject_name ORDER BY taxonomy_id DESC");
			
		}
		else {

			queryStr.append(" mt.taxonomy_id, t.subject_name FROM map_book_taxonomy mt");
			queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id ");
			if (featured) {
				queryStr.append(" AND t.is_featured = 'Y'");
			}
			queryStr.append(" UNION ");
			queryStr.append(" SELECT mt.taxonomy_id, t.subject_name FROM map_journal_taxonomy mt");
			queryStr.append(" JOIN taxonomy t ON mt.taxonomy_id = t.taxonomy_id");
			if (featured) {
				queryStr.append(" AND t.is_featured = 'Y'");
			}
		}
		return getJDBC().query(queryStr.toString(), new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				return subjectCategoryData;
			}
		});
	}
	
	@Override
	@Transactional
	public List<String> getAllCiplaKeywords(String category) {
		StringBuilder queryStr = new StringBuilder();
		queryStr.append(" SELECT  DISTINCT mb.keywords  FROM image_bank mb WHERE binary mb.speciality  like '%"+category+"%'");

		return getJDBC().query(queryStr.toString(), new RowMapper<String>() {
			@Override
			public String mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getString("keywords");
			}
		});
	}

	@Override
	public List<SubjectCategoryData> getCategoriesForOSCEs(SessionTrackingObject sto) {
		StringBuilder queryStr = new StringBuilder();
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			queryStr.append(" SELECT DISTINCT tx.taxonomy_id, tx.subject_name, tx.subject_code,  count(mtx.book_osces_id) as osces_count  FROM taxonomy tx, map_osces_taxonomy mtx,book_osces bo ");
			queryStr.append(" JOIN map_book_osces mbo  ON mbo.book_osces_id = bo.book_osces_id ");
			queryStr.append(" INNER JOIN map_institution_purchase mip ON (mbo.book_id=mip.artifact_id )");
			queryStr.append(" JOIN book b ON b.book_id = mbo.book_id WHERE  mtx.taxonomy_id = tx.taxonomy_id  AND bo.book_osces_id = mtx.book_osces_id");
			queryStr.append(" AND bo.book_osces_id = mtx.book_osces_id ");
			queryStr.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			queryStr.append(" AND  b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bo.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY tx.taxonomy_id, tx.subject_name ORDER BY tx.subject_name asc ");
			
		}else {
			queryStr.append(" SELECT tx.taxonomy_id, tx.subject_name, tx.subject_code,  count(mtx.book_osces_id)as osces_count  FROM taxonomy tx, map_osces_taxonomy mtx,book_osces bo ");
			queryStr.append(" JOIN map_book_osces mbo  ON mbo.book_osces_id = bo.book_osces_id ");
			queryStr.append(" JOIN book b ON b.book_id = mbo.book_id WHERE  mtx.taxonomy_id = tx.taxonomy_id  AND bo.book_osces_id = mtx.book_osces_id ");
			queryStr.append(" AND  b.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND bo.display_status ='" + Constants.DISPLAY_STATUS_ACTIVE + "' GROUP BY tx.taxonomy_id, tx.subject_name ORDER BY tx.subject_name asc ");
		}
		return getJDBC().query(queryStr.toString(), new RowMapper<SubjectCategoryData>() {
			@Override
			public SubjectCategoryData mapRow(ResultSet rs, int rownumber) throws SQLException {
				SubjectCategoryData subjectCategoryData = new SubjectCategoryData();
				subjectCategoryData.setSubCatId(rs.getInt("taxonomy_id"));
				subjectCategoryData.setSubCatName(rs.getString("subject_name"));
				subjectCategoryData.setSubCatCode(rs.getString("subject_code"));
				subjectCategoryData.setCount(rs.getInt("osces_count"));
				return subjectCategoryData;
			}
		});
	}
}
