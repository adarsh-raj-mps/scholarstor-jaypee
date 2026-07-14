package com.mps.journal.model;

import java.io.Serializable;

public class ArticleVersionDTO implements Serializable {

	private static final long serialVersionUID = -5140635926346408961L;
	private Long articleId;
	private Long articleVersionId;
	private String articleUrl;
	private String versionCode;
	private String versionDescription;

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public Long getArticleVersionId() {
		return articleVersionId;
	}

	public void setArticleVersionId(Long articleVersionId) {
		this.articleVersionId = articleVersionId;
	}

	public String getArticleUrl() {
		return articleUrl;
	}

	public void setArticleUrl(String articleUrl) {
		this.articleUrl = articleUrl;
	}

	public String getVersionCode() {
		return versionCode;
	}

	public void setVersionCode(String versionCode) {
		this.versionCode = versionCode;
	}

	public String getVersionDescription() {
		return versionDescription;
	}

	public void setVersionDescription(String versionDescription) {
		this.versionDescription = versionDescription;
	}

}
