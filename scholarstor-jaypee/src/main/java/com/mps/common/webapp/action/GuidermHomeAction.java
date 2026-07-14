package com.mps.common.webapp.action;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.client.RestTemplate;

import com.mps.common.Constants;
import com.mps.common.authentication.UserManager;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Banner;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.util.ApiResponse;
import com.mps.common.util.Data;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.util.SearchClass;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

public class GuidermHomeAction extends BaseAction {

	private static final long serialVersionUID = 5927670229856239996L;

	@Autowired
	private UserManager userManager;
	private String redirectionUrl;
	
	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineUrlHome;
	
	@Value("${guidermcrine.home.securepage.url}")
	private String guidermcrineUrlSecureHome;

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	/**
	 * @author Maheshwar Prasad
	 * @DBGYN GUIDERM New Site
	 * @return GUIDERM
	 */
	@Action(value = "guidermHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/guidermHome.ftl")})
	public String guidermHome() {
		getLogger().debug("Start guidermHome");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	  if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"Guiderm","GuidermHomeAction.java","guidermHome()")==null) {
		return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			getLogger().debug("User Not null and go to Home in Guiderm Home**************");
			//new
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM.toString());
			setRedirectionUrl("/home");
			return SUCCESS;
		}else {
			getLogger().debug("GO to GUIDERM page in GUIDERM Home**************");
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.GUIDERM.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM.toString());

		return SUCCESS;
		}
	}
	/**
	 * @author Satendra Sharma
	 * ENDS GUIDERM
	 * @return
	 */
	
	@Action(value = "guidermRedeemCoupenVerification", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerification() {
		HttpServletRequest request = getRequest(); 
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("GUIDERM")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM);
		}
		if (validateCoupan) {
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("GUIDERM")) {
				setRedirectionUrl("/guidermHome?error=invalidcoupon");	
			}
			return INPUT;
		}

	}
	
	
	
//	@RequestMapping(value = "/abc", method = RequestMethod.GET)
	
	@Action(value = "abc", results = { @Result(name = SUCCESS,  type = "freemarker", location = "ftl/sunPharma/homeGuiderm.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })	
	public String home() {
		System.out.println("inside home");
		return SUCCESS;

	}
	@Action(value = "guidermCopyright", results = { @Result(name = SUCCESS,  type = "freemarker", location = "ftl/sunPharma/guidermCopyright.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })	
	public String guidermCopyright() {
		System.out.println("inside home");
		return SUCCESS;

	}

	@Action(value = "getNewsById", results = {
			@Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/guidermnews.ftl"),
			@Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String getNewsById() {
		HttpServletRequest request = getRequest();
		Integer newsId = Integer.parseInt(request.getParameter("newsId"));
		System.out.println("  idUser URL  :: " + newsId);

		setNewsViews(newsId);
		ApiResponse jsonObj = makeApiCall(newsId);

		System.out.println("call");
		request.setAttribute("thumbnail", jsonObj.getNews().get(0).getThumbnail());
		request.setAttribute("news_title", jsonObj.getNews().get(0).getNews_title());
		request.setAttribute("author", jsonObj.getNews().get(0).getAuthor_name());
		request.setAttribute("highlights", jsonObj.getNews().get(0).getHighlights());
		request.setAttribute("news", jsonObj.getNews().get(0).getNews());
		request.setAttribute("viewCount", jsonObj.getNews().get(0).getViews_cnt());
		request.setAttribute("likes_cnt", jsonObj.getNews().get(0).getLikes_cnt());
		request.setAttribute("publish_date", jsonObj.getNews().get(0).getPublish_date());
		request.setAttribute("relatedNews", jsonObj.getRelatedNews());
		System.out.println(jsonObj);
		return "SUCCESS";

	}

	@Action(value = "searchNewsFullText", results = {
			@Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/searchGuider.ftl"),
			@Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
//	@RequestMapping(value = "/api/searchNewsFullText/{searchText}", method = RequestMethod.GET)
	public String getSearchNewsFullText() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String searchText = request.getParameter("searchText");

		ApiResponse apiResponse = getSearchNewsFullTextApi(searchText);
		request.setAttribute("newsDataSearch", apiResponse.getData());
		return "SUCCESS";

	}

	private ApiResponse makeApiCall(Integer id) {
		getLogger().debug("https://gmapi.mpstechnologies.com/api/setNewsViews/"+ id);
		final String uri = "https://gmapi.mpstechnologies.com/api/getNewsById";
		RestTemplate restTemplate = new RestTemplate();
		HttpEntity<Data> request = new HttpEntity<>(new Data(4545, id));
		getLogger().debug("After Api call  ******01********"+uri);
		ApiResponse apiResponse = restTemplate.postForObject(uri, request, ApiResponse.class);
		getLogger().debug("After Api call  ******02********"+uri);
		return apiResponse;
	}

	//https://gmapi.mpstechnologies.com/api/setNewsViews/1

	private void setNewsViews(Integer id) {
		getLogger().debug("https://gmapi.mpstechnologies.com/api/setNewsViews/" + id);
		final String uri = "https://gmapi.mpstechnologies.com/api/setNewsViews/"+id;
		RestTemplate restTemplate = new RestTemplate();
		HttpEntity<Data> request = new HttpEntity<>(new Data(4545, id));
		getLogger().debug("After Api call  ******01********"+uri);
		ApiResponse apiResponse = restTemplate.getForObject(uri,ApiResponse.class, request);
		getLogger().debug("After Api call  ***02***********"+uri);
	}

	
	private ApiResponse getSearchNewsFullTextApi(String searchText) {
		getLogger().debug("https://gmapi.mpstechnologies.com/api/setNewsViews/"+searchText);
		final String uri = "https://gmapi.mpstechnologies.com/api/searchNewsFullText";
		RestTemplate restTemplate = new RestTemplate();
		HttpEntity<SearchClass> request = new HttpEntity<>(new SearchClass(searchText));
		getLogger().debug("After Api call  ******01********"+uri);
		ApiResponse apiResponse = restTemplate.postForObject(uri, request, ApiResponse.class);
		getLogger().debug("After Api call  ***02***********"+uri);
		return apiResponse;
	}
}
