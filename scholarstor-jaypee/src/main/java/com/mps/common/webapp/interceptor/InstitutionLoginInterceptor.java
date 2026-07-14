package com.mps.common.webapp.interceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class InstitutionLoginInterceptor implements Interceptor {

	private static final long serialVersionUID = 3420013632394682480L;

	private static final Logger log = LogManager.getLogger(InstitutionLoginInterceptor.class);

	@Value("${home.page.url}")
	private String appStaticUrl;

	@Resource
	JournalService journalService;

	@Override
	public void destroy() {
		log.debug("Institution Login Interceptor destroy");
	}

	@Override
	public void init() {
		log.debug("Institution Login Interceptor Init");
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Inside Institution Login Interceptor");
		HttpServletRequest request = ServletActionContext.getRequest();

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
			String journalCode = request.getParameter("jCode");
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendRedirect(appStaticUrl + "/" + journalDetails.getJournalCodeAlias());
			return invocation.invoke();
		}
		return invocation.invoke();
	}
}
