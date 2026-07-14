package com.mps.common.webapp.interceptor;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

/**
 * Correctly report spring-security's AccessDeniedException thrown from within
 * Struts actions as 403 error. These exceptions can be fired in a call to the
 * service layer, for instance.
 * 
 */
public class AccessDeniedInterceptor implements Interceptor {
	private static final long serialVersionUID = 2720891595335292157L;

	private static final Logger log = LogManager.getLogger(AccessDeniedInterceptor.class);

	@Override
	public String intercept(ActionInvocation invocation) throws IOException {
		log.debug("Beginning Access Denied Interceptor");
		try {
			return invocation.invoke();
		} catch (Exception e) {
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			log.error("Error Inside Access Denied Interceptor::" + e);
			return null;
		}
	}

	/**
	 * This method currently does nothing.
	 */
	@Override
	public void destroy() {
		log.info("Access Denied Destroyed...");
	}

	/**
	 * This method currently does nothing.
	 */
	@Override
	public void init() {
		log.info("Access Denied init...");
	}
}
