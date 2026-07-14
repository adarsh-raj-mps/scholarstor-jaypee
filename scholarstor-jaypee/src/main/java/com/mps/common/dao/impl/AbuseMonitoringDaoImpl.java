package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.AbuseMonitoringDao;
import com.mps.common.model.AbuseMonitoring;
import com.mps.common.model.AbuseMonitoringRule;
import com.mps.common.model.SessionData;

@Repository("AbuseMonitoringDao")
public class AbuseMonitoringDaoImpl extends GenericDaoImpl<AbuseMonitoring, Long> implements AbuseMonitoringDao {

	public AbuseMonitoringDaoImpl() {
		super(AbuseMonitoring.class);

	}

	@Override
	public int insertAbuseData(AbuseMonitoring abusemonitoring) {
		StringBuilder sql = new StringBuilder("INSERT INTO abuse_monitoring(session_id,user_id,ip_address,created,hitcount,abuse_type)VALUES (?,?,?,?,?,?)");
		return getJDBC().update(sql.toString(), new Object[] { abusemonitoring.getSessionId(), abusemonitoring.getUserId(), abusemonitoring.getIpAddress(), abusemonitoring.getCreated(), abusemonitoring.getHitCount(), abusemonitoring.getAbuseType() });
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
	public AbuseMonitoring mapRow(ResultSet rs, int column) throws SQLException {

		return null;
	}

	@Override
	public int insertSessionDetail(SessionData sessionData) {
		StringBuilder sql = new StringBuilder("INSERT INTO session_info(sessionid,userid,ipAddress,devicetype,createdtime,updatetime,hitcount,remarks)VALUES (?,?,?,?,?,?,?,?)");
		return getJDBC().update(sql.toString(), new Object[] { sessionData.getSessionID(), sessionData.getUserId(), sessionData.getIpAddress(), sessionData.getDevicetype(), sessionData.getCreatedDateTime(), sessionData.getUpdateTime(), sessionData.getCount(), sessionData.getRemarks() });
	}

	@Override
	public Integer hitCount(int minutes) {
		StringBuilder sql = new StringBuilder("SELECT count(distinct(sessionid)) as sessioncreated FROM  session_info WHERE createdtime BETWEEN   (NOW()-INTERVAL ? MINUTE ) AND NOW() and userid is not null");
		try {

			Integer sessionDetail = getJDBC().queryForObject(sql.toString(), new Object[] { minutes }, Integer.class);
			return (sessionDetail != null ? sessionDetail : 0);
		}

		catch (EmptyResultDataAccessException e) {
			return 0;
		}
	}

	@Override
	public Integer hitCountInfo(int seconds, String ipAddress, String type) {

		StringBuilder sql = new StringBuilder();

		if (type.equalsIgnoreCase(Constants.DEVICE)) {
			sql.append("SELECT count(distinct ?) as accessInfo FROM  session_info WHERE createdtime BETWEEN   (NOW()-INTERVAL ? MINUTE ) AND NOW() and ipAddress = ?");
			sql.append(" Group by " + type);
		}

		else {
			sql.append("SELECT count(?) as accessInfo FROM  session_info WHERE createdtime BETWEEN   (NOW()-INTERVAL ? MINUTE ) AND NOW() and ipAddress = ?");

		}
		try {
			Integer sessionDetail = getJDBC().queryForObject(sql.toString(), new Object[] { type, seconds, ipAddress }, Integer.class);
			return (sessionDetail != null ? sessionDetail : 0);
		}

		catch (EmptyResultDataAccessException e) {
			return 0;
		}
	}

	@Override
	public List<AbuseMonitoringRule> abuseMonitoringRuleList() {
		StringBuilder sql = new StringBuilder("select 	rule_id,rule_code,rule,	number_of_hits_allowed,time,status from monitoring_rules where status= " + Constants.DISPLAY_STATUS_ACTIVE);
		List<AbuseMonitoringRule> sessionDetail = getJDBC().query(sql.toString(), new RowMapper<AbuseMonitoringRule>() {
			@Override
			public AbuseMonitoringRule mapRow(ResultSet rs, int rownumber) throws SQLException {
				AbuseMonitoringRule abuseMonitoringRule = new AbuseMonitoringRule();
				abuseMonitoringRule.setRuleId(rs.getInt("rule_id"));
				abuseMonitoringRule.setRuleCode(rs.getString("rule_code"));
				abuseMonitoringRule.setRuleDetail(rs.getString("rule"));
				abuseMonitoringRule.setHitsAllowed(rs.getInt("number_of_hits_allowed"));
				abuseMonitoringRule.setTimeUnit(rs.getInt("time"));
				return abuseMonitoringRule;
			}
		});
		if (!CollectionUtils.isEmpty(sessionDetail)) {
			return sessionDetail;
		} else {
			return null;
		}
	}

}
