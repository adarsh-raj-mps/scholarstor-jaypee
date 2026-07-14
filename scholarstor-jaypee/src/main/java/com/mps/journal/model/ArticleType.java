package com.mps.journal.model;

import java.io.Serializable;

public class ArticleType implements Serializable {

	private static final long serialVersionUID = 1L;
	private Integer articleTypeId;
	private Integer publisherId;
	private String articleType;
	private String articleTypeCode;
	private String displayStatus;

	public Integer getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Integer parentId) {
		this.publisherId = parentId;
	}

	public String getArticleType() {
		return articleType;
	}

	public void setArticleType(String articleType) {
		this.articleType = articleType;
	}

	public String getArticleTypeCode() {
		return articleTypeCode;
	}

	public void setArticleTypeCode(String articleTypeCode) {
		this.articleTypeCode = articleTypeCode;
	}

	public Integer getArticleTypeId() {
		return articleTypeId;
	}

	public void setArticleTypeId(Integer articleTypeId) {
		this.articleTypeId = articleTypeId;
	}

	public String getDisplayStatus() {
		return displayStatus;
	}

	public void setDisplayStatus(String displayStatus) {
		this.displayStatus = displayStatus;
	}

}
