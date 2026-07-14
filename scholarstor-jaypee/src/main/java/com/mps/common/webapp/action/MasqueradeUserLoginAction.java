package com.mps.common.webapp.action;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.common.Constants;
import com.mps.common.model.Advertisement;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.Role;
import com.mps.common.model.User;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

/**
 * Login/Logout Action class. Code moved from PasswordHintAction
 * @author shaweta.sharma
 *
 */
public class MasqueradeUserLoginAction extends BaseAction {
	private static final long serialVersionUID = 4915659136453586073L;

	private static final Logger log = LogManager.getLogger(MasqueradeUserLoginAction.class);

	@Resource
	JournalService journalService;

	private String targetUrl;
	private String redirectionUrl;
	private User user;
	private static String journalCode;

	@Override
	public String getTargetUrl() {
		return targetUrl;
	}

	@Override
	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}

	@Action(value = "masquerade", results = { @Result(name = "success", type = "freemarker", location = "ftl/masqueradeUserLogin.ftl") })
	public String masquerade() {

		targetUrl = (String) getRequest().getSession().getAttribute("targetUrl");
		HttpServletRequest request = getRequest();
		if (getRequest().getHeader("referer") != null) {
			targetUrl = getRequest().getHeader("referer");
		} else {
			targetUrl = getHomePageUrl();
		}
		journalCode = request.getParameter("jrCode");
		request.setAttribute("jcode", journalCode);
		fetchCommonDetails(request);
		if (!targetUrl.contains("masquerade")) {
			setCookies(Constants.MASQUERADE_TARGET_URL, targetUrl);
		}
		return SUCCESS;
	}

	@Action(value = "masqueradeSuccessLogin", interceptorRefs = { @InterceptorRef("masqueradeUserInterceptor"), @InterceptorRef("defaultStack") }, results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	public String masqueradeLogin() throws Exception {
		try {
			boolean customeSupport = false;
			user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
			HttpServletRequest request = getRequest();
			Set<Role> roles = user.getRoles();

			for (Role role : roles) {
				if (role.getRoleName() != null && role.getRoleName().equalsIgnoreCase(Constants.CS_ROLE)) {
					customeSupport = true;
				}
			}

			if (!customeSupport) {
				user.setUserType(Constants.MASQUERADE_USER);
			}

			Cookie[] urlCookies = getRequest().getCookies();
			if (urlCookies != null) {
				for (Cookie cookie : urlCookies) {
					if (cookie.getName().equalsIgnoreCase(Constants.MASQUERADE_TARGET_URL)) {
						log.info("In The MasqueradeUserLoginAction the method nameis masqueradeSuccessLogin value of target url is" + cookie.getValue() + "and user is " + user.getUsername());
						setRedirectionUrl(cookie.getValue());
					}
				}
			}
			fetchCommonDetails(request);
		} catch (Exception e) {
			log.debug("Exception while reading target URL cookie : " + e.getMessage());
		}
		return SUCCESS;

	}

	public void setCookies(String cookieName, String value) {
		Cookie cookie = new Cookie(cookieName, value);
		cookie.setPath("/");
		//cookie.setMaxAge(60 * 30);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		getResponse().addCookie(cookie);
	}

	private void fetchCommonDetails(HttpServletRequest request) {
		//tring journalCode = request.getParameter("jrCode");
		if (StringUtils.isNotEmpty(journalCode)) {
			request.setAttribute("jCode", journalCode);

			//Journal Details
			Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
			}
			request.setAttribute("journal", journalDetails);
			Long journalId = journalDetails.getJournalId();

			// Journal Menu
			List<MenuDetail> menuList = iBrowseService.getMenuList(journalId);
			Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
			Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
			request.setAttribute("parentMenuMap", parentMenuMap);
			request.setAttribute("menuListMap", menuListMap);

			Advertisement advertisementData = journalService.getAdvertisement(journalId);
			request.setAttribute("advertisementData", advertisementData);
		} else {
			// Other Menu
			List<MenuDetail> menuList = iBrowseService.getMenuList(0L);
			Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
			Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
			request.setAttribute("parentMenuMap", parentMenuMap);
			request.setAttribute("menuListMap", menuListMap);

			Advertisement advertisementData = journalService.getAdvertisement(0L);
			request.setAttribute("advertisementData", advertisementData);
		}

		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
	}

	@Action(value = "masqueradefailure", results = { @Result(name = "success", type = "freemarker", location = "ftl/masqueradeUserLogin.ftl") })
	public String masqueradefailure() {
		targetUrl = (String) getRequest().getSession().getAttribute("targetUrl");
		HttpServletRequest request = getRequest();

		log.info("Error in maquerade Faliure method of Maquerade Login action  is" + request.getSession().getAttribute("SPRING_SECURITY_LAST_EXCEPTION"));
		request.setAttribute("userInvalid", getText("errors.pairToken"));

		fetchCommonDetails(request);
		//	setCookies(Constants.MASQUERADE_TAURL, targetUrl);
		return SUCCESS;
	}

	@Action(value = "accessdenied", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	public String accessdenied() {

		targetUrl = (String) getRequest().getSession().getAttribute("targetUrl");
		HttpServletRequest request = getRequest();
		if (getRequest().getHeader("referer") != null) {
			targetUrl = getRequest().getHeader("referer");
		} else {
			targetUrl = getHomePageUrl();
		}
		setRedirectionUrl(targetUrl);
		fetchCommonDetails(request);
		//	setCookies(Constants.MASQUERADE_TAURL, targetUrl);
		return SUCCESS;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

}
