package com.mps.book.bo.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.model.BookResourceBean;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.SessionTrackingObject;

@Service("userChapterPurchaseChecker")
public class UserChapterPurchaseCheckerImpl implements IBookChecker {

	private static final Logger log = LogManager.getLogger(UserChapterPurchaseCheckerImpl.class);

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Override
	public int execute(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		try {
			if (sto != null && sto.getUser() != null) {
				int bookPurchaseCount = subscriptionDaoImpl.getUserBookPurchaseCount(bookResourceBean.getBookId(), sto.getUser().getUserId());
				if (bookPurchaseCount != 0) {
					return ResourceStrategyStatus.CHAPTERCHECKER.getStrategyStatus();
				} else {
					int chapterPurchaseId = subscriptionDaoImpl.getUserChapterPurchaseCount(bookResourceBean.getChapterId(), sto.getUser().getUserId());
					if (chapterPurchaseId != 0) {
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
