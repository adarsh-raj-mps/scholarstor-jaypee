package com.mps.common.webapp.action;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import com.mps.cases.service.OSCEsService;
import com.mps.common.Constants;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Banner;
import com.mps.common.model.GenericArtifact;
import com.mps.common.model.Institute;
import com.mps.common.model.Newsletter;
import com.mps.common.model.ReferrerDetails;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.UserAccountService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.webapp.rest.ApiResponse;
import com.mps.journal.webapp.rest.JournalPriceController;
import com.mps.video.model.Video;
import com.mps.video.service.VideoService;

public class HomeAction extends BaseAction {

	private static final long serialVersionUID = 3326526949657907331L;

	@Autowired
	private ContentBrowseService contentBrowseService;
	
	@Autowired
	private VideoService videoService;
	
	@Autowired
	FavouriteService favouriteService;
	
	@Autowired
	IBrowseService ibrowseService ;
	
	@Autowired
	UserAccountService userAccountService ;
	
	@Autowired
	private InstituteDAO insDao;
	
	@Autowired
	private OSCEsService oSCEsService;

	@Value("${piwik.url}")
	private String piwikUrl;

	@Value("${piwik.auth.token}")
	private String piwikAuthToken;

	@Value("${piwik.site.id}")
	private String piwikSiteId;

	@Value("${app.needhelp.email}")
	private String needHelp;
	@Value("${endocrine.home.page.url}")
	private String endocrineUrlHome;
	@Value("${endocrine.home.securepage.url}")
	private String endocrineUrlSecureHome;
	
	@Value("${entcrine.home.page.url}")
	private String entcrineUrlHome;
	@Value("${entcrine.home.securepage.url}")
	private String entcrineUrlSecureHome;
	
	@Value("${dbgyncrine.home.page.url}")
	private String dbgyncrineUrlHome;
	@Value("${dbgyncrine.home.securepage.url}")
	private String dbgyncrineUrlSecureHome;
	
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
	
	@Value("${ciplamed.home.page.url}")
	private String ciplaUrlHome;

	@Value("${ciplamed.home.securepage.url}")
	private String ciplaUrlSecureHome;

	@Value("${cipla.home.page.url}")
	private String ciplaUrlHomePage;
	
	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineUrlHome;
	
	@Value("${guidermcrine.home.securepage.url}")
	private String guidermcrineUrlSecureHome;


	@Value("${page.no.of.videos}")
	private int defaultNoOfVideos;
	
	private String redirectionUrl;
	private String ajaxResponse;
	private List<Role> userRoleList ;
	private User userDetails;
	private List<Institute> institute;
	private boolean isUserNameExist;

	public boolean isUserNameExist() {
		return isUserNameExist;
	}

	public void setUserNameExist(boolean isUserNameExist) {
		this.isUserNameExist = isUserNameExist;
	}

	public List<Institute> getInstitute() {
		return institute;
	}

	public void setInstitute(List<Institute> institute) {
		this.institute = institute;
	}

	public User getUserDetails() {
		return userDetails;
	}

	public void setUserDetails(User userDetails) {
		this.userDetails = userDetails;
	}

	public List<Role> getUserRoleList() {
		return userRoleList;
	}

	public void setUserRoleList(List<Role> userRoleList) {
		this.userRoleList = userRoleList;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}
	
	@SuppressWarnings("unused")
	@Action(value = "home",
			results = { @Result(name = "success", type = "freemarker", location = "ftl/home.ftl"), @Result(name = "EBOOKS", type = "redirect", location = "${redirectionUrl}"), @Result(name = "sunPharmaHome", type = "freemarker", location = "ftl/sunPharma/sunPharmaMyHome.ftl"), @Result(name = "SUNPHARMA", type = "redirect", location = "${redirectionUrl}"),
					 @Result(name = "entPharmaHome", type = "freemarker", location = "ftl/sunPharma/entPharmaMyHome.ftl"), @Result(name = "ENTPHARMA", type = "redirect", location = "${redirectionUrl}"), @Result(name = "organsPharmaHome", type = "freemarker", location = "ftl/sunPharma/organPharmaMyHome.ftl"),@Result(name = "ORGANSPHARMA", type = "redirect", location = "${redirectionUrl}"),@Result(name = "ORTHOPHARMA", type = "redirect", location = "${redirectionUrl}"),  @Result(name = "orthoPharmaHome", type = "freemarker", location = "ftl/sunPharma/orthoPharmaMyHome.ftl"),@Result(name = "IMEDICINE", type = "redirect", location = "${redirectionUrl}"),  @Result(name = "iMedicineHome", type = "freemarker", location = "ftl/sunPharma/iMedicineMyHome.ftl"),
					 @Result(name = "obgynPharmaHome", type = "freemarker", location = "ftl/sunPharma/obgynPharmaMyHome.ftl") ,@Result(name = "OBGYNPHARMA", type = "redirect", location = "${redirectionUrl}"),
					@Result(name = "cipla", type = "redirect", location = "${redirectionUrl}"),  @Result(name = "guidermHome", type = "freemarker", location = "ftl/sunPharma/guidermMyHome.ftl"), @Result(name = "GUIDERM", type = "redirect", location = "${redirectionUrl}") })
	public String home() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();	
		ReferrerDetails refDetails= null;
			String reffererUrl = null;
	    String urlPath=request.getRequestURL().toString();
		String httpReffererUrl = StringUtils.isNotBlank(reffererUrl) ? reffererUrl : request.getHeader("referer");
		System.out.println("urlPath --->> : "  +urlPath);
		System.out.println("httpReffererUrl  --->>: "+ httpReffererUrl);
		//urlValidateForHomeAction-TO Do For Journal Prod.
		//urlValidateAll-Restored for 1414
	  /*if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAll(request, response, getLogger(),"home","HomeAction.java","home()")==null) {
		   getLogger().debug("****************** Mahi 1 Home Action ********************");
		   return null;
	   }
	   //www.jaypeejournals.com/home--to handle -@todo migrateProd-if required
	   if(GoogleIndexingNonDoiAndJCodeValidation.mainJournal(request, response, getLogger(),"home","HomeAction.java","home()")==null) {
		   getLogger().debug("****************** Mahi 2 Home Action ********************");
		   return null;
		}*/
	  
	   
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		try {
		if(request.getParameter("key") != null && (sto != null && sto.getUser() == null && sto.getInstitutes().isEmpty() &&  !sto.isReferrelVal()) ) {
		String key =(new String(request.getParameter("key").getBytes("UTF-8")));
		   if(key != null) {
			   refDetails = iBrowseService.getReferrerDetails(key);
			   if(refDetails != null && refDetails.getCode() == null && refDetails.getAccessSiteName().equals(Constants.EVENT_FOR_JAYPEE)) {
				   sto.setReferrelVal(true);
			   }else {
				   sto.setReferrelVal(false);
			   }
		   }
		}
		}catch (Exception e) {
			getLogger().error("Class HomeAction : referrel Check " + e.getMessage());
		}
		
		String url = request.getServerName();
		if (sto != null && sto.getUser() == null && (url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			setRedirectionUrl("/iMedicineHome");
			return CustomerType.IMEDICINE.toString();
		} else if (sto == null && (url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE.toString());
			setRedirectionUrl("/iMedicineHome");
			return CustomerType.IMEDICINE.toString();
		} else if (sto != null && sto.getUser() == null && (url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			setRedirectionUrl("/entPharmaHome");
			return CustomerType.ENTPHARMA.toString();
		} else if (sto == null && (url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA.toString());
			setRedirectionUrl("/entPharmaHome");
			return CustomerType.ENTPHARMA.toString();
		}else if (sto != null && sto.getUser() == null && (url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			setRedirectionUrl("/organsPharmaHome");
			return CustomerType.ORGANSPHARMA.toString();
		} else if (sto == null && (url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA.toString());
			setRedirectionUrl("/organsPharmaHome");
			return CustomerType.ORGANSPHARMA.toString();
		}else if (sto != null && sto.getUser() == null && (url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			setRedirectionUrl("/orthoPharmaHome");
			return CustomerType.ORTHOPHARMA.toString();
		} else if (sto == null && (url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA.toString());
			setRedirectionUrl("/orthoPharmaHome");
			return CustomerType.ORTHOPHARMA.toString();
		} else if (sto != null && sto.getUser() == null && (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			setRedirectionUrl("/sunPharmaHome");
			return CustomerType.SUNPHARMA.toString();
		} else if (sto == null && (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA.toString());
			setRedirectionUrl("/sunPharmaHome");
			return CustomerType.SUNPHARMA.toString();
		}else if (sto != null && sto.getUser() == null && (url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			setRedirectionUrl("/obgynPharmaHome");
			return CustomerType.OBGYNPHARMA.toString();
		}else if (sto == null && (url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA.toString());
			setRedirectionUrl("/obgynPharmaHome");
			return CustomerType.OBGYNPHARMA.toString();
		}else if (sto != null && (url.equalsIgnoreCase(guidermcrineUrlHome) || url.equalsIgnoreCase(guidermcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM.toString());
			setRedirectionUrl("/guidermHome");
			getLogger().debug("Start HomeAction  /guidermHome -->> 01 ");
			return CustomerType.GUIDERM.toString();
		}/*else if (sto != null && (referUrl.equalsIgnoreCase(guidermcrineUrlHome) || referUrl.equalsIgnoreCase(guidermcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM.toString());
			setRedirectionUrl("/guidermHome");
			return CustomerType.GUIDERM.toString();
		}*/
		
		
		 /*else if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
				request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.CIPLA);
				setRedirectionUrl(ciplaUrlHomePage);
			}
			return Constants.CIPLA;
			}*/ /*else if (sto.getUser() == null && (url.equalsIgnoreCase("localhost") || url.equalsIgnoreCase(ciplaUrlSecureHome))) {
				request.setAttribute("ciplaHeader", "Y");
				}*/

		/*List<GenericArtifact> featuredArtifacts = contentBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), true, 12, getUseAWSS3(), getCloudfrontURL(), "");
		request.setAttribute("featuredArtifacts", featuredArtifacts);*/

		List<GenericArtifact> featuredJournalArtifacts = contentBrowseService.getRecentJournalArtifactsByPubCode(getPublisherCode(), true, 12, getUseAWSS3(), getCloudfrontURL(), "", sto);
		if (!CollectionUtils.isEmpty(featuredJournalArtifacts)) {
			for (GenericArtifact journal : featuredJournalArtifacts) {
				Integer journalReview = contentBrowseService.getJournalRatingDetails(journal.getArtifactId(), journal.getArtifactType());
				if (journalReview != null) {
					journal.setRating(journalReview.toString());
				}
			}
		}

		request.setAttribute("featuredJournalArtifacts", featuredJournalArtifacts);

		List<GenericArtifact> featuredBookArtifacts = contentBrowseService.getRecentBookArtifactsByPubCode(getPublisherCode(), true, 12, getUseAWSS3(), getCloudfrontURL(), "", sto);
		if (!CollectionUtils.isEmpty(featuredBookArtifacts)) {
			for (GenericArtifact book : featuredBookArtifacts) {
				Integer bookReview = contentBrowseService.getBookReviewRatingDetails(book.getArtifactId(), book.getArtifactType());
				if (bookReview != null) {
					book.setRating(bookReview.toString());
				}
			}
		}
		request.setAttribute("featuredBookArtifacts", featuredBookArtifacts);
		
		User user = sto.getUser();
		
		//List<Video> mostViewedVideos= null;
		List<Long> favouriteVideos = null;
		if (user != null) {
			favouriteVideos = favouriteService.fetchFavouriteListByUserId(user.getUserId(), Constants.INFO_TYPE_VIDEO);
			request.setAttribute("user", user);
		}
		
		if (sto != null && (url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome) || url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			List<Video> mostViewedVideos = videoService.getMostViewedVideos(getPublisherCode(), defaultNoOfVideos, getUseAWSS3(), getCloudfrontURL(), sto);
			request.setAttribute("mostViewedVideos", mostViewedVideos);
			if (CollectionUtils.isNotEmpty(favouriteVideos) && CollectionUtils.isNotEmpty(mostViewedVideos)) {
				for (Video video : mostViewedVideos) {
					if (favouriteVideos.contains(video.getVideoId())) {
						video.setIsFavourite("Y");
					}
				}
			}
		}
		List<GenericArtifact> mostViewedArtifacts = contentBrowseService.getMostViewedArtifacts(getPublisherCode(), 12,	getUseAWSS3(), getCloudfrontURL(), sto);
		if (!CollectionUtils.isEmpty(mostViewedArtifacts)) {
			for (GenericArtifact commonReview : mostViewedArtifacts) {
				Integer jvbReview = contentBrowseService.getCommonRatingDetails(commonReview.getArtifactId(),
						commonReview.getArtifactType());
				if (jvbReview != null) {
					commonReview.setRating(jvbReview.toString());
				}
			}
		}
		request.setAttribute("mostViewedArtifacts", mostViewedArtifacts);

		int osceCount = oSCEsService.getOsceCount();
		request.setAttribute("osceCount", osceCount);
		
		if (sto != null && sto.getUser() != null) {
			if (sto.getUser().getCustomerType() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
				if(sto.getUser().getCustomerType().equals("ENTPHARMA")) {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.ENTPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
				}else if(sto.getUser().getCustomerType().equals("OBGYNPHARMA")) {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.OBGYNPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
				}else if(sto.getUser().getCustomerType().equals("IMEDICINE")) {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.IMEDICINE.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
				}else if(sto.getUser().getCustomerType().equals("ORTHOPHARMA")) {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.ORTHOPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
				}else if(sto.getUser().getCustomerType().equals("ORGANSPHARMA")) {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.ORGANSPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
				}else if(sto.getUser().getCustomerType().equals("GUIDERM")) {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.GUIDERM.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
//					ArrayList<ApiResponse> apiResponse = getNews();
//					request.setAttribute("apiResponse", apiResponse);
					//request.setAttribute("msg", apiResponse.get(0).getMessage());
					request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM);
				}else {
					List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.SUNPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
					request.setAttribute("banner", listBanner);
				request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
				}
			} else {
				List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
				request.setAttribute("banner", listBanner);
			}
		} else {
			List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
			request.setAttribute("banner", listBanner);

		}

		/*
		Advertisement advertisementData = iBrowseService.getHomeAdvertisment();
		if (advertisementData != null) {
			StringBuilder advertisementImagePath = new StringBuilder();
			advertisementImagePath.append("/").append(getPublisherCode()).append("/static/img/advertisements/").append(advertisementData.getAdvertismentImage());
			advertisementData.setAdvertismentImagePath(advertisementImagePath.toString());
			request.setAttribute("advertisementData", advertisementData);
		}
		*/

		if (sto != null && sto.getUser() != null && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())||sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			request.setAttribute("customerType", sto.getUser().getCustomerType());
			if(sto.getUser().getCustomerType().equals("ENTPHARMA")) {
				return "entPharmaHome";	
			}else if(sto.getUser().getCustomerType().equals("OBGYNPHARMA")) {
				return "obgynPharmaHome";
			}else if(sto.getUser().getCustomerType().equals("ORGANSPHARMA")) {
				return "organsPharmaHome";
			}else if(sto.getUser().getCustomerType().equals("IMEDICINE")) {
				return "iMedicineHome";
			}else if(sto.getUser().getCustomerType().equals("ORTHOPHARMA")) {
				return "orthoPharmaHome";
			}else if(sto.getUser().getCustomerType().equals("GUIDERM")) {
				getLogger().debug("Start HomeAction  /guidermHome -->> 02 ");
				return "guidermHome";
			}
			else {
				return "sunPharmaHome";
			}
			
		} else {
			if(url.contains("ebooks")) {
				
				request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.EBOOKS);
				setRedirectionUrl("/eHome");
				return CustomerType.EBOOKS.toString();
				
				//request.setAttribute(Constants.CUSTOMER_TYPE, "EBOOKS");
				//return "EBOOKS";
			}else {
				request.setAttribute(Constants.CUSTOMER_TYPE, "JAYPEE");
			}
			return SUCCESS;
		}
	}
	/**
	 * @author Maheshwar Prasad
	 * @return Ebooks site
	 */
	@Action(value = "eHome", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/eHome.ftl") })
	public String ebooksHome() {
		HttpServletRequest request = getRequest();
		getLogger().error("*************Action ebookHome : ******************* " );
		return SUCCESS;
		}
 //ScholarStor-1160
/*	@Action(value = "autoRegistration", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/login/autoregister.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}"),@Result(name = "EBOOKS", type = "freemarker", location = "ftl/login/eRegistration.ftl") })
	public String autoRegistration() {
		HttpServletRequest request = getRequest();
		String customerType = request.getParameter("customerType");
		String url = request.getServerName();
		if(url.contains("ebooks")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.EBOOKS.toString());
			return CustomerType.EBOOKS.toString();
			
		}else {
			request.setAttribute(Constants.CUSTOMER_TYPE, "JAYPEE");
		
		List<Institute> SelfRegisteredInstitute =ibrowseService.getSelfRegisteredInstitute();
		request.setAttribute("selfRegInst", SelfRegisteredInstitute);
		request.getSession().setAttribute("autoRegistration", "true");
		
			return SUCCESS;
		}
	}
*/
	@Action(value = "autoRegistration", 
	        results = { 
	            @Result(name = "redirectHome", type = "redirect", location = "https://jaypeedigital-staging.mpstechnologies.com/home") 
	        }
	)
	public String autoRegistration() {
	    HttpServletRequest request = getRequest();
	    String customerType = request.getParameter("customerType");
	    List<Institute> selfRegisteredInstitute = ibrowseService.getSelfRegisteredInstitute();
	    request.setAttribute("selfRegInst", selfRegisteredInstitute);
	    request.getSession().setAttribute("autoRegistration", "true");

	    return "redirectHome"; // Use the defined result name to redirect to the external URL
	}



	
	@SuppressWarnings("unchecked")
	public String getUserRoleByEmail() {
		HttpServletRequest request = getRequest();
		boolean instUser =false;
		List<Institute> insDtos = null;
		try {
			String mailId= request.getParameter("emailId");
			List<Role> roles=userAccountService.getRolesByUserName(mailId);
			setUserRoleList(roles); 
			
			if (roles != null && !roles.isEmpty()) {
				instUser = roles.stream().anyMatch(role -> role.getRoleCode().equalsIgnoreCase(Constants.ROLE_INSR));
				if (instUser == true) {
					User userDetails = userAccountService.loadUserByUsername(mailId);
					if (userDetails != null) {
					insDtos = userAccountService.getInstituteDetailByInstituteUser(userDetails.getUserId());
					setInstitute(insDtos);
					setUserDetails(userDetails);
					}
				}
			}
			setAjaxResponse("successfull");
		}catch (Exception e) {
			getLogger().error("Class HomeAction : getUserRoleByEmail " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		
		
			return SUCCESS;} 
	
	@SuppressWarnings("unchecked")
	public String getUserByUname() {
		HttpServletRequest request = getRequest();
		boolean isUserNameExist=false;
		try {
			String username = request.getParameter("username");
			isUserNameExist = userAccountService.getUserIdByUsername(username);
			setUserNameExist(isUserNameExist);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class HomeAction : getUserRoleByEmail " + e.getMessage());
			setUserNameExist(isUserNameExist);
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}

	@Action(value = "newsletter")
	public String saveNewsletter() {
		HttpServletRequest request = getRequest();

		String newsletterEmail = request.getParameter("newsletterEmail");

		Newsletter newsletter = new Newsletter();
		newsletter.setUserName(newsletterEmail);
		newsletter.setEmailId(newsletterEmail);
		newsletter.setStatus(Constants.DISPLAY_STATUS_ACTIVE);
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

	@Action(value = "featuredArtifactList", results = { @Result(name = SUCCESS, location = "ftl/newReleaseView.ftl") })
	public String featuredArtifactList() {
		getLogger().debug("Start HomeAction -> featuredArtifactList ");
		HttpServletRequest request = getRequest();

		recentArtifacts(request, true);

		return SUCCESS;
	}

	@Action(value = "newArtifactList", results = { @Result(name = SUCCESS, location = "ftl/newReleaseView.ftl") })
	public String newReleases() {
		getLogger().debug("Start HomeAction -> newArtifactList ");
		HttpServletRequest request = getRequest();

		recentArtifacts(request, false);

		return SUCCESS;
	}

	private void recentArtifacts(HttpServletRequest request, boolean featured) {

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		List<GenericArtifact> recentArtifacts = null;
		String artifactType = request.getParameter("artifactType");
		String categoryName = request.getParameter("catagoryName");

		if (Constants.INFO_TYPE_JOURNAL.equals(artifactType)) {
			if (categoryName.equals("All")) {
				recentArtifacts = contentBrowseService.getRecentJournalArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), "", sto);
			} else {
				recentArtifacts = contentBrowseService.getRecentJournalArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), categoryName, sto);
			}
		} else if (Constants.INFO_TYPE_BOOK.equals(artifactType)) {
			if (categoryName.equals("All")) {
				recentArtifacts = contentBrowseService.getRecentBookArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), "", sto);
			} else {
				recentArtifacts = contentBrowseService.getRecentBookArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), categoryName, sto);
			}
		} else {
			if (categoryName.equals("All")) {
				recentArtifacts = contentBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), "", sto);
			} else {
				recentArtifacts = contentBrowseService.getRecentArtifactsByPubCode(getPublisherCode(), featured, 12, getUseAWSS3(), getCloudfrontURL(), categoryName, sto);
			}
		}
		if (!CollectionUtils.isEmpty(recentArtifacts)) {
			for (GenericArtifact commonReview : recentArtifacts) {
				Integer jvbReview = contentBrowseService.getCommonRatingDetails(commonReview.getArtifactId(), commonReview.getArtifactType());
				if (jvbReview != null) {
					commonReview.setRating(jvbReview.toString());
				}
			}
		}
		request.setAttribute("recentArtifacts", recentArtifacts);
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}
	
	//add new action for most viewed button 
	@Action(value = "mostViewed", results = { @Result(name = "success", location = "ftl/mostViewed.ftl") })
	public String mostViewed() {
		getLogger().debug("Start mostViewed action ");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		
		List<GenericArtifact> mostViewedArtifacts = contentBrowseService.getMostViewedArtifacts(getPublisherCode(), 12,	getUseAWSS3(), getCloudfrontURL(), sto);
		if (!CollectionUtils.isEmpty(mostViewedArtifacts)) {
			for (GenericArtifact commonReview : mostViewedArtifacts) {
				Integer jvbReview = contentBrowseService.getCommonRatingDetails(commonReview.getArtifactId(),
						commonReview.getArtifactType());
				if (jvbReview != null) {
					commonReview.setRating(jvbReview.toString());
				}
			}
		}
		request.setAttribute("mostViewedArtifacts", mostViewedArtifacts);
		return SUCCESS;
	}
	public ArrayList<ApiResponse> getNews()  {
		HttpHeaders headers = new HttpHeaders();
		RestTemplate restTemplate = new RestTemplate();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<ApiResponse> entity = new HttpEntity<ApiResponse>(headers);
		Object obj = restTemplate
				.exchange("https://gmapi.mpstechnologies.com/api/getNews", HttpMethod.GET, entity, Object.class)
				.getBody();	
			LinkedHashMap<String, List<ApiResponse>>  newsApi= (LinkedHashMap)obj;
			ArrayList<ApiResponse> apiResponse=(ArrayList) newsApi.get("Data");
			return apiResponse;	
	}
}
