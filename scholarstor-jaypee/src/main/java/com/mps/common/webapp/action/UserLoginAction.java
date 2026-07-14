package com.mps.common.webapp.action;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Banner;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserLogoutDetails;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.filter.LoginSuccessHandler;
import com.mps.common.webapp.util.CookieUtility;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

/**
 * Login/Logout Action class. Code moved from PasswordHintAction
 * @author shaweta.sharma
 *
 */
public class UserLoginAction extends BaseAction {

	private static final Logger LOG = LogManager.getLogger(UserLoginAction.class);

	private static final long serialVersionUID = 2217818342904282748L;

	@Value("${shibboleth.logout.url}")
	private String shibbolethLogOutUrl;
	@Value("${ciplamed.app.url}")
	private String ciplaUrl;

	@Value("${manuscript.base.url}")
	private String manuscriptBaseUrl;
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
	
	@Value("${ciplamed.home.page.url}")
	private String ciplaUrlHome;
	
	@Value("${ciplamed.home.securepage.url}")
	private String ciplaUrlSecureHome;

	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineUrlHome;
	
	@Value("${guidermcrine.home.securepage.url}")
	private String guidermcrineUrlSecureHome;
	
	@Autowired
	private CookieUtility cookieUtility;

	private String targetUrl;

	private String redirectionUrl;

	@Action(value = "logout", interceptorRefs = { @InterceptorRef("userAccessAnalyticsInterceptor") })
	public void logout() throws IOException {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String journalHomePageUrl = (String) request.getSession().getAttribute("journalHomePageUrl");
		HttpSession session = request.getSession(false);
		String url = request.getServerName();
		LOG.info("The server url  In Logout is  " + url);
		String abstractTragetUrl = null;
		/*String logoutSuccessUrl = logOutURL;
		String referrerHeader = request.getHeader("referer") != null ? request.getHeader("referer") : "";
		if (StringUtils.isNotBlank(referrerHeader) && (referrerHeader.contains("ealerts") || referrerHeader.contains("showAlerts") || referrerHeader.contains("editProfile") || referrerHeader.contains("changePassword") || referrerHeader.contains("showSubscriptions")
				|| referrerHeader.contains("showOrders") || referrerHeader.contains("myAccount") || referrerHeader.contains("addToCart") || referrerHeader.contains("deleteFromCart") || referrerHeader.contains("secureCheckOut") || referrerHeader.contains("redirectToPaymentGateway")
				|| referrerHeader.contains("makePayment") || referrerHeader.contains("authenticate") || referrerHeader.contains("signup"))) {
			logoutSuccessUrl = logOutURL;
		}*/
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		abstractTragetUrl = (String) request.getSession().getAttribute("targetUrl");
		targetUrl = getHomePageUrl();
		String referrerHeader = request.getHeader("referer");
		LOG.info("The refferer url  In Logout is  " + referrerHeader);
		if (StringUtils.isNotBlank(referrerHeader)) {

			if (referrerHeader.contains("ealerts") || referrerHeader.contains("showAlerts") || referrerHeader.contains("proceedToCheckout") || referrerHeader.contains("editProfile") || referrerHeader.contains("changePassword") || referrerHeader.contains("showSubscriptions")
					|| referrerHeader.contains("showOrders") || referrerHeader.contains("myAccount") || referrerHeader.contains("addToCart") || referrerHeader.contains("deleteFromCart") || referrerHeader.contains("secureCheckOut") || referrerHeader.contains("redirectToPaymentGateway")
					|| referrerHeader.contains("makePayment") || referrerHeader.contains("authenticate") || referrerHeader.contains("signup") || referrerHeader.contains("journalLogin")) {

				targetUrl = getHomePageUrl();
			} else {
				targetUrl = request.getHeader("referer");
			}
		}

		if (session != null) {
			session.invalidate();

			Cookie[] cookies = request.getCookies();

			if (cookies != null) {

				for (int i = 0; i < cookies.length; i++) {

					Cookie cookie = cookies[i];
					LOG.info("Cookies name in  Logout Method" + cookie.getName());
					if (cookie.getName().contains("shibsession") || cookie.getName().contains("idp") || cookie.getName().contains(Constants.SHIBBOLETH_ENTITY_ID) || cookie.getName().contains(Constants.AUTHENTICATION_TYPE) || cookie.getName().contains(Constants.AUTHENTICATED_VALUE)) {

						logoutShibboleth();
						cookies[i].setValue(null);
						cookies[i].setMaxAge(0);
						cookies[i].setPath("/");
						getResponse().addCookie(cookie);
					}
				}
			}
		}

		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
			targetUrl = ciplaUrl;
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.ORTHOPHARMA)) {
			targetUrl = orthocrineUrlHome;
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.GUIDERM)) {
			targetUrl = guidermcrineUrlHome;
			LOG.info("sto != null && sto.getUser() != null "+ targetUrl);
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.IMEDICINE)) {
			targetUrl = imedicineUrlHome;
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.OBGYNPHARMA)) {
			targetUrl = dbgyncrineUrlHome;
		}
		
		if (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome)) {
			targetUrl = "/sunPharmaHome";
		}else if(url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome)) {
			targetUrl = "/entPharmaHome";
		}else if(url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome)) {
			targetUrl = "/organsPharmaHome";
		/*}else if(url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome) || 
				(orthocrineUrlHome.contains(url) || orthocrineUrlSecureHome.contains(url))) {*/
		}else if(url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome)) {
			targetUrl = "/orthoPharmaHome";
		}else if(url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome)) {
			targetUrl = "/iMedicineHome";
		}else if(url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome)) {
			targetUrl = "/obgynPharmaHome";
		}else if(url.equalsIgnoreCase(guidermcrineUrlHome) || url.equalsIgnoreCase(guidermcrineUrlSecureHome)) {
			targetUrl = "/guidermHome";
			LOG.info("url.equalsIgnoreCase(guidermcrineUrlHome) || "+ targetUrl);
		}
		LOG.info("The targetUrl url  In Logout is  " + targetUrl);
		SecurityContextHolder.clearContext();
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		if((journalHomePageUrl!=null && journalHomePageUrl.contains("browseJournal")) && (abstractTragetUrl.contains("jpdAbstractArticle") || abstractTragetUrl.contains("browseJournal"))) {
			request.getSession().setAttribute("journalHomePageUrl", null);
			LOG.info("journalHomePageUrl!=null && journalHomePageUrl.contains "+ journalHomePageUrl);
			response.sendRedirect(journalHomePageUrl);
			return;
		}
		getResponse().sendRedirect(targetUrl);
	}

	public void logoutShibboleth() throws IOException {

		HttpServletRequest request = getRequest();

		if (StringUtils.isNotBlank(request.getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER))) {

			HttpURLConnection connection = (HttpURLConnection) (new URL(shibbolethLogOutUrl).openConnection());
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setRequestMethod("GET");

			connection.getResponseCode();
		}
	}

	@Action(value = "authenticate", results = { @Result(name = SUCCESS, location = "/ftl/login/login.ftl"), @Result(name = "SUNPHARMA", type = "redirect", location = "${redirectionUrl}"), @Result(name = "ENTPHARMA", type = "redirect", location = "${redirectionUrl}"), @Result(name = "ORGANSPHARMA", type = "redirect", location = "${redirectionUrl}"), @Result(name = "cipla", type = "redirect", location = "${redirectionUrl}"),@Result(name = "IMEDICINE", type = "redirect", location = "${redirectionUrl}"),@Result(name = "ORTHOPHARMA", type = "redirect", location = "${redirectionUrl}"),@Result(name = "OBGYNPHARMA", type = "redirect", location = "${redirectionUrl}"),@Result(name = "GUIDERM", type = "redirect", location = "${redirectionUrl}")})

	public String authenticate() {
		String jcode = null;
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		 HttpServletResponse response = getResponse();
		 //SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAll(request, response, getLogger(),"authenticate()","\r\n" + 
		   		"UserLoginAction.java","authenticate()")==null) {
		   return null;
		   }
		   
		String refererRequestHeader = request.getHeader("Referer");
		String journalFlag = request.getParameter("journalFlag");
		jcode = request.getParameter("jcode");

		String url = request.getServerName();
		if(url.contains("ebooks")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, "EBOOKS");
			request.getSession().setAttribute("registrationstatus", "false");

		}else {
			request.setAttribute(Constants.CUSTOMER_TYPE, "JAYPEE");
		}
		LOG.info("The Given URL is" + url);

		//jcode = refererRequestHeader.split("/")[refererRequestHeader.split("/").length-1];
		LOG.info("The refferere Header is For User: " + refererRequestHeader);
		LOG.info("The Target URL is ", session.getAttribute(targetUrl));
		if (StringUtils.isNotBlank((String) session.getAttribute(targetUrl))) {

			targetUrl = (String) session.getAttribute(targetUrl);

		} else if (session.getAttribute(Constants.REFERER) != null) {
			session.setAttribute("targetUrl", session.getAttribute(Constants.REFERER));
			LOG.debug("UserLoginAction authenticate targetUrl From Session:" + session.getAttribute(Constants.REFERER));
		} else if (StringUtils.isNotBlank(refererRequestHeader)) {
			if (orthocrineUrlHome.contains(url) || orthocrineUrlSecureHome.contains(url) && 
					!(refererRequestHeader == null || refererRequestHeader.contains("authenticate"))) {
				session.setAttribute("targetUrl", refererRequestHeader);
			
				LOG.info("The Target URL for OrthoLibrary is ", session.getAttribute(targetUrl));
			}
	   else if (!(refererRequestHeader.contains("myAccount")) && !(refererRequestHeader.contains("redirectToPaymentGateway")) && !(refererRequestHeader.contains("makePayment")) && !(refererRequestHeader.contains("showOrders")) && !(refererRequestHeader.contains("showSubscriptions"))
					&& !(refererRequestHeader.contains("authenticate")) && !(refererRequestHeader.contains("journalLogin")) && !(refererRequestHeader.contains("signup"))) {
				session.setAttribute("targetUrl", refererRequestHeader);
			}
		} else {
			if (url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome)) {
				session.setAttribute("targetUrl", entcrineUrlHome);
			}else if(url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome)) {
				session.setAttribute("targetUrl", organscrineUrlHome);
			}else if(url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome)) {
				session.setAttribute("targetUrl", imedicineUrlHome);
			}else if(url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome)) {
				session.setAttribute("targetUrl", orthocrineUrlHome);
			}else if (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome)) {
				session.setAttribute("targetUrl", endocrineUrlHome);
			}else if (url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome)) {
				session.setAttribute("targetUrl", dbgyncrineUrlHome);
			}else if (url.equalsIgnoreCase(guidermcrineUrlHome) || url.equalsIgnoreCase(guidermcrineUrlSecureHome)) {
				session.setAttribute("targetUrl", guidermcrineUrlHome);
			}else {
				session.setAttribute("targetUrl", getHomePageUrl());
			}
			
		}
		LOG.info("The Target URL is Agter Handled All site :  ", session.getAttribute(targetUrl));
		LOG.info("UserLoginAction authenticate targetUrl:" + refererRequestHeader);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		String encryptedCartIds = cookieUtility.getEncryptedCartItemIds(session.getId());
		if (encryptedCartIds != null && encryptedCartIds.length() > 0) {
			Cookie cookieCartItem = new Cookie(Constants.COOKIE_CARTITEM, encryptedCartIds);
			//			cookieCartItem.setSecure(true);
			cookieCartItem.setMaxAge(60 * 10);//for 10 minutes the cookie will stay
			getResponse().addCookie(cookieCartItem);
		}

		if (!StringUtils.isEmpty(journalFlag)) {
			request.setAttribute("journalFlag", journalFlag);
		}
		request.setAttribute("jcode", jcode);
		request.setAttribute("manuscriptBaseUrl", manuscriptBaseUrl);
		LOG.info("URL With Mahi ************************* :  ", url);
		if(url.contains("ebooks")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, "EBOOKS");
		}
		if (url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome)) {

			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/entPharmaHome?error=true");
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.ENTPHARMA.toString();
		}else if (url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome)) {

			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/organsPharmaHome?error=true");
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.ORGANSPHARMA.toString();
		}else if (url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome)) {

			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/iMedicineHome?error=true");
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.IMEDICINE.toString();
		}else if (url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome)) {

			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/orthoPharmaHome?error=true");
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.ORTHOPHARMA.toString();
		}else if (url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome)) {
			LOG.info("DBGYNPHARMA URL With Mahi ************************* :  ", url);
			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/obgynPharmaHome?error=true");
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.OBGYNPHARMA.toString();
		}else if (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome)) {

			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/sunPharmaHome?error=true");
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.SUNPHARMA.toString();
		}else if (url.equalsIgnoreCase(guidermcrineUrlHome) || url.equalsIgnoreCase(guidermcrineUrlSecureHome) || url.contains("guiderm")) {
			
			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM);
			if (request.getParameter("error") != null && request.getParameter("error").equalsIgnoreCase("true")) {
				setRedirectionUrl("/guidermHome?error=true");
				
			} else {
				setRedirectionUrl("/home");
			}
			return CustomerType.GUIDERM.toString();
		}else if (url.equalsIgnoreCase(ciplaUrlHome) || url.equalsIgnoreCase(ciplaUrlSecureHome)) {

			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.CIPLA);
			/*	if (request.getParameter("error")!=null && request.getParameter("error").equalsIgnoreCase("true")) {
					setRedirectionUrl(ciplaUrl);
				} else {*/
			setRedirectionUrl(ciplaUrl);
			//}
			LOG.info(" Cipla Med Url Login :===>" + ciplaUrl);
			return CustomerType.CIPLA.toString();
		} else if (url.contains("ciplamed")) {
			LOG.info("************ Check Contains Cipla Med Url Login :--->" + ciplaUrl);
			setRedirectionUrl(ciplaUrl);
			return CustomerType.CIPLA.toString();
		}

		return SUCCESS;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

}
