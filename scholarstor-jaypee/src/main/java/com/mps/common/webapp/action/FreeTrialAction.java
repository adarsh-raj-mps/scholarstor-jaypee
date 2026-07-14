package com.mps.common.webapp.action;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.model.FreeTrialDTO;
import com.mps.common.service.IBrowseService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.servlet.RecaptchaVerificationServlet;

public class FreeTrialAction extends BaseAction {

	private static final long serialVersionUID = 8805994639902635674L;

	@Autowired
	private IBrowseService iBrowseService;

	@Value("${app.free.trial.email}")
	private String appFreeTrialEmail;

	private String ajaxResponse;

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "freeTrial", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/freeTrial.ftl") })
	public String freeTrial() {
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"freeTrial","FreeTrialAction.java","freeTrial()")==null) {
	   return null;
	   }

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}
	

	public String sendFreeTrial() {
		HttpServletRequest request = getRequest();
		String token = request.getParameter("g-recaptcha-response");

		try {
		    if (StringUtils.isBlank(token) ||
		        !RecaptchaVerificationServlet.verifyRecaptcha(token)) {

		        setAjaxResponse("unsuccessfull");
		        return SUCCESS;
		    }
		} catch (Exception e) {
		    getLogger().error("reCAPTCHA verification failed", e);
		    setAjaxResponse("unsuccessfull");
		    return SUCCESS;
		}


		FreeTrialDTO freeTrialDTO = new FreeTrialDTO();
		freeTrialDTO.setName(request.getParameter("name"));
		freeTrialDTO.setJobTitle(request.getParameter("jobTitle"));
		freeTrialDTO.setInstitution(request.getParameter("institution"));
		freeTrialDTO.setStreetNumber(request.getParameter("streetNumber"));
		freeTrialDTO.setStreetName(request.getParameter("streetName"));
		freeTrialDTO.setTown(request.getParameter("town"));
		freeTrialDTO.setState(request.getParameter("state"));
		freeTrialDTO.setPostalCode(request.getParameter("postalCode"));
		freeTrialDTO.setCountry(request.getParameter("country"));
		freeTrialDTO.setTelephone(request.getParameter("telephone"));
		freeTrialDTO.setFax(request.getParameter("fax"));
		freeTrialDTO.setEmailId(request.getParameter("emailId"));
		freeTrialDTO.setInstitutionWebsite(request.getParameter("institutionWebsite"));

		if (ArrayUtils.isNotEmpty(request.getParameterValues("ipRange[]"))) {
			StringBuilder sb = new StringBuilder();
			for (String ipAddr : request.getParameterValues("ipRange[]")) {
				if (StringUtils.isNotEmpty(ipAddr)) {
					sb.append(ipAddr + ",");
				}
			}
			freeTrialDTO.setIpAddress(StringUtils.isNotEmpty(sb.toString()) ? sb.toString().substring(0, sb.toString().length() - 1) : null);
		}
		freeTrialDTO.setInstituteType(StringUtils.isNotEmpty(request.getParameterValues("institutionRadio")[0]) ? request.getParameterValues("institutionRadio")[0] : null);
		freeTrialDTO.setInstituteTotalStudent(StringUtils.isNotEmpty(request.getParameterValues("institutionInput")[0]) ? Integer.parseInt(request.getParameterValues("institutionInput")[0]) : 0);
		freeTrialDTO.setAdminName(request.getParameter("adminName"));
		freeTrialDTO.setAdminTelephone(request.getParameter("adminTelephone"));
		freeTrialDTO.setAdminEmail(request.getParameter("adminEmail"));
		freeTrialDTO.setComments(request.getParameter("comments"));
        
		if (StringUtils.length(freeTrialDTO.getName()) < 2 ||
			    StringUtils.length(freeTrialDTO.getInstitution()) < 2 ||
			    StringUtils.length(freeTrialDTO.getTelephone()) < 6 ||
			    StringUtils.length(freeTrialDTO.getEmailId()) < 6 ||
			    StringUtils.length(freeTrialDTO.getCountry()) < 2) {

			    setAjaxResponse("unsuccessfull");
			    return SUCCESS;
			}

		if (freeTrialDTO.getName().length() > 40 ||
			    freeTrialDTO.getName().matches("[A-Za-z]{15,}") ||
			    !freeTrialDTO.getName().matches(".*[aeiouAEIOU].*")) {

			    setAjaxResponse("unsuccessfull");
			    return SUCCESS;
			}

		if (!freeTrialDTO.getInstitution().matches("^[A-Za-z0-9 .,&()\\-]{2,100}$")) {
		    setAjaxResponse("unsuccessfull");
		    return SUCCESS;
		}
		if (!freeTrialDTO.getEmailId()
		        .matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,10}$")) {

		    setAjaxResponse("unsuccessfull");
		    return SUCCESS;
		}

		if (!freeTrialDTO.getTelephone()
		        .matches("^[0-9+()\\- ]{6,20}$")) {

		    setAjaxResponse("unsuccessfull");
		    return SUCCESS;
		}
		if (StringUtils.isNotBlank(freeTrialDTO.getComments())) {

		    if (freeTrialDTO.getComments().length() > 1000 ||
		        !freeTrialDTO.getComments().matches(".*[A-Za-z].*")) {

		        setAjaxResponse("unsuccessfull");
		        return SUCCESS;
		    }
		}

		try {
			int a = iBrowseService.saveFreeTrial(freeTrialDTO);
			if (a != 0) {
				// Customer Service
				String freeTrialTemplate = "freeTrial.ftl";
				Map<String, Object> model = new HashMap<>();
				model.put("freeTrialDTO", freeTrialDTO);

				Properties properties = getMailProperties();
				if(StringUtils.isNotBlank(request.getParameter("name")) && StringUtils.isNotBlank(request.getParameter("jobTitle")) && StringUtils.isNotBlank(request.getParameter("institution")) && StringUtils.isNotBlank(request.getParameter("country")) && StringUtils.isNotBlank(request.getParameter("telephone")) && StringUtils.isNotBlank(request.getParameter("emailId"))) {
					getMailEngine().sendEmail(properties, getAppFromEmail(), appFreeTrialEmail, "Ask For a Trial", freeTrialTemplate, model);
					setAjaxResponse("successfull");
					
				}else {
					setAjaxResponse("unsuccessfull");
				}
			
			} else {
				setAjaxResponse("unsuccessfull");
			}
		} catch (Exception e) {
			getLogger().error("FreeTrialAction : sendFreeTrial() : " + e.getMessage());
		}

		return SUCCESS;

	}

}
