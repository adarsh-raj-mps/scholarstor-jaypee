package com.mps.common.model;

import java.io.Serializable;

public class RedirectRule implements Serializable {
	private static final long serialVersionUID = 6920791725792200624L;

	private Integer redirectRuleId;
	private String redirectType;
	private String matchType;
	private String last;
	private String from;
	private String to;
	private boolean encodeURL;

	public Integer getRedirectRuleId() {
		return redirectRuleId;
	}

	public void setRedirectRuleId(Integer redirectRuleId) {
		this.redirectRuleId = redirectRuleId;
	}

	public String getRedirectType() {
		return redirectType;
	}

	public void setRedirectType(String redirectType) {
		this.redirectType = redirectType;
	}

	public String getMatchType() {
		return matchType;
	}

	public void setMatchType(String matchType) {
		this.matchType = matchType;
	}

	public String getLast() {
		return last;
	}

	public void setLast(String last) {
		this.last = last;
	}

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public boolean isEncodeURL() {
		return encodeURL;
	}

	public void setEncodeURL(boolean encodeURL) {
		this.encodeURL = encodeURL;
	}

}
