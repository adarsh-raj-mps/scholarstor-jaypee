package com.mps.common.webapp.action;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.interceptor.validation.SkipValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.apache.struts2.convention.annotation.InterceptorRef;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.AdvertisementImages;
import com.mps.common.model.ContactUs;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.service.IBrowseService;
import com.mps.common.webapp.servlet.RecaptchaVerificationServlet;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

public class ContactUsAction extends BaseAction {
	private static final long serialVersionUID = 4069241856329342566L;

	@Autowired
	IBrowseService iBrowseService;

	@Resource
	private JournalService journalService;

	@Value("${app.contact.us.misc}")
	private String contactUsMiscEmail;

	private ContactUs contactUs;
	private String ajaxResponse;

	public ContactUs getContactUs() {
		return contactUs;
	}

	public void setContactUs(ContactUs contactUs) {
		this.contactUs = contactUs;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	private static final String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@" + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

	public boolean validateContactInfo() {
		String successMessage = getText("successMessage");
		StringBuilder message = new StringBuilder();
		if (StringUtils.isEmpty(contactUs.getName())) {
			message = message.append("contactUs.name|| " + getText("contactUs.name.required")).append("::");
		}
		if (StringUtils.isEmpty(contactUs.getEmail())) {
			message = message.append("contactUs.email|| " + getText("contactUs.email.required")).append("::");
		} else if (!contactUs.getEmail().matches(EMAIL_PATTERN)) {
			message = message.append("contactUs.email||" + getText("contactUs.email.validate")).append("::");

		}
		if (StringUtils.isEmpty(contactUs.getPhoneNumber())) {
			message = message.append("contactUs.phoneNumber|| " + getText("contactUs.phoneNumber.required")).append("::");
		}
		if (StringUtils.isEmpty(contactUs.getCompany())) {
			message = message.append("contactUs.company||  " + getText("contactUs.company.required")).append("::");
		}
		if (StringUtils.isEmpty(contactUs.getMessage())) {
			message = message.append("contactUs.message|| " + getText("contactUs.message.required")).append("::");
		}

		successMessage = ("::") + successMessage;
		String validationMssage = message.toString();
		if (!validationMssage.equals("")) {
			generateScript(validationMssage);
			return true;
		}
		return false;
	}

	@Action(value = "contactUsMail", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/contactUs.ftl"), @Result(name = CANCEL, type = "redirect", location = "contactUs") })
	public String contactUsSave() {
		String successMessage = getText("successMessage");
		boolean flag = validateContactInfo();
		if (!flag) {
			PublisherDTO publisherDTO = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			contactUs.setPublisherId(Integer.parseInt(publisherDTO.getPublisherId()));
			contactUs.setCreatedBy(Constants.CREATED_BY_APP);
			getRequest().getSession().setAttribute("publisherDetails", publisherDTO);

			try {
				iBrowseService.saveContactUsForm(contactUs);

				SimpleMailMessage simpleMailMessage = getSimpleMailMessage();
				simpleMailMessage.setFrom(contactUs.getEmail());
				simpleMailMessage.setTo(publisherDTO.getPublisherEmail());
				simpleMailMessage.setSubject(getText("contactus.subject", new String[] { contactUs.getName() }));
				String templateName = getTemplateName();
				Map<String, Object> model = new HashMap<>();
				model.put("contactUs", contactUs);
				getLogger().debug("Before send Message~~ From:~~~" + simpleMailMessage.getFrom() + " To:~~~~" + simpleMailMessage.getTo().toString());
				getMailEngine().sendMessage(simpleMailMessage, templateName, model);
				getLogger().debug("After send Message");
				generateScript(successMessage);
			} catch (Exception e) {
				getLogger().error("Class: ContactUsAction   Method: contactUsSave() " + e);
			}
		}

		return null;
	}

	@Action(value = "contactUs", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/contactUs.ftl") })
	@SkipValidation
	public String contact() {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if ((sto != null)) {
			if ((sto.getUser() != null)) {
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			} else if (!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
			}
		}
		PublisherDTO publisherData = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		session.setAttribute("publisherDetails", publisherData);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	protected void generateScript(String procReq) {
		HttpServletResponse response = ServletActionContext.getResponse();
		StringBuilder sb = new StringBuilder();
		sb.append(procReq);
		ServletOutputStream out;
		try {
			out = response.getOutputStream();
			out.print(sb.toString());
			out.flush();
			out.close();
		} catch (IOException e) {
			getLogger().info("Error in generateScript : " + e);
		}
	}

	@Action(value = "freeTrialMail", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/freeTrial.ftl"), @Result(name = CANCEL, type = "redirect", location = "freeTrial") })
	public String freeTrialMail() {
		String successMessage = getText("successMessage");
		boolean flag = validateContactInfo();
		if (!flag) {
			PublisherDTO publisherDTO = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
			contactUs.setPublisherId(Integer.parseInt(publisherDTO.getPublisherId()));
			contactUs.setCreatedBy(Constants.CREATED_BY_APP);
			getRequest().getSession().setAttribute("publisherDetails", publisherDTO);

			try {
				SimpleMailMessage simpleMailMessage = getSimpleMailMessage();
				simpleMailMessage.setFrom(contactUs.getEmail());
				simpleMailMessage.setTo(publisherDTO.getPublisherEmail());
				simpleMailMessage.setSubject(getText("contactus.subject", new String[] { contactUs.getName() }));
				String templateName = getTemplateName();
				Map<String, Object> model = new HashMap<>();
				model.put("contactUs", contactUs);
				getLogger().debug("Before send Message~~ From:~~~" + simpleMailMessage.getFrom() + " To:~~~~" + simpleMailMessage.getTo().toString());
				getMailEngine().sendMessage(simpleMailMessage, templateName, model);
				getLogger().debug("After send Message");
				generateScript(successMessage);
			} catch (Exception e) {
				getLogger().error("Class: ContactUsAction   Method: contactUsSave() " + e);
			}
		}

		return null;
	}

	@Action(value = "journalContactUs", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/journal/contactUs.ftl") })
	public String journalContactUs() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1196(Starts)
		String journalCode="";
		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {
			request.setAttribute("jCode", request.getParameter("jCode"));
			journalCode=request.getParameter("jCode");
			Journal journalDetails = journalService.getJournalDetailByCode(request.getParameter("jCode"));

			request.setAttribute("journal", StringUtils.isNotEmpty(request.getParameter("jCode")) ? journalDetails : null);
			 
			Long journalId = journalDetails.getJournalId(); 
			String disclimerValue= journalService.getDisclimerValue(journalId);
			request.setAttribute("disclimer", disclimerValue);
			
			//JAYPEE-1674
			List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
					journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
			String mUser = "mUser";
			String desktopUser = "desktopUser";
			if (request.getHeader("User-Agent").contains("Mobi")) {
				request.setAttribute("mUser", mUser);
			} else {
				request.setAttribute("desktopUser", desktopUser);
			}
			request.setAttribute("listAdvertisementImages", listAdvertisementImages);
			
			if (journalDetails != null) {
				fetchSocietyLogo(journalDetails.getJournalId());
			}
			fetchCommonDetails(request, journalDetails);
		}
		
		Map<String, List<PublisherDTO>> publisherLocationMap = iBrowseService.getPublisherLocationMap(getPublisherCode(),journalCode);
		//SCHOLARSTOR-1196 (Ends)
		request.setAttribute("publisherLocationMap", publisherLocationMap);
		savePropertiesInSession(request);

		return SUCCESS;
	}

	@Action(value = "feedbackMail", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/feedback.ftl"), @Result(name = CANCEL, type = "redirect", location = "contactUs") })
	public String feedbackMail() {

		return null;
	}

	@Action(value = "needHelpMail", results = { @Result(name = INPUT, type = FREEMARKER, location = "ftl/needHelp.ftl"), @Result(name = CANCEL, type = "redirect", location = "contactUs") })
	public String needHelpMail() {

		return null;
	}

	private void fetchSocietyLogo(Long journalId) {
		Society societyData = journalService.getPrimarySocietyDetails(journalId);
		if (societyData != null) {
			if (StringUtils.isNotEmpty(societyData.getSocietyLogo())) {
				getRequest().setAttribute("societyLogo", ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.SOCIETY.getFolderName(), getUseAWSS3(), getCloudfrontURL()) + societyData.getSocietyLogo());
			}
		}
	}

	public String contactUsMisc() {
		
		
		
		 HttpServletRequest request = getRequest();
		 String token = request.getParameter("recaptchaToken");

		    try {
		        if (StringUtils.isBlank(token)
		            || !RecaptchaVerificationServlet.verifyRecaptcha(token)) {

		            setAjaxResponse("Un-Successful");
		            return SUCCESS;
		        }
		    } catch (Exception e) {
		        setAjaxResponse("Un-Successful");
		        return SUCCESS;
		    }
		    
		PublisherDTO publisherDetail = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		ContactUs contactUs = new ContactUs();
		contactUs.setName(request.getParameter("name"));
		contactUs.setEmail(request.getParameter("email"));
		contactUs.setPhoneNumber(request.getParameter("phone"));
		contactUs.setCompany(request.getParameter("company"));
		contactUs.setMessage(request.getParameter("comment"));
		contactUs.setPublisherId(Integer.parseInt(publisherDetail.getPublisherId()));
		contactUs.setContactUsType(request.getParameter("type"));
		
		// BASIC VALIDATION TO BLOCK BOT STRINGS 
	  
        
	    if (StringUtils.length(contactUs.getName()) < 2 ||
	        StringUtils.length(contactUs.getEmail()) < 5 ||
	        StringUtils.length(contactUs.getPhoneNumber()) < 5 ||
	        StringUtils.length(contactUs.getCompany()) < 2 ||
	        StringUtils.length(contactUs.getMessage()) < 5) {

	        setAjaxResponse("Un-Successful");
	        return SUCCESS;
	    }

	    // Reject if name is random garbage (only letters, too long, no vowels)
	    if (contactUs.getName().length() > 40 ||
	        contactUs.getName().matches("[A-Za-z]{15,}") ||
	        !contactUs.getName().matches(".*[aeiouAEIOU].*")) {

	        setAjaxResponse("Un-Successful");
	        return SUCCESS;
	    }

	    // Basic email regex
	    if (!contactUs.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,10}$")) {
	        setAjaxResponse("Un-Successful");
	        return SUCCESS;
	    }

	    // Basic phone validation
	    if (!contactUs.getPhoneNumber().matches("^[0-9+()\\- ]{6,20}$")) {
	        setAjaxResponse("Un-Successful");
	        return SUCCESS;
	    }

	    // Reject obvious bot company names (long random strings)
	    if (contactUs.getCompany().matches("[A-Za-z]{15,}")) {
	        setAjaxResponse("Un-Successful");
	        return SUCCESS;
	    }

	    
		try {
			int a = iBrowseService.saveContactUsTrack(contactUs);
			if (a != 0) {
				String templateName = "contactUsMisc.ftl";
				String subject = '[' + getText("webapp.name") + "] " + contactUs.getContactUsType();
				Map<String, Object> model = new HashMap<>();
				model.put("contactUs", contactUs);
				Properties properties = getMailProperties();
				if(StringUtils.isNotBlank(contactUs.getName()) && StringUtils.isNotBlank(contactUs.getEmail()) && StringUtils.isNotBlank(contactUs.getPhoneNumber())  && StringUtils.isNotBlank(contactUs.getCompany()) && StringUtils.isNotBlank(contactUs.getMessage()) ){
					getMailEngine().sendEmail(properties, getAppFromEmail(), contactUsMiscEmail, subject, templateName, model);
					getLogger().debug("After send Message");
					setAjaxResponse("Successful");					
				}else {
					getLogger().debug("Class: ContactUsAction Method: contactUsMisc(): ");
					setAjaxResponse("Un-Successful");
				}
				
			} else {
				getLogger().debug("Class: ContactUsAction Method: contactUsMisc(): ");
				setAjaxResponse("Un-Successful");
			}
		} catch (Exception e) {
			getLogger().debug("Class: ContactUsAction Method: contactUsMisc(): " + e);
			setAjaxResponse("Un-Successful");
		}
		return SUCCESS;
	}

	private void fetchCommonDetails(HttpServletRequest request, Journal journalDetails) {
		Long journalId = journalDetails.getJournalId();

		Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
		request.setAttribute("journalSettingMap", journalSettingMap);

		if (StringUtils.isNotBlank(journalSettingMap.get("overview"))) {
			request.setAttribute("shortOverview", ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalSettingMap.get("overview")), 100, ' ', ' ', " "));
		}

		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.JOURNAL_LOGO))) {
			getRequest().setAttribute("JournalLogo", ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(), journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL()) + journalSettingMap.get(Constants.JOURNAL_LOGO));
		} else {
			getRequest().setAttribute("JournalLogo", "NAT");
		}
		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.SOCIETY_LOGO))) {
			getRequest().setAttribute("societyLogon", ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(), journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL()) + journalSettingMap.get(Constants.SOCIETY_LOGO));
		} else {
			getRequest().setAttribute("societyLogon", "NAT");
		}
		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.SOCIETY_LOGO1))) {
			getRequest().setAttribute("societyLogon1", ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(), journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL()) + journalSettingMap.get(Constants.SOCIETY_LOGO1));
		} else {
			getRequest().setAttribute("societyLogon1", "NAT");
		}
		if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
			getRequest().setAttribute("licenseLogo", ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL()) + journalDetails.getLicenseLogo());
		}

		//fetchSocietyLogo(journalId);

	}

	@Action(value = "ciplaContactUs", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/contactUs.ftl") })
	@SkipValidation
	public String ciplaContactUs() {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		PublisherDTO publisherData = iBrowseService.getPublisherDetailByCode(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		session.setAttribute("publisherDetails", publisherData);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

}
