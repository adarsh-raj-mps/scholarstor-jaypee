package com.mps.journal.dao;

import java.util.List;

import com.mps.common.dao.GenericDao;
import com.mps.common.model.UserSubscriptionDTO;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionDTO;

public interface SubscriptionDao extends GenericDao<Subscription, Long> {
	List<Subscription> getSubscription(String csinstitueId);

	int[] subscriptionInsertion(List<SubscriptionDTO> journalSubsciptionDTOList, Long userId);

	List<UserSubscriptionDTO> getUserSubscriptions(Long userId);

	int getIssueCount(String jcode);

	List<SubscriptionDTO> getSubscriptionDetails(String jcode, String countryCode);

}
