package com.mps.journal.webapp.interceptor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.annotation.Resource;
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
import com.mps.common.Constants;
import com.mps.common.model.PageAccessAnalytics;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.IResourceStrategyService;
import com.mps.common.service.PageAccessAnalyticsService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalResourceBean;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class JournalAccessAnalyticsInterceptor extends ActionSupport implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = 898879923300946441L;

	@Value("${publisher.code}")
	private String publisherCode;
	private Long userId;
	private String userType;
	private String ipAddress;
	private String articleDoi;
	private String journalAccessAllow;
	private String instituteCode = "OTH";

	@Autowired
	PageAccessAnalyticsService pageAccessAnalyticsService;
	@Autowired
	IBrowseService browseService;
	@Resource
	private JournalService journalService;
	private static final Logger log = LogManager.getLogger(JournalAccessAnalyticsInterceptor.class);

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
		List<String> subscribedJournalsList = new ArrayList<String>();
		String journalCode = request.getParameter("jCode").trim();
		if (sto != null) {
			if(sto.getUser() != null && sto.getUser().getUserId()!=0 && sto.getInstitutes().isEmpty()) {
			//if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
				if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
					subscribedJournalsList = journalService.getCiplaJournalSubscriptionList(sto.getUser().getUserId());
				} else {
					Set<Role> roles = sto.getUser().getRoles();
					if (CollectionUtils.isNotEmpty(roles)) {
						for (Role role : roles) {
							if (Constants.READER_ROLE.equals(role.getRoleCode())) {
								subscribedJournalsList = journalService
										.getJournalSubscriptionList(sto.getUser().getUserId());
								break;
							} else if (Constants.ROLE_INSR.equals(role.getRoleCode())) {
								subscribedJournalsList = journalService
										.getJournalUserSubscriptionList(sto.getUser().getUserId());
							}
						}
					}
				}
				if (journalCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
						&& subscribedJournalsList.contains(journalCode)) {
					journalAccessAllow = Constants.SET_FLAG_1;
				} else {
					journalAccessAllow = Constants.SET_FLAG_0;
				}
			}
			
			  else if(sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() &&
			  sto.getInstitutes().get(0).getInstituteId()!=null) {
				  if(sto.getUser() != null && sto.getUser().getUserId()!=0) {
					    userId = sto.getUser().getUserId();
						userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
					    instituteCode=sto.getInstitutes().get(0).getInstituteCode();
				  }else {
			             userId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
			             userType=Constants.INSTITUTION_FOLDER; 
			             instituteCode=sto.getInstitutes().get(0).getInstituteCode(); 
				  }
			  if (journalCode != null && CollectionUtils.isNotEmpty(subscribedJournalsList)
						&& subscribedJournalsList.contains(journalCode)) {
					journalAccessAllow = Constants.SET_FLAG_1;
				} else {
					journalAccessAllow = Constants.SET_FLAG_0;
				}
			  }
			 
			else if (sto.isReferrelVal()) {
				userId = (long) 0;
				userType = Constants.REFERREL;
				journalAccessAllow = Constants.SET_FLAG_1;
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
				journalAccessAllow = Constants.SET_FLAG_0;
			}

			request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();
			String sessionId = session.getId();
			long articleId = 0L;
			long publisherId = browseService.getPublisherIdByCode(publisherCode);
			if (StringUtils.isNoneBlank(request.getParameter("articleId"))) {
				articleId = Long.parseLong(request.getParameter("articleId"));
				articleDoi = browseService.getArticleDoiByArticleId(articleId);

			} else {
				articleDoi = null;
			}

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
			log.info("Journal AccessAnalytics Institute Code Check : Mahi ------------->  " + instituteCode);

			ExecutorService executorService = Executors.newFixedThreadPool(1);
			Runnable runnable = () -> {
				PageAccessAnalytics pageAccessAnalytics = new PageAccessAnalytics();
				pageAccessAnalytics.setPublisherId(publisherId);
				pageAccessAnalytics.setUserId(userId);
				pageAccessAnalytics.setUserType(userType);
				pageAccessAnalytics.setSessionId(sessionId);
				pageAccessAnalytics.setRemoteIp(ipAddress);
				pageAccessAnalytics.setJournalCode(journalCode);
				if (StringUtils.isNotBlank(articleDoi)) {
					pageAccessAnalytics.setArticleDOI(articleDoi);
					pageAccessAnalytics.setPageType(Constants.INFO_TYPE_ARTICLE);
				} else {
					pageAccessAnalytics.setPageType(Constants.INFO_TYPE_JOURNAL);
				}
				pageAccessAnalytics.setCreatedDate(LocalDateTime.now());
				pageAccessAnalytics.setRefererUrl(referrerUrl);
				pageAccessAnalytics.setAccessAllow(journalAccessAllow);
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
