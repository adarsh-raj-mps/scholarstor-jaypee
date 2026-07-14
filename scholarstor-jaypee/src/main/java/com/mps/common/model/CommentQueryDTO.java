package com.mps.common.model;

import java.io.Serializable;

public class CommentQueryDTO implements Serializable {
	private static final long serialVersionUID = 328691553758808425L;

	private String url;
	private String apiKey;
	private String commentId;
	private String doi;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getApiKey() {
		return apiKey;
	}

	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public String getCommentId() {
		return commentId;
	}

	public void setCommentId(String commentId) {
		this.commentId = commentId;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

}
