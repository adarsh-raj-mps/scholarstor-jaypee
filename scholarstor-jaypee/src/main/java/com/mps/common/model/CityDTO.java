package com.mps.common.model;

import java.io.Serializable;
import java.util.Date;

public class CityDTO implements Serializable {
	private static final long serialVersionUID = -8819810421914076033L;

	private String cityId;
	private String cityName;
	private Integer stateId;
	private Date createdAt;
	private Date updatedAt;

	public String getCityId() {
		return cityId;
	}

	public void setCityId(String cityId) {
		this.cityId = cityId;
	}

	public String getCityName() {
		return cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}

	public Integer getStateId() {
		return stateId;
	}

	public void setStateId(Integer stateId) {
		this.stateId = stateId;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	@Override
	public String toString() {
		return "CityDTO [cityId=" + cityId + ", cityName=" + cityName + ", stateId=" + stateId + ", createdAt="
				+ createdAt + ", updatedAt=" + updatedAt + "]";
	}
	
	

}
