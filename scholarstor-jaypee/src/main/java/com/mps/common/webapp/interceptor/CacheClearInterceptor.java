package com.mps.common.webapp.interceptor;

import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.StrutsStatics;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class CacheClearInterceptor implements Interceptor {
	private static final long serialVersionUID = -3915086533237951588L;

	private static final Logger log = LogManager.getLogger(CacheClearInterceptor.class);

	@Override
	public void destroy() {
		log.info("Cache Control Destroyed...");
	}

	@Override
	public void init() {
		log.info("Cache Control Initialized...");
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Beginning Cache Control Initialized...");

		String className = invocation.getAction().getClass().getName();
		log.info("After calling action: " + className);
		ActionContext context = invocation.getInvocationContext();
		HttpServletResponse response = (HttpServletResponse) context.get(StrutsStatics.HTTP_RESPONSE);
		response.setHeader("Cache-Control", "no-store");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		log.debug("Before Return Cache Control Initialized...");
		return invocation.invoke();
	}

}
