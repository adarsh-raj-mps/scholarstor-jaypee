package com.mps.common.webapp.util;

import java.io.Serializable;
import java.util.Objects;

public class SubscriptionScope implements Serializable {
	private static final long serialVersionUID = -8960086129462289864L;

	public static final SubscriptionScope All = new SubscriptionScope("All");
	public static final SubscriptionScope Journal = new SubscriptionScope("Journal");
	public static final SubscriptionScope Article = new SubscriptionScope("Article");
	public static final SubscriptionScope[] scopes = { Journal, Article };

	private final String myName; // for debug only

	private SubscriptionScope(String name) {
		myName = name;
	}

	@Override
	public String toString() {
		return myName;
	}

	// -------------------------------------
	@Override
	public int hashCode() {
		return Objects.hash(this.myName);

	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (!(obj instanceof SubscriptionScope)) {
			return false;
		}
		SubscriptionScope other = (SubscriptionScope) obj;
		return Objects.equals(this.myName, other.myName);
	}

	public static final SubscriptionScope getInstance(String name) {
		if (name == null) {
			return All;
		} else if (name.trim().equalsIgnoreCase("journal")) {
			return Journal;
		} else if (name.trim().equalsIgnoreCase("article")) {
			return Article;
		} else {
			return All;
		}
	}
}
