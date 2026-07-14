package com.mps.common.bo.impl;

import java.time.LocalDate;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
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

@Service("ipChecker")
public class IPCheckerBOImpl implements IChecker {

	private static final Logger LOG = LogManager.getLogger(IPCheckerBOImpl.class);

	@Autowired
	private JournalService journalService;

	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {
		List<Subscription> subscriptions = null;
		if (!ScholarStorResourceAccessUtil.isValidInstitution(sto)) {
			return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
		}

		List<String> journalList = journalService.getJournalCodeList(resourceBean.getJournalId());

		if (sto.getSubscriptionSet() != null) {
			for (SubscriptionSet subSet : sto.getSubscriptionSet()) {
				subscriptions = subSet.getSubscriptions(SubscriptionSource.IP, SubscriptionScope.Journal);
				if (CollectionUtils.isEmpty(subscriptions)) {
					subscriptions = subSet.getSubscriptions(SubscriptionSource.IP, SubscriptionScope.All);
				} else {
					break;
				}
			}
		}

		if (subscriptions != null && !subscriptions.isEmpty()) {
			String actualDate = resourceBean.getPrintPubDate();
			for (Subscription subscription : subscriptions) {
				if (actualDate == null) {
					actualDate = resourceBean.getOnlinePubDate();
				}
				LOG.info("Subscription : " + subscription.getSubscriptionTypeCode());
				if (journalList.contains(subscription.getJournalCode())) {
					if (Constants.SUBSCRIPTION_TYPE_PERIOD_BASED.equals(subscription.getSubscriptionTypeCode()) || Constants.SUBSCRIPTION_TYPE_PERPETUAL.equals(subscription.getSubscriptionTypeCode())) {
						if ((ScholarStorResourceAccessUtil.getResourceValidity(subscription.getStartDate(), subscription.getEndDate(), actualDate))) {
							return ResourceStrategyStatus.IPCHECKER.getStrategyStatus();
						}
					}
				} else {
					if (Constants.SUBSCRIPTION_TYPE_INSTRIAL.equals(subscription.getSubscriptionTypeCode())) {
						if ((ScholarStorResourceAccessUtil.getResourceValidity(subscription.getStartDate(), subscription.getEndDate(), LocalDate.now()))) {
							return ResourceStrategyStatus.IPCHECKER.getStrategyStatus();
						}
					}
				}
			}
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}
}
