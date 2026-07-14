package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.EventSeminar;

public interface EventSeminarDAO extends GenericDao<EventSeminar, Long> {

	public List<EventSeminar> getEvents(String publisherCode, String eventType, String eventFor, int count);

}
