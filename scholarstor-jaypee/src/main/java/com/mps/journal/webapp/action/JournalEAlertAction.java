package com.mps.journal.webapp.action;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.Constants;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserAlertDTO;
import com.mps.common.service.EalertService;
import com.mps.common.service.IBrowseService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalAlertDTO;
import com.mps.journal.service.JournalService;

/**
 * Action to sign up for E-Alerts.
 */
public class JournalEAlertAction extends BaseAction {
	private static final long serialVersionUID = 7489572390257322751L;

	@Resource
	private JournalService journalService;

	private final String FILETYPE = ".html";

	@Autowired
	IBrowseService iBrowseService;

	@Autowired
	EalertService ealertService;

	private String ajaxResponse;

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Action(value = "ealertSignUp", results = { @Result(name = "success", type = "freemarker", location = "ftl/alert/ealert.ftl") })
	public String ealertSignUp() {
		HttpServletRequest request = getRequest();
		Long journalId = Long.parseLong(request.getParameter("jid"));
		String key = request.getParameter("key").toLowerCase();
		String locale = request.getLocale().toString();
		StringBuilder publisherStaticContentPath = new StringBuilder(FILE_SEP);
		publisherStaticContentPath.append(getPublisherCode()).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP);

		String alertFilePath = publisherStaticContentPath.toString() + locale + FILE_SEP + key + FILETYPE;
		String templatePath = getTemplatePath();
		File file = new File(templatePath + publisherStaticContentPath + locale + FILE_SEP + key + FILETYPE);

		if (!file.exists()) {
			alertFilePath = publisherStaticContentPath.toString() + Constants.DEFAULT_LOCALE + FILE_SEP + key + FILETYPE;
		}
		request.setAttribute("key", key);
		request.setAttribute(Constants.CONTENT_PATH, alertFilePath);

		Journal journal = journalService.getJournalDetailById(journalId);
		request.setAttribute("journal", journal);
		request.getSession().setAttribute("journalcode", journal.getJournalCode());
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null) {
			request.setAttribute("eAlertLoggedIn", "true");
			saveRefererToSession(getRequest(), null);
			try {
				String message = ealertService.addUserAlertForJournal(journalId, journal.getPublisherId(), ScholarStorUtilities.getUserId(getRequest()));
				request.setAttribute("subscriptionMessage", message);
			} catch (Exception e) {
				getLogger().error("Error while registering for journal alerts", e);
			}
			return SUCCESS;
		}

		request.setAttribute("eAlertLoggedIn", "false");
		return SUCCESS;
	}

	@Action(value = "journalEAlertSignUp", results = { @Result(name = "success", type = "freemarker", location = "ftl/journal/ealert.ftl") })
	public String journalEAlertSignUp() {
		HttpServletRequest request = getRequest();

		List<Journal> journalNameList = journalService.getAllJournal();
		request.setAttribute("journals", journalNameList);

		List<CountryDTO> countryList = iBrowseService.getCountryList();
		request.setAttribute("countryList", countryList);

		return SUCCESS;

	}

	public String saveJournalEAlert() {
		HttpServletRequest request = getRequest();
		JournalAlertDTO journalAlertDTO = new JournalAlertDTO();
		journalAlertDTO.setJournalId(StringUtils.isNotEmpty(request.getParameter("journalList")) ? Long.valueOf(request.getParameter("journalList")) : 0L);
		journalAlertDTO.setEmail(request.getParameter("email"));
		journalAlertDTO.setFirstName(request.getParameter("firstName"));
		journalAlertDTO.setLastName(request.getParameter("lastName"));
		journalAlertDTO.setCity(request.getParameter("city"));
		journalAlertDTO.setState(request.getParameter("state"));
		journalAlertDTO.setPostalCode(request.getParameter("postal"));
		journalAlertDTO.setPhone(request.getParameter("phone"));
		journalAlertDTO.setFax(request.getParameter("fax"));
		journalAlertDTO.setCountryId(StringUtils.isNotEmpty(request.getParameter("country_id")) ? Integer.parseInt(request.getParameter("country_id")) : 0);
		int result = ealertService.saveJournalEAlert(journalAlertDTO);

		if (result != 0) {

			try {
				String templateName = "journalEAlert.ftl";
				String subject = '[' + getText("webapp.name") + "] Journal E-Alert";
				Map<String, Object> model = new HashMap<>();
				model.put("journalAlertDTO", journalAlertDTO);
				Properties properties = getMailProperties();
				getLogger().debug("sendPasswordHintMessage....Before send Message~~ From:~~~" + journalAlertDTO.getEmail() + " To:~~~~" + getAppFromEmail());
				getMailEngine().sendEmail(properties, getAppFromEmail(), journalAlertDTO.getEmail(), subject, templateName, model);
				getLogger().debug("After send Message");
				setAjaxResponse("Successful");
			} catch (Exception e) {
				getLogger().debug("Class: HomeAction Method: needHelp(): " + e);
				setAjaxResponse("Un-Successful");
			}
		} else {
			setAjaxResponse("Un-Successful");
		}

		return SUCCESS;
	}

	@Action(value = "saveAlerts", results = { @Result(name = "success", type = "redirect", location = "/showAlerts") })
	public String saveUserAlerts() {
		String[] journalAlerts = getRequest().getParameterValues(Constants.JOURNAL_ALERTS);
		if (ArrayUtils.isEmpty(journalAlerts)) {
			ealertService.deleteAllUserAlerts(ScholarStorUtilities.getUserId(getRequest()));
		} else {
			try {
				Map<String, Long> alertTypeMap = ealertService.getAlertTypeMap();

				List<UserAlertDTO> userAlerts = new ArrayList<>();
				UserAlertDTO userAlertDTO = null;
				for (int i = 0; i < journalAlerts.length; i++) {
					userAlertDTO = new UserAlertDTO();
					userAlertDTO.setPublisherId(1L);
					userAlertDTO.setAlertType(Constants.ALERT_TYPE_JOURNAL);
					userAlertDTO.setAlertTypeId(alertTypeMap.get(userAlertDTO.getAlertType()));
					userAlertDTO.setJournalId(Long.valueOf(journalAlerts[i]));
					userAlertDTO.setRegistered(true);
					userAlerts.add(userAlertDTO);
				}

				ealertService.updateUserAlerts(userAlerts, ScholarStorUtilities.getUserId(getRequest()));
			} catch (Exception e) {
				getLogger().error("Error while registering for alerts", e);
			}
		}

		return SUCCESS;
	}
}
