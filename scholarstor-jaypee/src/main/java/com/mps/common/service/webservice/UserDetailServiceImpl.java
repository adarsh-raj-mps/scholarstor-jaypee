package com.mps.common.service.webservice;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.AuthenticationUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;

import com.mps.book.util.AESCryptUtils;
import com.mps.common.dao.UserDao;
import com.mps.common.model.User;

public class UserDetailServiceImpl implements AuthenticationUserDetailsService<Authentication> {

	private static final Logger log = LogManager.getLogger(UserDetailServiceImpl.class);

	@Autowired
	private UserDao userDao;

	@Override
	public UserDetails loadUserDetails(Authentication token) {
		log.info("in loadUserDetails token : " + token);
		User user = new User();
		AESCryptUtils aesCryptUtils = new AESCryptUtils();
		try {
			aesCryptUtils = new AESCryptUtils();
		} catch (Exception e1) {

			log.error(e1.getMessage());
		}
		String principalToken = token.getPrincipal().toString();
		String sessionToken = token.getCredentials().toString();
		log.info("CiplaUser :  before decryption username is " + principalToken);

		log.info("CiplaUser  :  before decryption session id  is " + sessionToken);
		try {
			String email = aesCryptUtils.decrypt(principalToken);
			String sessionId = aesCryptUtils.decrypt(sessionToken);

			log.info(" CiplaUser :  AFter decryption email is " + email);

			log.info(" CiplaUser :  AFter decryption session id  is " + sessionId);

			if (!StringUtils.isEmpty(principalToken)) {

				user = (User) userDao.loadCiplaUserByUsername(email);

				log.info("In UserdetailserviceImpl :  gettin userinformation");
				if (user != null) {
					log.info("The User detail is " + user.getUsername());
				}

				user.setToken(sessionId);
				/*Set<Role> userole = new HashSet<>();
				
				Role role1 = new Role();
				
				role1.setRoleName(Constants.READER_ROLE);
				
				userole.add(role1);
				List<Role> roles = userDao.getRolesByUserName(user.getEmail());
				if (!CollectionUtils.isEmpty(roles)) {
				
					for (Role role : roles) {
						role.setRoleName(role.getRoleCode());
						userole.add(role);
					}
				}
				user.setRoles(userole);
				user.setEnabled(true);
				user.setAccountExpired(false);
				user.setAccountLocked(false);
				user.setCredentialsExpired(false);*/
			}
		} catch (Exception e) {

			log.error(e.getMessage());
		}

		/*if (!Constants.NO_SESSION_COOKIE.equals(token.getPrincipal())) {
			String principalToken = token.getPrincipal().toString();
			log.info("UserDetailServiceImpl - loadUserDetails principalToken : " + principalToken);
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(ssoLoginTokenUrl, principalToken);
			String jsonResultString;
			try {
				log.info("UserDetailServiceImpl - loadUserDetails before api call");
				jsonResultString = httpGatewayImpl.callPOSTService(requestInfo);
				log.info("UserDetailServiceImpl - loadUserDetails after api call jsonResultString : " + jsonResultString);
		
				if (StringUtils.isNotBlank(jsonResultString) && (!(jsonResultString.contains("session") || jsonResultString.contains("UnSuccessful")))) {
					JSONArray jsonArray = new JSONArray(jsonResultString);
					log.debug("in loadUserDetails jsonArray length : " + jsonArray.length());
					if (jsonArray.length() > 0) {
						user = new User();
						JSONObject jsonObject = jsonArray.getJSONObject(0);
		
						user.setMigratedId(jsonObject.getString("uid"));
						user.setUsername(jsonObject.getString("mail"));
						user.setFirstName(jsonObject.getString("field_name_first_value"));
						user.setEmail(jsonObject.getString("mail"));
						log.debug("Email : " + jsonObject.getString("mail"));
						user.setLastName(jsonObject.getString("field_name_last_value"));*/

		return user;
	}

}
