package com.mps.common.webapp.action;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.model.RatingReview;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.RatingReviewService;

public class MailAction extends BaseAction {
	private static final long serialVersionUID = -6800146461429553073L;
	
	@Autowired
	private RatingReviewService ratingReviewService;

	@Value("${app.needhelp.email}")
	private String needHelp;

	@Value("${app.free.trial.email}")
	private String freeTrialEmail;

	@Value("${app.query.email}")
	private String queryEmail;

	@Value("${app.feedback.email}")
	private String feedBackEmail;

	private File fileTo;
	private String fileToFileName;
	private String fileToContentType;
	private String ajaxResponse;

	public File getFileTo() {
		return fileTo;
	}

	public void setFileTo(File fileTo) {
		this.fileTo = fileTo;
	}

	public String getFileToFileName() {
		return fileToFileName;
	}

	public void setFileToFileName(String fileToFileName) {
		this.fileToFileName = fileToFileName;
	}

	public String getFileToContentType() {
		return fileToContentType;
	}

	public void setFileToContentType(String fileToContentType) {
		this.fileToContentType = fileToContentType;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	/*@Action(value = "newsletter")
	public String saveNewsletter() {
		HttpServletRequest request = getRequest();
		Newsletter newsletter = new Newsletter();
		newsletter.setUserName(request.getParameter("newsletterEmail"));
		newsletter.setEmailId(request.getParameter("newsletterEmail"));
		iBrowseService.saveNewsletter(newsletter);
		HttpServletResponse response = ServletActionContext.getResponse();
		ServletOutputStream out;
		try {
			out = response.getOutputStream();
			out.print(getText("newsletter.thanks"));
			out.flush();
			out.close();
		} catch (Exception e) {
			getLogger().info(e.getMessage());
	
		}
		return null;
	}*/

	public String needHelp() {
		getLogger().debug("Start MailAction - needHelp");
		HttpServletRequest request = getRequest();

		String name = request.getParameter("name");
		String emailId = request.getParameter("emailId");
		String message = request.getParameter("message");

		String templateName = "needHelp.ftl";
		String subject = '[' + getText("webapp.name") + "] Need Help";
		Map<String, Object> model = new HashMap<>();
		model.put("cname", name);
		model.put("email", emailId);
		model.put("message", message);
		Properties properties = getMailProperties();

		try {
			if (this.fileTo != null && this.fileTo.isFile() && this.fileTo.length() > 0) {
				String fName = this.getFileToFileName();
				String filePath = getTemplatePath() + "scholarstoradmin/temp/";
				File fileToCreate = new File(filePath, fName);
				FileUtils.copyFile(this.fileTo, fileToCreate);

				getMailEngine().sendEmailWithAttachment(properties, getAppFromEmail(), needHelp, subject, templateName, model, fileToCreate, fName);
				getLogger().debug("After send Message");
				fileToCreate.delete();
				setAjaxResponse("Successful");
			} else {
				getLogger().debug("needHelp before send Message~~ From:~~~" + getAppFromEmail() + " To:~~~~" + needHelp);
				getMailEngine().sendEmail(properties, getAppFromEmail(), needHelp, subject, templateName, model);
				getLogger().debug("After send Message");
				setAjaxResponse("Successful");
			}
		} catch (IOException e) {
			getLogger().debug("IOException...Class:MailAction, Method:needHelp(): " + e);
			addActionError(e.getMessage());
			setAjaxResponse("Un-Successful");
		} catch (Exception e) {
			getLogger().debug("Exception...Class:MailAction, Method:needHelp(): " + e);
			setAjaxResponse("Un-Successful");
		}

		getLogger().debug("End MailAction - needHelp");

		return SUCCESS;
	}

	public String feedback() {
		getLogger().debug("Start MailAction - feedback");
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		String customerType = sto.getUser().getCustomerType();
		String referrerUrl = request.getHeader(HttpHeaders.REFERER);
		
		/*Isbn check*/
		String isbn="";
		if(referrerUrl.contains("book")){
			isbn=referrerUrl.substring(referrerUrl.lastIndexOf('/') + 1);
			request.setAttribute("isbn",isbn);
		}else if(referrerUrl.contains("videoAtlas")){
		    isbn=referrerUrl.substring(referrerUrl.lastIndexOf('/') + 1);
			request.setAttribute("isbn",isbn);
			
		}else if(referrerUrl.contains("video") && !referrerUrl.contains("videoList")){
			String isbnUrl = referrerUrl.substring(referrerUrl.substring(0, referrerUrl.lastIndexOf("/")).lastIndexOf("/") + 1);
			String s = isbnUrl;
			String[] vdoIsbn = s.split("/", 2);
			isbn = vdoIsbn[0];
			request.setAttribute("isbn",isbn);
		}
		/*End*/
		String name = request.getParameter("name");
		String emailId = request.getParameter("email");
		String message = request.getParameter("feedbackMsg");
		String ratingStar = request.getParameter("inlineRadioOptions");
		try {
			String templateName = "feedback.ftl";

			String customServiceFeedBacktemplateName = "feedbackCustomerServiceTemplate.ftl";
			String subject="";
			if(isbn.length()>10) {
			 subject = '[' + getText("webapp.name") + "] Feedback" + "(" +(isbn) + ") " ;
			}else {
				 subject = '[' + getText("webapp.name") + "] Feedback";
			}
			Map<String, String> model = new HashMap<>();
			model.put("cname", name);
			model.put("email", emailId);
			model.put("message", message);
			model.put("ratingStar", ratingStar);
			if(customerType.equalsIgnoreCase("SUNPHARMA")) {
				model.put("domainLink", getSunPharmaHomePageUrl());
			}
			else if(customerType.equalsIgnoreCase("ENTPHARMA")) {
				model.put("domainLink", getEntPharmaHomePageUrl());
			}
			else if(customerType.equalsIgnoreCase("ORGANSPHARMA")) {
				model.put("domainLink", getOrgansPharmaHomePageUrl());
			}
			else if(customerType.equalsIgnoreCase("ORTHOPHARMA")) {
				model.put("domainLink",  getOrthocrineReferPageUrl());
			}
			else if(customerType.equalsIgnoreCase("IMEDICINE")) {
				model.put("domainLink",  getImedicineReferPageUrl());
			}else if(customerType.equalsIgnoreCase("OBGYNPHARMA")) {
				model.put("domainLink",  getObgynPharmaHomePageurl());
			}
			else {
			model.put("domainLink", getHomePageUrl());
			}
			model.put("addUrl", referrerUrl);
			if(isbn.length()>10) {
			model.put("isbn", isbn);
			}
			Properties properties = getMailProperties();

			getMailEngine().sendEmail(properties, getAppFromEmail(), feedBackEmail, subject, customServiceFeedBacktemplateName, model);

			getLogger().debug("feedback before send Message~~ From:~~~" + getAppFromEmail() + " To:~~~~" + emailId);
			if(StringUtils.isNotBlank(name)  && StringUtils.isNotBlank(emailId) && StringUtils.isNotBlank(message)) {

			getMailEngine().sendEmail(properties, getAppFromEmail(), emailId, subject, templateName, model);
			getLogger().debug("feedback after send Message~~");

			/*Insert feedback Records(SCHOLARSTOR-1258)*/
			RatingReview ratingReview = new RatingReview();
			
		      ArrayList<String> feedbackDetails = new ArrayList<>(model.values());
		      ratingReview.setReviewerName(name);
		      ratingReview.setReviewerEmail(emailId);
		      ratingReview.setReviewerFeedback(message);
		      ratingReview.setReviewerStar(ratingStar);
		      ratingReview.setReviewPage("Home");
		      ratingReview.setPublisherId(1);
			  ratingReview.setReviewStatus("Pending");
		      ratingReview.setGenericId(0);
		      ratingReview.setUrl(referrerUrl);
			ratingReviewService.saveSubmitUserReview(ratingReview);
			
			/*End*/
			setAjaxResponse("Successful");
			}else {
			setAjaxResponse("Un-Successful");
			}
		} catch (Exception e) {
			getLogger().debug("Class: MailAction Method: needHelp(): " + e);
			setAjaxResponse("Un-Successful");
		}

		getLogger().debug("End MailAction - feedback");
		return SUCCESS;

	}

	public String trialAccess() {
		HttpServletRequest request = getRequest();

		String name = request.getParameter("name");
		String email = request.getParameter("email");
		String contactNo = request.getParameter("contact");
		String instName = request.getParameter("instName");
		String instAddress = request.getParameter("instAddress");

		try {
			String templateName = "trialAccess.ftl";
			String subject = '[' + getText("webapp.name") + "] Trial Access";
			Map<String, Object> model = new HashMap<>();
			model.put("cname", name);
			model.put("email", email);
			model.put("contact", contactNo);
			model.put("instName", instName);
			model.put("instAddress", instAddress);
			Properties properties = getMailProperties();

			getLogger().debug("trialAccess....Before send Message~~ From:~~~" + getAppFromEmail() + " To:~~~~" + freeTrialEmail);
			if(StringUtils.isNotBlank(name) && StringUtils.isNotBlank(email) && StringUtils.isNotBlank(contactNo) && StringUtils.isNotBlank(instName) && StringUtils.isNotBlank(instAddress)) {
				getMailEngine().sendEmail(properties, getAppFromEmail(), freeTrialEmail, subject, templateName, model);
				getLogger().debug("trialAccess....After send Message");
				setAjaxResponse("Successful");
			}else {
				setAjaxResponse("Un-Successful");
			}
		} catch (Exception e) {
			getLogger().debug("Class: MailAction Method: trialAccess(): " + e);
			setAjaxResponse("Un-Successful");
		}

		return SUCCESS;
	}

	public String sendQuery() {
		getLogger().debug("Start MailAction - sendQuery");
		HttpServletRequest request = getRequest();

		String name = request.getParameter("name");
		String email = request.getParameter("email");
		String message = request.getParameter("feedback");
		try {
			String templateName = "sendQuery.ftl";
			String subject = '[' + getText("webapp.name") + "] Feedback";
			Map<String, Object> model = new HashMap<>();
			model.put("cname", name);
			model.put("email", email);
			model.put("message", message);
			Properties properties = getMailProperties();
			getLogger().debug("sendQuery....Before send Message~~ From:~~~" + email + " To:~~~~" + queryEmail);
			if(StringUtils.isNotBlank(name) && StringUtils.isNotBlank(email) && StringUtils.isNotBlank(message)) {

			getMailEngine().sendEmail(properties, getAppFromEmail(), queryEmail, subject, templateName, model);
			getLogger().debug("sendQuery....After send Message");
			setAjaxResponse("Successful");
			}else {
				setAjaxResponse("Un-Successful");
			}
		} catch (Exception e) {
			getLogger().debug("Class: MailAction Method: needHelp(): " + e);
			setAjaxResponse("Un-Successful");
		}

		return SUCCESS;

	}

}
