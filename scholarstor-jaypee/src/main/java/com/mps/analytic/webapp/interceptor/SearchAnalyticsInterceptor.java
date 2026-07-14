package com.mps.analytic.webapp.interceptor;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.analytic.model.SearchAnalytics;
import com.mps.analytic.service.SearchAnalyticsService;
import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.IBrowseService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class SearchAnalyticsInterceptor extends ActionSupport implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = 8739394623300946441L;

	@Value("${publisher.code}")
	private String publisherCode;

	@Autowired
	SearchAnalyticsService searchAnalyticsService;
	@Autowired
	IBrowseService browseService;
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
		Long userId;
		String userType;
		HttpServletRequest request = ServletActionContext.getRequest();

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		if (sto != null) {

			if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			}else if (sto.isReferrelVal()) {
				userId = (long) 0;
				userType = Constants.REFERREL;
			} else if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null) {
				userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				userType = Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
			}

			request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();
			long publisherId = browseService.getPublisherIdByCode(publisherCode);
			//HttpSession session
			String searchKeyword = request.getParameter("searchTerm");
			StringBuilder searchFilter = new StringBuilder();

			if (StringUtils.isNotBlank(searchKeyword)) {
				searchFilter.append(searchKeyword);
			} else {

				if (StringUtils.isNotBlank(request.getParameter("docType"))) {
					searchFilter.append("DocumentType: " + request.getParameter("docType"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("subject"))) {
					searchFilter.append("Speciality : " + request.getParameter("subject"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("isbn"))) {
					searchFilter.append("ISBN/ISNN : " + request.getParameter("isbn"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("articletitle"))) {
					searchFilter.append("Title: " + request.getParameter("articletitle"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("authors"))) {
					searchFilter.append("Authors: " + request.getParameter("authors"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("id"))) {
					searchFilter.append("DOI: " + request.getParameter("id"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("volume"))) {
					searchFilter.append("Volume: " + request.getParameter("volume"));
					searchFilter.append(";");

				}
				if (StringUtils.isNotBlank(request.getParameter("bookType"))) {
					searchFilter.append("BookType : " + request.getParameter("bookType"));
					searchFilter.append(";");

				}

				if (StringUtils.isNotBlank(request.getParameter("frmPubYear"))) {
					searchFilter.append(" FromYear : " + request.getParameter("frmPubYear"));
					searchFilter.append(";");
				}
				if (StringUtils.isNotBlank(request.getParameter("toPubYear"))) {
					searchFilter.append("ToYear : " + request.getParameter("toPubYear"));
					searchFilter.append(";");
				}
				if (StringUtils.isNotBlank(request.getParameter("keyword"))) {
					searchFilter.append("Keyword : " + request.getParameter("keyword"));
					searchFilter.append(";");
				}
			}

			ExecutorService executorService = Executors.newCachedThreadPool();
			Runnable runnable = () -> {

				SearchAnalytics searchAnalytic = new SearchAnalytics();
				searchAnalytic.setUserId(userId);
				searchAnalytic.setSearchKeyword(searchFilter.toString());
				searchAnalytic.setSessionId(session.getId());
				searchAnalytic.setPublisherId(publisherId);
				searchAnalytic.setUserType(userType);
				searchAnalytic.setCreatedDate(LocalDateTime.now());
				searchAnalytic.setInstituteCode(instituteCode);
				searchAnalyticsService.insertSearchAnalytics(searchAnalytic);
				try {
					Thread.sleep(8000l);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			};
			executorService.execute(runnable);

			executorService.shutdown();
		}
		return invocation.invoke();
	}

}
