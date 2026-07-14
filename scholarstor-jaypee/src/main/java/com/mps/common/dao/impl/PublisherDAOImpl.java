package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.IPublisherDAO;
import com.mps.common.model.PublisherDTO;

@Repository("publisherDAO")
public class PublisherDAOImpl extends GenericDaoImpl<PublisherDTO, Long> implements IPublisherDAO, RowMapper<PublisherDTO> {

	public PublisherDAOImpl() {
		super(PublisherDTO.class);
	}

	@Override
	public String getTableName() {
		return "publisher";
	}

	@Override
	public String getPrimaryKey() {
		return "publisher_id";
	}

	@Override
	public String getFields() {
		return "publisher_name,publisher_code,publisher_description,email,country_id,state,city,address,contact_no,fax,pin_code,created_by,created_date,updated_by,updated_date,display_status";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public PublisherDTO mapRow(ResultSet rs, int arg1) throws SQLException {

		PublisherDTO publisher = new PublisherDTO();
		publisher.setPublisherId(rs.getString("publisher_id"));
		publisher.setPublisherName(rs.getString("publisher_name"));
		publisher.setPublisherCode(rs.getString("publisher_code"));
		publisher.setPublisherDescription(rs.getString("publisher_description"));
		publisher.setPublisherEmail(rs.getString("email"));
		publisher.setPublisherContact(rs.getString("contact_no"));
		publisher.setPublisherFaxno(rs.getString("fax"));
		publisher.setSkypeId(rs.getString("skype_id"));
		publisher.setFacebookProfile(rs.getString("facebook"));
		publisher.setLinkedinProfile(rs.getString("linkedin"));
		publisher.setTwitterProfile(rs.getString("twitter"));
		publisher.setInstagramProfile(rs.getString("instagram"));

		publisher.setHeaderLogo(rs.getString("publisherheader_logo"));
		publisher.setFooterLogo(rs.getString("publisherfooter_logo"));

		publisher.setPublisherAddress(rs.getString("address"));
		publisher.setPublisherCity(rs.getString("city"));
		publisher.setPublisherState(rs.getString("state"));
		publisher.setPublisherCountry(rs.getString("country_name"));
		publisher.setPublisherPincode(rs.getString("pin_code"));

		return publisher;

	}

	@Override
	@Transactional
	public List<PublisherDTO> getPublisherDetail() {
		StringBuilder sb = new StringBuilder("SELECT pub.publisher_id, pub.publisher_name, pub.publisher_code, pub.publisher_description, pub.email, pub.contact_no, pub.fax, pub.skype_id, pub.address, pub.city, pub.statepub.pin_code, pub.facebook, pub.instagram, pub.twitter, pub.linkedin, country.country_name, pub.publisherheader_logo, pub.publisherfooter_logo");
		sb.append(" FROM publisher pub LEFT JOIN ref_country AS country ON country.country_id = pub.country_id");
		return getJDBC().query(sb.toString(), this);
	}

	@Override
	@Transactional
	public List<PublisherDTO> getPublisherDetail(Long publisherId) {
		StringBuilder sb = new StringBuilder("SELECT pub.publisher_id, pub.publisher_name, pub.publisher_code, pub.publisher_description, pub.email, pub.contact_no, pub.fax, pub.skype_id, pub.facebook, pub.instagram, pub.twitter, pub.linkedin, pub.address, pub.city, pub.state, pub.pin_code, country.country_name, pub.publisherheader_logo, pub.publisherfooter_logo ");
		sb.append(" FROM publisher pub LEFT JOIN ref_country AS country ON country.country_id = pub.country_id where pub.publisher_id = ?");
		return getJDBC().query(sb.toString(), this, publisherId);
	}

	@Override
	@Transactional
	public List<String> getPublisherDetailWithRegion(long publisherId) {
		StringBuilder sb = new StringBuilder("SELECT regcountry.region_id FROM publisher pub LEFT JOIN ref_region_country_map AS regcountry ON regcountry.country_id = pub.country_id WHERE pub.publisher_id = ?");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), publisherId);
	}

	@Override
	public List<PublisherDTO> getPublisherDetailByCode(String publisherCode) {
		StringBuilder sb = new StringBuilder("SELECT pub.publisher_id, pub.publisher_name, pub.publisher_code, pub.publisher_description, pub.email, pub.contact_no, pub.fax, pub.skype_id, pub.facebook, pub.instagram, pub.twitter, pub.linkedin, pub.address, pub.city, pub.state, pub.pin_code, country.country_name, pub.publisherheader_logo, pub.publisherfooter_logo ");
		sb.append(" FROM publisher pub LEFT JOIN ref_country AS country ON country.country_id = pub.country_id where pub.publisher_code = ? AND pub.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), this, publisherCode);
	}

	@Override
	public long getPublisherIdByCode(String publisherCode) {
		StringBuilder sb = new StringBuilder("SELECT pub.publisher_id ");
		sb.append(" FROM publisher pub LEFT JOIN ref_country AS country ON country.country_id = pub.country_id where pub.publisher_code = ? AND pub.display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class), publisherCode);
	}

}