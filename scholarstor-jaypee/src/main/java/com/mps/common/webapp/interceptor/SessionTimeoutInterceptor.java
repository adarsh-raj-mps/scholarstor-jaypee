package com.mps.common.webapp.interceptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class SessionTimeoutInterceptor implements Interceptor {
	private static final long serialVersionUID = -3420013632394682380L;

	private static final Logger log = LogManager.getLogger(SessionTimeoutInterceptor.class);

	@Value("${session.cookie.name}")
	private String sessionCookieName;

	@Value("${environment.type}")
	private String environmentType;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Override
	public void destroy() {
		log.debug("Session Timeout Interceptor destroy");
	}

	@Override
	public void init() {
		log.debug("Session Timeout Interceptor Init");
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Inside Session Timeout Interceptor");
		HttpServletRequest request = ServletActionContext.getRequest();
		String principal = Constants.NO_SESSION_COOKIE;
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if (sessionCookieName.trim().equalsIgnoreCase(cookie.getName())) {
					log.debug("AuthenticationInterceptor Session cookie found");
					principal = cookie.getValue();
				}
			}
		}

		/*if (Constants.NO_SESSION_COOKIE.equals(principal)) {
		
			log.info("The Session ID to be Validate" + principal);
			HttpSession session = request.getSession(false);
		
			if (!Constants.ENVIRONMENT_TYPE_DEV.equals(environmentType) && environmentTypeStaging.equals("no") && session != null) {
				log.debug("Invalidating existing session");
				SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
				if (sto != null) {
					sto.setUser(null);
				}
				SecurityContextHolder.clearContext();
			}
			return invocation.invoke();
		}*/

		return invocation.invoke();
	}

}
