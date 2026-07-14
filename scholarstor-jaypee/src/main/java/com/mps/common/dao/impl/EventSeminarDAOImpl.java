package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.EventSeminarDAO;
import com.mps.common.model.EventSeminar;

@Repository("eventSeminarDao")
public class EventSeminarDAOImpl extends GenericDaoImpl<EventSeminar, Long> implements EventSeminarDAO, RowMapper<EventSeminar> {

	public EventSeminarDAOImpl() {
		super(EventSeminar.class);
	}

	@Override
	public String getTableName() {
		return "event_seminar";
	}

	@Override
	public String getPrimaryKey() {
		return "event_seminar_id";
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
	public EventSeminar mapRow(ResultSet rs, int rowNum) throws SQLException {
		EventSeminar eventSeminar = new EventSeminar();
		eventSeminar.setEventSeminarId(String.valueOf(rs.getInt("event_seminar_id")));
		eventSeminar.setEventType(rs.getString("event_type"));
		eventSeminar.setPublisherId(rs.getLong("publisher_id"));
		eventSeminar.setTitle(rs.getString("title"));
		eventSeminar.setImageName(rs.getString("image_name"));
		eventSeminar.setDescription(rs.getString("description"));
		eventSeminar.setUrl(rs.getString("event_url"));
		eventSeminar.setLocation(rs.getString("location"));
		eventSeminar.setCountry(rs.getString("country_name"));
		eventSeminar.setStartDate(rs.getObject("start_date", LocalDateTime.class));
		eventSeminar.setEndDate(rs.getObject("end_date", LocalDateTime.class));
		return eventSeminar;
	}

	@Override
	public List<EventSeminar> getEvents(String publisherCode, String eventType, String eventFor, int count) {
		StringBuilder sb = new StringBuilder("SELECT evs.event_seminar_id, evs.event_type, pub.publisher_id, evs.title,evs.image_name, evs.description, evs.event_url, evs.event_for, evs.location, ");
		sb.append("rc.country_name country_name, evs.start_date, evs.end_date FROM event_seminar evs, ref_country rc, publisher pub ");
		sb.append("WHERE rc.country_id = evs.country_id AND evs.publisher_id = pub.publisher_id AND pub.publisher_code = ? ");
		sb.append("AND evs.event_type = ? ");
		sb.append("AND evs.event_for = ? ");
		sb.append("AND evs.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ORDER BY evs.updated_date DESC");

		if (count != 0) {
			sb.append(" LIMIT " + count);
		}

		return getJDBC().query(sb.toString(), this, publisherCode, eventType, eventFor);
	}
}
