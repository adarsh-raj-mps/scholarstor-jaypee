package com.mps.book.bo.impl;

import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.model.BookResourceBean;
import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;

@Service("instUserChapterPurchaseChecker")
public class InstUserChapterPurchaseCheckerImpl implements IBookChecker {

	private static final Logger log = LogManager.getLogger(InstUserChapterPurchaseCheckerImpl.class);

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private InstituteDAO insDao;

	@Override
	public int execute(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		try {
			if (sto.getUser() != null) {
				Set<Role> roles = sto.getUser().getRoles();
				if (CollectionUtils.isNotEmpty(roles)) {
					for (Role role : roles) {
						if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
							Long instituteId = insDao.getSiteIdByInstituteAdmin(sto.getUser().getUserId());
							if (instituteId != 0) {
								int count = subscriptionDaoImpl.getBookPurchaseCount(bookResourceBean.getBookId(), instituteId);
								if (count != 0) {
									return ResourceStrategyStatus.CHAPTERCHECKER.getStrategyStatus();
								} else {
									count = subscriptionDaoImpl.getChapterPurchaseCount(bookResourceBean.getChapterId(), instituteId);
									if (count != 0) {
										return ResourceStrategyStatus.CHAPTERCHECKER.getStrategyStatus();
									}
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("Error inside UserChapterPurchaseCheckerImpl : execute(-,-) : " + e.getMessage());
		}
		return ResourceStrategyStatus.NOCHECKER.getStrategyStatus();
	}

}
