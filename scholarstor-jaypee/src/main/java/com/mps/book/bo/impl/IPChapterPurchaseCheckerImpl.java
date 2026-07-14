package com.mps.book.bo.impl;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.model.BookResourceBean;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.SessionTrackingObject;

@Service("ipChapterCheckerPurchaseChecker")
public class IPChapterPurchaseCheckerImpl implements IBookChecker {

	private static final Logger log = LogManager.getLogger(IPChapterPurchaseCheckerImpl.class);

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Override
	public int execute(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		try {
			String instituteId = CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";
			if (StringUtils.isNotBlank(instituteId) && !"0".equals(instituteId)) {
				int count = subscriptionDaoImpl.getBookPurchaseCount(bookResourceBean.getBookId(), Long.valueOf(instituteId));
				if (count != 0) {
					return ResourceStrategyStatus.CHAPTERCHECKER.getStrategyStatus();
				} else {
					count = subscriptionDaoImpl.getChapterPurchaseCount(bookResourceBean.getChapterId(), Long.valueOf(instituteId));
					if (count != 0) {
						return ResourceStrategyStatus.CHAPTERCHECKER.getStrategyStatus();
					}
				}
			}
		} catch (Exception e) {
			log.error("Error inside UserChapterPurchaseCheckerImpl : execute(-,-) : " + e.getMessage());
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
