package com.mps.common.enums;

public enum RuleMatchType {

	MATCH_TYPE_WILDCARD("wildcard"), DEFAULT_MATCH_TYPE("regex");

	private String matchType;

	RuleMatchType(final String matchType) {
		this.matchType = matchType;
	}

	public String getMatchType() {
		return matchType;
	}

}
