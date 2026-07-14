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

import com.mps.common.Constants;
import com.mps.common.model.Advertisement;
import com.mps.common.model.MenuDetail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@InterceptorRef(value = "instloginCheck")
public class InstLoginAction extends BaseAction {

	private static final long serialVersionUID = 1145334067128302492L;

	private static final Logger log = LogManager.getLogger(InstLoginAction.class);

	@Resource
	JournalService journalService;

	@Action(value = "instlogin", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/login/instlogin.ftl") })
	public String instlogin() {

		HttpServletRequest request = getRequest();

		String journalCode = request.getParameter("jCode");
		Journal journalDetails = journalService.getJournalDetailByCode(journalCode);
		String targetUrl = getHomePageUrl() + "/" + journalDetails.getJournalCodeAlias();

		log.info("Redirect Url : " + targetUrl);
		request.setAttribute("targetUrl", targetUrl);
		setCookies(Constants.COOKIES_TARGET_URL, targetUrl);
		request.setAttribute("jCode", journalCode);
		fetchCommonDetails(request);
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

		/*Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);*/
	}

	public void setCookies(String cookieName, String targetUrl) {
		Cookie cookie = new Cookie(cookieName, targetUrl);
		cookie.setPath("/");
		cookie.setMaxAge(-1);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		getResponse().addCookie(cookie);
	}

}