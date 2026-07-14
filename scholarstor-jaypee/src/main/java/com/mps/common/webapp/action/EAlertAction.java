package com.mps.common.webapp.action;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.EalertService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.util.ScholarStorUtilities;

public class EAlertAction extends BaseAction {
	private static final long serialVersionUID = 7825625620746339442L;

	@Autowired
	EalertService ealertService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	private String ajaxResponse;

	@Value("${app.eAlert.email}")
	private String eAlert;

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "eAlert", results = { @Result(name = SUCCESS, location = "ftl/ealert.ftl") })
	public String eAlert() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAll(request, response, getLogger(),"eAlert","EAlertAction.java","eAlert()")==null) {
	   return null;
	   }
	   //SCHOLARSTOR-1451
	   SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
	   if (sto.getUser() != null) {
			request.setAttribute("user", sto.getUser());
		}
		List<SubjectCategoryData> categoryList = subjectCategoryService.getFirstLevelSubjectCategories();
		Map<String, Integer> subjectCategory = categoryList.stream().collect(Collectors.toMap(SubjectCategoryData::getSubCatName, SubjectCategoryData::getSubCatId));
		request.setAttribute("categoryMap", subjectCategory);

		Map<String, List<SubjectCategoryData>> subjectMap = subjectCategoryService.getCategorySpecialityMap();
		request.setAttribute("subjectMap", subjectMap);

		/*fetchCommonData(request);*/
		return SUCCESS;
	}

	public String saveHomeEAlert() {
		HttpServletRequest request = getRequest();

		String name = request.getParameter("name");
		String email = request.getParameter("email");
		String presentAffiliation = request.getParameter("presentAffiliation");
		String[] eAlertSpecialityMedicine = request.getParameterValues("eAlertSpeciality-medical");
		String[] eAlertSpecialityDentistry = request.getParameterValues("eAlertSpeciality-dentistry");
		String[] eAlertSpecialityNusring = request.getParameterValues("eAlertSpeciality-nursing");
		String isCiplaUser = "N";
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
			isCiplaUser = sto.getUser().getIsCiplaUser();

		}

		List<String> stringList = new ArrayList<>();
		if (ArrayUtils.isNotEmpty(eAlertSpecialityMedicine)) {
			stringList.addAll(Arrays.stream(eAlertSpecialityMedicine).collect(Collectors.toCollection(ArrayList::new)));
		}

		if (ArrayUtils.isNotEmpty(eAlertSpecialityDentistry)) {
			stringList.addAll(Arrays.stream(eAlertSpecialityDentistry).collect(Collectors.toCollection(ArrayList::new)));
		}

		if (ArrayUtils.isNotEmpty(eAlertSpecialityNusring)) {
			stringList.addAll(Arrays.stream(eAlertSpecialityNusring).collect(Collectors.toCollection(ArrayList::new)));
		}
		try {
			int a = ealertService.saveHomeEAlert(name, email, presentAffiliation, Arrays.copyOf(stringList.toArray(), stringList.toArray().length, String[].class), isCiplaUser);
			if (a != 0) {
				String customerServiceTemplateName = "eAlertRegister.ftl";
				String eAlertRegistrationTemplate = "eAlertRegistrationTemplate.ftl";
				Map<String, Object> model = new HashMap<>();
				model.put("cname", name);
				model.put("email", email);
				model.put("presentAffiliation", presentAffiliation);
				if (isCiplaUser.equalsIgnoreCase("Y")) {
					model.put("domainLink", getHomePageUrl() + "/ciplaHome");
				} else {
					model.put("domainLink", getHomePageUrl());
				}
				Properties properties = getMailProperties();
				getMailEngine().sendEmail(properties, getAppFromEmail(), eAlert, "E-Alert", eAlertRegistrationTemplate, model);
				getMailEngine().sendEmail(properties, getAppFromEmail(), email, "E-Alert", customerServiceTemplateName, model);
				setAjaxResponse("successfull");
			}
		} catch (Exception e) {
			getLogger().error("Class EAlertAction : saveHomeEAlert()" + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}

	@Action(value = "ciplaEAlert", results = { @Result(name = SUCCESS, location = "ftl/ealert.ftl") })
	public String ciplaEAlert() {
		HttpServletRequest request = getRequest();

		List<SubjectCategoryData> categoryList = subjectCategoryService.getFirstLevelSubjectCategories();
		Map<String, Integer> subjectCategory = categoryList.stream().collect(Collectors.toMap(SubjectCategoryData::getSubCatName, SubjectCategoryData::getSubCatId));
		request.setAttribute("categoryMap", subjectCategory);

		Map<String, List<SubjectCategoryData>> subjectMap = subjectCategoryService.getCategorySpecialityMap();
		request.setAttribute("subjectMap", subjectMap);

		/*fetchCommonData(request);*/

		return SUCCESS;
	}

}
