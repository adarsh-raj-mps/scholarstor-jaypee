/**
 *
 */
package com.mps.common.dao.impl;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.UserAccessAnalyticsDAO;
import com.mps.common.model.UserAccessAnalytics;

/**
 * @author Dharmendra.varshney
 *
 */
@Repository("userAccessAnalyticsDAO")
public class UserAccessAnalyticsDAOImpl extends GenericDaoImpl<UserAccessAnalytics, Serializable> implements UserAccessAnalyticsDAO {

	public UserAccessAnalyticsDAOImpl() {
		super(UserAccessAnalytics.class);

	}

	@Override
	public String getTableName() {
		String currentMonth = null;
		LocalDate currentDate = LocalDate.now();
		int month = currentDate.getMonthValue();
		currentMonth = (month < 10 ? Constants.SET_FLAG_0 : "") + month;
		int year = currentDate.getYear();
		return "user_tracking" + "_" + currentMonth + "_" + year;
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
	public int insertUserAccessAnalytics(UserAccessAnalytics userAccessAnalytics) {
		if(!userAccessAnalytics.getInstituteCode().equals(Constants.INSTITUTION_GNAME)) {
		if (userAccessAnalytics.getLoginFlag().equalsIgnoreCase(Constants.DISPLAY_STATUS_ACTIVE)) {
			if (loginCount(userAccessAnalytics) == Integer.parseInt(Constants.SET_FLAG_0)) {
				Object[] arguments = new Object[] { userAccessAnalytics.getPublisherId(), userAccessAnalytics.getUserType(), userAccessAnalytics.getUserId(), userAccessAnalytics.getSessionId(), userAccessAnalytics.getRemoteIp(), userAccessAnalytics.getRemoteIpInet(),
						userAccessAnalytics.getUserAgent(), userAccessAnalytics.getLoginTime(), userAccessAnalytics.getLoginStatus(), userAccessAnalytics.getCreatedDate() };
				String sb = new String("INSERT INTO " + getTableName() + "( publisher_id,user_type,user_id,session_id,remote_ip,remote_ip_inet,user_agent," + "login_time,login_status,created_date) VALUES (?,?,?,?,?,?,?,?,?,?)");
				return getJDBC().update(sb, arguments);
			} else {
				return Constants.LOOP_INT_0;
			}
		} else {
			int userTrackingId = getUserTrackingId(userAccessAnalytics);
			return getJDBC().update("UPDATE " + getTableName() + " SET logout_time=? WHERE user_tracking_id = ?", new Object[] { userAccessAnalytics.getLogoutTime(), userTrackingId });
		}
		}else {
			return Constants.LOOP_INT_0;
		}
			
	}

	public int getUserTrackingId(UserAccessAnalytics userAccessAnalytics) {
		StringBuilder sb = new StringBuilder("SELECT user_tracking_id FROM " + getTableName()+" WHERE user_id=? and session_id=?");
		List<Integer> userTrackingId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), userAccessAnalytics.getUserId(),userAccessAnalytics.getSessionId());
		if (userTrackingId != null && !userTrackingId.isEmpty()) {
			return userTrackingId.get(0);
		}else {
			return Constants.LOOP_INT_0;
		}
	}
	
	@Override
	public int updateUserAccessAnalytics(String sessionId) {
		return getJDBC().update("UPDATE " + getTableName() + " SET logout_time=? WHERE session_id = ?", new Object[] { LocalDateTime.now(), sessionId });

	}

	@Override
	public UserAccessAnalytics mapRow(ResultSet rs, int rowNum) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	private int loginCount(UserAccessAnalytics userAccessAnalytics) {
		if(!userAccessAnalytics.getInstituteCode().equals(Constants.INSTITUTION_GNAME)) {
		StringBuilder sb = new StringBuilder("SELECT count(*) FROM " + getTableName() + " WHERE user_id=? and session_id=?");
		List<Integer> userTrackingId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<Integer>(Integer.class), userAccessAnalytics.getUserId(), userAccessAnalytics.getSessionId());
		if (userTrackingId != null && !userTrackingId.isEmpty()) {
			return userTrackingId.get(0);
		}else {
			return Constants.LOOP_INT_0;
		}
		}else {
			return Constants.LOOP_INT_0;
		}
	}
}
