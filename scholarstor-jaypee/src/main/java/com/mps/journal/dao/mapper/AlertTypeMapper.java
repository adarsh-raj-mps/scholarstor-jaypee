package com.mps.journal.dao.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.mps.common.model.AlertType;

public class AlertTypeMapper implements RowMapper<AlertType> {

	@Override
	public AlertType mapRow(ResultSet res, int len) throws SQLException {
		AlertType alertType = new AlertType();
		alertType.setAlertTypeId(res.getLong("alert_type_id"));
		alertType.setAlertType(res.getString("alert_type"));
		return alertType;
	}

}
