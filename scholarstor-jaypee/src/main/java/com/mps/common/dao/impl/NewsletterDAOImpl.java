package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.NewsletterDAO;
import com.mps.common.model.Newsletter;

@Repository("newsletterDao")
public class NewsletterDAOImpl extends GenericDaoImpl<Newsletter, Long> implements NewsletterDAO, RowMapper<Newsletter> {

	public NewsletterDAOImpl() {
		super(Newsletter.class);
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
	public Newsletter mapRow(ResultSet rs, int rowNum) throws SQLException {
		Newsletter newsletter = new Newsletter();
		newsletter.setNewsletterId(rs.getString("newsletterid"));
		newsletter.setUserName(rs.getString("username"));
		newsletter.setEmailId(rs.getString("emailid"));
		return newsletter;
	}

	@Override
	public int saveNewsletter(Newsletter newsletter) throws DataAccessException {
		boolean userEmailExists = false;
		Integer count = getJDBC().queryForObject("SELECT count(newsletterid) FROM newsletter where username = ? or emailid = ?", new String[] { newsletter.getUserName(), newsletter.getEmailId() }, Integer.class);
		if (count.intValue() > 0) {
			userEmailExists = true;
		}

		if (userEmailExists) {
			return 1;
		} else {
			if (newsletter.isCiplaUser() != null && newsletter.isCiplaUser().equalsIgnoreCase("Y")) {
				StringBuilder sb = new StringBuilder("INSERT INTO newsletter (username,emailid,cipla_user,active_status) VALUES (?,?,?,?)");
				getJDBC().update(sb.toString(), new Object[] { newsletter.getUserName(), newsletter.getEmailId(), newsletter.isCiplaUser(), newsletter.getStatus() });
				return 0;
			} else {
				StringBuilder sb = new StringBuilder("INSERT INTO newsletter (username,emailid,active_status) VALUES (?,?,?)");
				getJDBC().update(sb.toString(), new Object[] { newsletter.getUserName(), newsletter.getEmailId(), newsletter.getStatus() });
				return 0;
			}
		}
	}
}
