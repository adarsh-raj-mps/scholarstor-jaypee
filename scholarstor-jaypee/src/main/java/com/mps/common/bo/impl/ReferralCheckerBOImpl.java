package com.mps.common.bo.impl;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

@Service("httpRefererChecker")
public class ReferralCheckerBOImpl implements IChecker {

	private static final Logger log = LogManager.getLogger(ReferralCheckerBOImpl.class);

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
				subscriptions = subSet.getSubscriptions(SubscriptionSource.Referral, SubscriptionScope.Journal);
				if (CollectionUtils.isEmpty(subscriptions)) {
					subscriptions = subSet.getSubscriptions(SubscriptionSource.Referral, SubscriptionScope.All);
				} else {
					break;
				}
			}
		}

		if (subscriptions != null) {
			String actualDate = resourceBean.getPrintPubDate();
			for (Subscription subscription : subscriptions) {
				if (actualDate == null) {
					actualDate = resourceBean.getOnlinePubDate();
				}
				log.info("Subscription : " + subscription.getSubscriptionTypeCode());

				if (journalList.contains(subscription.getJournalCode())) {
					if (!"PERPETUAL".equals(subscription.getSubscriptionTypeCode())) {
						if (!"A_UPTO_LAST_X_YEAR".equals(subscription.getSubscriptionTypeCode())) {
							if ((ScholarStorResourceAccessUtil.getResourceValidity(subscription.getStartDate(), subscription.getEndDate(), actualDate))) {
								return ResourceStrategyStatus.HTTPREFERERCHECKER.getStrategyStatus();
							}
						} else {
							subscription.setEndDate(LocalDate.parse(getEndDateInString(subscription.getDuration())));
							if ((ScholarStorResourceAccessUtil.getResourceValidity(subscription.getStartDate(), subscription.getEndDate(), actualDate))) {
								return ResourceStrategyStatus.HTTPREFERERCHECKER.getStrategyStatus();
							}
						}
					} else {
						if ((ScholarStorResourceAccessUtil.getResourceValidity(subscription.getStartDate(), subscription.getEndDate(), actualDate))) {
							return ResourceStrategyStatus.HTTPREFERERCHECKER.getStrategyStatus();
						}
					}
				} else {
					if ("INSTRIAL".equals(subscription.getSubscriptionTypeCode())) {
						if ((ScholarStorResourceAccessUtil.getResourceValidity(subscription.getStartDate(), subscription.getEndDate(), LocalDate.now()))) {
							return ResourceStrategyStatus.HTTPREFERERCHECKER.getStrategyStatus();
						}
					}
				}
			}
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

	private String getEndDateInString(int duration) {
		Calendar now = Calendar.getInstance();
		now.add(Calendar.YEAR, -duration);
		StringBuilder sb = new StringBuilder();
		int year = now.get(Calendar.YEAR);
		sb.append(year);
		int month = now.get(Calendar.MONTH) + 1;
		if (month < 10) {
			sb.append("-0" + month);
		} else {
			sb.append("-" + month);
		}
		int day = now.get(Calendar.DATE);
		if (day < 10) {
			sb.append("-0" + day);
		} else {
			sb.append("-" + day);
		}

		return sb.toString();
	}
}
