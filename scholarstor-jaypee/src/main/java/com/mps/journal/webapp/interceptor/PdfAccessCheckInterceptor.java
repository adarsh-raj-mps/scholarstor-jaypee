package com.mps.journal.webapp.interceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;

import com.mps.common.Constants;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class PdfAccessCheckInterceptor implements Interceptor {
	private static final long serialVersionUID = 7462530277127525724L;

	private static final Logger log = LogManager.getLogger(PdfAccessCheckInterceptor.class);

	public static final String FILE_SEP = "/";

	@Resource
	private JournalService journalService;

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
		ResourceBean resourceBean = (ResourceBean) request.getAttribute("resourceBean");
		String doi = request.getParameter("doi");
		String jrCode = request.getParameter("jrCode");
		if(sto!=null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			resourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
		}
		if (sto != null && resourceBean != null) {
			if (resourceBean.getStrategyType() != null
					&& (Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED.equalsIgnoreCase(resourceBean.getStrategyType()) || Constants.ARTICLE_STRATEGY_TYPE_OPEN.equalsIgnoreCase(resourceBean.getStrategyType()) || Constants.ARTICLE_STRATEGY_TYPE_FREE.equalsIgnoreCase(resourceBean.getStrategyType()))) {

				log.info("PDF access available, doi : " + resourceBean.getArticleDoi() + ", id: " + resourceBean.getArticleId());
			} else {
				if (resourceBean.getJournalCode() != null) {
					log.info("PDF access not available");
					if (StringUtils.isNotBlank(resourceBean.getJournalCode()) && StringUtils.isNotBlank(resourceBean.getArticleUrl())) {
						Journal jDetails = journalService.getJournalDetailByCode(resourceBean.getJournalCode());
						HttpServletResponse response = ServletActionContext.getResponse();
						response.sendRedirect(FILE_SEP + "journal" + FILE_SEP + jDetails.getJournalCode() + FILE_SEP + resourceBean.getArticleUrl());
					}
				} else {
					HttpServletResponse response = ServletActionContext.getResponse();
					response.sendError(HttpServletResponse.SC_NOT_FOUND);
					return actionInvok.invoke();
				}
			}
			HttpServletResponse response = ServletActionContext.getResponse();
			if(StringUtils.isNotBlank(jrCode) ) {
				if(jrCode.equals(resourceBean.getJournalCode())) {
					request.setAttribute("resourceBean", resourceBean);
				}else {
					response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
					return null;
				}
			}else {
				request.setAttribute("resourceBean", resourceBean);
			}
			//request.setAttribute("resourceBean", resourceBean);
		} else {
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return actionInvok.invoke();
		}

		return actionInvok.invoke();
	}
}
