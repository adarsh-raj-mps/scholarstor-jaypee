package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.AdvertisementImagesDao;
import com.mps.common.model.AdvertisementImages;

@Repository("AdvertisementImagesDao")
public class AdvertisementImagesDaoImpl extends GenericDaoImpl<AdvertisementImages, Long> implements AdvertisementImagesDao, RowMapper<AdvertisementImages> {

	public AdvertisementImagesDaoImpl() {
		super(AdvertisementImages.class);
	}

	@Override
	public String getTableName() {
		return "advertisement_images";
	}

	@Override
	public String getPrimaryKey() {
		return "banner_id";
	}

	@Override
	public String getFields() {
		return "publisher_id, img_name, banner_text";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public AdvertisementImages mapRow(ResultSet rs, int rowNum) throws SQLException {
		AdvertisementImages advertisementimages = new AdvertisementImages();
		advertisementimages.setAdwordId(rs.getLong("id"));
		advertisementimages.setPublisherId(rs.getLong("publisher_id"));
		advertisementimages.setPageType(rs.getString("page_type"));
		advertisementimages.setBannerType(rs.getString("banner_type"));
		advertisementimages.setJournalId(rs.getLong("journal_id"));
		advertisementimages.setAdwordFilename(rs.getString("adword_filename"));
		advertisementimages.setAdwordURL(rs.getString("adword_url"));
		advertisementimages.setAdwordContent(rs.getString("adword_content"));
		advertisementimages.setmAdwordContent(rs.getString("m_adword_content"));
		advertisementimages.setDisplayStatus(rs.getString("display_status"));
		return advertisementimages;
	}

	@Override
	public List<AdvertisementImages> getAllAdvertisementImages(String journalCode) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT ai.id, ai.publisher_id, ai.page_type, ai.banner_type, ai.journal_id, ai.adword_filename, ai.adword_url, ai.adword_content, ai.m_adword_content, ai.display_status, j.journal_code ");
		sb.append(" FROM advertisement_images ai, journal j ");
		sb.append(" WHERE j.journal_code = ? AND ai.journal_id = j.journal_id ");
		sb.append(" AND ai.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), this, journalCode);
	}
}
