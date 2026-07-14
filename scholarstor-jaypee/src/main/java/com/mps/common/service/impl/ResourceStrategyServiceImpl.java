package com.mps.common.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.mps.book.model.BookResourceBean;
import com.mps.common.Constants;
import com.mps.common.dao.IStrategyDao;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IResourceStrategyService;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.common.service.ResourceAccessControl;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.SubscriptionPriceDTO;

@Service("IResourceStrategyService")
public class ResourceStrategyServiceImpl implements IResourceStrategyService {
	private static final Logger log = LogManager.getLogger(ResourceStrategyServiceImpl.class);

	@Autowired
	private ResourceAccessControl resourceAccessControl;

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;

	@Autowired
	private IStrategyDao iStrategyDao;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Override
	public ResourceBean getStrategy(SessionTrackingObject sto, HttpServletRequest request, String doi, String articleUrl) {
		ResourceBean resourceBeanData = null;
		try {
			log.debug("Inside ResourceAccessControlServiceImpl.getStrategy() doi:" + doi);
			List<ResourceBean> resourceBeanList = iStrategyDao.getStrategyByArtId(doi);
			if (CollectionUtils.isNotEmpty(resourceBeanList)) {
				if (StringUtils.isNotBlank(articleUrl) && resourceBeanList.size() > 1) {
					for (ResourceBean resourceBean : resourceBeanList) {
						if (articleUrl.equals(resourceBean.getArticleUrl())) {
							resourceBeanData = resourceBean;
							break;
						}
					}
				} else {
					resourceBeanData = resourceBeanList.get(0);
				}
			}
			log.debug("Environment Staging : " + environmentTypeStaging);

			if (resourceBeanData != null) {
				if ("yes".equals(environmentTypeStaging) && sto.getUser() != null) {
					resourceBeanData.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				} else {
					int accessStatus = resourceAccessControl.getAccessChecked(sto, resourceBeanData);

					if (accessStatus == ResourceStrategyStatus.USERCHECKER.getStrategyStatus() || accessStatus == ResourceStrategyStatus.ARTICLECHECKER.getStrategyStatus() || accessStatus == ResourceStrategyStatus.IPCHECKER.getStrategyStatus()
							|| accessStatus == ResourceStrategyStatus.HTTPREFERERCHECKER.getStrategyStatus() || accessStatus == ResourceStrategyStatus.CONTENTBUNDLECHECKER.getStrategyStatus() || accessStatus == ResourceStrategyStatus.JOURNALCHECKER.getStrategyStatus()) {
						resourceBeanData.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
					}
				}

				//				resourceBeanData.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				if (Constants.ARTICLE_STRATEGY_TYPE_PAID.equalsIgnoreCase(resourceBeanData.getStrategyType()) || Constants.ARTICLE_STRATEGY_TYPE_STD.equalsIgnoreCase(resourceBeanData.getStrategyType())) {
					/*SubscriptionDetailDTO articleSubscriptionDetailDTO = articlePurchaseService.getArticlePurchaseDetail(sto.getResourceBean());
					sto.setSubscriptionDetailDTO(articleSubscriptionDetailDTO);*/

					Map<String, List<SubscriptionPriceDTO>> subscriptionPriceDTOMap = sto.getSubscriptionPriceDTO() != null ? sto.getSubscriptionPriceDTO() : new HashMap<>();

					List<SubscriptionPriceDTO> articleSubscriptionPriceDTO = subscriptionPriceService.getArticlePriceDetails(resourceBeanData);
					if (articleSubscriptionPriceDTO != null) {
						subscriptionPriceDTOMap.put(doi, articleSubscriptionPriceDTO);
					}

					/*List<SubscriptionPriceDTO> issueSubscriptionDTO = subscriptionPriceService.getIssuePriceDetails(resourceBeanData);
					if (issueSubscriptionDTO != null) {
						subscriptionPriceDTOMap.put(resourceBeanData.getJournalCode() + "-Issue", issueSubscriptionDTO);
					}
					
					List<SubscriptionPriceDTO> journalSubscriptionPriceDTO = subscriptionPriceService.getJournalPriceDetails(resourceBeanData);
					if (journalSubscriptionPriceDTO != null) {
						subscriptionPriceDTOMap.put(resourceBeanData.getJournalCode(), journalSubscriptionPriceDTO);
					}*/

					sto.setSubscriptionPriceDTO(subscriptionPriceDTOMap);

					/*Map<String, ArticlePriceDTO> articlePriceDTOMap = sto.getArticlePriceDTO() != null ? sto.getArticlePriceDTO() : new HashMap<>();
					ArticlePriceDTO articlePriceDTO = articlePurchaseService.getArticlePriceDetail(resourceBeanData);
					if (articlePriceDTO != null) {
						articlePriceDTOMap.put(doi, articlePriceDTO);
					}
					
					ArticlePriceDTO journalPriceDTO = articlePurchaseService.getJournalPriceDetail(resourceBeanData);
					if (articlePriceDTOMap != null) {
						articlePriceDTOMap.put(resourceBeanData.getJournalCode(), journalPriceDTO);
					}
					
					sto.setArticlePriceDTO(articlePriceDTOMap);*/

					ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
				}
			}

			log.info("---End of ResourceStrategyServiceimpl---");
			/* Ended Article Purchase Details */
		} catch (DataAccessException dae) {
			log.error("ResourceAccessControlServiceImpl.getAccessChecked() :" + dae.getMessage());
		}
		return resourceBeanData;
	}

	@Override
	public BookResourceBean getBookStrategy(SessionTrackingObject sto, HttpServletRequest request, String isbn) {
		BookResourceBean bookResourceBean = null;
		try {
			List<BookResourceBean> bookResourceBeanList = iStrategyDao.getStrategyByIsbn(isbn);
			if (CollectionUtils.isNotEmpty(bookResourceBeanList)) {
				bookResourceBean = bookResourceBeanList.get(0);
			}
			if (bookResourceBean != null) {
				int accessStatus = resourceAccessControl.getBookAccessChecked(sto, bookResourceBean);
				if (accessStatus == ResourceStrategyStatus.USERCHECKER.getStrategyStatus() || accessStatus == ResourceStrategyStatus.BOOKCHECKER.getStrategyStatus() || accessStatus == ResourceStrategyStatus.FREECHECKER.getStrategyStatus()
						|| accessStatus == ResourceStrategyStatus.OPENCHECKER.getStrategyStatus()) {
					bookResourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
					bookResourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}
				/*if (Constants.ARTICLE_STRATEGY_TYPE_PAID.equalsIgnoreCase(bookResourceBean.getStrategyType())) {
				
					Map<String, List<SubscriptionPriceDTO>> subscriptionPriceDTOMap = sto.getSubscriptionPriceDTO() != null ? sto.getSubscriptionPriceDTO() : new HashMap<>();
				
					List<SubscriptionPriceDTO> bookSubscriptionPriceDTO = subscriptionPriceService.getBookPriceDetails(bookResourceBean);
					if (bookSubscriptionPriceDTO != null) {
						subscriptionPriceDTOMap.put(isbn, bookSubscriptionPriceDTO);
					}
					sto.setSubscriptionPriceDTO(subscriptionPriceDTOMap);
					ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
				}*/
			}
		} catch (Exception e) {
			log.error("ResourceStrategyServiceimpl.getBookStrategy() :" + e.getMessage());
		}
		return bookResourceBean;
	}

	@Override
	public BookResourceBean getChapterStrategy(SessionTrackingObject sto, HttpServletRequest request, String isbn, String chapterNo) {
		BookResourceBean bookResourceBean = null;
		try {
			List<BookResourceBean> bookResourceBeanList = iStrategyDao.getStrategyByChapter(isbn, chapterNo);
			if (CollectionUtils.isNotEmpty(bookResourceBeanList)) {
				bookResourceBean = bookResourceBeanList.get(0);
			}
			if (bookResourceBean != null) {
				int accessStatus = resourceAccessControl.getChapterAccessChecked(sto, bookResourceBean);
				if (accessStatus == ResourceStrategyStatus.FREECHECKER.getStrategyStatus()) {
					bookResourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_FREE);
				} else if (accessStatus == ResourceStrategyStatus.OPENCHECKER.getStrategyStatus()) {
					bookResourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_OPEN);
				} else if (accessStatus == ResourceStrategyStatus.CHAPTERCHECKER.getStrategyStatus()) {
					bookResourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}else if(sto != null && sto.isReferrelVal() && sto.getUser()== null && sto.getInstitutes().isEmpty()) {
					bookResourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}
				/*if (Constants.ARTICLE_STRATEGY_TYPE_PAID.equalsIgnoreCase(bookResourceBean.getStrategyType())) {
				
					Map<String, List<SubscriptionPriceDTO>> subscriptionPriceDTOMap = sto.getSubscriptionPriceDTO() != null ? sto.getSubscriptionPriceDTO() : new HashMap<>();
				
					List<SubscriptionPriceDTO> bookSubscriptionPriceDTO = subscriptionPriceService.getBookPriceDetails(bookResourceBean);
					if (bookSubscriptionPriceDTO != null) {
						subscriptionPriceDTOMap.put(isbn, bookSubscriptionPriceDTO);
					}
					sto.setSubscriptionPriceDTO(subscriptionPriceDTOMap);
					ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
				}*/
			}
		} catch (Exception e) {
			log.error("ResourceStrategyServiceimpl.getBookStrategy() :" + e.getMessage());
		}
		return bookResourceBean;
	}

}
