package com.mps.common.webapp.filter;

import java.io.IOException;
import java.time.LocalDateTime;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;

import com.mps.book.util.AESCryptUtils;
import com.mps.common.Constants;
import com.mps.common.dao.UserDao;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

/**
 * Servlet Filter implementation class RestAuthenticate
 */

public class RestPreAuthenticationFilter extends AbstractPreAuthenticatedProcessingFilter {

	private static final Logger log = LogManager.getLogger(RestPreAuthenticationFilter.class);

	private String targetUrl;

	@Value("${cipla.home.page.url}")
	private String appUrl;
	@Value("${ciplamed.app.url}")
	private String ciplaUrl;
	@Autowired
	private UserDao userDao;
	private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

	@Override
	protected Object getPreAuthenticatedPrincipal(HttpServletRequest request) {
		log.debug("In RestPreAuthenticationFilter getPreAuthenticatedPrincipal ");
		AESCryptUtils aesCryptUtils = new AESCryptUtils();
		User user = new User();
		try {
			aesCryptUtils = new AESCryptUtils();
		} catch (Exception e1) {
			log.error(e1.getMessage());
		}
		String userName =null;
		String uname= null;
		String uniqueCode= null;
		String decUname=null;
		String speciality=null;
		boolean userautoRegistration= false;
		String principal = null;
		// Add for API parameter Check and get All uname for differentiate with url login.
		if(!request.getParameter("username").isEmpty() && (request.getParameter("uname")!= null )) {
			userName= aesCryptUtils.encrypt(request.getParameter("username"));
			principal= userName ;
		}else {
			userName = request.getParameter("username");
			if(!StringUtils.isEmpty(request.getParameter("uniquecode"))&& request.getParameter("uniquecode").length()>2) {
				uniqueCode = request.getParameter("uniquecode");
				uname = request.getParameter("fname");
				try {
				 decUname = aesCryptUtils.decrypt(userName);
				 speciality= aesCryptUtils.decrypt(request.getParameter("speciality"));
				 //redeemCode = userDao.verifyRedeemCode(uniqueCode,"SUNPHARMA");
				 if(decUname!= null  && (uniqueCode != null && !StringUtils.isEmpty(uniqueCode))) {
					 logger.debug("Auto Registration for Cipla User in in with unique code  "+uniqueCode);
					 user.setEnabled(true);
					 user.setIsCiplaUser("Y");
					 user.getAddress().setCountry("101");
					 user.setUsername(decUname);
					 user.setEmail(decUname); 
					 user.setEncryptedPassword(aesCryptUtils.encrypt("cipla"));
					 user.setDateRegistered(LocalDateTime.now());
					 user.setDateLastLogin(LocalDateTime.now());
					 user.setUpdatedBy(0);
					 user.setFirstName(uname);
					 user.setCustomerType(Constants.USER_TYPE);
					 user.setSpeciality(speciality);
					 userautoRegistration = userDao.verifyCiplaUser(user);
					 if(userautoRegistration) {
						 principal= userName ;
					 }else {
						 logger.debug("Auto Registration for Cipla User in in user table or map_user speciality table -->"); 
						 principal= null ; 
					 }
				 
				 }
				 }catch (Exception e) {
					logger.debug("Auto Registration for Cipla User -->"+e.getMessage());
				}
			}else {
				logger.debug("Auto Registration for Cipla User in in with unique code not exist ************  ");
				 principal= userName ;
			}
		}
			log.info("In rest preauthentication filter : " + principal);
		return principal;
	}

	@Override
	protected Object getPreAuthenticatedCredentials(HttpServletRequest request) {
		String sessionId = request.getParameter("session");
		return sessionId;
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, Authentication authResult) {

		HttpSession session = request.getSession();
		User userDetail = (User) authResult.getPrincipal();

		log.debug("RestPreAuthenticationFilter - successfulAuthentication - userDetail before save : " + userDetail);

		SessionTrackingObject sto = new SessionTrackingObject();

		sto.setUser(userDetail);

		User user = (User) userDao.loadCiplaUserByUsername(userDetail.getUsername());

		if (user != null) {
			sto.setUser(user);
		}
		session.setAttribute(Constants.USERNAME, userDetail.getUsername());

		ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
		log.info("RestPreAuthenticationFilter - successfulAuthentication target URl is " + targetUrl);

		//targetUrl = (String) session.getAttribute("targetUrl");

		targetUrl = appUrl;

		log.debug("RestPreAuthenticationFilter targetUrl : " + targetUrl);

		try {
			super.successfulAuthentication(request, response, authResult);

		} catch (Exception e) {
			log.debug("RestPreAuthenticationFilter successfulAuthentication exception while redirecting for login : " + e);
		}
	}

	@Override
	public void setCheckForPrincipalChanges(boolean checkForPrincipalChanges) {

		super.setCheckForPrincipalChanges(checkForPrincipalChanges);
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

		if (SecurityContextHolder.getContext().getAuthentication() != null) {
			String sessionId = ((WebAuthenticationDetails) SecurityContextHolder.getContext().getAuthentication().getDetails()).getSessionId();
			log.info("In pre Authentication filter do Filter Method Current user login as" + sessionId);
			if (StringUtils.isEmpty(sessionId)) {
				SecurityContextHolder.clearContext();
			}
		}

		super.doFilter(request, response, chain);
	}

	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) {
		log.info("In RestPreAuthenticationFilter unsuccessfulAuthentication ");
		SecurityContextHolder.clearContext();

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null) {
			sto.setUser(null);
		}
		targetUrl = ciplaUrl;
		try {
			log.debug("RestPreAuthenticationFilter unsuccessfulAuthentication()" + targetUrl);
			redirectStrategy.sendRedirect(request, response, targetUrl);
		} catch (IOException e) {

			log.debug("RestPreAuthenticationFilter unsuccessfulAuthentication()" + e.getMessage());
		}
		/*	if (requestContext.equalsIgnoreCase("/login.action") || requestContext.contains("authenticate")) {
				try {
					String encryptedCartIds = cookieUtility.getEncryptedCartItemIds(session.getId());
					if (encryptedCartIds != null && encryptedCartIds.length() > 0) {
						Cookie cookieCartItem = new Cookie(Constants.COOKIE_CARTITEM, encryptedCartIds);
						cookieCartItem.setSecure(true);//for 10 minutes the cookie will stay
						cookieCartItem.setMaxAge(60 * 10);//for 10 minutes the cookie will stay
						response.addCookie(cookieCartItem);
					}
					//finally redirect
					log.debug("RestPreAuthenticationFilter unsuccessfulAuthentication() ssoLoginUrl + targetUrl : " + ssoLoginUrl + targetUrl);
					redirectStrategy.sendRedirect(request, response, ssoLoginUrl + targetUrl);
				} catch (IOException e) {
					log.info("RestPreAuthenticationFilter unsuccessfulAuthentication() exception : " + e);
				}
			}*/
	}

}
