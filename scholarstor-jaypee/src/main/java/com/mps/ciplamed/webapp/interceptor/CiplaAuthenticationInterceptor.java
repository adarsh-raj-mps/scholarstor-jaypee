package com.mps.ciplamed.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class CiplaAuthenticationInterceptor implements Interceptor {
	private static final long serialVersionUID = -6007644084010134141L;
	private static final Logger log = LogManager.getLogger(CiplaAuthenticationInterceptor.class);

	@Value("${ciplamed.app.url}")
	private String ciplaUrl;

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${use.aws.s3}")
	private String useAWSS3;

	@Value("${cloudfront.url}")
	private String cloudfrontUrl;

	@Autowired
	private CiplaBrowseService ciplaBrowseService;

	@Override
	public void destroy() {
		log.debug("CiplaAuthenticationInterceptor destroy");

	}

	@Override
	public void init() {
		log.debug("CiplaAuthenticationInterceptor initialized");

	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {

		try {
			HttpServletRequest request = ServletActionContext.getRequest();
			HttpSession session = request.getSession(true);
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			Authentication userName = SecurityContextHolder.getContext().getAuthentication();
			if (userName != null) {
				log.info("Cipla authentication interceptor Authenticated username" + userName.getPrincipal());
			}

			if (session == null) {
				HttpServletResponse response = ServletActionContext.getResponse();
				//SecurityContextHolder.clearContext();
				response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
				response.sendRedirect(ciplaUrl);
				return null;
			}

			if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equals(Constants.IS_CIPLA)) {
				String ciplaLogoURL = ciplaBrowseService.getCiplaSpecialityLogo(sto.getUser().getSpeciality(), useAWSS3, cloudfrontUrl);
				if (StringUtils.isNotBlank(ciplaLogoURL)) {
					request.setAttribute("ciplaLogoURL", ciplaLogoURL);
				}
				request.setAttribute("strategyType", Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				return invocation.invoke();
			} else {
				log.info("In else part of  CiplaAuthenticationInterceptor");

				if (sto != null) {
					log.info("User information inside ciplaAuthentication only sto");
					if (sto.getUser() != null) {
						log.info("User information inside ciplaAuthentication" + sto.getUser());
					}
				}
				HttpServletResponse response = ServletActionContext.getResponse();
				response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
				response.sendRedirect(ciplaUrl);
				return null;
			}
		} catch (Exception e) {
			HttpServletResponse response = ServletActionContext.getResponse();
			response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
			response.sendRedirect(ciplaUrl);
			return null;
		}
	}
}