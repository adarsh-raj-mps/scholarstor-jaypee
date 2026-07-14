package com.mps.book.bo.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.model.BookResourceBean;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.enums.ResourceStrategyType;
import com.mps.common.model.SessionTrackingObject;

@Service("freeChapterChecker")
public class FreeChapterCheckerImpl implements IBookChecker {

	private static final Logger log = LogManager.getLogger(FreeChapterCheckerImpl.class);

	@Override
	public int execute(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		String strategyType = bookResourceBean.getStrategyType();
		log.info("Strategy Type : " + strategyType);
		if (strategyType.equalsIgnoreCase(ResourceStrategyType.FREE.getStrategyType())) {
			return ResourceStrategyStatus.FREECHECKER.getStrategyStatus();
		} else if (strategyType.equalsIgnoreCase(ResourceStrategyType.OPEN.getStrategyType())) {
			return ResourceStrategyStatus.OPENCHECKER.getStrategyStatus();
		}

		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
