package com.mps.common.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.service.AbuseMonitoringService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class AbuseMonitoringInterceptor extends ActionSupport implements Interceptor {
	/**
	 *
	 */
	private static final long serialVersionUID = 8236103698962637664L;
	private static final Logger log = LogManager.getLogger(AbuseMonitoringInterceptor.class);
	@Autowired
	private AbuseMonitoringService abuseMonitoringService;

	@Override
	public void destroy() {
		log.info("Abuse Monitoring destroyed");
	}

	@Override
	public void init() {
		log.info("Abuse Monitoring initialized");
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {

		HttpServletRequest request = ServletActionContext.getRequest();
		HttpSession session = request.getSession();
		abuseMonitoringService.abuseMonitoring(request, session);

		return invocation.invoke();
	}

}
