package com.mps.cases.webapp.interceptor;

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

import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.model.PageAccessAnalytics;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.PageAccessAnalyticsService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class OSCEsAccessAnalyticsInterceptor extends ActionSupport implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = 898879923300946441L;

	@Value("${publisher.code}")
	private String publisherCode;

	private Long userId;
	private String userType;
	private String caseAccessAllow;

	@Autowired
	PageAccessAnalyticsService pageAccessAnalyticsService;

	private String ipAddress;

	@Autowired
	IBrowseService browseService;
	@Autowired
	CiplaBrowseService ciplaBrowseService;
	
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
		String strategyType = (String) request.getAttribute("strategyType");
		String isbn = request.getParameter("isbn");
		if (sto != null) {
			if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null) {
				userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				userType = Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
			}else if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
				if(sto.getUser().getCustomerType().contentEquals("CIPLA")) {
					int isbnAccessCheck = 0;
					String category = "";
					category = sto.getUser().getSpeciality();
					isbnAccessCheck = ciplaBrowseService.getIsbnAccessCheck(isbn, category);
					if (isbnAccessCheck < 1) {
						caseAccessAllow=Constants.SET_FLAG_0;
					}else {
						caseAccessAllow=Constants.SET_FLAG_1;
					}
					}else if(strategyType.contentEquals("Paid")){
						caseAccessAllow=Constants.SET_FLAG_0;
				}else {
					caseAccessAllow=Constants.SET_FLAG_1;
				}
			}else if (sto.isReferrelVal()) {
				userId = (long) 0;
				userType = Constants.REFERREL;
				caseAccessAllow=Constants.SET_FLAG_1;
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
				if(strategyType.contentEquals("Paid")){
					caseAccessAllow=Constants.SET_FLAG_0;
				}else {
					caseAccessAllow=Constants.SET_FLAG_1;
				}
			}

			String bookCaseId = request.getParameter("id");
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
			if (sto.getInstitutes() != null && sto.getInstitutes().size() > 0 && sto.getInstitutes().get(0).getInstituteId() != null) {
				userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				userType = Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
			} else if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
			}

			String referrerUrl = request.getHeader(HttpHeaders.REFERER);

			ExecutorService executorService = Executors.newFixedThreadPool(1);
			Runnable runnable = () -> {

				PageAccessAnalytics pageAccessAnalytics = new PageAccessAnalytics();
				pageAccessAnalytics.setPublisherId(publisherId);
				pageAccessAnalytics.setUserId(userId);
				pageAccessAnalytics.setUserId(sto.getUser().getUserId());
				pageAccessAnalytics.setUserId(userId);
				pageAccessAnalytics.setUserType(userType);
				pageAccessAnalytics.setSessionId(sessionId);
				pageAccessAnalytics.setRemoteIp(ipAddress);
				pageAccessAnalytics.setPageId(bookCaseId);
				pageAccessAnalytics.setPageType(Constants.INFO_TYPE_OSCES);
				pageAccessAnalytics.setCreatedDate(LocalDateTime.now());
				pageAccessAnalytics.setUserType(userType);
				pageAccessAnalytics.setRefererUrl(referrerUrl);
				pageAccessAnalytics.setAccessAllow(caseAccessAllow);
				pageAccessAnalytics.setInstituteCode(instituteCode);
				pageAccessAnalyticsService.insertPageAccessAnalytics(pageAccessAnalytics);
			};
			executorService.execute(runnable);

			executorService.shutdown();
		}
		return invocation.invoke();
	}

}
