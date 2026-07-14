package com.mps.common.model;

import java.io.Serializable;

public class FacebookDTO implements Serializable {

	private static final long serialVersionUID = -5770509603793273041L;

	private String facebookPostsUrl;
	private String facebookAppId;
	private String facebookApiSecret;
	private String limit;
	private String pageId;

	public String getFacebookPostsUrl() {
		return facebookPostsUrl;
	}

	public void setFacebookPostsUrl(String facebookPostsUrl) {
		this.facebookPostsUrl = facebookPostsUrl;
	}

	public String getFacebookAppId() {
		return facebookAppId;
	}

	public void setFacebookAppId(String facebookAppId) {
		this.facebookAppId = facebookAppId;
	}

	public String getFacebookApiSecret() {
		return facebookApiSecret;
	}

	public void setFacebookApiSecret(String facebookApiSecret) {
		this.facebookApiSecret = facebookApiSecret;
	}

	public String getLimit() {
		return limit;
	}

	public void setLimit(String limit) {
		this.limit = limit;
	}

	public String getPageId() {
		return pageId;
	}

	public void setPageId(String pageId) {
		this.pageId = pageId;
	}

}
