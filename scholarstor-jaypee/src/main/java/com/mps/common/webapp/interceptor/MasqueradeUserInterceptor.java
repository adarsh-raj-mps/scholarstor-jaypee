package com.mps.common.webapp.interceptor;

import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mps.common.Constants;
import com.mps.common.dao.UserDao;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.IBrowseService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class MasqueradeUserInterceptor implements Interceptor {

	private static final long serialVersionUID = -5920297228921737334L;
	private User user;
	@Autowired
	private UserDao userDao;

	@Autowired
	private IBrowseService iBrowseService;
	@Value("${environment.type}")
	private String environmentType;
	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {

		HttpServletRequest request = ServletActionContext.getRequest();
		HttpServletResponse response = ServletActionContext.getResponse();

		user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		User dbuser = user;
		if (user.getUsername() != null) {
			if (!Constants.ENVIRONMENT_TYPE_DEV.equals(environmentType) && environmentTypeStaging.equals("no")) {
				dbuser = userDao.getUserByEmailId(user.getUsername());
			} else {
				dbuser = (User) userDao.loadUserByUsername(user.getUsername());
			}
			user = dbuser;
		}

		Set<Role> roles = user.getRoles();

		boolean customeSupport = false;
		for (Role role : roles) {
			if (role.getRoleName() != null && role.getRoleName().equalsIgnoreCase(Constants.CS_ROLE)) {
				customeSupport = true;
			}
		}

		if (!customeSupport) {
			user.setUserType(Constants.MASQUERADE_USER);
		}
		SessionTrackingObject sto = new SessionTrackingObject();
		if (user != null) {
			sto.setUser(user);

			sto = iBrowseService.setCartItems(request, response, sto);
			ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);

		}

		return invocation.invoke();
	}

	@Override
	public void destroy() {

	}

	@Override
	public void init() {

	}

}
