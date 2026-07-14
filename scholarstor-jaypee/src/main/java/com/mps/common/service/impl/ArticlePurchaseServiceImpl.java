package com.mps.common.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.ResourceBean;
import com.mps.common.service.IArticlePurchaseService;
import com.mps.journal.dao.ArticlePriceDAO;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.model.ArticlePriceDTO;

@Service("articlePurchaseService")
public class ArticlePurchaseServiceImpl implements IArticlePurchaseService {
	private static final Logger log = LogManager.getLogger(ArticlePurchaseServiceImpl.class);

	@Autowired
	private IArticlePurchaseDAO articlePurchaseDAO;

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private ArticlePriceDAO articlePriceDAO;

	@Override
	public int getArticlePurchaseDetail(String articleDoi, Long userId) {
		int articlePurchaseId = 0;
		try {
			articlePurchaseId = articlePurchaseDAO.getExistenceArticlePurchase(articleDoi, userId);
		} catch (DataAccessException dae) {
			log.error("PublisherDetails : " + dae.getMessage());
		}
		return articlePurchaseId;

	}

	@Override
	public ArticlePriceDTO getArticlePriceDetail(ResourceBean resourceBean) {
		ArticlePriceDTO articlePurchaseDTO;
		long regionId = resourceBean.getRegionId();

		articlePurchaseDTO = articlePriceDAO.getArticlePriceByArticleId(resourceBean.getArticleId(), regionId);

		if (articlePurchaseDTO == null) {
			articlePurchaseDTO = articlePriceDAO.getArticlePriceBySubjectId(resourceBean.getSubjectId(), regionId);
		}
		if (articlePurchaseDTO == null) {
			articlePurchaseDTO = articlePriceDAO.getArticlePriceByPubId(resourceBean.getArticlePubId(), regionId);
		}

		if (articlePurchaseDTO != null) {
			articlePurchaseDTO.setArticleTitle(resourceBean.getTitle());
			articlePurchaseDTO.setArticleId(Long.valueOf(resourceBean.getArticleId()));
			articlePurchaseDTO.setSubscriptionCategory(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL);
			articlePurchaseDTO.setSubscriptionCategoryId(subscriptionDaoImpl.getSubscriptionCategoryId(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL));
			articlePurchaseDTO.setCountryCode(resourceBean.getAcountry());
			articlePurchaseDTO.setJournalCode(resourceBean.getJournalCode());
			articlePurchaseDTO.setSubjectId(resourceBean.getSubjectId());
			articlePurchaseDTO.setArtifactType(Constants.INFO_TYPE_ARTICLE);
		}

		return articlePurchaseDTO;
	}

	@Override
	public ArticlePriceDTO getJournalPriceDetail(ResourceBean resourceBean) {
		ArticlePriceDTO articlePriceDTO;
		long regionId = resourceBean.getRegionId();

		articlePriceDTO = articlePriceDAO.getJournalPriceByJournalId(resourceBean.getJournalId(), regionId);

		if (articlePriceDTO == null) {
			articlePriceDTO = articlePriceDAO.getJournalPriceByPubId(resourceBean.getArticlePubId(), regionId);
		}

		if (articlePriceDTO != null) {
			articlePriceDTO.setJournalId(Long.valueOf(resourceBean.getJournalId()));
			articlePriceDTO.setSubscriptionCategory(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL);
			articlePriceDTO.setSubscriptionCategoryId(subscriptionDaoImpl.getSubscriptionCategoryId(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL));
			articlePriceDTO.setCountryCode(resourceBean.getAcountry());
			articlePriceDTO.setJournalCode(resourceBean.getJournalCode());
			articlePriceDTO.setJournalTitle(resourceBean.getJournalTitle());
			articlePriceDTO.setArtifactType(Constants.INFO_TYPE_JOURNAL);
		}

		return articlePriceDTO;
	}

	@Override
	public int getJournalPurchaseDetail(String journalCode, Long userId) {
		int articlePurchaseId = 0;
		try {
			articlePurchaseId = articlePurchaseDAO.getJournalPurchaseDetail(journalCode, userId);
		} catch (DataAccessException dae) {
			log.error("getJournalPurchaseDetail : " + dae.getMessage());
		}
		return articlePurchaseId;

	}

	// Addition of New Cart Addition.

	/*@Override
	public SubscriptionPriceDTO getArticlePriceDetails(ResourceBean resourceBean) {
	
		SubscriptionPriceDTO subscriptionPriceDTO;
		long regionId = resourceBean.getRegionId();
	
		subscriptionPriceDTO = subscriptionPriceDAO.getArticlePriceByTypes(Constants.INFO_TYPE_ARTICLE, resourceBean.getArticleId(), regionId);
	
		if (subscriptionPriceDTO == null) {
			subscriptionPriceDTO = subscriptionPriceDAO.getArticlePriceByTypes(Constants.INFO_TYPE_JOURNAL, resourceBean.getJournalId(), regionId);
		}
		if (subscriptionPriceDTO == null) {
			subscriptionPriceDTO = subscriptionPriceDAO.getArticlePriceByTypes(Constants.INFO_TYPE_PUBLISHER, resourceBean.getArticlePubId(), regionId);
		}
	
		if (subscriptionPriceDTO != null) {
			subscriptionPriceDTO.setArtifactTitle(resourceBean.getTitle());
			subscriptionPriceDTO.setArtifactId(Long.valueOf(resourceBean.getArticleId()));
			subscriptionPriceDTO.setSubscriptionCategory(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL);
			subscriptionPriceDTO.setSubscriptionCategoryId(subscriptionDaoImpl.getSubscriptionCategoryId(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL));
			subscriptionPriceDTO.setCountryCode(resourceBean.getAcountry());
			subscriptionPriceDTO.setArtifactCode(resourceBean.getJournalCode());
			subscriptionPriceDTO.setArtifactType(Constants.INFO_TYPE_ARTICLE);
		}
	
		return subscriptionPriceDTO;
	
	}
	
	@Override
	public SubscriptionPriceDTO getJournalPriceDetails(ResourceBean resourceBean) {
		SubscriptionPriceDTO subscriptionPriceDTO;
		long regionId = resourceBean.getRegionId();
	
		subscriptionPriceDTO = subscriptionPriceDAO.getJournalPriceByType(Constants.INFO_TYPE_JOURNAL, resourceBean.getJournalId(), regionId);
	
		if (subscriptionPriceDTO == null) {
			subscriptionPriceDTO = subscriptionPriceDAO.getJournalPriceByType(Constants.INFO_TYPE_PUBLISHER, resourceBean.getArticlePubId(), regionId);
		}
	
		if (subscriptionPriceDTO != null) {
			subscriptionPriceDTO.setArtifactId(Long.valueOf(resourceBean.getJournalId()));
			subscriptionPriceDTO.setSubscriptionCategory(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL);
			subscriptionPriceDTO.setSubscriptionCategoryId(subscriptionDaoImpl.getSubscriptionCategoryId(Constants.SUBSCRIPTION_TYPE_INDIVIDUAL));
			subscriptionPriceDTO.setCountryCode(resourceBean.getAcountry());
			subscriptionPriceDTO.setArtifactCode(resourceBean.getJournalCode());
			subscriptionPriceDTO.setArtifactTitle(resourceBean.getJournalTitle());
			subscriptionPriceDTO.setArtifactType(Constants.INFO_TYPE_JOURNAL);
		}
	
		return subscriptionPriceDTO;
	}
	
	@Override
	public SubscriptionPriceDTO getBookPriceDetails(BookResourceBean bookResourceBean) {
	
		SubscriptionPriceDTO bookPriceDTO = subscriptionPriceDAO.getBookPrice(bookResourceBean.getBookId(), bookResourceBean.getRegionId());
	
		if (bookPriceDTO != null) {
			log.info("Price found for Book");
			bookPriceDTO.setArtifactId(bookResourceBean.getBookId());
			bookPriceDTO.setArtifactTitle(bookResourceBean.getBookTitle());
			bookPriceDTO.setCountryCode(bookResourceBean.getCountry());
		}
	
		return bookPriceDTO;
	}*/
}
