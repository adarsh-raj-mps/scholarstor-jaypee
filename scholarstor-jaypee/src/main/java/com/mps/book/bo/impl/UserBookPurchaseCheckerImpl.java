package com.mps.book.bo.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.dao.BookPriceDAO;
import com.mps.book.model.BookResourceBean;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.SessionTrackingObject;

@Service("userBookPurchaseChecker")
public class UserBookPurchaseCheckerImpl implements IBookChecker {

	private static final Logger log = LogManager.getLogger(UserBookPurchaseCheckerImpl.class);

	@Autowired
	private BookPriceDAO bookPriceDAO;

	@Override
	public int execute(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		try {
			if (sto.getUser() != null) {
				int bookPurchaseId = bookPriceDAO.getBookPurchaseDetail(bookResourceBean.getIsbn(), sto.getUser().getUserId());
				if (bookPurchaseId != 0) {
					return ResourceStrategyStatus.USERCHECKER.getStrategyStatus();
				}
			}
		} catch (Exception e) {
			log.error("Error inside UserBookPurchaseCheckerImpl : execute(-,-) : " + e.getMessage());
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
