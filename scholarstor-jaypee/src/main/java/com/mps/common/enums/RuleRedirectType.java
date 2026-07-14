package com.mps.common.enums;

public enum RuleRedirectType {

	TO_TYPE_REDIRECT("redirect"), TO_TYPE_PERMANENT_REDIRECT("permanent-redirect"), TO_TYPE_TEMPORARY_REDIRECT("temporary-redirect"), TO_TYPE_PRE_INCLUDE("pre-include"), TO_TYPE_POST_INCLUDE("post-include"), TO_TYPE_FORWARD("forward"), TO_TYPE_PASSTHROUGH("passthrough"), TO_TYPE_PROXY("proxy");

	private String redirectType;

	RuleRedirectType(final String redirectType) {
		this.redirectType = redirectType;
	}

	public String getRedirectType() {
		return redirectType;
	}

}
