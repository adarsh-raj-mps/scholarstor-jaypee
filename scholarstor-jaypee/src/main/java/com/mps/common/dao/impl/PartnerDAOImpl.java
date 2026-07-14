package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.PartnerDAO;
import com.mps.common.model.Partner;

@Repository("partnerDAO")
public class PartnerDAOImpl extends GenericDaoImpl<Partner, Long> implements PartnerDAO, RowMapper<Partner> {

	public PartnerDAOImpl() {
		super(Partner.class);
	}

	@Override
	public String getTableName() {
		return "partner";
	}

	@Override
	public String getPrimaryKey() {
		return "partner_id";
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public Partner mapRow(ResultSet rs, int rowNum) throws SQLException {
		Partner partner = new Partner();
		partner.setPartnerId(rs.getString("partner_id"));
		partner.setLogo(rs.getString("partner_logo"));
		partner.setName(rs.getString("partner_name"));
		partner.setDescription(rs.getString("partner_description"));
		partner.setEmail(rs.getString("email"));
		partner.setUrl(rs.getString("url"));
		partner.setContact(rs.getString("contact_no"));
		partner.setFaxNo(rs.getString("fax"));
		partner.setSkypeId(rs.getString("skype_id"));
		partner.setFacebookProfile(rs.getString("facebook"));
		partner.setInstagramProfile(rs.getString("instagram"));
		partner.setTwitterProfile(rs.getString("twitter"));
		partner.setLinkedinProfile(rs.getString("linkedin"));

		partner.setAddress(rs.getString("address"));
		partner.setCity(rs.getString("city"));
		partner.setState(rs.getString("state"));
		partner.setCountry(rs.getString("country_name"));
		partner.setPincode(rs.getString("pin_code"));
		partner.setRegion(rs.getString("region"));
		return partner;
	}

	@Override
	public List<Partner> getPartners(String countryCode, int startCount, int itemPerPage) {
		StringBuilder sb = new StringBuilder("SELECT pn.partner_id, pn.partner_logo, pn.partner_name, pn.partner_description, pn.email, pn.url, pn.contact_no, pn.fax, pn.skype_id, pn.address, ");
		sb.append("pn.city, pn.state, pn.pin_code, pn.facebook, pn.instagram, pn.twitter, pn.linkedin, country.country_name, pn.region ");
		sb.append("FROM partners pn JOIN ref_country country ON country.country_id = pn.country_id WHERE pn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (!"all".equals(countryCode)) {
			sb.append("AND pn.region = ?");
			if (itemPerPage != 0) {
				sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
			}
			return getJDBC().query(sb.toString(), this, countryCode);
		} else {
			if (itemPerPage != 0) {
				sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
			}
			return getJDBC().query(sb.toString(), this);
		}
	}

	@Override
	public List<String> getPartnersRegion() {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT region FROM partners WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class));
	}

	@Override
	public int getPartnerCount(String countryCode) {
		StringBuilder sb = new StringBuilder("SELECT COUNT(*) ");
		sb.append("FROM partners pn JOIN ref_country country ON country.country_id = pn.country_id WHERE pn.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		if (!"all".equals(countryCode)) {
			sb.append("AND pn.region = ?");
			List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), countryCode);
			if (count != null && !count.isEmpty()) {
				return count.get(0);
			}
			return 0;
		} else {
			List<Integer> count = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class));
			if (count != null && !count.isEmpty()) {
				return count.get(0);
			}
			return 0;
		}
	}

}
