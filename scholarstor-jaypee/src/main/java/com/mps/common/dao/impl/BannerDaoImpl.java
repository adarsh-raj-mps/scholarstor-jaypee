package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.BannerDao;
import com.mps.common.model.Banner;

@Repository("bannerDao")
public class BannerDaoImpl extends GenericDaoImpl<Banner, Long> implements BannerDao, RowMapper<Banner> {

	public BannerDaoImpl() {
		super(Banner.class);
	}

	@Override
	public String getTableName() {
		return "banner";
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
	public Banner mapRow(ResultSet rs, int rowNum) throws SQLException {
		Banner banner = new Banner();
		banner.setBannerId(rs.getLong("id"));
		banner.setPublisherId(rs.getLong("publisher_id"));
		banner.setBannerImage(rs.getString("img_name"));
		banner.setBannerText(rs.getString("banner_text"));
		banner.setBannerURL(rs.getString("banner_url"));
		return banner;
	}

	@Override
	public List<Banner> getAllActiveBanners(String bannerType) {
		StringBuilder sb = new StringBuilder();
		
		sb.append("SELECT b.id, b.publisher_id, b.img_name, b.banner_text, b.banner_url FROM banner b, ref_banner_type rbt ");
		sb.append(" WHERE b.banner_type_id = rbt.banner_type_id");
		sb.append(" AND rbt.banner_type = ?");
		sb.append(" AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().query(sb.toString(), this, bannerType);
		
	
	}
	@Override
	public List<Banner> getAllActiveBannersForCipla(String bannerType) {
		StringBuilder sb = new StringBuilder();

	sb.append("SELECT b.id, b.publisher_id, b.img_name, b.banner_text, b.banner_url FROM banner b, speciality rbt ");
	sb.append(" WHERE b.generic_id = rbt.speciality_id");
	sb.append(" AND rbt.speciality_name = ?");
	sb.append(" AND b.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
	
	return getJDBC().query(sb.toString(), this, bannerType);

}
}
