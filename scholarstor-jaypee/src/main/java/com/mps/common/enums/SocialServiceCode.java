package com.mps.common.enums;

/*
 * Enum for AddThis Service codes
 */
public enum SocialServiceCode {

	FACEBOOK("facebook", "Facebook"),
	TWITTER("twitter", "Twitter"),
	LINKEDIN("linkedin", "LinkedIn"),
	PINTEREST("pinterest", "Pinterest"),
	MENDELEY("mendeley", "Mendeley"),
	CITEULIKE("citeulike", "CiteULike"),
	RESEARCHGATE("researchgate", "ResearchGate"),
	BAIDU("baidu", "Baidu"),
	REDDIT("reddit", "Reddit");

	private String serviceCode;
	private String serviceLabel;

	SocialServiceCode(final String serviceCode, final String serviceLabel) {
		this.serviceCode = serviceCode;
		this.serviceLabel = serviceLabel;
	}

	public String getServiceCode() {
		return serviceCode;
	}

	public String getServiceLabel() {
		return serviceLabel;
	}

}
