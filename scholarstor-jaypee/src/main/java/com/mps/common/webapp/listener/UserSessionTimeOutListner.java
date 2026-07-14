package com.mps.common.webapp.listener;

import java.io.Serializable;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.UserAccessAnalyticsService;

public class UserSessionTimeOutListner implements HttpSessionListener, Serializable {
	private static final Logger log = LogManager.getLogger(UserSessionTimeOutListner.class);

	/**
	 *
	 */
	private static final long serialVersionUID = -6345197736195255873L;
	@Autowired
	UserAccessAnalyticsService userAccessAnalyticsService;

	@Override
	public void sessionDestroyed(HttpSessionEvent se) {
		log.info("before session destroyed in UserTimeOutListner");
		HttpSession session = se.getSession();
		ApplicationContext ctx = WebApplicationContextUtils.getWebApplicationContext(session.getServletContext());
		UserAccessAnalyticsService userAccessAnalyticsService = (UserAccessAnalyticsService) ctx.getBean("userAccessAnalyticsService");

		SessionTrackingObject sto = (SessionTrackingObject) session.getAttribute("STO");
		if (session != null && sto != null && sto.getUser() != null) {
			userAccessAnalyticsService.updateUserLogoutEvent(session.getId());
		}
		HttpSessionListener.super.sessionDestroyed(se);
	}

}
