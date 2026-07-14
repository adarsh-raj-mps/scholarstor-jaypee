package com.mps.common.dao;

import java.util.List;

import com.mps.journal.model.Subscription;

public interface IUserSubscriptionDao extends GenericDao<Subscription, Long> {
	List<Subscription> getUserSubscription(Long userId);

	List<Subscription> getInstituteSubscription(long instituteId);
}
