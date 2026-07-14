package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.SocietyDAO;
import com.mps.common.model.Society;

@Repository("societyDao")
public class SocietyDAOImpl extends GenericDaoImpl<Society, Long> implements SocietyDAO, RowMapper<Society> {

	public SocietyDAOImpl() {
		super(Society.class);
	}

	@Override
	public String getTableName() {
		return "society";
	}

	@Override
	public String getPrimaryKey() {
		return "society_id";
	}

	@Override
	public String getFields() {
		return "publisher_id, society_title, society_logo, society_description";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + ", " + getFields();
	}

	@Override
	public Society mapRow(ResultSet rs, int rowNum) throws SQLException {
		Society society = new Society();
		society.setSocietyId(rs.getLong("society_id"));
		society.setPublisherId(rs.getLong("publisher_id"));
		society.setJournalId(rs.getLong("journal_id"));
		society.setSocietyTitle(rs.getString("society_title"));
		society.setSocietyLogo(rs.getString("society_logo"));
		society.setSocietyDescription(rs.getString("society_description"));
		society.setIsPrimary(rs.getString("is_primary"));
		return society;
	}

	@Override
	public List<Society> getSocietyDetailByJournalId(Long journalId) {
		StringBuilder sb = new StringBuilder("SELECT st.society_id, st.publisher_id, st.society_title, st.society_logo, st.society_description, rsj.journal_id, rsj.is_primary FROM society st, map_journal_society rsj ");
		sb.append("WHERE st.society_id = rsj.society_id AND rsj.journal_id = ? AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), this, journalId);
	}

}
