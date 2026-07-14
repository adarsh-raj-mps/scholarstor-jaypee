package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.journal.dao.ISupplementaryFileInfoDAO;
import com.mps.journal.model.SupplementaryFileInformation;

@Repository("iSupplementaryFileDao")
public class SupplementaryFileInfoDAOImpl extends GenericDaoImpl<SupplementaryFileInformation, Long> implements ISupplementaryFileInfoDAO, RowMapper<SupplementaryFileInformation> {

	public SupplementaryFileInfoDAOImpl() {
		super(SupplementaryFileInformation.class);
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
	public SupplementaryFileInformation mapRow(ResultSet rs, int rowNum) throws SQLException {
		SupplementaryFileInformation fileInfo = new SupplementaryFileInformation();
		fileInfo.setFileDisplayName(rs.getString("title"));
		fileInfo.setFileOriginalName(rs.getString("filename"));
		fileInfo.setFileSize(rs.getInt("filesize"));
		return fileInfo;
	}

	@Override
	public List<SupplementaryFileInformation> getJournalSuppFileInformation(Long jid) throws DataAccessException {
		StringBuilder queryStr = new StringBuilder();
		queryStr.append(" SELECT supin.title,supin.filename,supin.filesize ");
		queryStr.append(" FROM supp_info supin JOIN ref_supp_info_type sit ON supin.supp_info_type_id = sit.supp_info_type_id ");
		queryStr.append(" WHERE supin.ext_generic_id = ? ");
		queryStr.append(" AND sit.supp_info_type = '" + Constants.INFO_TYPE_JOURNAL + "'");
		queryStr.append(" AND supin.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(queryStr.toString(), this, jid);
	}

	@Override
	public List<SupplementaryFileInformation> getArticleSuppFileInformation(Long articleId) throws DataAccessException {
		StringBuilder queryStr = new StringBuilder();
		queryStr.append(" SELECT supin.title,supin.filename,supin.filesize ");
		queryStr.append(" FROM supp_info supin JOIN ref_supp_info_type sit ON supin.supp_info_type_id = sit.supp_info_type_id ");
		queryStr.append("JOIN article art ON art.article_id = supin.ext_generic_id WHERE art.article_id = ? ");
		queryStr.append(" AND sit.supp_info_type = '" + Constants.INFO_TYPE_ARTICLE + "'");
		queryStr.append(" AND supin.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(queryStr.toString(), this, articleId);
	}

}
