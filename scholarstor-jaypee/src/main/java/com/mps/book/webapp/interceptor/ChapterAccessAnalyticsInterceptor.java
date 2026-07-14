package com.mps.book.webapp.interceptor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;

import com.mps.ciplamed.webapp.action.CiplaBrowseAction;
import com.mps.common.Constants;
import com.mps.common.dao.impl.UserDaoImpl;
import com.mps.common.model.PageAccessAnalytics;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.PageAccessAnalyticsService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class ChapterAccessAnalyticsInterceptor extends ActionSupport implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = 898879923300946441L;

	@Value("${publisher.code}")
	private String publisherCode;
	private Long userId;
	private String userType;
	private String ipAddress;
	private String chapterAccessAllow;
	private String instituteCode="OTH";
	@Autowired
	PageAccessAnalyticsService pageAccessAnalyticsService;
	@Autowired
	IBrowseService browseService;
	
	private static final Logger log = LogManager.getLogger(ChapterAccessAnalyticsInterceptor.class);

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
		if (sto != null) {
			if(sto.getUser() != null && sto.getUser().getUserId()!=0 && sto.getInstitutes().isEmpty()) {
			//if(sto.getUser() != null && sto.getUser().getUserId()!=0) {
				userId=sto.getUser().getUserId();
				userType=Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
				if(strategyType.contentEquals("Paid")){
					chapterAccessAllow=Constants.SET_FLAG_0;
				}else {
					chapterAccessAllow=Constants.SET_FLAG_1;
				}}
				else if(sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() &&  sto.getInstitutes().get(0).getInstituteId()!=null) {
					  if(sto.getUser() != null && sto.getUser().getUserId()!=0) {
						    userId = sto.getUser().getUserId();
							userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
						    instituteCode=sto.getInstitutes().get(0).getInstituteCode();
					  }else {
				             userId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				             userType=Constants.INSTITUTION_FOLDER; 
				             instituteCode=sto.getInstitutes().get(0).getInstituteCode(); 
					  }
					if(strategyType.contentEquals("Paid")){
						chapterAccessAllow=Constants.SET_FLAG_0;
					}else {
						chapterAccessAllow=Constants.SET_FLAG_1;
					}
					
				}else if (sto.isReferrelVal()) {
				userId = (long) 0;
				userType = Constants.REFERREL;
				chapterAccessAllow=Constants.SET_FLAG_1;
			}else {
				userId=(long) 0;
				userType=Constants.ANONYMOUS;
				if(strategyType.contentEquals("Paid")){
					chapterAccessAllow=Constants.SET_FLAG_0;
				}else {
					chapterAccessAllow=Constants.SET_FLAG_1;
				}
			}

			String chNo=request.getParameter("chapterNo");
			String isbn=request.getParameter("isbn");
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
				log.info("Chapter AccessAnalytics Institute Code Check : Mahi ------------->  " + instituteCode);
			ExecutorService executorService = Executors.newFixedThreadPool(1);
			Runnable runnable = () -> {
				PageAccessAnalytics pageAccessAnalytics = new PageAccessAnalytics();
				pageAccessAnalytics.setPublisherId(publisherId);
				pageAccessAnalytics.setUserId(userId);
				pageAccessAnalytics.setUserType(userType);				
				pageAccessAnalytics.setSessionId(sessionId);
				pageAccessAnalytics.setRemoteIp(ipAddress);
				pageAccessAnalytics.setPageId(isbn);
				pageAccessAnalytics.setChapterNumber(chNo);
				pageAccessAnalytics.setPageType(Constants.INFO_TYPE_CHAPTER);
				pageAccessAnalytics.setCreatedDate(LocalDateTime.now());
				pageAccessAnalytics.setRefererUrl(referrerUrl);
				pageAccessAnalytics.setAccessAllow(chapterAccessAllow);
				pageAccessAnalytics.setInstituteCode(instituteCode);
				pageAccessAnalytics.setUserId(userId);
				pageAccessAnalytics.setUserType(userType);

				pageAccessAnalyticsService.insertPageAccessAnalytics(pageAccessAnalytics);			
			};
			executorService.execute(runnable);
			

			executorService.shutdown();
		}
		return invocation.invoke();
	}

	

}
