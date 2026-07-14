package com.mps.common.webapp.action;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.common.Constants;
import com.mps.common.dao.SearchException;
import com.mps.common.model.CountryDTO;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.IJournalSubscriptionService;
import com.opensymphony.xwork2.Preparable;

/**
 * Action for facilitating User Management feature.
 */

public class UserAction extends BaseAction implements Preparable {
	private static final long serialVersionUID = 6776558938712115191L;
	private List<User> users;
	private User user;
	private String id;

	@Autowired
	private IJournalSubscriptionService subscriptionService;

	/**
	 * Grab the entity from the database before populating with request
	 * parameters
	 */
	@Override
	public void prepare() {
		// prevent failures on new
		if (getRequest().getMethod().equalsIgnoreCase("post") && (!"".equals(getRequest().getParameter("user.username")))) {
			HttpServletRequest request = getRequest();
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			String customerType=sto.getUser().getCustomerType();
			String userName = request.getRemoteUser()+"*"+customerType;
			user = getUserManager().getUserByUsername(userName);
			user = getUserManager().getUserByUsername(userName);
		}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
	}

	/**
	 * Holder for users to display on list screen
	 *
	 * @return list of users
	 */
	public List<User> getUsers() {
		return users;
	}

	public void setId(String id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	@Override
	public void validate() {
		super.validate();
		List<CountryDTO> countryDetails = subscriptionService.setCountryDetail();
		getRequest().setAttribute("AllCountryDetails", countryDetails);

		getRequest().setAttribute("user", user);

	}

	/**
	 * Delete the user passed in.
	 *
	 * @return success
	 */
	public String delete() {
		getUserManager().removeUser(user.getUserId().toString());
		List<Object> args = new ArrayList<Object>();
		args.add(user.getFullName());
		saveMessage(getText("user.deleted", args));

		return SUCCESS;
	}

	/**
	 * Grab the user from the database based on the "id" passed in.
	 *
	 * @return success if user found
	 * @throws IOException
	 *             can happen when sending a "forbidden" from
	 *             response.sendError()
	 */
	@Action(value = "myAccount/editProfile", results = { @Result(name = "success", location = "ftl/userAccount/userProfile.ftl"), @Result(name = "error", location = "ftl/userAccount/myAccount.ftl") })
	//@SkipValidation
	public String edit() throws IOException {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		String customerType=sto.getUser().getCustomerType();
		boolean editProfile = request.getRequestURI().contains("editProfile");
		List<CountryDTO> countryDetails = subscriptionService.setCountryDetail();
		request.setAttribute("AllCountryDetails", countryDetails);
		// if URL is "editProfile" - make sure it's the current user
		if (editProfile && ((request.getParameter("userId") != null) || (request.getParameter("from") != null))) {
			ServletActionContext.getResponse().sendError(HttpServletResponse.SC_FORBIDDEN);
			getLogger().warn("User '" + request.getRemoteUser() + "' is trying to edit user '" + request.getParameter("userId") + "'");
			return null;
		}

		// if a user's id is passed in
		if (id != null) {
			// lookup the user using that id
			user = getUserManager().getUser(id);
		} else if (editProfile) {
			String userName = request.getRemoteUser()+"*"+customerType;
			user = getUserManager().getUserByUsername(userName);
			request.setAttribute("user", user);
		} else {
			user = new User();
			user.addRole(new Role(Constants.READER_ROLE));
		}

		if (user.getUsername() != null) {
			user.setConfirmPassword(user.getPassword());

			// if user logged in with remember me, display a warning that they
			// can't change passwords
			getLogger().debug("checking for remember me login...");

			AuthenticationTrustResolver resolver = new AuthenticationTrustResolverImpl();
			SecurityContext ctx = SecurityContextHolder.getContext();

			if (ctx != null) {
				Authentication auth = ctx.getAuthentication();

				if (resolver.isRememberMe(auth)) {
					getSession().setAttribute("cookieLogin", "true");
					saveMessage(getText("userProfile.cookieLogin"));
				}
			}
		}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	/**
	 * Default: just returns "success"
	 *
	 * @return "success"
	 */
	@Override
	public String execute() {
		return SUCCESS;
	}

	/**
	 * Sends users to "home" when !from.equals("list"). Sends everyone else to
	 * "cancel"
	 *
	 * @return "home" or "cancel"
	 */
	@Override
	public String cancel() {
		if (!"list".equals(getFrom())) {
			return "home";
		}
		return "cancel";
	}

	/**
	 * Save user
	 *
	 * @return success if everything worked, otherwise input
	 * @throws Exception
	 *             when setting "access denied" fails on response
	 */
	@Action(value = "myAccount/saveUser", results = { @Result(name = "success", location = "ftl/userAccount/userProfile.ftl"), @Result(name = "input", location = "ftl/userAccount/userProfile.ftl"), @Result(name = "cancel", location = "ftl/userAccount/myAccount.ftl") })
	//	@SkipValidation
	public String save() {

		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		String customerType=sto.getUser().getCustomerType();
		// only attempt to change roles if user is admin
		// for other users, prepare() method will handle populating
		if (getRequest().isUserInRole(Constants.READER_ROLE)) {
			user.getRoles().clear(); // APF-788: Removing roles from user
			// doesn't work
			String[] userRoles = getRequest().getParameterValues("userRoles");

			for (int i = 0; userRoles != null && i < userRoles.length; i++) {
				// String roleName = userRoles[i];
				String roleCode = userRoles[i];
				try {
					user.addRole(getRoleManager().getRoleCode(roleCode));
					// user.addRole(roleManager.getRole(roleName));
				} catch (DataIntegrityViolationException e) {
					return showUserExistsException();
				}
			}
		}

		if (getUserManager().editProfile(user) == true) {
			saveMessage(getText("user.saved"));
			getRequest().setAttribute("successMsg", getText("user.saved"));
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return SUCCESS;
		} else {
			getRequest().setAttribute("user", user);
			List<CountryDTO> countryDetails = subscriptionService.setCountryDetail();
			getRequest().setAttribute("AllCountryDetails", countryDetails);
			List<Object> args = new ArrayList<Object>();
			args.add(user.getEmail());
			addActionError(getText("errors.existing.email", args));
			/*savePropertiesInSession(getRequest());
			fetchCommonData(getRequest());*/
			return INPUT;
		}
	}

	private String showUserExistsException() {
		List<Object> args = new ArrayList<Object>();
		args.add(user.getUsername());
		args.add(user.getEmail());
		addActionError(getText("errors.existing.user", args));

		// reset the version # to what was passed in
		// redisplay the unencrypted passwords
		return INPUT;
	}

	/**
	 * Fetch all users from database and put into local "users" variable for
	 * retrieval in the UI.
	 *
	 * @return "success" if no exceptions thrown
	 */
	public String list() {
		try {
			users = getUserManager().getUsers();
		} catch (SearchException se) {
			addActionError(se.getMessage());
			users = getUserManager().getUsers();
		}
		return SUCCESS;
	}

}
