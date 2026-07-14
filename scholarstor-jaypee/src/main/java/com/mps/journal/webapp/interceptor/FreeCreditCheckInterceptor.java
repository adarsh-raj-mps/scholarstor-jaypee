package com.mps.journal.webapp.interceptor;

import java.util.HashSet;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.Constants;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class FreeCreditCheckInterceptor implements Interceptor {
	private static final long serialVersionUID = 7362530267127525724L;

	private static final Logger log = LogManager.getLogger(FreeCreditCheckInterceptor.class);

	@Autowired
	private ContentBrowseService contentBrowseService;

	@Override
	public void destroy() {
		log.info("Free Credit Check Destroyed...");
	}

	@Override
	public void init() {
		log.info("Free Credit Check init...");
	}

	@Override
	public String intercept(ActionInvocation actionInvok) throws Exception {
		log.debug("Beginning Free Credit Check Interceptor");
		String accessType = "";
		HttpServletRequest request = ServletActionContext.getRequest();
		HttpSession session = request.getSession();

		String articleUrl = request.getParameter("articleUrl");
		String doi = request.getParameter("doi");
		if (StringUtils.isEmpty(doi)) {
			doi = contentBrowseService.getArticleDoiByArticleUrl(articleUrl);
		}

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		ResourceBean resourceBean = (ResourceBean) request.getAttribute("resourceBean");
		String allowFreeTokenAccess = request.getParameter("allowFreeTokenAccess");

		@SuppressWarnings("unchecked")
		Set<String> freeArticles = (HashSet<String>) session.getAttribute("freeArticles");
		if (sto != null && sto.getUser() != null && resourceBean != null && StringUtils.isNotBlank(allowFreeTokenAccess) && "yes".equalsIgnoreCase(allowFreeTokenAccess)) {
			resourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
			//put the article doi in session
			if (doi != null && freeArticles != null) {
				freeArticles.add(doi);
				session.setAttribute("freeArticles", freeArticles);
			} else {
				freeArticles = new HashSet<>();
				freeArticles.add(doi);
				session.setAttribute("freeArticles", freeArticles);
			}
		} else if (freeArticles != null && StringUtils.isNotBlank(doi) && resourceBean != null) {
			for (String freeArt : freeArticles) {
				if (freeArt.equalsIgnoreCase(doi)) {
					resourceBean.setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
					break;
				}
			}
		}

		//To generate report logs

		if (sto != null && resourceBean != null && resourceBean.getStrategyType() != null
				&& (resourceBean.getStrategyType().equalsIgnoreCase(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED) || resourceBean.getStrategyType().equalsIgnoreCase(Constants.ARTICLE_STRATEGY_TYPE_OPEN) || resourceBean.getStrategyType().equalsIgnoreCase(Constants.ARTICLE_STRATEGY_TYPE_FREE)))

		{
			accessType = "FULLTEXT";

		} else {
			accessType = "ABSTRACT";
		}
		request.setAttribute("resourceBean", resourceBean);
		request.setAttribute("accessType", accessType);
		//Now set sto to session
		ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
		return actionInvok.invoke();

	}

}
