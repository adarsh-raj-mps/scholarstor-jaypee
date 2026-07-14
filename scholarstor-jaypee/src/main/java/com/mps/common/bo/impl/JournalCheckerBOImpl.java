package com.mps.common.bo.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.bo.IChecker;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IArticlePurchaseService;

@Service("journalChecker")
public class JournalCheckerBOImpl implements IChecker {
	private static final Logger log = LogManager.getLogger(JournalCheckerBOImpl.class);

	@Autowired
	private IArticlePurchaseService articlePurchaseService;

	@Override
	public int execute(SessionTrackingObject sto, ResourceBean resourceBean) {
		try {
			if (sto.getUser() != null) {
				int articlePurId = articlePurchaseService.getJournalPurchaseDetail(resourceBean.getJournalCode(), sto.getUser().getUserId());
				if (articlePurId != 0) {
					return ResourceStrategyStatus.JOURNALCHECKER.getStrategyStatus();
				}
			}
		} catch (Exception e) {
			log.info("Error populating version info", e);
		}

		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
