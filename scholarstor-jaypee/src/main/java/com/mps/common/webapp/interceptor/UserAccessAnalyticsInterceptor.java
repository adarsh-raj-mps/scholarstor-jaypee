package com.mps.common.webapp.interceptor;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserAccessAnalytics;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.UserAccessAnalyticsService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class UserAccessAnalyticsInterceptor extends ActionSupport implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = 898879923300946441L;

	@Value("${publisher.code}")
	private String publisherCode;
	private Long userId;
	private String userType;
	@Autowired
	UserAccessAnalyticsService userAccessAnalyticsService;

	@Autowired
	IBrowseService browseService;

	private String ipAddress;
	
	private String instituteCode="OTH";

	@Override
	public void destroy() {
		// TODO Auto-generated method stub

	}

	@Override
	public void init() {
		// TODO Auto-generated method stub
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		HttpServletRequest request = ServletActionContext.getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		if (sto != null) {

			if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			} else if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null) {
				userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				userType = Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
			}else if (sto.isReferrelVal()) {
				userId = (long) 0;
				userType = Constants.REFERREL;
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
			}
			String userAgent = request.getHeader("User-Agent");
			request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();
			String sessionId = session.getId();
			sto.setSessionId(sessionId);
			long publisherId = browseService.getPublisherIdByCode(publisherCode);
			if (request.getHeader("X-FORWARDED-FOR") != null) {
				ipAddress = request.getHeader("X-FORWARDED-FOR");
				String[] ips = ipAddress.split(",");
				if (ips.length > 1) {
					ipAddress = ips[ips.length - 2].trim();
				} else if (ips.length == 1) {
					ipAddress = ips[0].trim();
				}
			}
			if (StringUtils.isBlank(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = request.getRemoteAddr();
			}
			ExecutorService executorService = Executors.newFixedThreadPool(1);
			Runnable runnable = () -> {
				UserAccessAnalytics userAccessAnalytics = new UserAccessAnalytics();
				userAccessAnalytics.setPublisherId(publisherId);
				userAccessAnalytics.setUserId(userId);
				userAccessAnalytics.setUserType(userType);
				userAccessAnalytics.setSessionId(sessionId);
				userAccessAnalytics.setRemoteIp(ipAddress);
				userAccessAnalytics.setRemoteIpInet(" ");
				userAccessAnalytics.setUserAgent(userAgent);
				userAccessAnalytics.setLogoutTime(LocalDateTime.now());
				userAccessAnalytics.setLoginFlag(Constants.DISPLAY_STATUS_INACTIVE);
				userAccessAnalytics.setLoginStatus(Constants.DISPLAY_STATUS_ACTIVE);
				userAccessAnalytics.setCreatedDate(LocalDateTime.now());
				userAccessAnalytics.setInstituteCode(instituteCode);
				userAccessAnalyticsService.insertUserAccessAnalytics(userAccessAnalytics);
			};
			executorService.execute(runnable);

			executorService.shutdown();
		}
		return invocation.invoke();
	}

}
