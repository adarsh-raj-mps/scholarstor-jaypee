package com.mps.common.bo.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.bo.IChecker;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.SubscriptionScope;
import com.mps.common.webapp.util.SubscriptionSource;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionSet;
import com.mps.journal.service.JournalService;

@Service("userChecker")
public class UserCheckerBOImpl implements IChecker {

	@Autowired
	private JournalService journalService;

	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {

		if (sto.getUser() != null) {
			List<Subscription> subscriptions = null;
			if (sto.getSubscriptionSet() != null) {
				for (SubscriptionSet subSet : sto.getSubscriptionSet()) {
					subscriptions = subSet.getSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal);
					if (subscriptions != null && !subscriptions.isEmpty()) {
						break;
					}
				}
			}

			List<String> journalList = journalService.getJournalCodeList(resourceBean.getJournalId());

			if (subscriptions != null && !subscriptions.isEmpty()) {
				for (Subscription sub : subscriptions) {
					if (journalList.contains(sub.getJournalCode()) && ScholarStorResourceAccessUtil.getResourceValidity(sub.getStartDate(), sub.getEndDate(), LocalDate.now())) {
						return ResourceStrategyStatus.USERCHECKER.getStrategyStatus();
					}
				}
			}
		}

		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}