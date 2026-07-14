package com.mps.common.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.model.BookResourceBean;
import com.mps.common.bo.IChecker;
import com.mps.common.dao.IUserSubscriptionDao;
import com.mps.common.handler.CommandHandler;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.common.service.ResourceAccessControl;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.model.Subscription;

@Service("resourceAccessControl")
public class ResourceAccessControlServiceImpl implements ResourceAccessControl {
	private static final Logger log = LogManager.getLogger(ResourceAccessControlServiceImpl.class);

	@Autowired
	private IUserSubscriptionDao iUserSubscriptionDao;
	@Autowired
	private IArticlePurchaseDAO iArticlePurchaseDAO;
	@Autowired
	private IChecker freeOpenChecker;
	@Autowired
	private IChecker registrationChecker;
	@Autowired
	private IChecker userChecker;
	@Autowired
	private IChecker ipChecker;
	@Autowired
	private IChecker articleChecker;
	@Autowired
	private IChecker httpRefererChecker;
	@Autowired
	private IChecker contentBundleChecker;
	@Autowired
	private CommandHandler handler;
	@Autowired
	private IChecker journalChecker;

	@Autowired
	private IBookChecker freeBookChecker;

	@Autowired
	private IBookChecker userBookPurchaseChecker;

	@Autowired
	private IBookChecker freeChapterChecker;

	@Autowired
	private IBookChecker userChapterPurchaseChecker;

	@Autowired
	private IBookChecker ipChapterCheckerPurchaseChecker;

	@Autowired
	private IBookChecker ipBookPurchaseCheckerImpl;

	@Autowired
	private IBookChecker instUserBookPurchaseChecker;

	@Autowired
	private IBookChecker instUserChapterPurchaseChecker;

	@Autowired
	private IChecker instUserJournalCheckerBO;

	@Override
	public int getAccessChecked(SessionTrackingObject sto, ResourceBean resourceBean) {

		List<IChecker> checkerBOs = new ArrayList<IChecker>();
		checkerBOs.add(articleChecker);
		checkerBOs.add(freeOpenChecker);
		checkerBOs.add(contentBundleChecker);
		checkerBOs.add(registrationChecker);
		checkerBOs.add(userChecker);
		checkerBOs.add(ipChecker);
		checkerBOs.add(httpRefererChecker);
		checkerBOs.add(journalChecker);
		checkerBOs.add(instUserJournalCheckerBO);

		handler.init(checkerBOs);
		return handler.doCommands(sto, resourceBean);
	}

	@Override
	public List<Subscription> getUserSubscription(Long userId) {
		List<Subscription> userSubscription = null;
		try {
			userSubscription = iUserSubscriptionDao.getUserSubscription(userId);

		} catch (DataAccessException dae) {
			log.error("ResourceStrategyServiceImpl.getStrategy() :" + dae.getMessage());
		}
		return userSubscription;
	}

	@Override
	public List<Subscription> getInstituteSubscription(long instituteId) {
		List<Subscription> instituteSubscription = null;
		try {
			instituteSubscription = iUserSubscriptionDao.getInstituteSubscription(instituteId);

		} catch (DataAccessException dae) {
			log.error("ResourceStrategyServiceImpl.getStrategy() :" + dae.getMessage());
		}
		return instituteSubscription;
	}
	
	@Override
	public List<UserArticlePurchaseDTO> getUserArticlePurchase(Long userId) {
		List<UserArticlePurchaseDTO> userSubscription = null;
		try {
			userSubscription = iArticlePurchaseDAO.getUserArticlePurchase(userId);

		} catch (DataAccessException dae) {
			log.error("ResourceStrategyServiceImpl.getStrategy() :" + dae.getMessage());
		}
		return userSubscription;
	}

	@Override
	public List<String> getUserSubscriptionList(Long userId) {
		List<String> userSubscription = null;
		try {
			userSubscription = iArticlePurchaseDAO.getUserSubscriptionList(userId);
		} catch (DataAccessException dae) {
			log.error("ResourceStrategyServiceImpl.getStrategy() :" + dae.getMessage());
		}
		return userSubscription;
	}

	@Override
	public int getBookAccessChecked(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		List<IBookChecker> checkerBOs = new ArrayList<IBookChecker>();
		checkerBOs.add(freeBookChecker);
		checkerBOs.add(userBookPurchaseChecker);
		checkerBOs.add(ipBookPurchaseCheckerImpl);
		checkerBOs.add(instUserBookPurchaseChecker);
		handler.initBookHandler(checkerBOs);
		return handler.doBookCommands(sto, bookResourceBean);
	}

	@Override
	public int getChapterAccessChecked(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		List<IBookChecker> checkerBOs = new ArrayList<IBookChecker>();
		checkerBOs.add(freeChapterChecker);
		checkerBOs.add(userChapterPurchaseChecker);
		checkerBOs.add(ipChapterCheckerPurchaseChecker);
		checkerBOs.add(instUserChapterPurchaseChecker);
		handler.initBookHandler(checkerBOs);
		return handler.doBookCommands(sto, bookResourceBean);
	}

}
