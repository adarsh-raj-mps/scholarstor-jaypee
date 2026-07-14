package com.mps.common.webapp.action;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;

import com.mps.common.Constants;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

public class StaticPageAction extends BaseAction {
	private static final long serialVersionUID = 1L;

	@Action(value = "staticContentDisplay", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/displayStaticPage.ftl"), @Result(name = INPUT, location = "/WEB-INF/pages/error.jsp") })
	public String staticPageContent() {
		HttpServletRequest request = getRequest();
		 HttpServletResponse response = getResponse();
		 //SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"staticContentDisplay","StaticPageAction.java","staticPageContent()")==null) {
		   return null;
		   }

		String key = request.getParameter("key");

		if (StringUtils.isNotBlank(key)) {
			String locale = "en_US";
			String pageAvailable = iBrowseService.getStaticPageDetails(Constants.INFO_TYPE_HOME, key);
			if (pageAvailable != null) {
				String pageContent = ScholarStorResourceAccessUtil.getStaticPageFileContent(getTemplatePath(), getPublisherCode(), locale, key, ".html", getUseAWSS3(), getS3Detail(), Constants.PAGE_CONTENT_FOLDER, null);
				request.setAttribute(Constants.CONTENT_PATH, pageContent);
				request.setAttribute("staticPageTitle", pageAvailable);
			}
		}
		/*fetchCommonData(request)*/;
		return SUCCESS;
	}

}
