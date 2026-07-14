package com.mps.common.webapp.action;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.LongPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.IBrowseService;
import com.mps.common.webapp.util.RequestUtil;

/**
 * Action class to send password hints to registered users.
 *
 */
public class PasswordHintAction extends BaseAction {
	private static final long serialVersionUID = -4037514607101222025L;
	private String username;
	private String currentPassword;
	private String newPassword;
	private String confirmNewPassword;
	private User user;
	private long userId;

	public long getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	@Autowired
	private IBrowseService iBrowseService;

	/**
	 * @param username
	 *            The username to set.
	 */

	public void setUsername(String username) {
		this.username = username;
	}

	public String getCurrentPassword() {
		return currentPassword;
	}

	public void setCurrentPassword(String currentPassword) {
		this.currentPassword = currentPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getConfirmNewPassword() {
		return confirmNewPassword;
	}

	public void setConfirmNewPassword(String confirmNewPassword) {
		this.confirmNewPassword = confirmNewPassword;
	}

	public String getUsername() {
		return username;
	}

	@Override
	public String execute() {
		return SUCCESS;
	}

	private String ajaxResponse;

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Value("${home.page.url}")
	private String serviceEmail;

	@Value("${endocrine.home.page.url}")
	private String sunpharmaServiceEmail;
	
	@Value("${entcrine.home.page.url}")
	private String entPharmaServiceEmail;
	
	@Value("${organscrine.home.page.url}")
	private String organsPharmaServiceEmail;
	
	@Value("${orthocrine.home.page.url}")
	private String orthoPharmaServiceEmail;

	@Value("${imedicine.home.page.url}")
	private String imedicineServiceEmail;
	
	@Value("${dbgyncrine.home.page.url}")
	private String dbgyncrineServiceEmail;
	
	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineServiceEmail;
	
	
	
	/**
	 * Execute sending the password hint via e-mail.
	 *
	 * @return success if username works, input if not
	 */
	public String passwordReset() {

		StringBuilder message = new StringBuilder();
		boolean error = false;
		String username = getRequest().getParameter("username");
		if (StringUtils.isEmpty(username)) {
			message = message.append("username|| " + getText("user.name.required")).append("::");
		}

		String validationMssage = message.toString();
		if (!validationMssage.equals("")) {
			generateScript(validationMssage);
			error = true;
		}
		if (!error) {

			List<Object> args = new ArrayList<Object>();

			if (getLogger().isDebugEnabled()) {
				getLogger().debug("Processing Password Hint...");
			}

			// look up the user's information
			try {
				user = getUserManager().getUserByUsername(username);

				/*
				String hint = user.getPasswordHint();
				if (hint == null || hint.trim().equals("")) {
					getLogger().warn("User '" + username + "' found, but no password hint exists.");
					addActionError(getText("login.passwordHint.missing"));
					return INPUT;
				}*/

				sendPasswordHintMessage();
				getLogger().debug("PassowrdHintAction...After sending message");

				args.add(user.getEmail());

				saveMessage(getText("login.passwordHint.sent", args));
				setAjaxResponse("Successful");
			} catch (UsernameNotFoundException e) {
				getLogger().warn(e.getMessage());
				/*args.add(username);
				addActionError(getText("login.passwordHint.error", args));
				getSession().setAttribute("errors", getActionErrors());
				message = message.append("username|| " + getText("login.passwordHint.error", args)).append("::");
				validationMssage = message.toString();
				if (StringUtils.isNotBlank(validationMssage)) {
					generateScript(validationMssage);
				}*/
				setAjaxResponse("UsernameNotFoundException");
			} catch (MailException me) {
				/*getLogger().warn(me.getMessage());
				addActionError(me.getCause().getLocalizedMessage());
				getSession().setAttribute("errors", getActionErrors());
				message = message.append("username|| " + getText("user.email.valid")).append("::");
				validationMssage = message.toString();
				if (StringUtils.isNotBlank(validationMssage)) {
					generateScript(validationMssage);
				}*/
				setAjaxResponse("Unsuccessful");
			}
		}
		return SUCCESS;
	}

	private void sendPasswordHintMessage() {
		getLogger().debug("sending e-mail to user [" + user.getEmail() + "]...");
		try {
			HttpServletRequest request = getRequest();
			String url = request.getServerName();
			String completeurl = request.getRequestURL().toString();
			

			StringBuilder passwordResetLink = new StringBuilder(RequestUtil.getAppURL(getRequest()));
			byte[] encodedUserId = Base64.encodeBase64(user.getUserId().toString().getBytes());
			if(url.contains(entPharmaServiceEmail)) {
				passwordResetLink.append("/entPharmaForgotPassword?user=" + new String(encodedUserId));
			}else if(url.contains(organsPharmaServiceEmail) || completeurl.contains("organsPasswordHin")) {
				passwordResetLink.append("/organsPharmaForgotPassword?user=" + new String(encodedUserId));
			}else if(url.contains(orthoPharmaServiceEmail) || completeurl.contains("orthoPasswordHin")) {
				passwordResetLink.append("/orthoPharmaForgotPassword?user=" + new String(encodedUserId));
			}else if(url.contains(imedicineServiceEmail) || completeurl.contains("iMedicinePasswordHin")) {
				passwordResetLink.append("/iMedicineForgotPassword?user=" + new String(encodedUserId));
			}else if(url.contains(dbgyncrineServiceEmail) || completeurl.contains("obgynPasswordHin")) {
				passwordResetLink.append("/obgynPharmaForgotPassword?user=" + new String(encodedUserId));
			}else if (url.contains(sunpharmaServiceEmail)) {
				passwordResetLink.append("/sunpharmaForgotPassword?user=" + new String(encodedUserId));
			}else if (url.contains(guidermcrineServiceEmail)|| completeurl.contains("guidermPasswordHin")) {
				passwordResetLink.append("/guidermForgotPassword?user=" + new String(encodedUserId));
			} else {
				passwordResetLink.append("/forgotPassword?user=" + new String(encodedUserId));
			}
			String templateName = "forgotPassword.ftl";
			String subject = '[' + getText("webapp.name") + "] " + getText("user.reset.password.message");
			Map<String, Object> model = new HashMap<>();
			model.put("user", user);
			model.put("passwordResetLink", passwordResetLink.toString());
			if(url.contains(entPharmaServiceEmail)) {
				model.put("serviceEmail", entPharmaServiceEmail);	
			}else if(url.contains(organsPharmaServiceEmail)) {
				model.put("serviceEmail", organsPharmaServiceEmail);	
			}else if(url.contains(orthoPharmaServiceEmail)) {
				model.put("serviceEmail", orthoPharmaServiceEmail);	
			}else if(url.contains(imedicineServiceEmail)) {
				model.put("serviceEmail", imedicineServiceEmail);	
			}else if(url.contains(dbgyncrineServiceEmail)) {
				model.put("serviceEmail", dbgyncrineServiceEmail);	
			}else if (url.contains(sunpharmaServiceEmail)) {
				model.put("serviceEmail", sunpharmaServiceEmail);
			}else if (url.contains(guidermcrineServiceEmail)) {
				model.put("serviceEmail", guidermcrineServiceEmail);
			}else {
				model.put("serviceEmail", serviceEmail);
			}

			getLogger().debug("sendPasswordHintMessage....Before send Message~~ From:~~~" + getAppFromEmail() + " To:~~~~" + user.getEmail());
			Properties properties = getMailProperties();
			//getMailEngine().sendEmail(properties, getAppFromEmail(), user.getEmail(), subject, templateName, model);
            
			//added for JAYPEE-1502
			getMailEngine().sendEmailForgetPassword(properties, getAppFromEmail(), user.getEmail(), subject, templateName, model);

			getLogger().debug("After send Message");
		} catch (Exception e) {
			getLogger().debug("Class: ContactUsAction   Method: contactUsSave(): " + e);
		}
	}

	@Action(value = "myAccount/changePassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/changePassword.ftl"), @Result(name = INPUT, location = "/ftl/userAccount/myAccount.ftl") })
	public String changePassword() {
		HttpServletRequest request=getRequest();
		HttpServletResponse response=getResponse();
		String url=request.getServerName();
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		String customerType = sto.getUser().getCustomerType();
		try {
		if (sto.getUser()!=null && (customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()))) {
			response.sendRedirect("/orthoPharmaHome");
		}
		else if(sto.getUser()!=null && (customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()))) {
			response.sendRedirect("/iMedicineHome");
		}
		}catch (Exception e) {
			getLogger().debug(" Error Exception in Sto Level for Redirect : " + e.getMessage());
		}
		
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
				/*SCHOLARSTOR-985*/
			}else if(sto.getUser()==null && url.contains("entdigitallibrary")) {
				try {
					response.sendRedirect("/entPharmaHome");
					}catch (Exception e) {
						getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
					}
			}else if(sto.getUser()==null && url.contains("respiratorydigitallibrary")) {
				try {
					response.sendRedirect("/organsPharmaHome");
					}catch (Exception e) {
						getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
					}
				}else if(sto.getUser()==null && url.contains("ortholibrary")) {
					try {
						response.sendRedirect("/orthoPharmaHome");
						}catch (Exception e) {
							getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
						}
					}else if(sto.getUser()==null && url.contains("physicianlibrary")) {
						try {
							response.sendRedirect("/iMedicineHome");
							}catch (Exception e) {
								getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
							}
						}else if(sto.getUser()==null && url.contains("obgynhub")) {
							try {
								response.sendRedirect("/obgynPharmaHome");
								}catch (Exception e) {
									getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
								}
							}else if(sto.getUser()==null && url.contains("digitallibrary")) {
				try {
					response.sendRedirect("/sunPharmaHome");
					}catch (Exception e) {
						getLogger().debug(" Error Exception in Sto Level for Redirect : "+e.getMessage());
					}
			}
		}
		/*fetchCommonData(getRequest())*/;
		return SUCCESS;
	}

	public void validateEnterNewPasswordAction() {
		super.validate();

		if (getNewPassword().length() == 0) {
			addFieldError("newPassword", getText("errorss.newPassword"));
		} else {
			boolean passPatternError = false;
			passPatternError = isPasswordValid(getNewPassword());
			if (!passPatternError) {
				addFieldError("newPassword", getText("errors.passwordFormat"));
			}
		}
		if (getConfirmNewPassword().length() == 0) {
			addFieldError("confirmNewPassword", getText("errorss.confirmNewPassword"));
		}

		if (getConfirmNewPassword().length() != 0 && getNewPassword().length() != 0) {
			if (!getNewPassword().equals(getConfirmNewPassword())) {
				addFieldError("confirmNewPassword", getText("errors.PasswordMisMatch", new String[] { getText("newPassword"), getText("confirmNewPassword") }));
			}
		}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
	}

	@Action(value = "forgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewPassword.ftl") })
	public String enterNewPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "sunpharmaForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewSunpharmaPassword.ftl") })
	public String sunpharmaForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	//SCHOLARSTOR-1562
	@Action(value = "entPharmaForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewEntPharmaPassword.ftl") })
	public String entPharmaForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	
	@Action(value = "organsPharmaForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewOrgansPharmaPassword.ftl") })
	public String organsPharmaForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	
	@Action(value = "orthoPharmaForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewOrthoPharmaPassword.ftl") })
	public String orthoPharmaForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	
	@Action(value = "iMedicineForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewIMedicinePassword.ftl") })
	public String iMedicineForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	@Action(value = "obgynPharmaForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewOBgynPharmaPassword.ftl") })
	public String obgynPharmaForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "forgotPasswordAction", results = { @Result(name = SUCCESS, type = "redirectAction", location = "home"), @Result(name = INPUT, location = "ftl/userAccount/enterNewPassword.ftl") })
	public String enterNewPasswordAction() {
		user = new User();
		user.setUserId(getUserId());
		user.setNewPassword(getNewPassword());
		user.setConfirmNewPassword(getConfirmNewPassword());
		userId = user.getUserId();
		String password = user.getNewPassword();
		getUserManager().forgotPassword(user, userId, password);
		saveMessage(getText("user.passwordChanged"));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}
	/**
	 * @author Maheshwar Prasad
	 * @return forget Password 
	 */
	@Action(value = "guidermForgotPassword", results = { @Result(name = SUCCESS, location = "/ftl/userAccount/enterNewGuidermPassword.ftl") })
	public String guidermForgotPassword() {
		String encryptedUserId = getRequest().getParameter("user");
		byte[] decodedUserId = Base64.decodeBase64(encryptedUserId.getBytes());
		String userId = new String(decodedUserId);
		setUserId(Integer.parseInt(userId));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	//create a new action for forgotPassword - sunpharma user
	@Action(value = "sunpharmaForgotPasswordAction", results = { @Result(name = SUCCESS, type = "redirectAction", location = "home"), @Result(name = INPUT, location = "ftl/userAccount/enterNewSunpharmaPassword.ftl") })
	public String sunpharmaForgotPasswordAction() {
		user = new User();
		user.setUserId(getUserId());
		user.setNewPassword(getNewPassword());
		user.setConfirmNewPassword(getConfirmNewPassword());
		userId = user.getUserId();
		String password = user.getNewPassword();
		getUserManager().forgotPassword(user, userId, password);
		saveMessage(getText("user.passwordChanged"));
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}
	
	//SCHOLARSTOR-1562 create a new action for forgotPassword - entPharma user 
		
		public String entPharmaForgotPasswordAction() {
			HttpServletRequest request = getRequest();
			user = new User();
			String id=request.getParameter("userId");
			String pwd=request.getParameter("password");
			String cnfpwd=request.getParameter("confirmNewPassword");
			user.setUserId(Long.parseLong(id));
			user.setNewPassword(pwd);
			user.setConfirmNewPassword(cnfpwd);
			userId = user.getUserId();
			String password = user.getNewPassword();
			getUserManager().forgotPassword(user, userId, password);
			saveMessage(getText("user.passwordChanged"));
			setAjaxResponse("Successful");
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;

		}
		
		
		public String organsPharmaForgotPasswordAction() {
			HttpServletRequest request = getRequest();
			user = new User();
			String id=request.getParameter("userId");
			String pwd=request.getParameter("password");
			String cnfpwd=request.getParameter("confirmNewPassword");
			user.setUserId(Long.parseLong(id));
			user.setNewPassword(pwd);
			user.setConfirmNewPassword(cnfpwd);
			userId = user.getUserId();
			String password = user.getNewPassword();
			getUserManager().forgotPassword(user, userId, password);
			saveMessage(getText("user.passwordChanged"));
			setAjaxResponse("Successful");
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;

		}

		public String orthoPharmaForgotPasswordAction() {
			HttpServletRequest request = getRequest();
			user = new User();
			String id=request.getParameter("userId");
			String pwd=request.getParameter("password");
			String cnfpwd=request.getParameter("confirmNewPassword");
			user.setUserId(Long.parseLong(id));
			user.setNewPassword(pwd);
			user.setConfirmNewPassword(cnfpwd);
			userId = user.getUserId();
			String password = user.getNewPassword();
			getUserManager().forgotPassword(user, userId, password);
			saveMessage(getText("user.passwordChanged"));
			setAjaxResponse("Successful");
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;

		}
		
		public String iMedicineForgotPasswordAction() {
			HttpServletRequest request = getRequest();
			user = new User();
			String id=request.getParameter("userId");
			String pwd=request.getParameter("password");
			String cnfpwd=request.getParameter("confirmNewPassword");
			user.setUserId(Long.parseLong(id));
			user.setNewPassword(pwd);
			user.setConfirmNewPassword(cnfpwd);
			userId = user.getUserId();
			String password = user.getNewPassword();
			getUserManager().forgotPassword(user, userId, password);
			saveMessage(getText("user.passwordChanged"));
			setAjaxResponse("Successful");
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;

		}
		
		public String obgynPharmaForgotPasswordAction() {
			HttpServletRequest request = getRequest();
			user = new User();
			String id=request.getParameter("userId");
			String pwd=request.getParameter("password");
			String cnfpwd=request.getParameter("confirmNewPassword");
			user.setUserId(Long.parseLong(id));
			user.setNewPassword(pwd);
			user.setConfirmNewPassword(cnfpwd);
			userId = user.getUserId();
			String password = user.getNewPassword();
			getUserManager().forgotPassword(user, userId, password);
			saveMessage(getText("user.passwordChanged"));
			setAjaxResponse("Successful");
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;

		}
		/**
		 * @author Maheshwar Prasad
		 * @return
		 */
		public String guidermForgotPasswordAction() {
			HttpServletRequest request = getRequest();
			user = new User();
			String id=request.getParameter("userId");
			String pwd=request.getParameter("password");
			String cnfpwd=request.getParameter("confirmNewPassword");
			user.setUserId(Long.parseLong(id));
			user.setNewPassword(pwd);
			user.setConfirmNewPassword(cnfpwd);
			userId = user.getUserId();
			String password = user.getNewPassword();
			getUserManager().forgotPassword(user, userId, password);
			saveMessage(getText("user.passwordChanged"));
			setAjaxResponse("Successful");
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;

		}
		
	@Action(value = "myAccount/changePasswordAction", results = { @Result(name = SUCCESS, location = "ftl/userAccount/changePassword.ftl"), @Result(name = INPUT, location = "ftl/userAccount/changePassword.ftl"), @Result(name = "cancel", location = "ftl/userAccount/myAccount.ftl") })
	public String changePasswordAction() {
		user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		if (user != null) {
			getRequest().setAttribute("customerType", user.getCustomerType());
		}
		long user_id = user.getUserId();
		username = user.getUsername();
		user.setNewPassword(getNewPassword());
		user.setCurrentPassword(getCurrentPassword());
		user.setConfirmNewPassword(getConfirmNewPassword());
		boolean hasFieldErrors = false;
		if (getCurrentPassword().length() == 0) {
			addFieldError("currentPassword", getText("errorss.currentPassword"));
			hasFieldErrors = true;
		}
		if (getNewPassword().length() == 0) {
			addFieldError("newPassword", getText("errorss.newPassword"));
			hasFieldErrors = true;
		}
		if (getConfirmNewPassword().length() == 0) {
			addFieldError("confirmNewPassword", getText("errorss.confirmNewPassword"));
			hasFieldErrors = true;
		}
		if (hasFieldErrors) {
			return INPUT;
		}
		boolean passPatternError = false;
		passPatternError = isPasswordValid(getNewPassword());
		if (!passPatternError) {
			addFieldError("newPassword", getText("errors.passwordFormat"));
			return INPUT;
		}
		boolean hasErrors = false;
		boolean changePassword = false;
		if (getNewPassword().equals(getConfirmNewPassword())) {
			changePassword = getUserManager().changePasswordAction(user, user_id, username);
			if (!changePassword) {
				addActionError(getText("errors.wrongPassword"));
				hasErrors = true;
			}
		} else {
			addActionError(getText("errors.PasswordMisMatch", new String[] { getText("newPassword"), getText("confirmNewPassword") }));
			hasErrors = true;
		}
		if (hasErrors) {
			return INPUT;
		} else {
			saveMessage(getText("user.passwordChanged"));
			getRequest().setAttribute("updatePswMsg", getText("user.passwordChanged"));
			return SUCCESS;
		}

	}

	public boolean isPasswordValid(String password) {
		Pattern p = Pattern.compile("((?=(.*\\d.*){1,})(?=(.*[a-z].*){1,})(?=(.*[A-Z].*){1,})(?=(.*[@#$%_].*){1,}).{8,15})");
		Matcher m = p.matcher(password);
		return m.matches();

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
			getLogger().info(e.getMessage());
		}
	}	
}
