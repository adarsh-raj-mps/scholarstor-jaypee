package com.mps.common.model;

import java.io.Serializable;

public class StaticPages implements Serializable {

	private static final long serialVersionUID = -2284219623097897322L;

	private String pageTitle;
	private String pageUrl;
	private String pageStatus;

	public String getPageTitle() {
		return pageTitle;
	}

	public void setPageTitle(String pageTitle) {
		this.pageTitle = pageTitle;
	}

	public String getPageUrl() {
		return pageUrl;
	}

	public void setPageUrl(String pageUrl) {
		this.pageUrl = pageUrl;
	}

	public String getPageStatus() {
		return pageStatus;
	}

	public void setPageStatus(String pageStatus) {
		this.pageStatus = pageStatus;
	}

}
