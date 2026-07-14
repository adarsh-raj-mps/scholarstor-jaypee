package com.mps.common.webapp.action;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.Advertisement;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Institute;
import com.mps.common.model.MenuDetail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

public class ShibbolethLoginAction extends BaseAction {
	private static final long serialVersionUID = -1678505851584586922L;

	private static final Logger log = LogManager.getLogger(ShibbolethLoginAction.class);

	@Resource
	JournalService journalService;

	@Value("${shibboleth.redirect.url}")
	private String shibbolethRedirectUrl;

	@Value("${shibboleth.logout.url}")
	private String shibbolethLogOutUrl;

	@Value("${openathens.idp}")
	private String defaultAthensIDP;

	private String redirectionUrl;
	private String targetUrl;

	private int countryid;
	private String instituteName;
	private List<CountryDTO> allCountryList = new ArrayList<>();
	private List<Institute> instituteList = new ArrayList<>();

	public List<Institute> getInstituteList() {
		return instituteList;
	}

	public void setInstituteList(List<Institute> instituteList) {
		this.instituteList = instituteList;
	}

	public int getCountryid() {
		return countryid;
	}

	public void setCountryid(int countryid) {
		this.countryid = countryid;
	}

	@Override
	public String getTargetUrl() {
		return targetUrl;
	}

	@Override
	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	public List<CountryDTO> getAllCountryList() {
		return allCountryList;
	}

	public void setAllCountryList(List<CountryDTO> allCountryList) {
		this.allCountryList = allCountryList;
	}

	public String getInstituteName() {
		return instituteName;
	}

	public void setInstituteName(String instituteName) {
		this.instituteName = instituteName;
	}

	@Action(value = "shibbolethLogin", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/login/shibbolethLogin.ftl") })
	public String shibbolethLogin() {
		HttpServletRequest request = getRequest();
		targetUrl = (String) request.getSession().getAttribute("targetUrl");
		if (request.getHeader("referer") != null) {
			targetUrl = request.getHeader("referer");
		} else {
			targetUrl = getHomePageUrl();
		}

		log.info("Shibboleth Login Action:  :the referel URL is " + targetUrl);
		setCookies(Constants.COOKIES_TARGET_URL, targetUrl);
		setAllCountryList(iBrowseService.getCountryDetails());
		request.getSession().setAttribute("allcountryList", getAllCountryList());
		request.setAttribute("target", targetUrl);
		fetchCommonDetails(request);

		return SUCCESS;
	}

	public String shibbolethInstituteList() {
		int countryId = getCountryid();
		log.info("shibbolethInstituteList :  " + countryId);
		if (countryId == 1) {
			setInstituteList(iBrowseService.getAllInstituteDetail(countryId));
		}
		return SUCCESS;
	}

	public String shibbolethInstituteListByKeyword() {
		String instituteName = getInstituteName();
		log.info("shibbolethInstituteList :  " + instituteName);
		setInstituteList(iBrowseService.getAllInstituteDetailByKeyword(instituteName));

		return SUCCESS;
	}

	@Action(value = "shibboleth", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	public String shibbolethValidate() {
		String targetCookie = null;
		setRedirectionUrl(getHomePageUrl());
		log.info("Shibboleth Login Acton value of Shibboleth Identity Provider is  " + getRequest().getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER));
		/*	if (StringUtils.isNotBlank(getRequest().getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER))) {
			StringBuilder shibIdentityProvider = new StringBuilder(getRequest().getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER));
		
			String shibdentityId = cookieUtility.encryprCookies(shibIdentityProvider.toString());
		
			setCookies(Constants.SHIBBOLETH_ENTITY_ID, shibdentityId);
		
		}*/

		try {
			Cookie[] cookies = getRequest().getCookies();
			if (cookies != null) {
				for (Cookie cookie : cookies) {
					if (cookie.getName().equalsIgnoreCase(Constants.COOKIES_TARGET_URL)) {
						targetCookie = cookie.getValue();
						setRedirectionUrl(targetCookie);
					}
				}
			}
		} catch (Exception e) {
			log.debug("Exception while reading target URL cookie : " + e);
		}
		return SUCCESS;
	}

	/*@Action(value = "ssostart", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	public String OpenAthensValidate() {
	
		setRedirectionUrl(mainPageURL);
		try {
			targetUrl = getRequest().getParameter("requestUrl");
			if (targetUrl != null) {
				log.info("In shibboleth Login action Openathens validate methidtarget Value of openathen redirect URL is");
				setRedirectionUrl(targetUrl);
			}
		} catch (Exception e) {
			log.debug("Exception while reading target URL cookie : " + e);
		}
		return SUCCESS;
	}*/

	public void setCookies(String cookieName, String targetUrl) {
		Cookie cookie = new Cookie(cookieName, targetUrl);
		cookie.setPath("/");
		cookie.setMaxAge(-1);
		//cookie.setMaxAge(60 * 30);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		getResponse().addCookie(cookie);
	}

	@Action(value = "instituteLogout")
	public void logout() throws IOException {

		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession(false);
		log.info("institute logout :Logout  shibboleth header value: " + request.getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER));
		if (StringUtils.isNotBlank(request.getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER))) {

			HttpURLConnection connection = (HttpURLConnection) (new URL(shibbolethLogOutUrl).openConnection());
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setRequestMethod("GET");

			connection.getResponseCode();
		}
		if (session != null) {
			session.invalidate();
		}

		Cookie[] cookies = request.getCookies();

		if (cookies != null) {

			for (int i = 0; i < cookies.length; i++) {

				Cookie cookie = cookies[i];
				log.info("Cookies name in  Logout Method" + cookie.getName());
				if (cookie.getName().contains("shibsession") || cookie.getName().contains("idp")) {

					cookies[i].setValue(null);
					cookies[i].setMaxAge(0);
					getResponse().addCookie(cookie);
				}
			}
		}
		getResponse().sendRedirect(getHomePageUrl());
	}

	private void fetchCommonDetails(HttpServletRequest request) {
		String journalCode = request.getParameter("jrCode");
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

	@Action(value = "ssoStart", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	public String ssoLogin() throws Exception {
		String entityID = getRequest().getParameter("entityID");
		String requestUri = getRequest().getParameter("target");
		setCookies(Constants.COOKIES_TARGET_URL, requestUri);
		if (defaultAthensIDP.equalsIgnoreCase(entityID)) {
			setCookies(Constants.SCOPE, Constants.USE_OPENATHENS);
		}
		String shibbolethUrl = shibbolethRedirectUrl + entityID;
		setRedirectionUrl(shibbolethUrl);
		return SUCCESS;

	}

	@Action(value = "shibbolethFailure", results = { @Result(name = SUCCESS, location = "/shibboletherror.jsp") })
	public String shibbolethFailure() {
		HttpServletRequest request = getRequest();

		log.info("In shibboleth Login action shibbolethFailure1 the error message is " + request.getParameter("errorText"));

		String targetCookie = null;
		fetchCommonDetails(request);
		try {
			Cookie[] cookies = getRequest().getCookies();
			if (cookies != null) {
				for (Cookie cookie : cookies) {
					if (cookie.getName().equalsIgnoreCase(Constants.COOKIES_TARGET_URL)) {
						targetCookie = cookie.getValue();
						request.setAttribute("targetvalue", targetCookie);

					}
				}
			}
		} catch (Exception e) {
			log.debug("Exception while reading target URL cookie : " + e);
		}
		return SUCCESS;
	}

}
