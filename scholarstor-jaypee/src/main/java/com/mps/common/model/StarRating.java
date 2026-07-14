package com.mps.common.model;

import java.io.Serializable;

public class StarRating implements Serializable {

	private static final long serialVersionUID = 1L;

	private Integer userId;
	private Integer publisherId;
	private Integer ratingTypeId;
	private Long genericId;
	private String ratingValue;
	private Integer createdBy;
	private Integer updatedBy;
	private String ratingType;

	public Integer getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Integer createdBy) {
		this.createdBy = createdBy;
	}

	public Integer getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(Integer updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Integer publisherId) {
		this.publisherId = publisherId;
	}

	public Integer getRatingTypeId() {
		return ratingTypeId;
	}

	public void setRatingTypeId(Integer ratingTypeId) {
		this.ratingTypeId = ratingTypeId;
	}

	public Long getGenericId() {
		return genericId;
	}

	public void setGenericId(Long genericId) {
		this.genericId = genericId;
	}

	public String getRatingValue() {
		return ratingValue;
	}

	public void setRatingValue(String ratingValue) {
		this.ratingValue = ratingValue;
	}

	public String getRatingType() {
		return ratingType;
	}

	public void setRatingType(String ratingType) {
		this.ratingType = ratingType;
	}

}
