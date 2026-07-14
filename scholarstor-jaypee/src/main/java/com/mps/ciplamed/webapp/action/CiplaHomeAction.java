package com.mps.ciplamed.webapp.action;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.ciplamed.webapp.interceptor.CiplaAuthenticationInterceptor;
import com.mps.common.Constants;
import com.mps.common.authentication.UserManager;
import com.mps.common.dao.UserDao;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Banner;
import com.mps.common.model.CIplaUserApi;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.Newsletter;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.model.UserAccessAnalytics;
import com.mps.common.service.UserAccessAnalyticsService;
import com.mps.common.service.webservice.impl.CiplaLoginImpl;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;

public class CiplaHomeAction extends BaseAction {

	private static final long serialVersionUID = 3326526949657907331L;
	private static final Logger log = LogManager.getLogger(CiplaAuthenticationInterceptor.class);

	private String messageString;
	@Autowired
	private CiplaBrowseService ciplaBrowseService;
	@Autowired
	private UserManager userManager;
	@Autowired
	private UserDao userDao;
	@Autowired
	private CiplaLoginImpl ciplaLoginImpl;
	
	@Autowired
	UserAccessAnalyticsService userAccessAnalyticsService;
	
	@Value("${ciplamed.app.url}")
	private String ciplaUrl;


	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${app.needhelp.email}")
	private String needHelp;

	@Value("${cipla.my.page.url}")
	private String myPageUrl;

	@Value("${home.page.cipla.url}")
	private String myCiplaPageUrl;

	private String redirectionUrl;
	private String ajaxResponse;
	private CIplaUserApi cIplaUserApi;

	/*@Action(value = "ciplaMyPage", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/ciplaMed/home.ftl") })
	public String home() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();
		request.setAttribute("isCipla", "Y");

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		String specialityGroup = "";
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			specialityGroup = user.getSpeciality();
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				userDao.updateCiplaFirstLogin(user);
				if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.JAYPEE.toString()))) {
					userDao.updateUserType(user);

				}

			}
			//	specialityGroup = ciplaBrowseService.getUserSpeciality(sto.getUser().getUserId());
		}
		List<GenericArtifact> recentArtifacts = ciplaBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
		if (!CollectionUtils.isEmpty(recentArtifacts)) {
			for (GenericArtifact bkJrn : recentArtifacts) {
				Integer bkjrnReview = ciplaBrowseService.getNewReleasesRatingDetails(bkJrn.getArtifactId(), bkJrn.getArtifactType());
				if (bkjrnReview != null) {
					bkJrn.setRating(bkjrnReview.toString());
				}
			}
		}
		request.setAttribute("recentArtifacts", recentArtifacts);

		List<GenericArtifact> featuredArtifacts = ciplaBrowseService.getFeaturedArtifactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
		if (!CollectionUtils.isEmpty(featuredArtifacts)) {
			for (GenericArtifact bkJrn : featuredArtifacts) {
				Integer bkjrnReview = ciplaBrowseService.getNewReleasesRatingDetails(bkJrn.getArtifactId(), bkJrn.getArtifactType());
				if (bkjrnReview != null) {
					bkJrn.setRating(bkjrnReview.toString());
				}
			}
		}
		request.setAttribute("featuredArtifacts", featuredArtifacts);
		/* New Released Books 
		List<GenericArtifact> featuredBookArtifacts = ciplaBrowseService.getFeaturedBookArtfactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
		request.setAttribute("featuredBookArtifacts", featuredBookArtifacts);

		if (StringUtils.isNotBlank(specialityGroup)) {
			List<Banner> listBanner = iBrowseService.getAllActiveBannersForCipla(getPublisherCode(), specialityGroup, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);
		}
		List<GenericArtifact> mostViewedArtifacts = ciplaBrowseService.getMostViewedArtifacts(getPublisherCode(), specialityGroup, 12, getUseAWSS3(), getCloudfrontURL(), sto);
		if (!CollectionUtils.isEmpty(mostViewedArtifacts)) {
			for (GenericArtifact commonReview : mostViewedArtifacts) {
				Integer jvbReview = ciplaBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
				if (jvbReview != null) {
					commonReview.setRating(jvbReview.toString());
				}
			}
		}
		request.setAttribute("mostViewedArtifacts", mostViewedArtifacts);
			List<GenericArtifact> mostViewedArtifacts = ciplaBrowseService.getMostViewedArtifacts(getPublisherCode(), specialityGroup, 12, getUseAWSS3(), getCloudfrontURL());
			if (!CollectionUtils.isEmpty(mostViewedArtifacts)) {
				for (GenericArtifact commonReview : mostViewedArtifacts) {
					Integer jvbReview = ciplaBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
					if (jvbReview != null) {
						commonReview.setRating(jvbReview.toString());
			List<GenericArtifact> mostViewedArtifacts = ciplaBrowseService.getMostViewedArtifacts(getPublisherCode(), specialityGroup, 12, getUseAWSS3(), getCloudfrontURL());
			if (!CollectionUtils.isEmpty(mostViewedArtifacts)) {
				for (GenericArtifact commonReview : mostViewedArtifacts) {
					Integer jvbReview = ciplaBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
					if (jvbReview != null) {
						commonReview.setRating(jvbReview.toString());
			//Code commented for cipla user
				List<GenericArtifact> mostViewedArtifacts = ciplaBrowseService.getMostViewedArtifacts(getPublisherCode(), specialityGroup, 12, getUseAWSS3(), getCloudfrontURL());
				if (!CollectionUtils.isEmpty(mostViewedArtifacts)) {
					for (GenericArtifact commonReview : mostViewedArtifacts) {
						Integer jvbReview = ciplaBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
						if (jvbReview != null) {
							commonReview.setRating(jvbReview.toString());
						}
					}
				}
			}
		
			request.setAttribute("mostViewedArtifacts", mostViewedArtifacts);
		
			}
		
			request.setAttribute("mostViewedArtifacts", mostViewedArtifacts);
		
		
				request.setAttribute("mostViewedArtifacts", mostViewedArtifacts);
			
		savePropertiesInSession(request);
		fetchCommonData(request);

		return SUCCESS;
	}*/

	@Action(value = "ciplaHome",  results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	//@Action(value = "ciplaHome", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor"), @InterceptorRef("ciplaUserAccessAnalyticsInterceptor") }, results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}") })
	
	public String shibbolethValidate() {
		HttpServletRequest request = getRequest();
		String servername = request.getServerName();
		if (servername.contains("ciplamed")) {
			setRedirectionUrl(myPageUrl);
		} else {
			setRedirectionUrl(myCiplaPageUrl);
		}

		return SUCCESS;
	}

	/*@Action(value = "ciplanewsletter", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") })*/
	@Action(value = "ciplanewsletter")
	public String saveNewsletter() {
		getLogger().debug("Start  cipla newsletter");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		Newsletter newsletter = new Newsletter();
		newsletter.setUserName(request.getParameter("newsletterEmail"));
		newsletter.setEmailId(request.getParameter("newsletterEmail"));
		newsletter.setStatus(Constants.DISPLAY_STATUS_ACTIVE);

		if (sto != null) {
			newsletter.setCiplaUser(sto.getUser().getIsCiplaUser());
		}
		int isUserSubscriber = iBrowseService.saveNewsletter(newsletter);
		HttpServletResponse response = ServletActionContext.getResponse();
		ServletOutputStream out;
		try {
			out = response.getOutputStream();
			if (isUserSubscriber == 0) {
				out.print(getText("newsletter.thanks"));
				out.flush();
				out.close();
			} else {
				out.print(getText("newsletter.alreadySubscribed"));
				out.flush();
				out.close();
			}

		} catch (Exception e) {
			getLogger().info(e.getMessage());

		}
		return null;
	}

	/*@Action(value = "newReleases", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/newReleaseView.ftl") })
	*/
	@Action(value = "newReleases" , results = { @Result(name = SUCCESS, location = "ftl/newReleaseView.ftl") })
	public String newReleases() {
		getLogger().debug("Start New Release Under Home Action************************** ");
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		String specialityGroup = "";
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			specialityGroup = user.getSpeciality();
		}

		List<GenericArtifact> recentArtifacts = null;
		if (request.getParameter("catagoryName") != null) {
			String catagoryName = request.getParameter("catagoryName");
			if (catagoryName.equals("All")) {
				recentArtifacts = ciplaBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
			} else {
				recentArtifacts = ciplaBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
			}
			if (!CollectionUtils.isEmpty(recentArtifacts)) {
				for (GenericArtifact commonReview : recentArtifacts) {
					Integer jvbReview = ciplaBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
					if (jvbReview != null) {
						commonReview.setRating(jvbReview.toString());
					}
				}
			}

			request.setAttribute("recentArtifacts", recentArtifacts);
		}
		return SUCCESS;
	}
	// Calling landing page @Action(value = "featuredArtifactList", results = { @Result(name = SUCCESS, location = "ftl/newReleaseView.ftl") })
	@Action(value = "ciplaFeaturedArtifactList", results = { @Result(name = SUCCESS, location = "ftl/newReleaseView.ftl") })
	public String ciplaFeaturedArtifactList() {
		getLogger().debug("Start HomeAction -> featuredArtifactList ");
		HttpServletRequest request = getRequest();

		recentArtifacts(request, true);

		return SUCCESS;
	}
	private void recentArtifacts(HttpServletRequest request, boolean featured) {

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<GenericArtifact> recentArtifacts = null;
		String artifactType = request.getParameter("artifactType");
		String categoryName = request.getParameter("catagoryName");
		String specialityGroup = "";
		if (sto != null && sto.getUser() != null) {
			User user = sto.getUser();
			specialityGroup = user.getSpeciality();
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				userDao.updateCiplaFirstLogin(user);
				if (sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.JAYPEE.toString()))) {
					userDao.updateUserType(user);

				}

			}
			//	specialityGroup = ciplaBrowseService.getUserSpeciality(sto.getUser().getUserId());
		}
		if (Constants.INFO_TYPE_JOURNAL.equals(artifactType)) {
			if (categoryName.equals("All")) {
				recentArtifacts = ciplaBrowseService.getFeaturedArtifactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
			} else {
				recentArtifacts = ciplaBrowseService.getFeaturedArtifactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),categoryName, getCloudfrontURL());
			}
		} else if (Constants.INFO_TYPE_BOOK.equals(artifactType)) {
			if (categoryName.equals("All")) {
				recentArtifacts =ciplaBrowseService.getFeaturedBookArtfactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),"", getCloudfrontURL());
			} else {
				recentArtifacts =  ciplaBrowseService.getFeaturedBookArtfactsByPubCode(getPublisherCode(), specialityGroup, 12, getUseAWSS3(),categoryName, getCloudfrontURL());
				
			}
		} /*else {
			if (categoryName.equals("All")) {
				recentArtifacts = contentBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), "", sto);
			} else {
				recentArtifacts = contentBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), categoryName, sto);
			}
		}*/
		if (!CollectionUtils.isEmpty(recentArtifacts)) {
			for (GenericArtifact commonReview : recentArtifacts) {
				Integer jvbReview = ciplaBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
				if (jvbReview != null) {
					commonReview.setRating(jvbReview.toString());
				}
			}
		}
		request.setAttribute("recentArtifacts", recentArtifacts);
	}
	// Check API Calling Response 
	public String ciplaCheckAccessLogin() {
		
		getLogger().debug("Start cipla Get  Access Login************************** ");
		HttpServletRequest request = getRequest();
		String userName = request.getParameter("username");
		//String userName = request.getParameter("uname");
		String password = request.getParameter("password");
		String isbn = request.getParameter("isbn");
		String jCode = request.getParameter("jCode");	//SCHOLARSTOR-1115
		CIplaUserApi ciplaUserApi = null;
		try {
			
			User user = new User();
			ciplaUserApi = ciplaLoginImpl.ciplaUserAuthentication(userName, password);
			getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus());
			ciplaUserApi.setUname(userName);
			ciplaUserApi.setCaptureSession(request.getSession().getId());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {

				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			}
			user = ciplaBrowseService.getUserByUsername(userName);
			if (user != null) {
				if (StringUtils.isNotBlank(isbn) && !isbn.isEmpty() && !isbn.equals("undefined")) {
					int isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, user.getSpeciality());
					if (isbnAccessCount > 0) {
						ciplaUserApi.setAccessCheck("Open");
						
					} else {
						ciplaUserApi.setAccessCheck("Paid");
					}
				} 
				else if (StringUtils.isNotBlank(jCode) && !jCode.isEmpty() && !jCode.equals("undefined")) {
					int jCodeAccessCount = ciplaBrowseService.getJournalAccessCheck(jCode, user.getSpeciality());
					if (jCodeAccessCount > 0) {

						ciplaUserApi.setCaptureSession(request.getSession().getId());
						ciplaUserApi.setAccessCheck("journalOpen");
					} else {
						ciplaUserApi.setAccessCheck("journalPaid");
					}
				} 
				//SCHOLARSTOR-1115 end
				else {
					ciplaUserApi.setAccessCheck("ciplaHome");
					
				}
			} else {
				setAjaxResponse("UserNotExist");
				setcIplaUserApi(ciplaUserApi);
			}
			//setRedirectionUrl(myCiplaPageUrl);
		} catch (Exception e) {
			setAjaxResponse("Exception");
			setcIplaUserApi(ciplaUserApi);
			getLogger().info(e.getMessage());

		}
		
		return SUCCESS;
	}
	
	//@Action(value = "ciplaGetAccessLogin", results = {@Result(type = "json", name = SUCCESS)})
    @Action(value = "ciplaGetAccessLogin", results = { @Result(name = SUCCESS, type = "redirect", location = "${redirectionUrl}")})
	public String ciplaGetAccessLogin() {
		getLogger().debug("Start cipla Get  Access Login************************** ");
		HttpServletRequest request = getRequest();
		String isbn = request.getParameter("isbn");
		String ajaxResponse=request.getParameter("ajaxResponse");
		CIplaUserApi ciplaUserApi = null;
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		try {
			
		/*	User user = new User();
			ciplaUserApi = ciplaLoginImpl.ciplaUserAuthentication(userName, password);
			getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {

				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			}
			user = ciplaBrowseService.getUserByUsername(userName);
			if (user != null) {
				if (!isbn.isEmpty() && !isbn.equals("undefined")) {
					int isbnAccessCount = ciplaBrowseService.getIsbnAccessCheck(isbn, user.getSpeciality());
					if (isbnAccessCount > 0) {
						ciplaUserApi.setAccessCheck("Open");
						if (sto != null) {
							sto.setUser(user);
						} else {
							sto = new SessionTrackingObject();
							sto.setUser(user);
						}
					} else {
						ciplaUserApi.setAccessCheck("Paid");
					}
				} else {
					ciplaUserApi.setAccessCheck("ciplaHome");
					if (sto != null) {
						sto.setUser(user);
					} else {
						sto = new SessionTrackingObject();
						sto.setUser(user);
					}
				}
			} else {
				setAjaxResponse("UserNotExist");
				setcIplaUserApi(ciplaUserApi);
			}
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth != null) {
				
				log.info("Cipla authentication interceptor Authenticated username" + auth.getPrincipal());
			}*/
			/*	if (sto != null) {
					sto.setUser(user);
				}
			getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {
				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
			}*/
			if(ajaxResponse.equalsIgnoreCase("Open")) {
				setRedirectionUrl("/ciplaBooks/"+isbn);	
			}else if(ajaxResponse.equalsIgnoreCase("ciplaHome")) {
				setRedirectionUrl("/ciplaMyPage");	
//SCHOLARSTOR-1115
			}else if(ajaxResponse.equalsIgnoreCase("journalOpen")) {
				setRedirectionUrl("/ciplaBrowseJournal/"+isbn);	
				
			}else if(ajaxResponse.equalsIgnoreCase("CaseOpen")) {
				String caseId = request.getParameter("caseId");
				String bookId= request.getParameter("bookId");
	
				setRedirectionUrl("/ciplaCaseDetail/"+isbn+"/"+caseId+"/"+bookId);	
			}else if (ajaxResponse.equalsIgnoreCase("Video")) {
				String videoId = request.getParameter("videoId");
				setRedirectionUrl("/ciplaVideo/"+isbn+"/"+videoId);	
			}else if (ajaxResponse.equalsIgnoreCase("journalVideo")) {
				String videoId = request.getParameter("videoId");
				setRedirectionUrl("/ciplaJournalVideo/"+isbn+"/"+videoId);
			}
			/*else if(ajaxResponse.equalsIgnoreCase("unSuccessfull")) {
				setRedirectionUrl("/ciplaBooks/"+isbn);	
			}else if(ajaxResponse.equalsIgnoreCase("FALSE")) {
				setRedirectionUrl("/ciplaBooks/"+isbn);	
			}else if(ajaxResponse.equalsIgnoreCase("FALSE")) {
				setRedirectionUrl("/ciplaBooks/"+isbn);	
			}*/
			userTrackforApiLogin(sto.getUser(),sto);
		} catch (Exception e) {
			setAjaxResponse("Exception");
			setcIplaUserApi(ciplaUserApi);
			getLogger().info(e.getMessage());

		}
		return SUCCESS;
	}
	public String ciplaGetAccessLoginforArticle() {
		getLogger().debug("Start cipla Get  Access Login************************** ");
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		/*Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null) {
			log.info("Cipla authentication interceptor Authenticated username" + auth.getPrincipal());
		}*/
		String specialityGroup = "";
		String userName = request.getParameter("username");
		String password = request.getParameter("password");
		String articleDoi = request.getParameter("articleDoi");
		CIplaUserApi ciplaUserApi = null;
		try {
			User user = new User();
			ciplaUserApi = ciplaLoginImpl.ciplaUserAuthentication(userName, password);
			getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus()+" : Speciality-->"+ciplaUserApi.getSpeciality());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {

				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			}
			user = ciplaBrowseService.getUserByUsername(userName);
			if (user != null) {
				if (!articleDoi.isEmpty() ) {
					Integer isbnAccessCount = ciplaBrowseService.getArticleAccessCheck(articleDoi, user.getSpeciality());
					if (isbnAccessCount > 0) {
						ciplaUserApi.setAccessCheck("Open");
						if (sto != null) {
							sto.setUser(user);
						} else {
							sto = new SessionTrackingObject();
							sto.setUser(user);
						}
					} else {
						ciplaUserApi.setAccessCheck("Paid");
						/*if (sto != null) {
							sto.setUser(user);
						} else {
							sto = new SessionTrackingObject();
							sto.setUser(user);
						}*/
					}
				} else {
					ciplaUserApi.setAccessCheck("ciplaHome");
					if (sto != null) {
						sto.setUser(user);
					} else {
						sto = new SessionTrackingObject();
						sto.setUser(user);
					}
				}
			} else {
				setAjaxResponse("UserNotExist");
				setcIplaUserApi(ciplaUserApi);
			}
			/*	if (sto != null) {
					sto.setUser(user);
				}*/
			/*getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {
				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
			}*/

		} catch (Exception e) {
			setAjaxResponse("Exception");
			setcIplaUserApi(ciplaUserApi);
			getLogger().info(e.getMessage());

		}
		return SUCCESS;
	}
	//SCHOLARSTOR-1115
	public String ciplaGetAccessLoginforJournal() {
		getLogger().debug("Start cipla Get  Access Login************************** ");
		HttpServletRequest request = getRequest();

		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		String specialityGroup = "";
		String userName = request.getParameter("username");
		String password = request.getParameter("password");
		String jCode = request.getParameter("jCode");
		CIplaUserApi ciplaUserApi = null;
		try {
			User user = new User();
			ciplaUserApi = ciplaLoginImpl.ciplaUserAuthentication(userName, password);
			getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus()+" : Speciality-->"+ciplaUserApi.getSpeciality());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {

				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
				return SUCCESS;
			}
			user = ciplaBrowseService.getUserByUsername(userName);
			if (user != null) {
				if (!jCode.isEmpty() ) {
					Integer isbnAccessCount = ciplaBrowseService.getJournalAccessCheck(jCode, user.getSpeciality());
					if (isbnAccessCount > 0) {
						ciplaUserApi.setAccessCheck("journalOpen");	//SCHOLARSTOR-1115
						if (sto != null) {
							sto.setUser(user);
						} else {
							sto = new SessionTrackingObject();
							sto.setUser(user);
						}
					} else {
						ciplaUserApi.setAccessCheck("journalPaid");	//SCHOLARSTOR-1115
						/*if (sto != null) {
							sto.setUser(user);
						} else {
							sto = new SessionTrackingObject();
							sto.setUser(user);
						}*/
					}
				} else {
					ciplaUserApi.setAccessCheck("ciplaHome");
					if (sto != null) {
						sto.setUser(user);
					} else {
						sto = new SessionTrackingObject();
						sto.setUser(user);
					}
				}
			} else {
				setAjaxResponse("UserNotExist");
				setcIplaUserApi(ciplaUserApi);
			}
			/*	if (sto != null) {
					sto.setUser(user);
				}*/
			/*getLogger().info("ciplaUserApi.getStatus===>" + ciplaUserApi.getStatus());
			if (ciplaUserApi.getStatus().equalsIgnoreCase("TRUE")) {
				setAjaxResponse("successfull");
				setcIplaUserApi(ciplaUserApi);
			} else if (ciplaUserApi.getStatus().equalsIgnoreCase("FALSE")) {
				setAjaxResponse("FALSE");
				setcIplaUserApi(ciplaUserApi);
			} else {
				setAjaxResponse("unSuccessfull");
				setcIplaUserApi(ciplaUserApi);
			}*/

		} catch (Exception e) {
			setAjaxResponse("Exception");
			setcIplaUserApi(ciplaUserApi);
			getLogger().info(e.getMessage());

		}
		return SUCCESS;
	}
	public void userTrackforApiLogin(User user, SessionTrackingObject sto ) {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession(true);
		String remoteAddr =null;
		if (request != null) {
            remoteAddr = request.getHeader("X-FORWARDED-FOR");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }
		UserAccessAnalytics userAccessAnalytics = new UserAccessAnalytics();
		String userAgent = request.getHeader("User-Agent");
		userAccessAnalytics.setPublisherId(1l);
		userAccessAnalytics.setUserId(user.getUserId());
		userAccessAnalytics.setUserType("Individual");
		userAccessAnalytics.setSessionId(session.getId());
		if(sto.getIpAddr()!= null) {
			userAccessAnalytics.setRemoteIp(sto.getIpAddr());
		}else {
			userAccessAnalytics.setRemoteIp(remoteAddr);	
		}
		userAccessAnalytics.setRemoteIpInet(" ");
		userAccessAnalytics.setUserAgent(userAgent);
		userAccessAnalytics.setLoginTime(LocalDateTime.now());
		userAccessAnalytics.setLoginFlag(Constants.DISPLAY_STATUS_ACTIVE);
		userAccessAnalytics.setLoginStatus("1");
		userAccessAnalytics.setCreatedDate(LocalDateTime.now());
		userAccessAnalyticsService.insertUserAccessAnalytics(userAccessAnalytics);
	}
	
	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	public String getMessageString() {
		return messageString;
	}

	public void setMessageString(String messageString) {
		this.messageString = messageString;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public CIplaUserApi getcIplaUserApi() {
		return cIplaUserApi;
	}

	public void setcIplaUserApi(CIplaUserApi cIplaUserApi) {
		this.cIplaUserApi = cIplaUserApi;
	}

}
