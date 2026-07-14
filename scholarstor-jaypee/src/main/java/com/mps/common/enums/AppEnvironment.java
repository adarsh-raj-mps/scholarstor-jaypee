package com.mps.common.enums;

public enum AppEnvironment {

	LIVE("live"), QA("qa"), DEV("dev");

	private String environmentType;

	AppEnvironment(final String environmentType) {
		this.environmentType = environmentType;
	}

	public String getEnvironmentType() {
		return environmentType;
	}

}
