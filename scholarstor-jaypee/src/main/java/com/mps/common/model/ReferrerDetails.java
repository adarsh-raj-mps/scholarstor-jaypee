package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mps.journal.model.SubscriptionOrderDTO;

/**
 * @author Maheshwar.Prasad
 * @Referrer Details Fetch and Insert in DB 
 */

public class ReferrerDetails implements Serializable  {
	private static final long serialVersionUID = 3832626162173359411L;
	private Long id;
	private String refKey; // required
	private String refValue; // required
	private String baseUrl; // required
	private String code;
	private LocalDate createdDate;
	private String displayStatus ;
	private String accessSiteName ;
	

	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getRefKey() {
		return refKey;
	}
	public void setRefKey(String refKey) {
		this.refKey = refKey;
	}
	public String getRefValue() {
		return refValue;
	}
	public void setRefValue(String refValue) {
		this.refValue = refValue;
	}
	public String getBaseUrl() {
		return baseUrl;
	}
	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public LocalDate getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}
	public String getDisplayStatus() {
		return displayStatus;
	}
	public void setDisplayStatus(String displayStatus) {
		this.displayStatus = displayStatus;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public String getAccessSiteName() {
		return accessSiteName;
	}
	public void setAccessSiteName(String accessSiteName) {
		this.accessSiteName = accessSiteName;
	}
	

}
