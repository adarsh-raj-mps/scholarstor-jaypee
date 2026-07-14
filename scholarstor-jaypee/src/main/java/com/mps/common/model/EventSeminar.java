package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class EventSeminar implements Serializable {

	private static final long serialVersionUID = -2282838507776159148L;

	private String eventSeminarId;
	private String eventType;
	private String eventFor;
	private long publisherId;
	private String title;
	private String imageName;
	private String description;
	private String url;
	private String location;
	private String country;
	private LocalDateTime startDate;
	private LocalDateTime endDate;
	private String createdBy;
	private String updatedBy;
	private int displayStatus;
	private String start;
	private String end;

	public String getEventSeminarId() {
		return eventSeminarId;
	}

	public void setEventSeminarId(String eventSeminarId) {
		this.eventSeminarId = eventSeminarId;
	}

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(long publisherId) {
		this.publisherId = publisherId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getImageName() {
		return imageName;
	}

	public void setImageName(String imageName) {
		this.imageName = imageName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public LocalDateTime getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDateTime startDate) {
		this.startDate = startDate;
	}

	public LocalDateTime getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDateTime endDate) {
		this.endDate = endDate;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public int getDisplayStatus() {
		return displayStatus;
	}

	public void setDisplayStatus(int displayStatus) {
		this.displayStatus = displayStatus;
	}

	public String getStart() {
		return start;
	}

	public void setStart(String start) {
		this.start = start;
	}

	public String getEnd() {
		return end;
	}

	public void setEnd(String end) {
		this.end = end;
	}
	public String getEventFor() {
		return eventFor;
	}

	public void setEventFor(String eventFor) {
		this.eventFor = eventFor;
	}

}
