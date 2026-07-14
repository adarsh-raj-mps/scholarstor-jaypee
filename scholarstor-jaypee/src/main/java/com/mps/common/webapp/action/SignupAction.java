package com.mps.common.webapp.action;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.interceptor.validation.SkipValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.exceptions.UserEmailExistsException;
import com.mps.common.exceptions.UserSaveException;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Institute;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.model.UserAlertDTO;
import com.mps.common.service.AccessControl;
import com.mps.common.service.EalertService;
import com.mps.common.service.IJournalSubscriptionService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;

/**
 * Action to allow new users to sign up.
 */
public class SignupAction extends BaseAction {
	private static final long serialVersionUID = 6558317334878272308L;
	
	@Autowired
	private AccessControl accessControl;

	@Autowired
	private IJournalSubscriptionService subscriptionService;

	@Autowired
	private EalertService ealertService;

	private User user;
	private String cancel;
	private boolean checkMe;

	public boolean isCheckMe() {
		return checkMe;
	}

	public void setCheckMe(boolean checkMe) {
		this.checkMe = checkMe;
	}

	public void setCancel(String cancel) {
		this.cancel = cancel;
	}

	public void setUser(User user) {
		this.user = user;
	}

	/**
	 * Return an instance of the user - to display when validation errors occur
	 * 
	 * @return a populated user
	 */
	public User getUser() {
		return user;
	}

	/**
	 * When method=GET, "input" is returned. Otherwise, "success" is returned.
	 * 
	 * @return cancel, input or success
	 */
	@Override
	public String execute() {
		if (cancel != null) {
			return cancel();
		}
		if (Constants.GET.equalsIgnoreCase(ServletActionContext.getRequest().getMethod())) {
			return INPUT;
		}
		return SUCCESS;
	}

	@Override
	public void validate() {
		super.validate();
		/*if (!isCheckMe()) {
			addActionError(getText("conditioncheck"));
		}*/

		List<CountryDTO> countryDetails = subscriptionService.setCountryDetail();
		getRequest().setAttribute("AllCountryDetails", countryDetails);
		getRequest().setAttribute("user", user);

		List<UserAlertDTO> allList = ealertService.getAllJournalAlerts();
		getRequest().setAttribute("allList", allList);

		Map<String, Set<UserAlertDTO>> userAlertMap = ealertService.getAllAlerts();
		getRequest().setAttribute("userAlertMap", userAlertMap);

	}

	/**
	 * Save the user, encrypting their passwords if necessary
	 * 
	 * @return success
	 * @throws Exception
	 * 
	 */
	@Action(value = "saveSignup", results = { @Result(name = "cancel", type = "redirect", location = "/"), @Result(name = "success", type = "redirect", location = "${targetUrl}"), @Result(name = "input", location = "/ftl/login/signup.ftl") })
	// @SkipValidation
	public String save() throws IOException {
		HttpServletRequest request = getRequest();

		User existingUser = getUserManager().getUserDetailByMailId(user.getEmail(), CustomerType.JAYPEE.toString());
		user.setEnabled(true);
		user.setIsCiplaUser("N");
		// Set the default user role on this new user
		user.addRole(getRoleManager().getRoleCode(Constants.READER_ROLE));
		
		if(existingUser!=null) {
			user.setCustomerType(existingUser.getCustomerType());
		}
		

		try {
			user = getUserManager().saveUser(user);

			getSession().setAttribute(Constants.REGISTERED, Boolean.TRUE);
			// log user in automatically
			UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user.getUsername(), user.getConfirmPassword(), user.getAuthorities());
			auth.setDetails(user);
			SecurityContextHolder.getContext().setAuthentication(auth);

			try {
				String[] journalAlerts = getRequest().getParameterValues(Constants.JOURNAL_ALERTS);
				if (journalAlerts != null && journalAlerts.length > 0) {
					List<UserAlertDTO> userAlerts = new ArrayList<>();
					UserAlertDTO userAlertDTO = null;
					Map<String, Long> alertTypeMap = ealertService.getAlertTypeMap();
					for (int i = 0; i < journalAlerts.length; i++) {
						userAlertDTO = new UserAlertDTO();
						userAlertDTO.setUserAlertId(user.getUserId());
						userAlertDTO.setPublisherId(1L);
						userAlertDTO.setAlertType(Constants.ALERT_TYPE_JOURNAL);
						userAlertDTO.setAlertTypeId(alertTypeMap.get(Constants.ALERT_TYPE_JOURNAL));
						userAlertDTO.setSubjectCatId(Integer.valueOf(journalAlerts[i]));

						userAlerts.add(userAlertDTO);
					}
					ealertService.addJournalAlert(userAlerts);
				}
			} catch (Exception e) {
				getLogger().error("Error while registering for alerts", e);
			}

			// Send an account information e-mail
			sendAccountCreatedMessage();

			// prepare STO during registration
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto == null) {
				sto = new SessionTrackingObject();
			}
			List<Institute> institutes = accessControl.getInstituteinfoByInstUser(user.getUserId());
			
			sto.setUser(user);
			sto.setInstitutes(institutes);
			ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
		} catch (AccessDeniedException ade) {
			getLogger().error(ade);
			getResponse().sendError(HttpServletResponse.SC_FORBIDDEN);
			return null;
		} catch (UserEmailExistsException e) {
			getLogger().error(e.getMessage());
			List<Object> args = new ArrayList<>();
			args.add(user.getUsername());
			args.add(user.getEmail());
			addActionError(getText("errors.existing.user", args));
			return INPUT;
		} catch (UserSaveException e) {
			getLogger().error(e.getMessage());
			addActionError(getText("errors.registering.user"));
		}

		String refererUrl = request.getHeader("referer");
		request.getSession().setAttribute("RefererUrl", refererUrl);
		if (request.getSession().getAttribute(Constants.REFERER) != null) {
			setTargetUrl(ScholarStorUtilities.urlToAction((String) request.getSession().getAttribute(Constants.REFERER)));
		}
		return SUCCESS;
	}

	protected void sendAccountCreatedMessage() {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug("sending e-mail to user [" + user.getEmail() + "]...");
		}

		try {
			SimpleMailMessage simpleMailMessage = getSimpleMailMessage();
			simpleMailMessage.setTo(user.getFirstName() + " " + user.getLastName() + "<" + user.getEmail() + ">");
			simpleMailMessage.setSubject(getText("signup.email.subject"));
			Map<String, Object> model = new HashMap<>();
			model.put("firstName", user.getFirstName());
			model.put("username", user.getUsername());
			model.put("confirmPassword", user.getConfirmPassword());
			model.put("message", getText("signup.email.message"));
			model.put("applicationURL", getHomePageUrl());
			getMailEngine().sendMessage(simpleMailMessage, "accountCreated.ftl", model);
		} catch (Exception e) {
			getLogger().error("Class: SignUpAction   Method: sendAccountCreatedMessage() " + e);
		}

	}

	@Action(value = "signup", results = { @Result(name = "success", type = "freemarker", location = "ftl/login/signup.ftl") })
	@SkipValidation
	public String signUp() {
		HttpServletRequest request = ServletActionContext.getRequest();
		HttpSession session = request.getSession();
		if ((String) session.getAttribute("targetUrl") != null) {
			saveRefererToSession(request, (String) session.getAttribute("targetUrl"));
		} else {
			saveRefererToSession(request, request.getHeader("referer"));
		}

		String refererRequestHeader = request.getHeader("referer");
		if (session.getAttribute(Constants.REFERER) != null) {
			session.setAttribute("targetUrl", session.getAttribute(Constants.REFERER));
		} else if (StringUtils.isNotBlank(refererRequestHeader)) {
			if (!(refererRequestHeader.contains("myAccount")) && !(refererRequestHeader.contains("redirectToPaymentGateway")) && !(refererRequestHeader.contains("makePayment")) && !(refererRequestHeader.contains("showOrders")) && !(refererRequestHeader.contains("showSubscriptions"))
					&& !(refererRequestHeader.contains("authenticate")) && !(refererRequestHeader.contains("signup"))) {
				session.setAttribute("targetUrl", refererRequestHeader);
			}
		} else {
			session.setAttribute("targetUrl", request.getRequestURI());
		}

		List<CountryDTO> countryDetails = subscriptionService.setCountryDetail();
		getRequest().setAttribute("AllCountryDetails", countryDetails);

		Map<String, Set<UserAlertDTO>> userAlertMap = ealertService.getAllAlerts();
		getRequest().setAttribute("userAlertMap", userAlertMap);

		List<UserAlertDTO> allList = ealertService.getAllJournalAlerts();
		getRequest().setAttribute("allList", allList);

		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		return SUCCESS;
	}
	
	
}
