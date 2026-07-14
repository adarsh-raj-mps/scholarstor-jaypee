package com.mps.common.enums;

public enum SocialProvider {
	FACEBOOK("facebook"), TWITTER("twitter"), GOOGLE("google");

	private String providerType;

	SocialProvider(final String providerType) {
		this.providerType = providerType;
	}

	public String getProviderType() {
		return providerType;
	}

}
