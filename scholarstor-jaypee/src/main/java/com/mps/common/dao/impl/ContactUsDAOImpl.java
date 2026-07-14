package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.ContactUsDAO;
import com.mps.common.model.ContactUs;

@Repository("contactUsDAO")
public class ContactUsDAOImpl extends GenericDaoImpl<ContactUs, Long> implements ContactUsDAO, RowMapper<ContactUs> {

	public ContactUsDAOImpl() {
		super(ContactUs.class);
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
	public ContactUs mapRow(ResultSet arg0, int arg1) throws SQLException {
		return null;
	}

	@Override
	public int saveContactUsForm(ContactUs contactUs) throws DataAccessException {
		String insertsql = "INSERT INTO contactus_track (publisher_id, name, email, contact, message, company, created_by) VALUES (?,?,?,?,?,?,?)";
		return getJDBC().update(insertsql, new Object[] { contactUs.getPublisherId(), contactUs.getName(), contactUs.getEmail(), contactUs.getPhoneNumber(), contactUs.getMessage(), contactUs.getCompany(), contactUs.getCreatedBy() });
	}

}
