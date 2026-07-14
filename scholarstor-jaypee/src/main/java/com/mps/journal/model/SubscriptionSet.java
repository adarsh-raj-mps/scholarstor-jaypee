package com.mps.journal.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mps.common.webapp.util.SubscriptionScope;
import com.mps.common.webapp.util.SubscriptionSource;

public class SubscriptionSet implements Serializable {

	private static final long serialVersionUID = 2431792710276648707L;

	private final Map<SubscriptionType, List<Subscription>> licenseMap = new HashMap<>();

	public Map<SubscriptionType, List<Subscription>> getLicenseMap() {
		return licenseMap;
	}

	public void setSubscriptions(SubscriptionSource source, SubscriptionScope scope, List<Subscription> licenses) {
		clearSubscriptions(source, scope);
		addSubscriptions(source, scope, licenses);
	}

	public void clearSubscriptions(SubscriptionSource source, SubscriptionScope scope) {
		if (scope.equals(SubscriptionScope.All) && source.equals(SubscriptionSource.All)) {
			getLicenseMap().clear();
		} else if (scope.equals(SubscriptionScope.All)) {

			for (SubscriptionScope subscriptionScope : SubscriptionScope.scopes) {
				if (!subscriptionScope.equals(SubscriptionScope.All)) {
					clearSubscriptions(source, subscriptionScope);
				}
			}
		} else if (source.equals(SubscriptionSource.All)) {
			for (SubscriptionSource subscriptionSource : SubscriptionSource.sources) {
				if (!subscriptionSource.equals(SubscriptionSource.All)) {
					clearSubscriptions(subscriptionSource, scope);
				}
			}
		} else {
			clearCached(source, scope);
		}

		SubscriptionType type = new SubscriptionType(source, scope);
		if (getLicenseMap().containsKey(type)) {
			getLicenseMap().remove(type);
		}
	}

	public List<Subscription> getSubscriptions(SubscriptionSource source, SubscriptionScope scope) {
		SubscriptionType type = new SubscriptionType(source, scope);
		if (getLicenseMap().containsKey(type)) {
			return getLicenseMap().get(type);
		} else if (source.equals(SubscriptionSource.All)) {
			List<Subscription> subscription = new ArrayList<>();
			for (SubscriptionSource subscriptionSource : SubscriptionSource.sources) {
				if (!subscriptionSource.equals(SubscriptionSource.All)) {
					subscription.addAll(getSubscriptions(subscriptionSource, scope));
				}
			}
			getLicenseMap().put(type, subscription);
			return subscription;
		} else if (scope.equals(SubscriptionScope.All)) {
			List<Subscription> subscriptions = new ArrayList<>();
			for (SubscriptionScope subscriptionScope : SubscriptionScope.scopes) {
				if (!subscriptionScope.equals(SubscriptionScope.All)) {
					subscriptions.addAll(getSubscriptions(source, subscriptionScope));
				}
			}
			getLicenseMap().put(type, subscriptions);
			return subscriptions;
		} else {
			return new ArrayList<>(0);
		}
	}

	public void addSubscriptions(SubscriptionSource source, SubscriptionScope scope, List<Subscription> subscriptions) {
		SubscriptionType type = new SubscriptionType(source, scope);

		clearCached(source, scope);

		if (getLicenseMap().containsKey(type)) {
			(getLicenseMap().get(type)).addAll(subscriptions);
		} else {
			getLicenseMap().put(type, subscriptions);
		}
	}

	private void clearCached(SubscriptionSource source, SubscriptionScope scope) {
		// clear out cached grouping lists which may need to contain this list
		SubscriptionType allType = new SubscriptionType(SubscriptionSource.All, SubscriptionScope.All);
		if (getLicenseMap().containsKey(allType)) {
			getLicenseMap().remove(allType);
		}
		allType = new SubscriptionType(SubscriptionSource.All, scope);
		if (getLicenseMap().containsKey(allType)) {
			getLicenseMap().remove(allType);
		}
		allType = new SubscriptionType(source, SubscriptionScope.All);
		if (getLicenseMap().containsKey(allType)) {
			getLicenseMap().remove(allType);
		}
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();

		sb.append("Flagged Sources: ");
		sb.append("\n");
		sb.append("License Set: ");
		sb.append(getLicenseMap().toString());
		sb.append("\n");

		return sb.toString();
	}

	private static class SubscriptionType extends ArrayList<Object> {

		private static final long serialVersionUID = -52280792070039525L;

		public SubscriptionType(SubscriptionSource source, SubscriptionScope scope) {
			super(2);
			super.add(source);
			super.add(scope);
		}

	}
}
