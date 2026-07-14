package com.mps.common.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class PageRedirectInterceptor implements Interceptor {

	private static final long serialVersionUID = 3420013632394682480L;

	private static final Logger log = LogManager.getLogger(PageRedirectInterceptor.class);

	@Value("${home.page.url}")
	private String homePageUrl;
	@Value("${environment.type}")
	private String environmentType;
	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Override
	public void destroy() {
		log.debug("Page Redirect Interceptor destroy");
	}

	@Override
	public void init() {
		log.debug("Page Redirect Interceptor Init");
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Inside Page Redirect Interceptor");
		String urlPath = ServletActionContext.getRequest().getRequestURL().toString();

		HttpServletRequest request = ServletActionContext.getRequest();
		if (!Constants.ENVIRONMENT_TYPE_DEV.equals(environmentType) && environmentTypeStaging.equals("no")) {
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getUser() == null) {
				return invocation.invoke();
			}

			log.info("urlPath : " + urlPath);
			String matchUrl = "/home";
			log.info("matchUrl : " + matchUrl);
			if (urlPath.contains(matchUrl)) {
				HttpServletResponse response = ServletActionContext.getResponse();
				response.sendRedirect(homePageUrl);
				log.info("PageRedirectInterceptor.. ");
				return invocation.invoke();

			}

		}
		return invocation.invoke();
	}
}
