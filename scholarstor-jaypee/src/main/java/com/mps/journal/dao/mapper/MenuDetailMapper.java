package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.MenuDetail;

public class MenuDetailMapper implements RowMapper<MenuDetail> {

	@Override
	public MenuDetail mapRow(ResultSet rs, int len) throws SQLException {
		MenuDetail menuDetail = new MenuDetail();
		menuDetail.setMenuId(rs.getInt("menu_id"));
		menuDetail.setMenuTitle(rs.getString("menu_title"));
		menuDetail.setArticleTypeId(rs.getInt("taxonomy_id"));
		menuDetail.setStaticPageId(rs.getInt("static_page_id"));
		menuDetail.setParentMenuId(rs.getInt("parent_menu_id"));
		menuDetail.setMenuStatus(rs.getString("menu_status"));
		menuDetail.setMenuUrl(rs.getString("menu_url"));
		menuDetail.setMenuOrder(rs.getInt("menu_order"));
		menuDetail.setMenuType(rs.getString("menu_type"));
		menuDetail.setMenuCategory(rs.getString("menu_category"));
		return menuDetail;
	}
}
