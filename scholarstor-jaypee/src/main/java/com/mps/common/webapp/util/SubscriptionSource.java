package com.mps.common.webapp.util;

import java.io.Serializable;

import com.mps.common.Constants;

public class SubscriptionSource implements Serializable {
	private static final long serialVersionUID = -5753755222453678692L;

	public static final SubscriptionSource All = new SubscriptionSource(Constants.SUBSCRIPTION_SOURCE_ALL);
	public static final SubscriptionSource IP = new SubscriptionSource(Constants.SUBSCRIPTION_SOURCE_IP);
	public static final SubscriptionSource Referral = new SubscriptionSource(Constants.SUBSCRIPTION_SOURCE_REF);
	public static final SubscriptionSource User = new SubscriptionSource(Constants.SUBSCRIPTION_SOURCE_USER);
	public static final SubscriptionSource Token = new SubscriptionSource(Constants.SUBSCRIPTION_SOURCE_TOKEN);

	public static final SubscriptionSource[] sources = { IP, Referral, User, Token };

	private final String myName; // for debug only

	private SubscriptionSource(String name) {
		myName = name;
	}

	@Override
	public String toString() {
		return myName;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((myName == null) ? 0 : myName.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (!(obj instanceof SubscriptionSource)) {
			return false;
		}
		SubscriptionSource other = (SubscriptionSource) obj;
		if (myName == null) {
			if (other.myName != null) {
				return false;
			}
		} else if (!myName.equals(other.myName)) {
			return false;
		}
		return true;
	}

	public static final SubscriptionSource getInstance(String name) {
		if (name == null) {
			return All;
		} else {
			if (Constants.SUBSCRIPTION_SOURCE_ALL.equalsIgnoreCase(name.trim())) {
				return IP;
			} else if (Constants.SUBSCRIPTION_SOURCE_REF.equalsIgnoreCase(name.trim())) {
				return Referral;
			} else if (Constants.SUBSCRIPTION_SOURCE_USER.equalsIgnoreCase(name.trim())) {
				return User;
			} else if (Constants.SUBSCRIPTION_SOURCE_TOKEN.equalsIgnoreCase(name.trim())) {
				return Token;
			} else {
				return All;
			}
		}
	}
}
