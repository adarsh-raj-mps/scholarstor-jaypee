package com.mps.journal.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.Constants;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.IResourceStrategyService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class AccessCheckInterceptor implements Interceptor {
	private static final long serialVersionUID = 7362530267127525724L;

	public static final String FILE_SEP = "/";

	@Autowired
	private IResourceStrategyService iStrategyService;

	@Autowired
	private ContentBrowseService contentBrowseService;
	
	@Autowired
	private JournalService journalService;

	private static final Logger log = LogManager.getLogger(AccessCheckInterceptor.class);

	@Override
	public void destroy() {
		log.debug("Access Check Destroyed...");

	}

	@Override
	public void init() {
		log.debug("Access Check init...");

	}

	@Override
	public String intercept(ActionInvocation actionInvok) throws Exception {
		try {
			log.debug("Beginning AccessCheck Interceptor");
			HttpServletRequest request = ServletActionContext.getRequest();
			HttpServletResponse response = ServletActionContext.getResponse();
			String articleUrl = request.getParameter("articleUrl");
			log.info("Access Check interceptor value of articleUrl is " + articleUrl);
			String jrCode=request.getParameter("jrCode"); 
			String doi = request.getParameter("doi");
			if (StringUtils.isEmpty(doi)) {
				doi = contentBrowseService.getArticleDoiByArticleUrl(articleUrl);
			}				
			log.info("Access Check interceptor value of DOI is " + doi);
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto != null) {
				ResourceBean resourceBean = iStrategyService.getStrategy(sto, request, doi, articleUrl);
				if (resourceBean != null) {
					request.setAttribute("resourceBean", resourceBean);
					if (StringUtils.isNotEmpty(articleUrl) && ("Subscribed".equals(resourceBean.getStrategyType()) || "Free".equals(resourceBean.getStrategyType()) || "Open".equals(resourceBean.getStrategyType()))) {
						//HttpServletResponse response = ServletActionContext.getResponse();
						response.sendRedirect(FILE_SEP + "doi" + FILE_SEP + "pdf" + FILE_SEP + doi);
					} else {
						log.debug("Before Return AccessCheck Interceptor");
						
						String  serverName= request.getServerName(); 
						if(serverName.contains("jaypeedigital")|| serverName.contains("ciplamed") || serverName.contains("digitallibrary")|| serverName.contains("jaypee")) {
							log.debug(" Go for Jaypee Digital Access Check ************************ ");
							if(StringUtils.isNotBlank(jrCode) ) {
								if(jrCode.equals(resourceBean.getJournalCode())) {
									request.setAttribute("resourceBean",resourceBean);
								}else {
									response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
									return null;
								}
							}else {
								request.setAttribute("resourceBean", resourceBean);
							}
						}else {
							jrCode =  journalService.getJournalDomainCode(serverName);
							log.debug(" Go for Jaypee Journal Access Check ************************ ");
							if(StringUtils.isNotBlank(jrCode) ) {
								if(jrCode.equals(resourceBean.getJournalCode())) {
									request.setAttribute("resourceBean",resourceBean);
									log.debug(" Mahi jrCode and resourceBean JCode Are Equal  ***--> "+jrCode+"   : resourceBean.getJournalCode() -->"+resourceBean.getJournalCode());
								}else {
									log.debug(" HttpServletResponse.SC_EXPECTATION_FAILED  *************** MAHI JCOde *********** "+jrCode);
									response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
									return null;
								}
							}else {
								request.setAttribute("resourceBean", resourceBean);
							}
						}
						
						
						/*if(StringUtils.isNotBlank(jrCode) ) {
							if(jrCode.equals(resourceBean.getJournalCode())) {
								request.setAttribute("resourceBean",resourceBean);
							}else {
								response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
								return null;
							}
						}else {
							request.setAttribute("resourceBean", resourceBean);
						}*/
						
						
						
						return actionInvok.invoke();
					}
               //Request attribute set for insight-Logs
	                request.setAttribute("doi", doi);
					request.setAttribute("documentCode", resourceBean.getJournalCode());
					request.setAttribute("documentType", Constants.INFO_TYPE_JOURNAL);
				}
			}

		} catch (Exception e) {
			log.debug("AccessCheckInterceptor Exception : " + e.getMessage());
			log.debug("Before Return AccessCheck Interceptor : Invalid");
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return actionInvok.invoke();
		}

		HttpServletResponse response = ServletActionContext.getResponse();
		response.sendError(HttpServletResponse.SC_NOT_FOUND);
		return actionInvok.invoke();
	}

}
