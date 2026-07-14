package com.mps.common.model;

import java.io.Serializable;

public class NewsFeatureDTO implements Serializable {

	private static final long serialVersionUID = 7023377833472602286L;

	private String newsFeatureId;
	private String jCode;
	private String publishedDate;
	private String archivekey;
	private String archiveValue;

	public String getNewsFeatureId() {
		return newsFeatureId;
	}

	public void setNewsFeatureId(String newsFeatureId) {
		this.newsFeatureId = newsFeatureId;
	}

	public String getjCode() {
		return jCode;
	}

	public void setjCode(String jCode) {
		this.jCode = jCode;
	}

	public String getPublishedDate() {
		return publishedDate;
	}

	public void setPublishedDate(String publishedDate) {
		this.publishedDate = publishedDate;
	}

	public String getArchivekey() {
		return archivekey;
	}

	public void setArchivekey(String archivekey) {
		this.archivekey = archivekey;
	}

	public String getArchiveValue() {
		return archiveValue;
	}

	public void setArchiveValue(String archiveValue) {
		this.archiveValue = archiveValue;
	}

}
