package com.mps.ciplamed.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.ciplamed.model.SessionTracking;
import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.webservice.CiplaSessionTrackingService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class CiplaSessionTrackingInterceptor implements Interceptor {
	/**
	 *
	 */
	private static final long serialVersionUID = -2085984895944755299L;

	private static final Logger log = LogManager.getLogger(CiplaSessionTrackingInterceptor.class);
	@Value("${ciplamed.app.url}")
	private String ciplaUrl;
	@Value("${environment.type}")
	private String environmentType;
	@Autowired
	CiplaSessionTrackingService ciplasessionTrackingService;

	@Override
	public void destroy() {
		log.debug("CiplaSessionTrackingInterceptor destroy");

	}

	@Override
	public void init() {
		// TODO Auto-generated method stub

	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {

		try {
			HttpServletRequest request = ServletActionContext.getRequest();
			HttpSession session = request.getSession(false);

			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (session == null) {
				HttpServletResponse response = ServletActionContext.getResponse();
				response.setStatus(HttpServletResponse.SC_MOVED_TEMPORARILY);
				response.sendRedirect(ciplaUrl);
				return invocation.invoke();
			}

			if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equals(Constants.IS_CIPLA)) {

				log.info("sessionId in ciplasessiontracking" + sto.getUser().getToken());
				/*SessionTracking sessionTrack = ciplasessionTrackingService.getCiplaSessionTrackingService(sto.getUser().getToken());
				log.info("sessionId in ciplasessiontracking" + sessionTrack.getStatus());
				if (sessionTrack.getStatus().equalsIgnoreCase("true")) {
					return invocation.invoke();
				} else if (environmentType.equals(Constants.ENVIRONMENT_TYPE_DEV)) {*/
					return invocation.invoke();
				}
			/*
				else {
					HttpServletResponse response = ServletActionContext.getResponse();
					response.setStatus(HttpServletResponse.SC_MOVED_TEMPORARILY);
					response.sendRedirect(ciplaUrl);
					return invocation.invoke();
				}
						}*/
		}

		catch (Exception e) {
			HttpServletResponse response = ServletActionContext.getResponse();
			response.setStatus(HttpServletResponse.SC_MOVED_TEMPORARILY);
			response.sendRedirect(ciplaUrl);
			return invocation.invoke();

		}
		return ciplaUrl;
	}

}
