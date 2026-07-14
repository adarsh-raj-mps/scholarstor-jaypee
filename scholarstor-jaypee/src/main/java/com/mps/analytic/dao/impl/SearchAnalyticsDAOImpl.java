/**
 *
 */
package com.mps.analytic.dao.impl;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Repository;

import com.mps.analytic.dao.SearchAnalyticsDAO;
import com.mps.analytic.model.SearchAnalytics;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;

/**
 * @author shaweta.sharma
 *
 */
@Repository("searchAnalyticsDAO")
public class SearchAnalyticsDAOImpl extends GenericDaoImpl<SearchAnalytics, Serializable> implements SearchAnalyticsDAO {

	public SearchAnalyticsDAOImpl() {
		super(SearchAnalytics.class);

	}

	@Override
	public String getTableName() {

		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? Constants.SET_FLAG_0 : "") + month;
		int year = currentDate.getYear();

		return "search_tracking" + "_" + currentMonth + "_" + year;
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
	public SearchAnalytics mapRow(ResultSet arg0, int arg1) throws SQLException {

		return null;
	}

	@Override
	public int insertSearchAnalytics(SearchAnalytics searchAnalytics) {
		if(!searchAnalytics.getInstituteCode().equals(Constants.INSTITUTION_GNAME)) {
		Object[] arguments = new Object[] { searchAnalytics.getPublisherId(), searchAnalytics.getUserType(), searchAnalytics.getUserId(), searchAnalytics.getSessionId(), searchAnalytics.getSearchKeyword(), LocalDateTime.now() };
		String sb = new String("INSERT INTO " + getTableName() + " ( publisher_id,user_type,user_id,session_id,search_keyword,created_date) VALUES (?,?,?,?,?,?)");
		return getJDBC().update(sb, arguments);
		}else {
			return Constants.LOOP_INT_0;
		}
	}

}
