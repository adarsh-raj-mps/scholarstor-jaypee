package com.mps.common.webapp.action;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.Advertisement;
import com.mps.common.model.MenuDetail;
import com.mps.common.service.AccessControl;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

public class PairTokenLoginAction extends BaseAction {

	private static final long serialVersionUID = 1145334067128302492L;

	private static final Logger log = LogManager.getLogger(PairTokenLoginAction.class);

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Autowired
	private AccessControl accessControl;

	@Resource
	JournalService journalService;

	private String redirectionUrl;
	private String targetUrl;

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	@Override
	public String getTargetUrl() {
		return targetUrl;
	}

	@Override
	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}

	@Action(value = "pairTokenLogin", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/login/pairTokenLogin.ftl") })
	public String peerTokenLogin() {
		HttpServletRequest request = getRequest();
		targetUrl = (String) request.getSession().getAttribute("targetUrl");

		if (request.getHeader("referer") != null) {
			targetUrl = request.getHeader("referer");
		} else {
			targetUrl = getHomePageUrl();
		}
		request.getSession().setAttribute("targetUrl", targetUrl);

		fetchCommonDetails(request);
		return SUCCESS;
	}

	@Action(value = "pairTokenLoginSuccess", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}"), @Result(name = INPUT, type = FREEMARKER, location = "ftl/pairTokenLogin.ftl") })
	public String pairTokenLoginSuccess() throws IOException {
		HttpServletRequest request = getRequest();

		String pairToken = request.getParameter("pairAccessToken");
		//String pairTokenCookie = cookieUtility.encryprCookies(pairToken);
		//setCookies(Constants.PAIR_TOKEN_VALUE, pairTokenCookie);
		fetchCommonDetails(request);
		if (CollectionUtils.isEmpty(accessControl.getInstituteinfoByAccessToken(pairToken))) {
			request.setAttribute("tokenInvalid", getText("errors.pairToken"));
			return INPUT;
		}
		setRedirectionUrl(getHomePageUrl());
		try {
			targetUrl = (String) request.getSession().getAttribute("targetUrl");
			if (targetUrl != null) {
				log.info("In Pair token action-LoginSucces pairTokenLoginSuccess method value of target url is  " + targetUrl);
				setRedirectionUrl(targetUrl);
			}
		} catch (Exception e) {
			log.debug("Exception while reading target URL cookie : " + e);
		}
		return SUCCESS;
	}

	private void fetchCommonDetails(HttpServletRequest request) {
		String journalCode = request.getParameter("jCode");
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

	@Action(value = "sessionLogout", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	public String sessionLogout() {

		log.info("In sessionLogout method : PairTokenLogin Action");
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession(false);
		targetUrl = (String) request.getSession().getAttribute("targetUrl");

		if (request.getHeader("referer") != null) {
			targetUrl = request.getHeader("referer");
		}
		if (targetUrl == null || targetUrl.contains("sessionLogout")) {

			targetUrl = getHomePageUrl();
		}

		Cookie[] cookies = request.getCookies();
		if (session != null) {
			session.invalidate();
		}
		if (cookies != null) {

			for (int i = 0; i < cookies.length; i++) {

				Cookie cookie = cookies[i];
				log.info("Cookies name in  Logout Method" + cookie.getName());
				if (cookie.getName().contains("shibsession") || cookie.getName().contains("idp") || cookie.getName().contains(Constants.AUTHENTICATION_TYPE) || cookie.getName().contains(Constants.AUTHENTICATED_VALUE) || cookie.getName().contains(Constants.SHIBBOLETH_ENTITY_ID)) {

					cookies[i].setValue(null);
					cookies[i].setMaxAge(0);
					cookies[i].setPath("/");
					getResponse().addCookie(cookie);
				}
			}
		}

		setRedirectionUrl(targetUrl);

		fetchCommonDetails(request);
		return SUCCESS;
	}

	public void setCookies(String cookieName, String targetUrl) {
		Cookie cookie = new Cookie(cookieName, targetUrl);
		cookie.setPath("/");
		cookie.setMaxAge(-1);
		//cookie.setMaxAge(60 * 30);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		getResponse().addCookie(cookie);
	}
}