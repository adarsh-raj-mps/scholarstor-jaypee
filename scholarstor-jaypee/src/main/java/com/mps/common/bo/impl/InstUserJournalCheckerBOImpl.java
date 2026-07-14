package com.mps.common.bo.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.bo.IChecker;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Subscription;
import com.mps.journal.service.JournalService;

@Service("instUserJournalCheckerBO")
public class InstUserJournalCheckerBOImpl implements IChecker {

	@Autowired
	private JournalService journalService;

	@Autowired
	private InstituteDAO insDao;

	@Autowired
	private ISubscriptionDao sDao;

	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {

		if (sto.getUser() != null) {
			Set<Role> roles = sto.getUser().getRoles();
			if (CollectionUtils.isNotEmpty(roles)) {
				for (Role role : roles) {
					if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
						Long instituteId = insDao.getSiteIdByInstituteAdmin(sto.getUser().getUserId());

						if (instituteId != 0) {
							List<Subscription> subcriptionList = sDao.getSubscription(String.valueOf(instituteId));
							if (CollectionUtils.isNotEmpty(subcriptionList)) {
								List<String> journalList = journalService.getJournalCodeList(resourceBean.getJournalId());
								String actualDate = resourceBean.getPrintPubDate();
								for (Subscription subscription : subcriptionList) {
									if (actualDate == null) {
										actualDate = resourceBean.getOnlinePubDate();
									}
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
						}
					}
				}
			}
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}