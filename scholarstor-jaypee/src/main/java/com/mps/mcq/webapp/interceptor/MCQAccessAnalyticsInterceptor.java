package com.mps.mcq.webapp.interceptor;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;

import com.mps.common.Constants;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.PageAccessAnalytics;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.PageAccessAnalyticsService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class MCQAccessAnalyticsInterceptor extends ActionSupport implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = 898879923300946441L;

	@Value("${publisher.code}")
	private String publisherCode;
	private Long userId;
	private String userType;
	private String ipAddress;
	private String mcqAccessAllow;
	private String instituteCode="OTH";
	
	@Autowired
	PageAccessAnalyticsService pageAccessAnalyticsService;
	
	@Autowired
	private InstituteDAO insDao;
	
	
	@Autowired
	IBrowseService browseService;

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
			long instituteId = 0;
			String mcqStatus = null;
			if(sto.getInstitutes()!=null && !sto.getInstitutes().isEmpty()) {
				 instituteId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());		
				 mcqStatus = insDao.getMCQStatusByInstituteId(instituteId).toLowerCase();
			}
			//if(sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() &&  sto.getInstitutes().get(0).getInstituteId()!=null) {
			if(sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() &&  sto.getInstitutes().get(0).getInstituteId()!=null && mcqStatus.equals(Constants.INSTITUTE_STATUS_PAID) ) {
				userId=sto.getUser().getUserId();
				userType=Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
				mcqAccessAllow=Constants.SET_FLAG_1;
			}else if(sto.getUser() != null && sto.getUser().getUserId()!=0) {
				userId=sto.getUser().getUserId();
				userType=Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
				mcqAccessAllow=Constants.SET_FLAG_1;
			}else if (sto.isReferrelVal()) {
				userId = (long) 0;
				userType = Constants.REFERREL;
				mcqAccessAllow=Constants.SET_FLAG_1;
			}else {
				userId=(long) 0;
				userType=Constants.ANONYMOUS;
				mcqAccessAllow=Constants.SET_FLAG_0;
			}
			
			String examResultId=request.getParameter("examResultId");
			request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();
			String sessionId = session.getId();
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

			String referrerUrl = request.getHeader(HttpHeaders.REFERER);

			ExecutorService executorService = Executors.newFixedThreadPool(1);
			Runnable runnable = () -> {

				PageAccessAnalytics pageAccessAnalytics = new PageAccessAnalytics();
				pageAccessAnalytics.setPublisherId(publisherId);
				pageAccessAnalytics.setUserId(userId);
				pageAccessAnalytics.setUserType(userType);
				pageAccessAnalytics.setSessionId(sessionId);
				pageAccessAnalytics.setRemoteIp(ipAddress);
				pageAccessAnalytics.setPageId(examResultId);
				pageAccessAnalytics.setPageType(Constants.SUPP_INFO_TYPE_MCQ);
				pageAccessAnalytics.setCreatedDate(LocalDateTime.now());
				pageAccessAnalytics.setRefererUrl(referrerUrl);
				pageAccessAnalytics.setAccessAllow(mcqAccessAllow);
				pageAccessAnalytics.setInstituteCode(instituteCode);
				pageAccessAnalyticsService.insertPageAccessAnalytics(pageAccessAnalytics);
			};
			executorService.execute(runnable);

			executorService.shutdown();
		}
		return invocation.invoke();
	}

}
