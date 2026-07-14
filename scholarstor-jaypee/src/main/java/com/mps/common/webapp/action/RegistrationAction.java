package com.mps.common.webapp.action;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.interceptor.validation.SkipValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.common.Constants;
import com.mps.common.authentication.UserManager;
import com.mps.common.dao.CityDAO;
import com.mps.common.dao.StateDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.exceptions.UserEmailExistsException;
import com.mps.common.exceptions.UserSaveException;
import com.mps.common.model.Address;
import com.mps.common.model.CityDTO;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Institute;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.StateDTO;
import com.mps.common.model.User;
import com.mps.common.model.UserAccessAnalytics;
import com.mps.common.model.UserAlertDTO;
import com.mps.common.service.AccessControl;
import com.mps.common.service.EalertService;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.IJournalSubscriptionService;
import com.mps.common.service.UserAccessAnalyticsService;
import com.mps.common.webapp.interceptor.UserAccessAnalyticsInterceptor;
import com.mps.common.service.UserAccountService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.opensymphony.xwork2.Preparable;

public class RegistrationAction extends BaseAction implements Preparable {

	private static final Logger log = LogManager.getLogger(RegistrationAction.class);

	/**
	 * Allow SunPharma new user to register
	 */
	private static final long serialVersionUID = -7338919606768554613L;
	
	@Autowired
	IBrowseService browseService;
	private String ipAddress;
	@Value("${publisher.code}")
	private String publisherCode;
	private Long userId;
	private String userType;
	@Autowired
	UserAccessAnalyticsService userAccessAnalyticsService;
	
	@Autowired
	private AccessControl accessControl;

	@Autowired
	private IJournalSubscriptionService subscriptionService;

	@Autowired
	private EalertService ealertService;
	
	@Autowired
	private CityDAO cityDAO;
	
	@Autowired
	private StateDAO stateDAO;
	
	// jayp-184
	@Autowired
	private StateDAO address;
	
	@Autowired
	private UserAccountService userAccountService;

	@Value("${smtp.enable}")
	private String smtpEnable;

	@Value("${institute.code}")
	private String instCode;
	
	@Value("${entinstitute.code}")
	private String entinstCode;

	@Value("${endocrine.home.page.url}")
	private String endocrineHomeUrl;
	
	@Value("${guidermcrine.home.page.url}")
	private String guidermcrineHomeUrl;
	

	@Value("${orgsinstitute.code}")
	private String organinstCode;
	
	@Value("${orthoinstitute.code}")
	private String orthoinstCode;
	
	@Value("${imedicineinstitute.code}")
	private String IMediinstCode;

	@Value("${organscrine.home.page.url}")
	private String organcrineHomeUrl;
	
	@Value("${dbgyninstitute.code}")
	private String dbgyninstCode;
	
	@Value("${guiderminstitute.code}")
	private String guiderminstCode;
	
	@Value("${user.approval.url}")
	private String userApprovalUrl;

	@Value("${user.rejection.url}")
	private String userRejectionUrl;
	
	@Value("${home.page.url}")
	private String jaypeeHomeUrl;
	
	@Autowired
	private UserManager userManager;
	
	private User user;
	private String cancel;
	private boolean checkMe;
	private String redirectionUrl;
	private String instituteCode="OTH";

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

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
	@Autowired
	IBrowseService ibrowseService ;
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

	@Action(value = "register", results = { @Result(name = "success", type = "freemarker", location = "ftl/sunPharma/register.ftl") })
	@SkipValidation
	public String register() {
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

	/*To register new users for sunpharma By Binod*/
//update the city state id for guiderm ?
	@Action(value = "saveRegistration" ,
			results = { @Result(name = "cancel", type = "redirect", location = "/"), @Result(name = "success", type = "redirect", location = "/home"), @Result(name = "invalidcoupon", type = "redirect", location = "${redirectionUrl}"),
					@Result(name = "input", location = "/ftl/sunPharma/register.ftl") })
	// @SkipValidation
	public String saveRegistration() throws Exception {
		HttpServletRequest request = getRequest();
		String customerType = request.getParameter("customerType");
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("OBGYNPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else if(customerType.equals("ORTHOPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
		}else if(customerType.equals("IMEDICINE")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
		}else {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
		getLogger().debug("Save Registration In Institute Customer Type Check : "+customerType);
		String couponCode = request.getParameter("couponCode");
		/*User existingUser = getUserManager().getUserDetailByMailId(user.getEmail(), CustomerType.SUNPHARMA.toString());*/
		User existingUser = getUserManager().getUserDetailByMailId(user.getEmail(), customerType);
		user.setEnabled(true);
		user.setIsCiplaUser("N");
		user.getAddress().setCountry("101");
		user.addRole(getRoleManager().getRoleCode(Constants.ROLE_INSR));
		if(existingUser!=null) {
			user.setUserId(existingUser.getUserId());
			user.setCustomerType(existingUser.getCustomerType());
			user.setUsername(existingUser.getUsername());
			user.setEmail(existingUser.getEmail());
		}else {
			//user.setCustomerType(customerType);
			user.setUsername(user.getEmail());
		}

		/*boolean validateCoupan = getUserManager().redeemCodeVerification(couponCode, CustomerType.SUNPHARMA.toString());*/
		boolean validateCoupan = getUserManager().redeemCodeVerification(couponCode,customerType);
		if (validateCoupan == false) {
			if(customerType.equals("ENTPHARMA")) {
			setRedirectionUrl("/entPharmaHome?error=invalidcoupon");
			}else if(customerType.equals("OBGYNPHARMA")) {
				setRedirectionUrl("/obgynPharmaHome?error=invalidcoupon");
			}else if(customerType.equals("ORGANSPHARMA")) {
				setRedirectionUrl("/organsPharmaHome?error=invalidcoupon");
			}else if(customerType.equals("IMEDICINE")) {
				setRedirectionUrl("/iMedicineHome?error=invalidcoupon");
			}else if(customerType.equals("ORTHOPHARMA")) {
				Date date = new Date();
			    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
			    simpleDateFormat = new SimpleDateFormat("MMMM");
			    String month=simpleDateFormat.format(date).toUpperCase().toString();
			    simpleDateFormat = new SimpleDateFormat("YYYY");
			    String year=simpleDateFormat.format(date).toUpperCase().toString();
			    String passwordCode= userManager.getPasswordCode(month, year, customerType);
			    request.setAttribute("passwordCode", passwordCode);
				setRedirectionUrl("/orthoPharmaHome?error=invalidcoupon");
			}else {
				setRedirectionUrl("/sunPharmaHome?error=invalidcoupon");
			}
			return "invalidcoupon";
		}
		try {
			user = getUserManager().registerUser(user,customerType);
			if (user != null) {
				boolean status = getUserManager().changeRedeemCodeStatus(couponCode, user);
				boolean userStatus= false;
				if(customerType.equals("ENTPHARMA")) {
					userStatus = getUserManager().updateUserSiteAccount(entinstCode, user); 
				}else if(customerType.equals("OBGYNPHARMA")) {
					userStatus = getUserManager().updateUserSiteAccount(dbgyninstCode, user); 
				}else if(customerType.equals("ORGANSPHARMA")) {
					userStatus = getUserManager().updateUserSiteAccount(organinstCode, user); 
				}else if(customerType.equals("IMEDICINE")) {
					userStatus = getUserManager().updateUserSiteAccount(IMediinstCode, user); 
				}else if(customerType.equals("ORTHOPHARMA")) {
					userStatus = getUserManager().updateUserSiteAccount(orthoinstCode, user); 
					Date date = new Date();
				    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
				    simpleDateFormat = new SimpleDateFormat("MMMM");
				    String month=simpleDateFormat.format(date).toUpperCase().toString();
				    simpleDateFormat = new SimpleDateFormat("YYYY");
				    String year=simpleDateFormat.format(date).toUpperCase().toString();
				    String passwordCode= userManager.getPasswordCode(month, year, customerType);
				    request.setAttribute("passwordCode", passwordCode);
				}else {
				    userStatus = getUserManager().updateUserSiteAccount(instCode, user);
				}
				
				//UserAccessAnalyticsInterceptor userAnalytics = new UserAccessAnalyticsInterceptor()

			}
			getSession().setAttribute(Constants.REGISTERED, Boolean.TRUE);
			// log user in automatically
			//UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user.getUsername(), user.getConfirmPassword(), user.getAuthorities());
			//auth.setDetails(user);
			//SecurityContextHolder.getContext().setAuthentication(auth);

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
				//To show welcome pop up message for first time registered user in ORTHOPHARMA & IMEDICINE
				if(customerType!=null &&(customerType.equals("ORTHOPHARMA") || customerType.equals("IMEDICINE"))){
					request.setAttribute("registrationstatus", "true");
				}else{
					request.setAttribute("registrationstatus", "false");
				}
			} catch (Exception e) {
				request.setAttribute("registrationstatus", "false");
				getLogger().error("Error while registering for alerts", e);
			}

			// Send an account information e-mail
			try {
				ExecutorService emailExecutor = Executors.newFixedThreadPool(1);
		        emailExecutor.execute(new Runnable() {
		            @Override
		            public void run() {
		                try {
		                	sendAccountCreatedMessage();
		                } catch (Exception e) {
		                	getLogger().error("failed", e);
		                }
		            }
		        });
		        emailExecutor.shutdown();
			}catch(Exception e) {
				getLogger().error("Error while sending mail for User Registration ", e);
			}
			// prepare STO during registration
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto == null) {
				sto = new SessionTrackingObject();
			}
			
			List<Institute> institutes = accessControl.getInstituteinfoByInstUser(user.getUserId());
			
			sto.setUser(user);
			sto.setInstitutes(institutes);
			ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
			intercept(request, sto);
			//To show welcome pop up message for first time registered user in ORTHOPHARMA & IMEDICINE		
			request.setAttribute("userName", sto.getUser().getFirstName() +" "+ sto.getUser().getLastName());
			
		} catch (AccessDeniedException ade) {
			request.setAttribute("registrationstatus", "false");
			getLogger().error(ade);
			getResponse().sendError(HttpServletResponse.SC_FORBIDDEN);
			return null;
		} catch (UserEmailExistsException e) {
			request.setAttribute("registrationstatus", "false");
			getLogger().error(e.getMessage());
			List<Object> args = new ArrayList<>();
			//	args.add(user.getUsername());
			args.add(user.getEmail());
			addActionError(getText("errors.existing.email", args));
			return INPUT;
		} catch (UserSaveException e) {
			request.setAttribute("registrationstatus", "false");
			getLogger().error(e.getMessage());
			addActionError(getText("errors.registering.user"));
		}

		String refererUrl = request.getHeader("referer");
		request.getSession().setAttribute("RefererUrl", refererUrl);
		if (request.getSession().getAttribute(Constants.REFERER) != null) {
			setTargetUrl(ScholarStorUtilities.urlToAction((String) request.getSession().getAttribute(Constants.REFERER)));
		}
//To show welcome pop up message for first time registered user in ORTHOPHARMA & IMEDICINE
		if(customerType!=null && customerType.equals("ORTHOPHARMA")){
			Date date = new Date();
		    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
		    simpleDateFormat = new SimpleDateFormat("MMMM");
		    String month=simpleDateFormat.format(date).toUpperCase().toString();
		    simpleDateFormat = new SimpleDateFormat("YYYY");
		    String year=simpleDateFormat.format(date).toUpperCase().toString();
		    String passwordCode= userManager.getPasswordCode(month, year, customerType);
		    request.setAttribute("passwordCode", passwordCode);
			return INPUT;
		}else if(customerType!=null && customerType.equals("IMEDICINE")) {
			return INPUT;
		}
		return SUCCESS;
	}
	
	// Guiderm Action 
	@Action(value = "saveGuiRegistration" ,
			results = { @Result(name = "cancel", type = "redirect", location = "/"),@Result(name = "invalidcoupon", type = "redirect", location = "${redirectionUrl}"),
					@Result(name = "input", location = "/ftl/sunPharma/register.ftl"),@Result(name = "success", type = "redirect", location = "/home") })
	@SkipValidation
	public String saveGuiRegistration() throws Exception {
		System.out.println("-------------------GUIDERM-------------------------------");
		HttpServletRequest request = getRequest();
		String customerType = request.getParameter("customerType");
		String stateID=null;
		String cityID=null;
		 if(customerType.equals("GUIDERM")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM.toString());
			 stateID=request.getParameter("hStateID");
			 cityID=request.getParameter("hcityID");
			String pinCode=request.getParameter("hpinCode");
			String qualification=request.getParameter("qualification");
			String mciRegno=request.getParameter("mciRegNo");
			String emplID=request.getParameter("empId");
			user.setCityId(Integer.parseInt(cityID));
			user.setStateId(Integer.parseInt(stateID));
			user.setPinCode(Integer.parseInt(pinCode));
			user.setQualification(qualification);
			user.setMciRegno(mciRegno);
			user.setGlenMarkEmpID(emplID);
		}
		getLogger().debug("Save Registration In Institute Customer Type Check : "+customerType);
		String couponCode = request.getParameter("couponCode");
		
		
		/*User existingUser = getUserManager().getUserDetailByMailId(user.getEmail(), CustomerType.SUNPHARMA.toString());*/
		User existingUser = getUserManager().getUserDetailByMailId(user.getEmail(), customerType);
		user.setEnabled(true);
		user.setIsCiplaUser("N");
		user.getAddress().setCountry("101");
		user.addRole(getRoleManager().getRoleCode(Constants.ROLE_INSR));
		if(existingUser!=null) {
			user.setUserId(existingUser.getUserId());
			user.setCustomerType(existingUser.getCustomerType());
			user.setUsername(existingUser.getUsername());
			user.setEmail(existingUser.getEmail());
			List<StateDTO> state =stateDAO.getStateDetail();
			System.out.println("STATE" +state );
			request.setAttribute("state", state);
			setRedirectionUrl("/guidermHome?error=EmailID already exist");
		}else {
			//user.setCustomerType(customerType);
			user.setUsername(user.getEmail());;
			//JAYP-184
			String stateName= stateDAO.getStateName(stateID);
			user.setState(stateName);
			String cityName= cityDAO.getCityName(cityID);
			user.getAddress().setCity(cityName);
		}

		boolean validateCoupan = getUserManager().redeemCodeVerification(couponCode,customerType);
		if (validateCoupan == false) {
			if(customerType.equals("GUIDERM")) {
				setRedirectionUrl("/guidermHome?error=invalidcoupon");
			}
			return "invalidcoupon";
		}
		try {
			
			user = getUserManager().registerUser(user,customerType);
			if (user != null) {
				boolean status = getUserManager().changeRedeemCodeStatus(couponCode, user);
				boolean userStatus= false;
				 if(customerType.equals("GUIDERM")) {
					userStatus = getUserManager().updateUserSiteAccount(guiderminstCode, user); 
				}
				
				//UserAccessAnalyticsInterceptor userAnalytics = new UserAccessAnalyticsInterceptor()

			}
			
			getSession().setAttribute(Constants.REGISTERED, Boolean.TRUE);
			// log user in automatically
			//UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user.getUsername(), user.getConfirmPassword(), user.getAuthorities());
			//auth.setDetails(user);
			//SecurityContextHolder.getContext().setAuthentication(auth);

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
				//To show welcome pop up message for first time registered user in ORTHOPHARMA & IMEDICINE
				if( customerType.equals("GUIDERM")){
					request.setAttribute("registrationstatus", "true");
				}else{
					request.setAttribute("registrationstatus", "false");
				}
			} catch (Exception e) {
				request.setAttribute("registrationstatus", "false");
				getLogger().error("Error while registering for alerts", e);
			}

			// Send an account information e-mail
			try {
				ExecutorService emailExecutor = Executors.newFixedThreadPool(1);
				emailExecutor.execute(new Runnable() {
					@Override
					public void run() {
						try {
							sendAccountCreatedMessageforGuiderm();						
						} catch (Exception e) {
							getLogger().error("failed", e);
						}
					}
				});
				emailExecutor.shutdown();
			} catch (Exception e) {
				getLogger().error("Error while sending mail for User Registration ", e);
			}
			// prepare STO during registration
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			if (sto == null) {
				sto = new SessionTrackingObject();
			}
			//if(!customerType.equals(CustomerType.GUIDERM.toString())) {
			List<Institute> institutes = accessControl.getInstituteinfoByInstUser(user.getUserId());
			
			sto.setUser(user);
			sto.setInstitutes(institutes);
			ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
			intercept(request, sto);
			//To show welcome pop up message for first time registered user in ORTHOPHARMA & IMEDICINE		
			//request.setAttribute("userName", sto.getUser().getFirstName() +" "+ sto.getUser().getLastName());
			//request.setAttribute("userName", sto.getUser().getLastName() );
			//}
		} catch (AccessDeniedException ade) {
			request.setAttribute("registrationstatus", "false");
			getLogger().error(ade);
			getResponse().sendError(HttpServletResponse.SC_FORBIDDEN);
			return null;
		} catch (UserEmailExistsException e) {
			request.setAttribute("registrationstatus", "false");
			getLogger().error(e.getMessage());
			List<Object> args = new ArrayList<>();
			//	args.add(user.getUsername());
			args.add(user.getEmail());
			addActionError(getText("errors.existing.email", args));
			return INPUT;
		} catch (UserSaveException e) {
			request.setAttribute("registrationstatus", "false");
			getLogger().error(e.getMessage());
			addActionError(getText("errors.registering.user"));
		}

		String refererUrl = request.getHeader("referer");
		request.getSession().setAttribute("RefererUrl", refererUrl);
		if (request.getSession().getAttribute(Constants.REFERER) != null) {
			setTargetUrl(ScholarStorUtilities.urlToAction((String) request.getSession().getAttribute(Constants.REFERER)));
		}
//To show welcome pop up message for first time registered user in ORTHOPHARMA & IMEDICINE
		
		//return "redirect:/login";
		if(customerType!=null && customerType.equals("GUIDERM")) {
			//setRedirectionUrl("/login");
			return SUCCESS;
		}else {
			return INPUT;
		}
		//return SUCCESS;
	}
	@Action(value = "eBookRegister", results = { @Result(name = "cancel", type = "redirect", location = "/"), @Result(name = "success", type = "redirect", location = "/autoRegistration"), 
			@Result(name = "input", location = "/ftl/login/eRegistration") })
	public String eBookRegistration() {
		HttpServletRequest request = getRequest();
		String firstName = request.getParameter("autorgstn_firstname");
		String lastName = request.getParameter("autorgstn_lastname");
		String email = request.getParameter("emailId");
		String username = request.getParameter("username");
		String userId = request.getParameter("userId");
		String pswd = request.getParameter("password");
		String cnfpswd = request.getParameter("confirmpassword");
		String country = request.getParameter("country");
		String state = request.getParameter("state");
		String gender = request.getParameter("gender");
		String customerType = request.getParameter("customerType");
		String countryId ="";
		
		boolean isUserExist = false;
		User user = new User();
		User existingUser = getUserManager().getUserDetailByMailId(user.getEmail(), customerType);
		getSession().setAttribute(Constants.REGISTERED, Boolean.TRUE);
		
	try {	
		if (existingUser == null) {
			user.setFirstName(firstName);
			user.setLastName(lastName);
			user.setEmail(email);
			user.setUsername(username);
			user.setPassword(pswd);
			user.setConfirmPassword(cnfpswd);
			countryId= getUserManager().getCountryIdByName(country);
			if(countryId.isEmpty()) {
				countryId =	getUserManager().getCountryID(Constants.JAYPEE);
			}
			user.getAddress().setCountry(countryId);
			user.setState(state);
			if(gender.equals("Male")) {
				user.setGender("M");
			}else {
				user.setGender("F");
			}
			
			user.setEnabled(true);
		}if(customerType!=null &&(customerType.equals("EBOOKS"))){
			request.getSession().setAttribute("registrationstatus", "true");
		}else{
			isUserExist=true;
			request.setAttribute("registrationstatus", "false");
		}	
	} catch (Exception e) {
		request.setAttribute("registrationstatus", "false");
		getLogger().error("Error while registering for alerts", e);
	}
	
	
			try {
				user = getUserManager().registerUser(user, customerType);
			} catch (UserSaveException | UserEmailExistsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		
		
		return SUCCESS;
	}

	@Action(value = "jpdRegistration", 
			results = { @Result(name = "cancel", type = "redirect", location = "/"), @Result(name = "success", type = "redirect", location = "/home"), 
					@Result(name = "input", location = "/ftl/login/autoregister") })
	public String jpdRegistration() {
		HttpServletRequest request = getRequest();
		
		String firstName = request.getParameter("autorgstn_firstname");
		String lastName = request.getParameter("autorgstn_lastname");
		String email = request.getParameter("emailId");
		String username = request.getParameter("username");
		String userId = request.getParameter("userId");
		String instId = request.getParameter("subCategory");
		String pswd = request.getParameter("password");
		String cnfpswd = request.getParameter("confirmpassword");
		String mobNmbr = request.getParameter("autorgstn_number");
		String city = request.getParameter("autorgstn_city");
		String country = request.getParameter("autorgstn_country");
		String customerType = request.getParameter("customerType");

		String instName =browseService.getInstitutenameByInstCode(instId);
		
		String institutionId = browseService.getInstituteIdByInstCode(instId);
		
		List<String> adminMailId =browseService.getInstituteAdminMailId(instId);
		

		boolean mapUserSiteAccount = false;
		boolean isUserExist = false;
		User user = new User();

		if (userId != null && !(userId.isEmpty())) {
			mapUserSiteAccount = getUserManager().mapUserSiteAccount(instId, userId); 
			user= userAccountService.loadUserByUsername(email);
			isUserExist=true;
		} else {
			
			user.setFirstName(firstName);
			user.setLastName(lastName);
			user.setEmail(email);
			user.setUsername(username);
			user.setPassword(pswd);
			user.setConfirmPassword(cnfpswd);
			user.setPhoneNumber(mobNmbr);
			user.getAddress().setCity(city);
			user.setEnabled(true);
		//	user.getAddress().setCountry(country);
			user.getAddress().setCountry("101");
			user.addRole(getRoleManager().getRoleCode(Constants.ROLE_INSR));
			try {
				user = getUserManager().registerUser(user, customerType);
				mapUserSiteAccount = getUserManager().mapUserSiteAccount(instId, user.getUserId().toString());
			} catch (UserSaveException | UserEmailExistsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		jaypeeSendAccountCreatedMessage(user, instName,instId);
		if (isUserExist == true) {
			for (String mailId : adminMailId) {
				user.setEmail(mailId);
				jaypeeAdminSendAccountCreatedMessage(user, instName ,institutionId);
			}
		}
		return SUCCESS;
	}

	
	@Action(value = "userActivation",results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/activation.ftl")})
	public String userActivation() throws Exception {
		HttpServletRequest request = getRequest();

		String email = request.getParameter("emialId");
		String instId = request.getParameter("instId");
	
     	try {
     		String institutionId = browseService.getInstituteIdByInstCode(instId);
			user = userAccountService.loadUserByUsername(email);
			if (user.getActive().equalsIgnoreCase("N")) {
				user = userAccountService.updateJaypeeUserActivationStatus(user);
				String instName = browseService.getInstitutenameByInstCode(instId);
				List<String> adminMailId = browseService.getInstituteAdminMailId(instId);
				for (String mailId : adminMailId) {
					user.setEmail(mailId);
					jaypeeAdminSendAccountCreatedMessage(user, instName, institutionId);
				}
			}
			request.getSession().setAttribute("autoRegistration", "true");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return SUCCESS;
	}

	public String intercept(HttpServletRequest request, SessionTrackingObject sto) throws Exception {
		if (sto != null) {
			if (sto.getUser() != null && sto.getUser().getUserId() != 0) {
				userId = sto.getUser().getUserId();
				userType = Constants.SUBSCRIPTION_TYPE_INDIVIDUAL;
			} else if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null) {
				userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				userType = Constants.INSTITUTION_FOLDER;
				instituteCode= sto.getInstitutes().get(0).getInstituteCode();
			} else {
				userId = (long) 0;
				userType = Constants.ANONYMOUS;
			}
			String userAgent = request.getHeader("User-Agent");
			HttpSession session = request.getSession();
			String sessionId = session.getId();
			long publisherId = browseService.getPublisherIdByCode(publisherCode);
			if (request.getHeader("X-FORWARDED-FOR") != null) {
				ipAddress = request.getHeader("X-FORWARDED-FOR");

				String[] ips = ipAddress.split(",");
				if (ips.length > 1) {
					ipAddress = ips[ips.length - 2].trim();
				} else if (ips.length == 1) {
					ipAddress = ips[0].trim();
				}
			}

			if (StringUtils.isBlank(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = request.getRemoteAddr();
			}
			ExecutorService executorService = Executors.newFixedThreadPool(1);
			Runnable runnable = () -> {
				UserAccessAnalytics userAccessAnalytics = new UserAccessAnalytics();
				userAccessAnalytics.setPublisherId(publisherId);
				userAccessAnalytics.setUserId(userId);
				userAccessAnalytics.setUserType(userType);
				userAccessAnalytics.setSessionId(sessionId);
				userAccessAnalytics.setRemoteIp(ipAddress);
				userAccessAnalytics.setRemoteIpInet(" ");
				userAccessAnalytics.setUserAgent(userAgent);
				userAccessAnalytics.setLoginTime(LocalDateTime.now());
				userAccessAnalytics.setLoginFlag(Constants.DISPLAY_STATUS_ACTIVE);
				userAccessAnalytics.setLoginStatus("1");
				userAccessAnalytics.setCreatedDate(LocalDateTime.now());
				userAccessAnalytics.setInstituteCode(instituteCode);
				userAccessAnalyticsService.insertUserAccessAnalytics(userAccessAnalytics);
			};
			executorService.execute(runnable);

			executorService.shutdown();
		}
		return "";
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
			model.put("username", user.getEmail());
			model.put("confirmPassword", user.getConfirmPassword());
			model.put("message", getText("signup.email.message"));
			model.put("applicationURL", endocrineHomeUrl);
			getMailEngine().sendMessage(simpleMailMessage, "accountCreated.ftl", model);
		} catch (Exception e) {
			getLogger().error("Class: RegistrationAction   Method: sendAccountCreatedMessage() " + e);
		}

	}

	protected void sendAccountCreatedMessageforGuiderm() {
		getLogger().debug("In sendAccountCreatedMessageforGuiderm");

		int mailStatus;
		getLogger().debug("sendAccountCreatedMessageforGuiderm....Before send Message~~ From:~~~" + getAppFromEmail() + " To:~~~~" + user.getEmail());
		Properties properties = getMailProperties();
		String templateName = "accountCreatedforGuiderm.ftl";
		String subject = "Account Information";
		Map<String, Object> model = new HashMap<>();
		model.put("firstName", user.getFirstName());
		model.put("username", user.getEmail());
		model.put("confirmPassword", user.getConfirmPassword());
		model.put("message", "You have successfully registered for access. Your username and password information is given below-");
		model.put("applicationURL", guidermcrineHomeUrl);
		try {
			mailStatus=getMailEngine().sendAccountCreatedMessageGuiderm(properties, getAppFromEmail(), user.getEmail(), subject, templateName, model);
			if(mailStatus==1) {
				getLogger().debug("Email successfully  sent on your emailid "+user.getEmail());
			}else {
				getLogger().debug("Email successfully  not sent on youu emailid "+user.getEmail());
			}
		} catch (Exception e) {
			getLogger().error("Class: RegistrationAction   Method: sendAccountCreatedMessage() " + e);
		}		
	}

	protected void jaypeeSendAccountCreatedMessage(User user, String instName, String instId) {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug("sending e-mail to user [" + user.getEmail() + "]...");
		}

		try {
			String customerServiceTemplateName = "JaypeeAccountCreated .ftl";
			String activationLink =null;
			if(jaypeeHomeUrl.contains("home")) {
				 activationLink = jaypeeHomeUrl.substring(0,jaypeeHomeUrl.lastIndexOf("/")+1)+"userActivation?emialId="+ user.getEmail() + "&instId=" + instId+ "&customerType=" + user.getCustomerType();
				}else {
					activationLink =jaypeeHomeUrl+"/"+"userActivation?emialId="+ user.getEmail() + "&instId=" + instId+ "&customerType=" + user.getCustomerType();
				}
			SimpleMailMessage simpleMailMessage = getSimpleMailMessage();
			simpleMailMessage.setTo(user.getFirstName() + " " + user.getLastName() + "<" + user.getEmail() + ">");
			simpleMailMessage.setSubject(getText("signup.email.subject"));
			Map<String, Object> model = new HashMap<>();
			model.put("firstName", user.getFirstName());
			model.put("username", user.getUsername());
			model.put("confirmPassword", user.getConfirmPassword());
			model.put("message", getText("signup.email.message"));
			model.put("applicationURL", jaypeeHomeUrl);
			model.put("activationLink", activationLink);
			model.put("instName", instName);
			
		//	getMailEngine().sendMessage(simpleMailMessage, "accountCreated.ftl", model);
			Properties properties = getMailProperties();
			getMailEngine().sendEmail(properties, getAppFromEmail(), user.getEmail(), "JaypeeDigital Institute User Registration", customerServiceTemplateName, model);
		} catch (Exception e) {
			getLogger().error("Class: RegistrationAction   Method: sendAccountCreatedMessage() " + e);
		}

	}
	
	
	protected void jaypeeAdminSendAccountCreatedMessage(User user, String instName, String instId ) {
		if (getLogger().isDebugEnabled()) {
			getLogger().debug("sending e-mail to user [" + user.getEmail() + "]...");
		}

		try {
			String userApproval  = userApprovalUrl+instId+"/"+user.getUserId();
			String userRejection = userRejectionUrl+instId+"/"+user.getUserId();
			String customerServiceTemplateName = "JaypeeAdminAccountCreated .ftl";
			SimpleMailMessage simpleMailMessage = getSimpleMailMessage();
			simpleMailMessage.setTo(user.getFirstName() + " " + user.getLastName() + "<" + user.getEmail() + ">");
			simpleMailMessage.setSubject(getText("signup.email.subject"));
			Map<String, Object> model = new HashMap<>();
			model.put("firstName", user.getFirstName());
			model.put("username", user.getUsername());
			model.put("message", "Please Approve for login");
			model.put("userApprovalUrl", userApproval);
			model.put("userRejectionUrl", userRejection);
			model.put("applicationURL", jaypeeHomeUrl);
			model.put("instName", instName);
			
		//	getMailEngine().sendMessage(simpleMailMessage, "accountCreated.ftl", model);
			Properties properties = getMailProperties();
			getMailEngine().sendEmail(properties, getAppFromEmail(), user.getEmail(), "JaypeeDigital Institute User Registration", customerServiceTemplateName, model);
		} catch (Exception e) {
			getLogger().error("Class: RegistrationAction   Method: sendAccountCreatedMessage() " + e);
		}

	}

	@Override
	public void prepare() throws Exception {
		HttpServletRequest request = getRequest();
		String couponCode = request.getParameter("couponCode");
		if (couponCode != null && !(couponCode.isEmpty())) {
			request.setAttribute("couponCode", couponCode);
		}
		String customerType = request.getParameter("customerType");
		if(customerType.equals("ENTPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ENTPHARMA);
		}else if(customerType.equals("OBGYNPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.OBGYNPHARMA);
		}else if(customerType.equals("ORGANSPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORGANSPHARMA);
		}else if(customerType.equals("ORTHOPHARMA")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.ORTHOPHARMA);
		}else if(customerType.equals("IMEDICINE")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.IMEDICINE);
		}
		else if(customerType.equals("GUIDERM")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.GUIDERM);
		}
		else if(customerType.equals("JAYPEE")) {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.JAYPEE);
		}
		else {
			request.setAttribute(Constants.CUSTOMER_TYPE, CustomerType.SUNPHARMA);
		}
	}
}
