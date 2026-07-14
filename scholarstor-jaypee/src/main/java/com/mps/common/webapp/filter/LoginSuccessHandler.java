package com.mps.common.webapp.filter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import com.mps.common.Constants;
import com.mps.common.authentication.UserManager;
import com.mps.common.dao.UserDao;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.model.UserAccessAnalytics;
import com.mps.common.model.UserLogoutDetails;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.ResourceAccessControl;
import com.mps.common.service.UserAccessAnalyticsService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.SubscriptionScope;
import com.mps.common.webapp.util.SubscriptionSource;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionSet;

public class LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
	private static final Logger log = LogManager.getLogger(LoginSuccessHandler.class);

	private User user;

	private String targetUrl;

	private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

	@Autowired
	IBrowseService browseService;
	private String ipAddress;
	@Value("${publisher.code}")
	private String publisherCode;
	private Long userId;
	private String userType;
	@Autowired
	UserAccessAnalyticsService userAccessAnalyticsService;

	@Autowired
	private ResourceAccessControl resourceAccessControl;

	@Autowired
	private UserManager userManager;

	@Autowired
	private UserDao userDao;

	@Value("${home.page.url}")
	private String appUrl;
	@Value("${endocrine.home.page.url}")
	private String endocrineUrlHome;
	@Value("${endocrine.home.securepage.url}")
	private String endocrineUrlSecureHome;
	
	@Value("${entcrine.home.page.url}")
	private String entcrineUrlHome;
	@Value("${entcrine.home.securepage.url}")
	private String entcrineUrlSecureHome;
	
	@Value("${organscrine.home.page.url}")
	private String organscrineUrlHome;
	@Value("${organscrine.home.securepage.url}")
	private String organscrineUrlSecureHome;
	
	@Value("${orthocrine.home.page.url}")
	private String orthocrineUrlHome;
	@Value("${orthocrine.home.securepage.url}")
	private String orthocrineUrlSecureHome;
	
	@Value("${imedicine.home.page.url}")
	private String imedicineUrlHome;
	@Value("${imedicine.home.securepage.url}")
	private String imedicineUrlSecureHome;
	
	@Value("${dbgyncrine.home.page.url}")
	private String dbgyncrineUrlHome;
	@Value("${dbgyncrine.home.securepage.url}")
	private String dbgyncrineUrlSecureHome;
	
	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineUrlHome;
	
	@Value("${guidermcrine.home.securepage.url}")
	private String guidermcrineUrlSecureHome;
	
	private String instituteCode="OTH";
	//1337
	private static Map<String, HttpSession> sessionObjectMap = new HashMap<String, HttpSession>();	
	public static HttpSession getHttpSession(String sessionID)
    {
        return sessionObjectMap.get(sessionID);
    }
		
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
		log.debug("Start LoginSuccessHandler onAuthenticationSuccess...");
		user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		//SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.JAYPEE.toString()))) {
			sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			userDao.updateFirstLoginStatus(user);
		} else {
			sto = new SessionTrackingObject();
		}

		List<Subscription> subscriptions = resourceAccessControl.getUserSubscription(user.getUserId());
		if (sto.getSubscriptionSet() != null) {
			SubscriptionSet subs = new SubscriptionSet();
			subs.setSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal, subscriptions);
			sto.getSubscriptionSet().add(subs);
		}
		user.setMigratedId(userManager.getUserMigratedId(user.getUserId()));
		sto.setUser(user);
		//date_last_login  column update behalf of User id
		/*if (user != null) {
			userManager.updateDateLastLogin(user);
		}*/
		//sto = iBrowseService.setCartItems(request, response, sto);
		
		//1337 begin
		HttpSession sessionUser = request.getSession(false);
		sessionObjectMap.put(sessionUser.getId(), sessionUser);
		log.debug("sessionObjectMap-->"+sessionObjectMap.size());
		
		Long loginUserId=null;
		String userType=null;
		String customerType=null;
		if(sto !=null) {
			if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				loginUserId = sto.getUser().getUserId();
				customerType=sto.getUser().getCustomerType();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			}
			
			if (sto.getUser() != null && sto.getUser().getApproved().equalsIgnoreCase("N")) {
			log.debug("You are not an authorized user.");
			targetUrl = "/authenticate?userNotauthorized=true";
			redirectStrategy.sendRedirect(request, response, targetUrl);
			return;
			}
		}	
		log.debug("loginUserId-->"+loginUserId);		
		 
		
		ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
		handle(request, response, authentication);
		super.clearAuthenticationAttributes(request);
		try {
			intercept(request, sto);
		} catch (Exception e) {
			log.error("Exception at User Access Analytics on Login Authentication" + e);
		}
		log.info("End LoginSuccessHandler onAuthenticationSuccess...");
	}

	@Override
	protected void handle(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		targetUrl = (String) request.getSession().getAttribute("targetUrl");

		String url = request.getServerName();
		log.info("Server url: " + url);
		log.info("orthocrineUrlHome url: " + orthocrineUrlHome);
		log.info("orthocrineUrlSecure url: " + orthocrineUrlSecureHome);
		log.info("dbgyncrineUrlHome url: " + dbgyncrineUrlHome);

		
		 if (url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome)) {
			targetUrl = "/iMedicineHome";
		log.info("Condition check under home url: " + targetUrl);
		}else if(url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome)) {
			targetUrl = "/entPharmaHome";
			log.info("Condition check url: " + targetUrl);
		}else if(url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome)|| url.contains(dbgyncrineUrlSecureHome)) {
			targetUrl = "/obgynPharmaHome";
			log.info("Condition check url: " + targetUrl);
		}else if (url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome)) {
			targetUrl = "/organsPharmaHome";
			log.info("Condition check under home url: " + targetUrl);
		}else if (url.equalsIgnoreCase(guidermcrineUrlHome) || url.equalsIgnoreCase(guidermcrineUrlSecureHome)) {
			targetUrl = "/abc";
			log.info("Condition check under home url: " + targetUrl);
		}else if (url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome)) {
			if (!(targetUrl == null || targetUrl.contains("authenticate"))) {
				targetUrl = targetUrl;
			}else
			{
			targetUrl = "/orthoPharmaHome";
			}
			log.info("Condition check under home url: " + targetUrl);
		}else if (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome)) {
			targetUrl = "/home";
			log.info("Condition check under home url: " + targetUrl);
		}
		else if (targetUrl == null || targetUrl.contains("authenticate")) {
			targetUrl = appUrl;
		}
		
		log.info("LoginSuccessHandler handle: " + targetUrl);
		redirectStrategy.sendRedirect(request, response, targetUrl);
	}

	public String intercept(HttpServletRequest request, SessionTrackingObject sto) throws Exception {
		if (sto != null) {
			if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			} else if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null) {
				userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				userType = Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
			}
			String userAgent = request.getHeader("User-Agent");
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
				userAccessAnalytics.setLoginTime(LocalDateTime.now());
				userAccessAnalytics.setLoginFlag(Constants.DISPLAY_STATUS_ACTIVE);
				userAccessAnalytics.setLoginStatus("1");
				userAccessAnalytics.setCreatedDate(LocalDateTime.now());
				userAccessAnalytics.setInstituteCode(instituteCode);
				userAccessAnalyticsService.insertUserAccessAnalytics(userAccessAnalytics);
			};
			executorService.execute(runnable);

			executorService.shutdown();
		}
		return "";
	}

}
