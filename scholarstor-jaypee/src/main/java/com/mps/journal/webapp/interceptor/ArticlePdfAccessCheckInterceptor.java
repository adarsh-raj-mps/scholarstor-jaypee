package com.mps.journal.webapp.interceptor;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Article;
import com.mps.journal.model.Journal;
import com.mps.journal.service.ArticleService;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class ArticlePdfAccessCheckInterceptor implements Interceptor {
	private static final long serialVersionUID = 7462530277127525724L;

	private static final Logger log = LogManager.getLogger(PdfAccessCheckInterceptor.class);

	public static final String FILE_SEP = "/";

	@Resource
	private JournalService journalService;

	@Resource
	private ArticleService articleService;

	@Value(" ${home.page.url}")
	private String homePage;

	@Override
	public void destroy() {
		log.info("Pdf Access Check Destroyed...");
	}

	@Override
	public void init() {
		log.info("Pdf Access Check init...");
	}

	@Override
	public String intercept(ActionInvocation actionInvok) throws Exception {
		log.debug("Beginning PdfAccessCheck Interceptor");
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		String jCode = (String) request.getAttribute("jCode");
		String doi = (String) request.getAttribute("doi");
		String baseUrl = request.getServerName();
		ResourceBean resourceBean = (ResourceBean) request.getAttribute("resourceBean");
		if (sto != null && sto.getUser() != null
				&& sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			resourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
		}

		// SCHOLARSTOR-1115 start
		List<String> subscribedJournalsList = new ArrayList<String>();
		if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
			} else {
				subscribedJournalsList = journalService.getJournalSubscriptionList(sto.getUser().getUserId());
			}
		} else if (sto != null && !sto.getInstitutes().isEmpty()) {
			subscribedJournalsList = journalService
					.getInstitutionalJournalSubscriptionList(sto.getInstitutes().get(0).getInstituteId());
		}

		if (sto != null && resourceBean != null) {
			if (resourceBean.getJournalCode() != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
					&& subscribedJournalsList.contains(resourceBean.getJournalCode())) {
				resourceBean.setJournalSubscription("true");
			} else {
				resourceBean.setJournalSubscription("false");
			}
			/*
			 * if (resourceBean.getStrategyType() != null &&
			 * (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equalsIgnoreCase(resourceBean.
			 * getStrategyType()) ||
			 * Constants.ARTICLE_STRATEGY_TYPE_OPEN.equalsIgnoreCase(resourceBean.
			 * getStrategyType()) ||
			 * Constants.ARTICLE_STRATEGY_TYPE_FREE.equalsIgnoreCase(resourceBean.
			 * getStrategyType()))) {
			 */ if (resourceBean.getStrategyType() != null
					&& (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equalsIgnoreCase(resourceBean.getStrategyType())
							|| Constants.ARTICLE_STRATEGY_TYPE_FREE.equalsIgnoreCase(resourceBean.getStrategyType()))) {

				log.info("PDF access available, doi : " + resourceBean.getArticleDoi() + ", id: "
						+ resourceBean.getArticleId());
			} else if (resourceBean.getStrategyType() != null
					&& (Constants.ARTICLE_STRATEGY_TYPE_OPEN.equalsIgnoreCase(resourceBean.getStrategyType())
							&& resourceBean.getJournalSubscription()
									.equalsIgnoreCase(Constants.SOLR_HL_CONSTANT_VALUE_TRUE))
					|| Constants.ARTICLE_STRATEGY_TYPE_OPEN.equalsIgnoreCase(resourceBean.getStrategyType())
							&& !homePage.contains(baseUrl)) {
				log.info("PDF access available, doi : " + resourceBean.getArticleDoi() + ", id: "
						+ resourceBean.getArticleId());
			} else {
				if (resourceBean.getJournalCode() != null) {
					log.info("PDF access not available");
					if (StringUtils.isNotBlank(resourceBean.getJournalCode())
							&& StringUtils.isNotBlank(resourceBean.getArticleUrl())) {
						Journal jDetails = journalService.getJournalDetailByCode(resourceBean.getJournalCode());
						HttpServletResponse response = ServletActionContext.getResponse();
						// response.sendRedirect(FILE_SEP + "journal" + FILE_SEP +
						// jDetails.getJournalCode() + FILE_SEP + resourceBean.getArticleUrl());
						// ${searchRes.documentCode}/article/${searchRes.articleId}
						response.sendRedirect(FILE_SEP + "browseLockedJournal" + FILE_SEP + jDetails.getJournalCode()
								+ FILE_SEP + Constants.INFO_TYPE_ARTICLE.toLowerCase() + FILE_SEP
								+ resourceBean.getArticleId());
					}
				} else {
					HttpServletResponse response = ServletActionContext.getResponse();
					response.sendError(HttpServletResponse.SC_NOT_FOUND);
					return actionInvok.invoke();
				}
			}
			request.setAttribute("resourceBean", resourceBean);
		} else if (resourceBean == null && StringUtils.isNotBlank(jCode) && StringUtils.isNotBlank(doi)) {
			// String[] doi=request.getAttribute("doi").toString().split("/");

			Journal jDetails = journalService.getJournalDetailByCode(jCode);
			Long articleDetails = articleService.getArticleDetailsByDoi(jCode, doi);
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendRedirect(FILE_SEP + "browseLockedJournal" + FILE_SEP + jCode + FILE_SEP
					+ Constants.INFO_TYPE_ARTICLE.toLowerCase() + FILE_SEP + articleDetails);
		} else {
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return actionInvok.invoke();
		}

		return actionInvok.invoke();
	}
}
