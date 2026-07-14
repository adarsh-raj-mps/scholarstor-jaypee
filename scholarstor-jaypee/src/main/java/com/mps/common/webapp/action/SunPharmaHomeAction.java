package com.mps.common.webapp.action;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mps.common.Constants;
import com.mps.common.authentication.UserManager;
import com.mps.common.dao.CityDAO;
import com.mps.common.dao.StateDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Banner;
import com.mps.common.model.CityDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.StateDTO;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
public class SunPharmaHomeAction extends BaseAction {

	private static final long serialVersionUID = 5927670229856239996L;
	
	@Autowired
	private CityDAO cityDAO;
	
	@Autowired
	private StateDAO stateDAO;
	

	@Autowired
	private UserManager userManager;
	private String redirectionUrl;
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
	
	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineUrlHome;
	
	@Value("${guidermcrine.home.securepage.url}")
	private String guidermcrineUrlSecureHome;
	
	@Value("${ciplamed.home.page.url}")
	private String ciplaUrlHome;

	@Value("${ciplamed.home.securepage.url}")
	private String ciplaUrlSecureHome;

	@Value("${cipla.home.page.url}")
	private String ciplaUrlHomePage;
	private String targetUrl;
	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	@Action(value = "sunPharmaHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/home.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String sunPharmaHome() {
		getLogger().debug("Start sunPharmaHome");
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"sunPharmaHome","SunPharmaHomeAction.java","sunPharmaHome()")==null) {
	   return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			setRedirectionUrl("/home");
			return INPUT;
		}
		if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE.toString());
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA.toString());
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA.toString());
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA.toString());
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA.toString());
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else {
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.SUNPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);

		return SUCCESS;
		}
	}
/** New Implementation for Sunpharma base speciality by Maheshwar Prasad **/
	@Action(value = "entPharmaHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/entHome.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String entPharmaHome() {
		getLogger().debug("Start pharmaHome");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"sunPharmaHome","SunPharmaHomeAction.java","sunPharmaHome()")==null) {
	   return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			setRedirectionUrl("/home");
			return INPUT;
		}
		if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		}else if((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA.toString());
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE.toString());
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA.toString());
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA.toString());
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA.toString());
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		}else {
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.ENTPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);

		return SUCCESS;
		}
	}
	
	@Action(value = "organsPharmaHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/organHome.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String organPharmaHome() {
		getLogger().debug("Start organPharmaHome");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	  if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"sunPharmaHome","SunPharmaHomeAction.java","sunPharmaHome()")==null) {
	   return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			setRedirectionUrl("/home");
			return INPUT;
		}
		if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE.toString());
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA.toString());
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA.toString());
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA.toString());
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA.toString());
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		}else {
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.ORGANSPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);

		return SUCCESS;
		}
	}
	@Action(value = "orthoPharmaHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/orthoHome.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String orthoPharmaHome() {
		getLogger().debug("Start orthoPharmaHome");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	 if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"sunPharmaHome","SunPharmaHomeAction.java","sunPharmaHome()")==null) {
	   return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			setRedirectionUrl("/home");
			return INPUT;
		}
		String customerType = CustomerType.ORTHOPHARMA.toString();
		Date date = new Date();
	    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
	    simpleDateFormat = new SimpleDateFormat("MMMM");
	    String month=simpleDateFormat.format(date).toUpperCase().toString();
	    simpleDateFormat = new SimpleDateFormat("YYYY");
	    String year=simpleDateFormat.format(date).toUpperCase().toString();
	    String passwordCode= userManager.getPasswordCode(month, year, customerType);
	    request.setAttribute("passwordCode", passwordCode);
		if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE.toString());
			setRedirectionUrl("/iMedicineHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA.toString());
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA.toString());
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA.toString());
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA.toString());
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		}else {
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.ORTHOPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);

		return SUCCESS;
		}
	}
	@Action(value = "iMedicineHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/iMedicineHome.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String iMedicineHome() {
		getLogger().debug("Start iMedicineHome");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	  if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"sunPharmaHome","SunPharmaHomeAction.java","sunPharmaHome()")==null) {
	   return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			setRedirectionUrl("/home");
			return INPUT;
		}
		if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA.toString());
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA.toString());
			setRedirectionUrl("/obgynPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA.toString());
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA.toString());
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA.toString());
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		}else {
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.IMEDICINE.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);

		return SUCCESS;
		}
	}
	/**
	 * @DBGYN PHARMA New Site
	 * @return DBGYN PHARMA
	 */
	@Action(value = "obgynPharmaHome", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/obgynHome.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String obgynPharmaHome() {
		getLogger().debug("Start obgynPharmaHome");
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String url = request.getServerName();
	  if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"sunPharmaHome","SunPharmaHomeAction.java","sunPharmaHome()")==null) {
		return null;
	   }

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null) {
			getLogger().debug("User Not null and go to Home in Obgyn Pharma Home**************");
			setRedirectionUrl("/home");
			return INPUT;
		}else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA.toString());
			setRedirectionUrl("/entPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA.toString());
			setRedirectionUrl("/organsPharmaHome");
			return INPUT;
		}else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA.toString());
			setRedirectionUrl("/orthoPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		} else if ((url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome))) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA.toString());
			setRedirectionUrl("/sunPharmaHome");
			return INPUT;
		}else {
			getLogger().debug("GO to OBGYNPHARMA page in Obgyn Pharma Home**************");
		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), CustomerType.OBGYNPHARMA.toString(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);

		return SUCCESS;
		}
	}
	
	@Action(value = "redeemCoupenVerificationObgyn", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerificationObgyn() {
		HttpServletRequest request = getRequest();
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		String acceptance = StringUtils.isNotBlank(request.getParameter("acceptance")) ? request.getParameter("acceptance") : "N";
		request.setAttribute("acceptance", acceptance);
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("OBGYNPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else {
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("OBGYNPHARMA")) {
				setRedirectionUrl("/obgynPharmaHome?error=invalidcoupon");	
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else {
			setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return INPUT;
		}

	}
	
	// GUIDERM
	@Action(value = "redeemCoupenVerificationGuid", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerificationGuid() {
		HttpServletRequest request = getRequest();
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("GUIDERM")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM);
			List<StateDTO> state =stateDAO.getStateDetail();
			System.out.println("STATE" +state );
			request.setAttribute("state", state);
			System.out.println("Rigesteeeesr Customer Type :: " + customerType);
		}
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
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
	
	@Action(value = "obgynPharmaContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/viewContentDemo.ftl") })
	public String obgynPharmaContent() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);

		return SUCCESS;
	}

	@Action(value = "obgynPharmaContact", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/contactUs.ftl") })
	public String obgynPharmaContact() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);

		return SUCCESS;
	}
	
	@Action(value = "obgynPharmaDisclaimer", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/obgynDisclaimer.ftl") })
	public String obgynPharmaDisclaimer() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		/*List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);*/

		return SUCCESS;
	}
	@Action(value = "privacy-Policy",results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/obgynPrivacyAndPolicy.ftl") })
	public String obgynPrivacyAndPolicy() {
		getLogger().debug("Start obgynPrivacyAndPolicy Action");
		HttpServletRequest request = getRequest();
		 HttpServletResponse response = getResponse();
		 //SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"staticContentDisplay","StaticPageAction.java","staticPageContent()")==null) {
		   return null;
		   }

		/*String key = request.getParameter("key");

		if (StringUtils.isNotBlank(key)) {
			String locale = "en_US";
			String pageAvailable = iBrowseService.getStaticPageDetails(Constants.INFO_TYPE_HOME, key);
			if (pageAvailable == null) {
				String pageContent = ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(), getPublisherCode(), locale, key, ".html", getUseAWSS3(), getS3Detail(), Constants.PAGE_CONTENT_FOLDER, null);
				request.setAttribute(Constants.CONTENT_PATH, pageContent);
				request.setAttribute("staticPageTitle", pageAvailable);
			}
		}*/
		/*fetchCommonData(request)*/;
		return SUCCESS;
	}
	@Action(value = "termAndCondition",results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/obgynTermAndCondition.ftl") })
	public String termAndCondition() {
		getLogger().debug("Start termAndCondition Action");
		HttpServletRequest request = getRequest();
		 HttpServletResponse response = getResponse();
		 //SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"staticContentDisplay","StaticPageAction.java","staticPageContent()")==null) {
		   return null;
		   }

		String key = request.getParameter("key");

		if (StringUtils.isNotBlank(key)) {
			request.setAttribute("coupancode",key);
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
		}
		/*fetchCommonData(request)*/;
		return SUCCESS;
	}
	/**
	 * ENDS OBGYNPHARMA
	 * @return
	 */
	
	@Action(value = "redeemCoupenVerification", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerification() {
		HttpServletRequest request = getRequest(); 
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else {
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("ENTPHARMA")) {
				setRedirectionUrl("/entPharmaHome?error=invalidcoupon");	
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else {
			setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return INPUT;
		}

	}
	@Action(value = "redeemCoupenVerificationEnt", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerificationEnt() {
		HttpServletRequest request = getRequest();
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else {
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("ENTPHARMA")) {
				setRedirectionUrl("/entPharmaHome?error=invalidcoupon");	
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else {
			setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return INPUT;
		}

	}
	@Action(value = "redeemCoupenVerificationOrgans", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerificationOrgans() {
		HttpServletRequest request = getRequest();
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else {
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("ENTPHARMA")) {
				setRedirectionUrl("/entPharmaHome?error=invalidcoupon");	
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else {
			setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return INPUT;
		}

	}
	@Action(value = "redeemCoupenVerificationOrtho", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerificationOrtho() {
		HttpServletRequest request = getRequest();
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		String passCode = request.getParameter("passCode");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else if(customerType.equals("ORTHOPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
		}else {
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		if(customerType.equals("ORTHOPHARMA")) {
			Date date = new Date();
		    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
		    simpleDateFormat = new SimpleDateFormat("MMMM");
		    String month=simpleDateFormat.format(date).toUpperCase().toString();
		    simpleDateFormat = new SimpleDateFormat("YYYY");
		    String year=simpleDateFormat.format(date).toUpperCase().toString();
		    String passwordCode= userManager.getPasswordCode(month, year, customerType);
		    request.setAttribute("passwordCode", passwordCode);
		    request.getSession().setAttribute("passwordCode", passwordCode);
			}
		
		
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			//To show welcome pop up message for first time registered user in ORTHOPHARMA			
			request.setAttribute("registrationstatus", "false");
			
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("ENTPHARMA")) {
				setRedirectionUrl("/entPharmaHome?error=invalidcoupon");	
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else if(customerType.equals("ORTHOPHARMA")) {
				setRedirectionUrl("/orthoPharmaHome?error=invalidcoupon");
			}else {
			setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return INPUT;
		}

	}
	@Action(value = "redeemCoupenVerificationIMedi", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sunPharma/register.ftl"), @Result(name = INPUT, type = "redirect", location = "${redirectionUrl}") })
	public String redeemCoupenVerificationIMedi() {
		HttpServletRequest request = getRequest();
		String coupanCode = request.getParameter("coupancode");
		String customerType = request.getParameter("customerType");
		boolean validateCoupan = userManager.redeemCodeVerification(coupanCode, customerType);
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else if(customerType.equals("IMEDICINE")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
		}else if(customerType.equals("ORTHOPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
		}else {
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		if (validateCoupan) {
			//boolean status = userManager.changeRedeemCodeStatus(coupanCode, customerType);
			request.setAttribute("couponCode", coupanCode);
			request.setAttribute(Constants.CUSTOMER_TYPE,customerType);
			return SUCCESS;
		} else {
			request.setAttribute("coupanInvalid", getText("invalid.reedemed.coupan"));
			if(customerType.equals("ENTPHARMA")) {
				setRedirectionUrl("/entPharmaHome?error=invalidcoupon");	
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else if(customerType.equals("IMEDICINE")) {
				setRedirectionUrl("/iMedicineHome?error=invalidcoupon");
			}else if(customerType.equals("ORTHOPHARMA")) {
				setRedirectionUrl("/orthoPharmaHome?error=invalidcoupon");
			}else {
			setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return INPUT;
		}

	}
	@Action(value = "sunPharmaContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/viewContentDemo.ftl") })
	public String sunPharmaContent() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);

		return SUCCESS;
	}

	@Action(value = "sunPharmaContact", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/contactUs.ftl") })
	public String sunPharmaContact() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);

		return SUCCESS;
	}
	@Action(value = "entPharmaContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/viewContentDemo.ftl") })
	public String entPharmaContent() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);

		return SUCCESS;
	}

	@Action(value = "entPharmaContact", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/contactUs.ftl") })
	public String entPharmaContact() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);

		return SUCCESS;
	}
	
	@Action(value = "entPharmaDisclaimer", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/entDisclaimer.ftl") })
	public String entPharmaDisclaimer() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		/*List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);*/

		return SUCCESS;
	}
	
	@Action(value = "organsPharmaContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/viewContentDemo.ftl") })
	public String organPharmaContent() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);

		return SUCCESS;
	}

	@Action(value = "organsPharmaContact", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/contactUs.ftl") })
	public String organPharmaContact() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);

		return SUCCESS;
	}
	@Action(value = "orthoPharmaContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/viewContentDemo.ftl") })
	public String orthoPharmaContent() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);

		return SUCCESS;
	}

	@Action(value = "orthoPharmaContact", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/contactUs.ftl") })
	public String orthoPharmaContact() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);

		return SUCCESS;
	}

	@Action(value = "iMedicineViewContent", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/viewContentDemo.ftl") })
	public String iMedicineViewContent() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);
		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);

		return SUCCESS;
	}

	@Action(value = "iMedicineContact", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/contactUs.ftl") })
	public String iMedicineContact() {
		getLogger().debug("Start HomeAction");
		HttpServletRequest request = getRequest();

		List<Banner> listBanner = iBrowseService.getAllActiveBanners(getPublisherCode(), Constants.INFO_TYPE_HOME, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("banner", listBanner);		request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);

		return SUCCESS;
	}
	@Action(value = "logoff", interceptorRefs = { @InterceptorRef("userAccessAnalyticsInterceptor") })
	public void logout() throws IOException {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		String journalHomePageUrl = (String) request.getSession().getAttribute("journalHomePageUrl");
		HttpSession session = request.getSession(false);
		String url = request.getServerName();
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
		getLogger().info("The refferer url  In Logout is  " + referrerHeader);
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
					//LOG.info("Cookies name in  Logout Method" + cookie.getName());
					if (cookie.getName().contains("shibsession") || cookie.getName().contains("idp") || cookie.getName().contains(Constants.SHIBBOLETH_ENTITY_ID) || cookie.getName().contains(Constants.AUTHENTICATION_TYPE) || cookie.getName().contains(Constants.AUTHENTICATED_VALUE)) {

						//logoutShibboleth();
						cookies[i].setValue(null);
						cookies[i].setMaxAge(0);
						cookies[i].setPath("/");
						getResponse().addCookie(cookie);
					}
				}
			}
		}

		
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.ORTHOPHARMA)) {
			targetUrl = orthocrineUrlHome;
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.IMEDICINE)) {
			targetUrl = imedicineUrlHome;
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.OBGYNPHARMA)) {
			targetUrl = dbgyncrineUrlHome;
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.GUIDERM)) {
			targetUrl = guidermcrineUrlHome;
		}
		if (url.equalsIgnoreCase(endocrineUrlHome) || url.equalsIgnoreCase(endocrineUrlSecureHome)) {
			targetUrl = "/sunPharmaHome";
		}else if(url.equalsIgnoreCase(entcrineUrlHome) || url.equalsIgnoreCase(entcrineUrlSecureHome)) {
			targetUrl = "/entPharmaHome";
		}else if(url.equalsIgnoreCase(organscrineUrlHome) || url.equalsIgnoreCase(organscrineUrlSecureHome)) {
			targetUrl = "/organsPharmaHome";
		}/*else if(url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome) || 
				(orthocrineUrlHome.contains(url) || orthocrineUrlSecureHome.contains(url))) {
			targetUrl = "/orthoPharmaHome";
		}*/
		else if(url.equalsIgnoreCase(orthocrineUrlHome) || url.equalsIgnoreCase(orthocrineUrlSecureHome)) {
			targetUrl = "/orthoPharmaHome";
		}else if(url.equalsIgnoreCase(imedicineUrlHome) || url.equalsIgnoreCase(imedicineUrlSecureHome)) {
			targetUrl = "/iMedicineHome";
		}else if( url.equalsIgnoreCase(dbgyncrineUrlHome) || url.equalsIgnoreCase(dbgyncrineUrlSecureHome)) {
			targetUrl = "/obgynPharmaHome";
		}else if(url.equalsIgnoreCase(guidermcrineUrlHome) || url.equalsIgnoreCase(guidermcrineUrlSecureHome)) {
			targetUrl = "/guidermHome";
		}
		getLogger().info("The targetUrl url  In Logout is  " + targetUrl);
		SecurityContextHolder.clearContext();
		if((journalHomePageUrl!=null && journalHomePageUrl.contains("browseJournal")) && (abstractTragetUrl.contains("jpdAbstractArticle") || abstractTragetUrl.contains("browseJournal"))) {
			request.getSession().setAttribute("journalHomePageUrl", null);
			response.sendRedirect(journalHomePageUrl);
			return;
		}
		getResponse().sendRedirect(targetUrl);
	}
}
