package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.UserSavedSearchDAO;
import com.mps.common.model.UserSavedSearch;

@Repository("userSavedSearchDAO")
public class UserSavedSearchDAOImpl extends GenericDaoImpl<UserSavedSearch, Long> implements UserSavedSearchDAO, RowMapper<UserSavedSearch> {

	public UserSavedSearchDAOImpl() {
		super(UserSavedSearch.class);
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
	public UserSavedSearch mapRow(ResultSet rs, int rowNum) throws SQLException {
		UserSavedSearch userSavedSearch = new UserSavedSearch();
		userSavedSearch.setSearchKeyword(rs.getString("search_keyword"));
		userSavedSearch.setSearchFilter(rs.getString("search_filter"));
		userSavedSearch.setCreatedDate(rs.getString("created_date"));
		userSavedSearch.setSearchId(rs.getLong("search_id"));
		return userSavedSearch;
	}

	/* saved searches Details */
	@Override
	public List<UserSavedSearch> getSavedSearchesDetails(Long userId, int startCount, int itemPerPage) {
		StringBuilder sb = new StringBuilder("select DISTINCT(search_keyword),search_filter,created_date,search_id ");
		sb.append("FROM user_saved_search ");
		sb.append("where user_id =? order by search_id desc");
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}

		return getJDBC().query(sb.toString(), this, userId);

	}

	@Override
	public List<UserSavedSearch> getSaveSearchCount(Long userId) {
		StringBuilder sb = new StringBuilder("select * from  user_saved_search where user_id=?");
		return getJDBC().query(sb.toString(), this, userId);
	}

	@Override
	public List<UserSavedSearch> deleteSavedSearch(Long userId, Long searchId) {
		String deleteSQL = "DELETE FROM user_saved_search WHERE user_id = ? AND search_id= ?";
		getJDBC().update(deleteSQL, userId, searchId);
		return null;
	}

	@Override
	public int userSavedSearch(UserSavedSearch saveSearch) {
		String insertsql = "INSERT INTO user_saved_search (user_id,publisher_id,search_keyword,search_filter, created_by, updated_by) VALUES (?,?,?,?,?,?)";
		return getJDBC().update(insertsql, saveSearch.getUserId(), saveSearch.getPublisherId(), saveSearch.getSearchKeyword(), saveSearch.getSearchFilter(), saveSearch.getUserId(), saveSearch.getUserId());
	}
}
