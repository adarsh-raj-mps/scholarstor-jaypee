package com.mps.common.model;

import java.io.Serializable;

/**
 * @author k.ravresh
 * 
 * Generic class for loading loading most viewed Articles, Chapter, Videos etc.
 * artifactType is used to distinguish different type of artifacts   
 */

public class TopArtifactSearchDTO implements Serializable {

	private static final long serialVersionUID = 137150521290980729L;

	private String artifactType;
	private String url;
	private String authToken;
	private String moduleName;
	private String methodName;
	private String responseFormat;
	private String siteId;
	private String searchSegment;
	private String searchPeriod;
	private String searchDate;
	private String flatSearch;
	private String recordCount;

	public String getArtifactType() {
		return artifactType;
	}

	public void setArtifactType(String artifactType) {
		this.artifactType = artifactType;
	}

	public String getAuthToken() {
		return authToken;
	}

	public void setAuthToken(String authToken) {
		this.authToken = authToken;
	}

	public String getModuleName() {
		return moduleName;
	}

	public void setModuleName(String moduleName) {
		this.moduleName = moduleName;
	}

	public String getMethodName() {
		return methodName;
	}

	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}

	public String getResponseFormat() {
		return responseFormat;
	}

	public void setResponseFormat(String responseFormat) {
		this.responseFormat = responseFormat;
	}

	public String getSiteId() {
		return siteId;
	}

	public void setSiteId(String siteId) {
		this.siteId = siteId;
	}

	public String getSearchSegment() {
		return searchSegment;
	}

	public void setSearchSegment(String searchSegment) {
		this.searchSegment = searchSegment;
	}

	public String getSearchPeriod() {
		return searchPeriod;
	}

	public void setSearchPeriod(String searchPeriod) {
		this.searchPeriod = searchPeriod;
	}

	public String getSearchDate() {
		return searchDate;
	}

	public void setSearchDate(String searchDate) {
		this.searchDate = searchDate;
	}

	public String getFlatSearch() {
		return flatSearch;
	}

	public void setFlatSearch(String flatSearch) {
		this.flatSearch = flatSearch;
	}

	public String getRecordCount() {
		return recordCount;
	}

	public void setRecordCount(String recordCount) {
		this.recordCount = recordCount;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((searchSegment == null) ? 0 : searchSegment.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TopArtifactSearchDTO other = (TopArtifactSearchDTO) obj;
		if (searchSegment == null) {
			if (other.searchSegment != null)
				return false;
		} else if (!searchSegment.equals(other.searchSegment))
			return false;
		return true;
	}

}
