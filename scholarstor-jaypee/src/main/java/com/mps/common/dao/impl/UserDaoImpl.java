package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.book.mapper.BookSettingsMapper;
import com.mps.book.model.Book;
import com.mps.common.Constants;
import com.mps.common.dao.UserDao;
import com.mps.common.enums.CustomerType;
import com.mps.common.exceptions.UserEmailExistsException;
import com.mps.common.exceptions.UserSaveException;
import com.mps.common.model.Address;
import com.mps.common.model.Contributor;
import com.mps.common.model.Institute;
import com.mps.common.model.ReferrerDetails;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;

import freemarker.core.CustomAttribute;

@Repository("userDao")
public class UserDaoImpl extends GenericDaoImpl<User, Long> implements UserDao, RowMapper<User>, UserDetailsService {

	private static final Logger log = LogManager.getLogger(UserDaoImpl.class);

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	public UserDaoImpl() {
		super(User.class);
	}

	@Override
	public String getTableName() {
		return "user";
	}

	@Override
	public String getPrimaryKey() {
		return "user_id";
	}

	@Override
	public String getFields() {
		return "created_by, username,customer_type, password, first_name, last_name, gender, email, url, phone, mailing_address, city, postal_code, country_id, date_last_email, date_registered, date_validated, date_last_login, account_enabled, account_expired, account_locked, credentials_expired, password_hint, created_date, updated_by, updated_date";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		log.info("In Userdaoimpl:loadUserByUsername the  name  of User is  " + username);
		String[] usernameAndDomain = StringUtils.split(username, '*');

		if (usernameAndDomain == null || usernameAndDomain.length != 2) {
			throw new UsernameNotFoundException("user '" + username + "' not found...");
		}
		username = usernameAndDomain[0];
		String customerType = usernameAndDomain[1];
		StringBuilder query = new StringBuilder("SELECT tbluser.*, refcount.country_id, refcount.country_name FROM user tbluser, ref_country refcount "
				+ "WHERE (tbluser.username = ? or tbluser.email=?) AND tbluser.social_user='N' AND tbluser.country_id=refcount.country_id AND tbluser.account_enabled = '" + Constants.DISPLAY_STATUS_ACTIVE + "' and customer_type=?");
		List<User> users = getJDBC().query(query.toString(), new Object[] { username, username, customerType }, this);
		if (users == null || users.isEmpty()) {
			throw new UsernameNotFoundException("user '" + username + "' not found...");
		} else {
			User user = users.get(0);
			List<Role> roles = getRolesByUserName(user.getEmail());
			boolean readeRoleFound = false;

			if (!CollectionUtils.isEmpty(roles)) {
				for (Role role : roles) {
					log.info("Role code : " + role.getRoleCode());
					if (Constants.READER_ROLE.equals(role.getRoleCode()) || Constants.ROLE_INSR.equals(role.getRoleCode())) {
						readeRoleFound = true;
					}
					if (role.getRoleCode().equalsIgnoreCase(Constants.IA_ROLE) || role.getRoleCode().equalsIgnoreCase(Constants.IR_ROLE)) {
						throw new UsernameNotFoundException("Access denied for user '" + username + "' ...");
					}
					role.setRoleName(role.getRoleCode());
					role.setRoleCode(role.getRoleCode());
					user.getRoles().add(role);
				}
			}

			if (!readeRoleFound) {
				Role readerRole = new Role();
				readerRole.setRoleName(Constants.READER_ROLE);
				readerRole.setRoleCode(Constants.READER_ROLE);
				user.getRoles().add(readerRole);
			}

			user.setDateLastLogin(LocalDateTime.now());
			return user;
		}
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserForMasqueradeUser(String username) throws UsernameNotFoundException {
		boolean customer_support = false;
		boolean reader = false;
		StringBuilder query = new StringBuilder("SELECT tbluser.*, refcount.country_id, refcount.country_name FROM user tbluser, ref_country refcount "
				+ "WHERE tbluser.username = ? and tbluser.email=? AND tbluser.social_user='N' AND tbluser.country_id=refcount.country_id AND tbluser.account_enabled = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<User> users = getJDBC().query(query.toString(), new Object[] { username, username }, this);
		if (users == null || users.isEmpty()) {
			throw new UsernameNotFoundException("user '" + username + "' not found...");
		} else {
			User user = users.get(0);
			Role role1 = new Role();
			/*
			 * role1.setRoleName(Constants.READER_ROLE); role1.setRoleCode("Reader");
			 */
			List<Role> roles = getRolesByUserName(user.getEmail());
			if (!CollectionUtils.isEmpty(roles)) {
				for (Role role : roles) {

					if (role.getRoleCode().equals(Constants.READER_ROLE)) {

						role.setRoleName(role.getRoleCode());
						role.setRoleCode(role.getRoleCode());
						user.getRoles().add(role);
						reader = true;
					}
					if (role.getRoleCode().equals(Constants.CS_ROLE)) {
						customer_support = true;
					}
				}
			}
			if (!reader || customer_support) {
				throw new UsernameNotFoundException("user '" + username + "' is not a valid User .");
			} else {
				user.getRoles().add(role1);
				user.setDateLastLogin(LocalDateTime.now());
			}
			return users.get(0);
		}
	}

	@Override
	public User forgotPasswordAction(User user, String username, String password) throws DataAccessException {
		getJDBC().update("update user set password = ? where username=?", user.getNewPassword(), username);
		return user;
	}

	@Override
	public boolean changePasswordAction(User user, long id1, String username) throws DataAccessException {
		String encodedPassword = getJDBC().queryForObject("select password from user where username = ?", String.class, username);
		if (passwordEncoder.matches(user.getCurrentPassword(), encodedPassword)) {
			getJDBC().update("update user set password = ? where username=?", user.getEncryptedPassword(), username);
			return true;
		}

		return false;
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> getUsers() {
		return getAll();
	}

	@Override
	@Transactional
	public User saveUser(User user) throws UserSaveException, UserEmailExistsException {
		int accountEnabled = 0;
		int credentialsExpired = 0;
		boolean expired = user.isCredentialsExpired();
		boolean enabled = user.isEnabled();
		if (enabled) {
			accountEnabled = 1;
		} else {
			accountEnabled = 0;
		}
		if (expired) {
			credentialsExpired = 1;
		} else {
			credentialsExpired = 0;
		}

		boolean userEmailExists = false;
		Integer count = getJDBC().queryForObject("SELECT count(user_id) FROM user where (username = ? or email = ?) and account_enabled=?", new String[] { user.getUsername(), user.getEmail(), Integer.toString(Constants.LOOP_INT_1) }, Integer.class);
		log.debug("Count : " + count);
		log.debug("Count Int Value: " + count.intValue());

		if (count.intValue() > 0) {
			userEmailExists = true;
		}

		if (userEmailExists && user.getCustomerType() != null && user.getCustomerType().equalsIgnoreCase(CustomerType.JAYPEE.toString())) {
			throw new UserEmailExistsException("User/Email already exists");
		} else {
			StringBuilder insertQuery = new StringBuilder();
			int x = 0;

			//catch exception for duplicate username entry
			try {
			String customerType = CustomerType.JAYPEE.toString();
			insertQuery.append("INSERT INTO user").append("(created_by, username, password, first_name, last_name, gender, email, url, phone, mailing_address, city, postal_code, country_id, date_last_email, date_registered, date_validated, date_last_login, account_enabled, account_expired, account_locked, credentials_expired, password_hint, updated_by, state,migrated_id, customer_type)").append("values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			Object[] arguments = new Object[] { user.getCreatedBy(), user.getUsername(), user.getEncryptedPassword(), user.getFirstName(), user.getLastName(), user.getGender(), user.getEmail(), user.getWebsite(), user.getPhoneNumber(), user.getAddress().getAddress(), user.getAddress().getCity(),
					user.getAddress().getPostalCode(), user.getAddress().getCountry(), user.getDateLastEmail(), user.getDateRegistered(), user.getDateValidated(), user.getDateLastLogin(), accountEnabled, user.isAccountExpired(),
					user.isAccountLocked(), credentialsExpired, user.getPasswordHint(), user.getUpdatedBy(), user.getAddress().getLocales(), user.getMigratedId(), customerType };

			
				 x = getJDBC().update(insertQuery.toString(), arguments);
			}catch(Exception key) {
				throw new UserEmailExistsException("Username already exists");
			}

			long userId = getJDBC().queryForObject("SELECT user_id FROM user WHERE username = ?", new String[] { user.getUsername() }, Long.class);
		

			Set<Role> roles = user.getRoles();

			long roleId = 0;
			for (Role role : roles) {
				if (!StringUtils.isBlank(role.getRoleCode())) {
					roleId = getJDBC().queryForObject("SELECT role_id FROM  role WHERE role_code = ? AND display_status = ?", new String[] { role.getRoleCode(), Constants.DISPLAY_STATUS_ACTIVE }, Long.class);
					log.debug("roleId : " + roleId);

					Object[] values = new Object[] { userId, roleId, role.getPubId() };
					int k = getJDBC().update("INSERT INTO map_user_role(user_id, role_id, publisher_id) VALUES(?,?,?)", values);
					log.debug("k : " + k);
				}
			}
			if (x > 0) {
				user.setUserId(userId);
				user.setCustomerType(CustomerType.JAYPEE.toString());
			}

			return user;
		}
	}

	@Override
	public boolean editProfile(User user) throws DataAccessException {
		try {
		StringBuilder updateQuery = new StringBuilder();
		Address add = user.getAddress();
		boolean emailExists = false;
		Integer count = getJDBC().queryForObject("SELECT count(user_id) FROM user where username <> ? and email = ? and customer_type=?", new String[] { user.getUsername(), user.getEmail(), user.getCustomerType() }, Integer.class);
		if (count.intValue() > 0) {
			emailExists = true;
		}
		if (!emailExists) {
			updateQuery.append("update user ").append("set username=?, password_hint=?, first_name=?, last_name=?, email=?, phone=?, url=?, " + "mailing_address=?, city=?, postal_code=?, country_id=?, updated_by=?, state=? , customer_type=?  where user_id=?");

			Object[] arguments = new Object[] { user.getUsername(), user.getPasswordHint(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhoneNumber(), user.getWebsite(), add.getAddress(), add.getCity(), add.getPostalCode(), user.getAddress().getCountry(), user.getUpdatedBy(),
					add.getLocales(),user.getCustomerType(), user.getUserId() };
			getJDBC().update(updateQuery.toString(), arguments);
			return true;
		} else {
			return false;
		}}catch(Exception e)
		{
			return true;
		}

	}

	@Override
	public boolean ciplaEditProfile(User user) throws DataAccessException {
		StringBuilder updateQuery = new StringBuilder();

		boolean emailExists = false;
		Integer count = getJDBC().queryForObject("SELECT count(user_id) FROM user where username <> ? and email = ?", new String[] { user.getUsername(), user.getEmail() }, Integer.class);
		if (count.intValue() > 0) {
			emailExists = true;
		}
		if (!emailExists) {
			updateQuery.append("update user ").append("set username=?,  first_name=?, last_name=?, email=?, phone=?,  updated_by=? where user_id=?");

			Object[] arguments = new Object[] { user.getUsername(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhoneNumber(), user.getUpdatedBy(), user.getUserId() };
			getJDBC().update(updateQuery.toString(), arguments);
			return true;
		} else {
			return false;
		}

	}

	@Override
	public String getUserPassword(Long userId) throws DataAccessException {
		return getJDBC().queryForObject("select password from user where user_id=?", String.class, userId);
	}

	@Override
	public User mapRow(ResultSet rs, int rowNum) throws SQLException {
		User user = new User();
		Address add = new Address();
		user.setUserId(rs.getLong("user_id"));
		user.setCreatedBy(rs.getInt("created_by"));
		user.setUsername(rs.getString("username"));
		user.setPassword(rs.getString("password"));
		user.setFirstName(rs.getString("first_name"));
		user.setLastName(rs.getString("last_name"));
		user.setGender(rs.getString("gender"));
		user.setEmail(rs.getString("email"));
		user.setWebsite(rs.getString("url"));
		user.setPhoneNumber(rs.getString("phone"));
		user.setCustomerType(rs.getString("customer_type"));
		user.setApproved(rs.getString("approved"));
		user.setActive(rs.getString("active"));
		//user.setEndGraceDate(rs.getObject("end_grace_date", LocalDate.class));
		if ((!StringUtils.isBlank(rs.getString("is_cipla")) && rs.getString("is_cipla").equals(Constants.IS_CIPLA))) {
			user.setSpeciality(rs.getString("speciality_name"));
		}
		add.setAddress(rs.getString("mailing_address"));
		add.setCity(rs.getString("city"));
		if (rs.getString("customer_type").equals(CustomerType.JAYPEE.toString()) &&  
			 (rs.getString("country_name") !=null && !StringUtils.isEmpty(rs.getString("country_name")))){
			add.setCountry(rs.getString("country_name"));	
		}else {
		add.setCountry(rs.getString("country_id"));
		}
		add.setPostalCode(rs.getString("postal_code"));
		add.setLocales(rs.getString("state"));
		user.setAddress(add);

		if (rs.getObject("date_last_email") == null) {
			user.setDateLastEmail(LocalDateTime.now());
		} else {
			user.setDateLastEmail(rs.getObject("date_last_email", LocalDateTime.class));
		}
		if (rs.getObject("date_registered") == null) {
			user.setDateRegistered(LocalDateTime.now());
		} else {
			user.setDateRegistered(rs.getObject("date_registered", LocalDateTime.class));
		}
		if (rs.getObject("date_validated") == null) {
			user.setDateValidated(LocalDateTime.now());
		} else {
			user.setDateValidated(rs.getObject("date_validated", LocalDateTime.class));
		}
		if (rs.getObject("date_last_login") == null) {
			user.setDateLastLogin(LocalDateTime.now());
		} else {
			user.setDateLastLogin(rs.getObject("date_last_login", LocalDateTime.class));
		}
		user.setIsCiplaUser(rs.getString("is_cipla"));
		user.setEnabled(rs.getBoolean("account_enabled"));
		user.setPasswordHint(rs.getString("password_hint"));
		user.setAccountExpired(rs.getBoolean("account_expired"));
		user.setAccountLocked(rs.getBoolean("account_locked"));
		user.setCredentialsExpired(rs.getBoolean("credentials_expired"));
		user.setCreatedBy(rs.getInt("created_by"));
		user.setUpdatedBy(rs.getInt("updated_by"));
		return user;
	}

	@Override
	public String getUsernameByUserId(long userId) throws DataAccessException {
		return getJDBC().queryForObject("select username from user where user_id = ?", String.class, userId);
	}
	
	@Override
	public String isUserNameExist(String Username) throws DataAccessException {
		return getJDBC().queryForObject("select username from user where Username = ?", String.class, Username);
	}

	@Override
	public User getUserByEmailId(String emailId) {
		String sql = "Select user_id, username,first_name,last_name,migrated_id,account_enabled, account_expired, account_locked, credentials_expired from user where username=?  ";
		List<User> userList = getJDBC().query(sql, new Object[] { emailId }, new RowMapper<User>()

		{
			@Override
			public User mapRow(ResultSet rs, int rownumber) throws SQLException {
				User user = new User();
				user.setUserId(rs.getLong("user_id"));
				user.setUsername(rs.getString("username"));
				user.setFirstName(rs.getString("first_name"));
				user.setLastName(rs.getString("last_name"));
				user.setMigratedId(rs.getString("migrated_id"));

				user.setEnabled(true);
				user.setAccountExpired(false);
				user.setAccountLocked(false);
				user.setCredentialsExpired(false);
				Set<Role> roleh = new HashSet<>();
				Role role1 = new Role();

				role1.setRoleName(Constants.READER_ROLE);
				role1.setRoleCode("ROLE_READER");
				roleh.add(role1);
				List<Role> roles = getRolesByUserName(emailId);
				if (!CollectionUtils.isEmpty(roles)) {
					roleh.addAll(roles);

					for (Role role : roleh) {
						role.setRoleName(role.getRoleCode());
						role.setRoleCode(role.getRoleCode());
						user.getRoles().add(role);
					}
				}
				user.getRoles().add(role1);
				return user;

			}
		});

		if (!CollectionUtils.isEmpty(userList)) {
			return userList.get(0);
		}
		return null;

	}

	@Override
	public List<Role> getRolesByUserName(String email) {
		String sql = "SELECT role.role_id,role_name,role_code FROM role INNER JOIN map_user_role ON role.role_id=map_user_role.role_id INNER JOIN user ON user.user_id=map_user_role.user_id WHERE user.email=? ";
		List<Role> roleList = getJDBC().query(sql, new Object[] { email }, new RowMapper<Role>()

		{
			@Override
			public Role mapRow(ResultSet rs, int rownumber) throws SQLException {
				Role role = new Role();
				role.setRoleId(rs.getInt("role_id"));
				role.setRoleName(rs.getString("role_code"));
				role.setRoleCode(rs.getString("role_code"));

				return role;

			}
		});

		if (!CollectionUtils.isEmpty(roleList)) {
			return roleList;
		}
		return null;

	}

	@Override
	public String getUserMigratedId(Long userId) {
		return getJDBC().queryForObject("SELECT migrated_id FROM user WHERE user_id = ?", String.class, userId);
	}

	@Override
	public String getUserCoundryID(String publisherCode) throws DataAccessException {
		return getJDBC().queryForObject("SELECT country_id FROM publisher WHERE publisher_code=?", String.class, publisherCode);
	}

	@Override
	public void updateDateLastLogin(User user) {
		Object[] arguments = new Object[] { user.getDateLastLogin(), user.getUserId() };
		getJDBC().update("update user set date_last_login = ? where user_id=?", arguments);
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadCiplaUserByUsername(String username) throws UsernameNotFoundException {

		log.info("In Userdaoimpl:loadUserByUsername the  name  of User is  " + username);

		StringBuilder query = new StringBuilder("SELECT tbluser.*, refcount.country_id, refcount.country_name,speciality_name FROM user tbluser, ref_country refcount " + " " + ",speciality left join map_user_speciality on map_user_speciality.speciality_id=speciality.speciality_id "
				+ "where  tbluser.username = ? AND tbluser.social_user='N' AND tbluser.country_id=refcount.country_id AND tbluser.account_enabled = '1'and  is_cipla='Y'and tbluser.user_id=map_user_speciality.user_id");
		List<User> users = getJDBC().query(query.toString(), new Object[] { username }, this);
		if (users == null || users.isEmpty()) {
			throw new UsernameNotFoundException("user '" + username + "' not found...");
		} else {
			User user = users.get(0);

			List<Role> roles = getRolesByUserName(user.getEmail());
			boolean readeRoleFound = false;

			if (!CollectionUtils.isEmpty(roles)) {
				for (Role role : roles) {
					log.info("Role code : " + role.getRoleCode());
					if (Constants.READER_ROLE.equals(role.getRoleCode()) || Constants.ROLE_INSR.equals(role.getRoleCode())) {
						readeRoleFound = true;
					}
					if (role.getRoleCode().equalsIgnoreCase(Constants.IA_ROLE) || role.getRoleCode().equalsIgnoreCase(Constants.IR_ROLE)) {
						throw new UsernameNotFoundException("Access denied for user '" + username + "' ...");
					}
					role.setRoleName(role.getRoleCode());
					role.setRoleCode(role.getRoleCode());
					user.getRoles().add(role);
				}
			}

			if (!readeRoleFound) {
				Role readerRole = new Role();
				readerRole.setRoleName(Constants.READER_ROLE);
				readerRole.setRoleCode(Constants.READER_ROLE);
				user.getRoles().add(readerRole);
			}

			user.setDateLastLogin(LocalDateTime.now());
			return user;
		}
       }

	@Override
	public boolean verifyRedeemCode(String reedemedCode, String customerType) {

		try {
			String count = getJDBC().queryForObject("SELECT registration_coupon_id FROM registration_coupon WHERE  coupon_code=? AND  customer_type=? AND display_status='" + Constants.DISPLAY_STATUS_ACTIVE + "' AND used='" + Constants.NOT_USED
					+ "'", new Object[] { reedemedCode, customerType }, new SingleColumnRowMapper<String>(String.class));

			if (!StringUtils.isBlank(count)) {
				return true;
			} else {
				return false;
			}

		} catch (EmptyResultDataAccessException e) {
			return false;
		}

	}

	@Override
	public User updateFirstLoginStatus(User user) {
		getJDBC().update("UPDATE user set first_login_status= '" + Constants.FIRST_LOGIN_STATUS + "'  where user_id= ? ", user.getUserId());
		return user;
	}

	@Override
	public User updateUserType(User user) {
		getJDBC().update("UPDATE user set customer_type= '" + Constants.USER_TYPE + "'  where user_id= ? AND is_cipla='Y' ", user.getUserId());
		return user;
	}
	
	@Override
	public User updateJaypeeUserActivationStatus(User user) {
		getJDBC().update("UPDATE user set active= 'Y'  where user_id= ? ", user.getUserId());
		return user;
	}

	@Override
	public User updateCiplaFirstLogin(User user) {
		getJDBC().update("UPDATE user set first_login_status= '" + Constants.FIRST_LOGIN_STATUS + "'  where user_id= ? AND is_cipla='Y' ", user.getUserId());
		return user;
	}

	/* for sunpharma newly registered users */

	@Override
	@Transactional
	public User registerUser(User user, String customerType) throws UserSaveException, UserEmailExistsException {
		int accountEnabled = 0;
		int credentialsExpired = 0;
		boolean expired = user.isCredentialsExpired();
		boolean enabled = user.isEnabled();
		if (enabled) {
			accountEnabled = 1;
		} else {
			accountEnabled = 0;
		}
		if (expired) {
			credentialsExpired = 1;
		} else {
			credentialsExpired = 0;
		}

		boolean userEmailExists = false;
		Integer count = getJDBC().queryForObject("SELECT count(user_id) FROM user where (username = ? or email = ?) and account_enabled=?", new String[] { user.getUsername(), user.getEmail(), Integer.toString(Constants.LOOP_INT_1) }, Integer.class);
		log.debug("Count : " + count);
		log.debug("Count Int Value: " + count.intValue());

		if (count.intValue() > 0) {
			userEmailExists = true;
		}

		if (user.getFirstName() != null) {
			user.setFirstName(user.getFirstName().trim());
		}
		if (user.getLastName() != null) {
			user.setLastName(user.getLastName().trim());
		}
		if (user.getEmail() != null) {
			user.setEmail(user.getEmail().trim());
		}
		if (user.getPhoneNumber() != null) {
			user.setFirstName(user.getFirstName().trim());
		}

		/*if (userEmailExists && user.getCustomerType() != null && user.getCustomerType().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {*/
		if (userEmailExists && user.getCustomerType() != null && user.getCustomerType().equalsIgnoreCase(customerType)) {
		throw new UserEmailExistsException("Email already exists");
		} else {
			StringBuilder insertQuery = new StringBuilder();
			Object[] arguments =null;
			if(customerType.equalsIgnoreCase(CustomerType.JAYPEE.toString())) {
				insertQuery.append("INSERT INTO user").append("(created_by, username, password, first_name, last_name, gender, email, url, phone, mailing_address, city, postal_code, country_id, sc_code, headquarter, region, date_last_email, date_registered, date_validated, date_last_login, account_enabled, account_expired, account_locked, credentials_expired, password_hint, updated_by, state,migrated_id, customer_type,approved,active)").append("values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			
			//	String userName = user.getFirstName()+user.getEmail();
				
				 arguments = new Object[] { user.getCreatedBy(), user.getUsername(), user.getEncryptedPassword(), user.getFirstName(), user.getLastName(), user.getGender(), user.getEmail(), user.getWebsite(), user.getPhoneNumber(), user.getAddress().getAddress(), user.getAddress().getCity(),
						user.getAddress().getPostalCode(), user.getAddress().getCountry(), user.getScCode(), user.getHeadQuarter(), user.getRegion(), user.getDateLastEmail(), user.getDateRegistered(), user.getDateValidated(), user.getDateLastLogin(), accountEnabled, user.isAccountExpired(),
						user.isAccountLocked(), credentialsExpired, user.getPasswordHint(), user.getUpdatedBy(), user.getAddress().getLocales(), user.getMigratedId(), customerType,"N","N" };

			}
			else {
				insertQuery.append("INSERT INTO user").append("(created_by, username, password, first_name, last_name, gender, email, url, phone, mailing_address, city, postal_code, country_id, sc_code, headquarter, region, date_last_email, date_registered, date_validated, date_last_login, account_enabled, account_expired, account_locked, credentials_expired, password_hint, updated_by, state,migrated_id, customer_type, state_id,city_id,pin_code,qualification,mciRegno,glenmarkempId)").append("values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
				String userName = user.getFirstName()+user.getEmail();
				
					arguments = new Object[] { user.getCreatedBy(), userName, user.getEncryptedPassword(), user.getFirstName(), user.getLastName(), user.getGender(), user.getEmail(), user.getWebsite(), user.getPhoneNumber(), user.getAddress().getAddress(), user.getAddress().getCity(),
						user.getAddress().getPostalCode(), user.getAddress().getCountry(), user.getScCode(), user.getHeadQuarter(), user.getRegion(), user.getDateLastEmail(), user.getDateRegistered(), user.getDateValidated(), user.getDateLastLogin(), accountEnabled, user.isAccountExpired(),
						user.isAccountLocked(), credentialsExpired, user.getPasswordHint(), user.getUpdatedBy(), user.getState(), user.getMigratedId(), customerType, user.getStateId(), user.getCityId(), user.getPinCode(), user.getQualification(), user.getMciRegno(), user.getGlenMarkEmpID() };
			}
			//String customerType = CustomerType.SUNPHARMA.toString();
			


			int x = getJDBC().update(insertQuery.toString(), arguments);

			//long userId = getJDBC().queryForObject("SELECT user_id FROM user WHERE email = ? and customer_type = ? and account_enabled=?", new String[] { user.getEmail(), CustomerType.SUNPHARMA.toString(), Integer.toString(Constants.LOOP_INT_1) }, Long.class);
			
			long userId = getJDBC().queryForObject("SELECT user_id FROM user WHERE email = ? and customer_type = ? and account_enabled=?", new String[] { user.getEmail(), customerType, Integer.toString(Constants.LOOP_INT_1) }, Long.class);
			Integer maxUserId = getJDBC().queryForObject("SELECT MAX(user_id) FROM user ", Integer.class);
		
			//added if condition for JAYPEE-1760 (for Guiderm)
			if(customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString())) {
				String newUserName = user.getEmail();
				getJDBC().update("UPDATE user SET username = ? where user_id = ? ", new Object[] {newUserName, userId});
			}else if(!customerType.equalsIgnoreCase(CustomerType.JAYPEE.toString())) {
				String newUserName = user.getFirstName() + maxUserId;
				getJDBC().update("UPDATE user SET username = ? where user_id = ? ", new Object[] {newUserName, userId});	
			}
			Set<Role> roles = user.getRoles();

			long roleId = 0;
			for (Role role : roles) {
				if (!StringUtils.isBlank(role.getRoleCode())) {
					roleId = getJDBC().queryForObject("SELECT role_id FROM  role WHERE role_code = ? AND display_status = ?", new String[] { role.getRoleCode(), Constants.DISPLAY_STATUS_ACTIVE }, Long.class);
					log.debug("roleId : " + roleId);

					Object[] values = new Object[] { userId, roleId, role.getPubId() };
					int k = getJDBC().update("INSERT INTO map_user_role(user_id, role_id, publisher_id) VALUES(?,?,?)", values);
					log.debug("k : " + k);
				}
			}
			String getUserName = getJDBC().queryForObject("SELECT username FROM user WHERE user_id = ?", new String[] { Long.toString(userId) }, String.class);
			if (x > 0) {
				user.setUserId(userId);
				user.setUsername(getUserName);
				/*user.setCustomerType(CustomerType.SUNPHARMA.toString());*/
				user.setCustomerType(customerType);
			}

			return user;
		}
	}

	@Override
	public boolean redeemCodeStatus(String couponCode, User user) {
		try {
			int count = getJDBC().update("UPDATE registration_coupon SET used='Y', updated_by=? WHERE customer_type=? AND coupon_code=?", new Object[] { user.getUserId(), user.getCustomerType(), couponCode });
			if (count > 0) {
				return true;
			} else {
				return false;
			}
		} catch (EmptyResultDataAccessException e) {
			return false;
		}
	}

	@Override
	public boolean updateUserMapping(String instCode, User user) {
		try {
			StringBuilder insertQuery = new StringBuilder();
			insertQuery.append("INSERT INTO map_site_account_user ").append("(site_id, user_id)").append("values((select site_id from site_account where institute_code=?),(select user_id from user where username=?  and customer_type=?))");

			Object[] arguments = new Object[] { instCode, user.getUsername(), user.getCustomerType() };

			int count = getJDBC().update(insertQuery.toString(), arguments);
			if (count > 0) {
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			return false;
		}
	}

	@Override
	public User getUserDetailByEmail(String email, String cType) {
		String sql = "Select user_id,username,email,customer_type from user where (username=? or email= ?) and account_enabled=?";
		List<User> userList = getJDBC().query(sql, new Object[] { email, email, Constants.LOOP_INT_1 }, new RowMapper<User>()

		{
			@Override
			public User mapRow(ResultSet rs, int rownumber) throws SQLException {
				User user = new User();
				user.setUserId(rs.getLong("user_id"));
				user.setUsername(rs.getString("username"));
				user.setEmail(rs.getString("email"));
				user.setCustomerType(rs.getString("customer_type"));

				user.setEnabled(true);
				user.setAccountExpired(false);
				user.setAccountLocked(false);
				user.setCredentialsExpired(false);
				Set<Role> roleh = new HashSet<>();
				Role role1 = new Role();

				role1.setRoleName(Constants.READER_ROLE);
				role1.setRoleCode("ROLE_READER");
				roleh.add(role1);
				List<Role> roles = getRolesByUserName(email);
				if (!CollectionUtils.isEmpty(roles)) {
					roleh.addAll(roles);

					for (Role role : roleh) {
						role.setRoleName(role.getRoleCode());
						role.setRoleCode(role.getRoleCode());
						user.getRoles().add(role);
					}
				}
				user.getRoles().add(role1);
				return user;

			}
		});

		if (!CollectionUtils.isEmpty(userList)) {
		if(cType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
			List<User> sunpharmaUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.SUNPHARMA.toString())).collect(Collectors.toList());
			List<User> jaypeeUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.JAYPEE.toString())).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(sunpharmaUserList) && cType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())) {
				return sunpharmaUserList.get(0);
			} else if (!CollectionUtils.isEmpty(jaypeeUserList) && cType.equalsIgnoreCase(CustomerType.JAYPEE.toString())){
				return jaypeeUserList.get(0);
			}
		}else if(cType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())){
			List<User> entpharmaUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())).collect(Collectors.toList());
			List<User> jaypeeUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.JAYPEE.toString())).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(entpharmaUserList) && cType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) {
				return entpharmaUserList.get(0);
			} else if (!CollectionUtils.isEmpty(jaypeeUserList) && cType.equalsIgnoreCase(CustomerType.JAYPEE.toString())){
				return jaypeeUserList.get(0);
			}
		}else if(cType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())){
			List<User> obgynpharmaUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())).collect(Collectors.toList());
			List<User> jaypeeUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.JAYPEE.toString())).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(obgynpharmaUserList) && cType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())) {
				return obgynpharmaUserList.get(0);
			} else if (!CollectionUtils.isEmpty(jaypeeUserList) && cType.equalsIgnoreCase(CustomerType.JAYPEE.toString())){
				return jaypeeUserList.get(0);
			}
		}else if(cType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())){
			List<User> organspharmaUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())).collect(Collectors.toList());
			List<User> jaypeeUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.JAYPEE.toString())).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(organspharmaUserList) && cType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) {
				return organspharmaUserList.get(0);
			} else if (!CollectionUtils.isEmpty(jaypeeUserList) && cType.equalsIgnoreCase(CustomerType.JAYPEE.toString())){
				return jaypeeUserList.get(0);
			}
		}else if(cType.equalsIgnoreCase(CustomerType.GUIDERM.toString())){
			List<User> guidermUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.GUIDERM.toString())).collect(Collectors.toList());
			List<User> jaypeeUserList = userList.stream().filter(type -> type.getCustomerType().toString().equalsIgnoreCase(CustomerType.JAYPEE.toString())).collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(guidermUserList) && cType.equalsIgnoreCase(CustomerType.GUIDERM.toString())) {
				return guidermUserList.get(0);
			} else if (!CollectionUtils.isEmpty(jaypeeUserList) && cType.equalsIgnoreCase(CustomerType.JAYPEE.toString())){
				return jaypeeUserList.get(0);
			}
		}
		}
		return null;

	}
	@Override //Scholarstor-1363
	public String getInstitutenameByUserId(long userId) throws DataAccessException {
		return getJDBC().queryForObject("SELECT sa.institute_name FROM site_account AS sa LEFT JOIN map_site_account_user AS msau ON sa.site_id=msau.site_id WHERE user_id=?", String.class, userId);
	}
	

	@Override
	public String getInstitutenameByInstituteId(Long instituteId) {
		// TODO Auto-generated method stub
		return getJDBC().queryForObject("SELECT sa.institute_name FROM site_account AS sa LEFT JOIN map_site_account_user AS msau ON sa.site_id=msau.site_id WHERE sa.site_id=? GROUP BY sa.institute_name", String.class, instituteId);

	}
	// for Cipla Auto registration via unique code
	@Override
	public boolean verifyCiplaUser(User user) throws DataAccessException {
		boolean emailExists = false;
		int accountEnabled = 0;
		int credentialsExpired = 0;
		boolean expired = user.isCredentialsExpired();
		boolean enabled = user.isEnabled();
		if (enabled) {
			accountEnabled = 1;
		} else {
			accountEnabled = 0;
		}
		if (expired) {
			credentialsExpired = 1;
		} else {
			credentialsExpired = 0;
		}
		StringBuilder str= new StringBuilder() ;
				
		str.append(" SELECT count(tbluser.user_id) FROM user tbluser, ref_country refcount ,speciality ");
		str.append(" left join map_user_speciality on map_user_speciality.speciality_id=speciality.speciality_id ");
		str.append("  where  tbluser.username = ? AND tbluser.social_user='N' ");
		str.append("  AND tbluser.country_id=refcount.country_id AND tbluser.account_enabled = '1'and  is_cipla='Y' ");
		str.append("  and tbluser.user_id=map_user_speciality.user_id ");
		Integer count = getJDBC().queryForObject(str.toString(), new String[] { user.getUsername()}, Integer.class);

		if (count.intValue() > 0) {
			log.info("User Already Exist ********************>>>> " + user.getUsername());
			emailExists = true;
		}
		if (!emailExists) {
			log.info("User not insert new user Exist ********************>>>> " + user.getUsername());
			if (user.getFirstName() != null) {
				user.setFirstName(user.getFirstName().trim());
			}
			if (user.getLastName() != null) {
				user.setLastName(user.getLastName().trim());
			}
			if (user.getEmail() != null) {
				user.setEmail(user.getEmail().trim());
			}
			if (user.getPhoneNumber() != null) {
				user.setFirstName(user.getFirstName().trim());
			}
			StringBuilder insertQuery = new StringBuilder();
			insertQuery.append("INSERT INTO user").append("(created_by, username, password, first_name, last_name, gender, email, url, phone, mailing_address, city, postal_code, country_id, sc_code, headquarter, region, date_last_email, date_registered, date_validated, date_last_login, account_enabled, account_expired, account_locked, credentials_expired, password_hint, updated_by, state,migrated_id, customer_type,is_cipla)").append("values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

			String customerType = CustomerType.CIPLA.toString();
			
			Object[] arguments = new Object[] { user.getCreatedBy(),  user.getUsername(), user.getEncryptedPassword(), user.getFirstName(), user.getLastName(), user.getGender(), user.getEmail(), user.getWebsite(), user.getPhoneNumber(), user.getAddress().getAddress(), user.getAddress().getCity(),
					user.getAddress().getPostalCode(), user.getAddress().getCountry(), user.getScCode(), user.getHeadQuarter(), user.getRegion(), user.getDateLastEmail(), user.getDateRegistered(), user.getDateValidated(), user.getDateLastLogin(), accountEnabled, user.isAccountExpired(),
					user.isAccountLocked(), credentialsExpired, user.getPasswordHint(), user.getUpdatedBy(), user.getAddress().getLocales(), user.getMigratedId(), customerType,"Y" };

			int x = getJDBC().update(insertQuery.toString(), arguments);
			long userId = getJDBC().queryForObject("SELECT user_id FROM user WHERE email = ? and customer_type = ? and account_enabled=?", new String[] { user.getEmail(), CustomerType.CIPLA.toString(), Integer.toString(Constants.LOOP_INT_1) }, Long.class);
			if(userId >0 && x >0) {
				log.info("User inserted successfully and go to map user speciality insertion  ********************>>>> User Id ==>" +userId +"  ==> And Speciality Name ==> "+user.getSpeciality());
				long specialityId = getJDBC().queryForObject(" SELECT speciality_id FROM speciality WHERE speciality_name =? AND customer_type=?", new String[] { user.getSpeciality(), CustomerType.CIPLA.toString() }, Long.class);
				insertQuery= new StringBuilder();
				insertQuery.append("INSERT INTO map_user_speciality	").append("(user_id,speciality_id,publisher_id )").append("values( ?, ?,? )");
				Object[] argument = new Object[] {userId,specialityId,1L};
				int y = getJDBC().update(insertQuery.toString(), argument);
				if(y >0) {
					log.info("Map User Insertion  successfully with  ********************>>>> User Id ==>" +userId +"  ==> And Speciality Id ==> "+specialityId);
					return true;
				}else {
					return false;
				}
			}else {
				return false;
			}
		} else {
			log.info("User Already Exist in db ******************************** ");
			return true;
		}

	}
	/*
	 * (non-Javadoc)
	 * @Password starting for every month of start
	 */
	@Override
	public String getPasswordCode(String month, String year,String customerType){

		try {
			StringBuilder sb = new StringBuilder(" SELECT password FROM specialty_pwd where year=? AND month= ? AND customer_type=? ");
			
			Object[] arguments = new Object[] { year, month,customerType};

			
			List<String> password = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), arguments);

			if (password != null && !password.isEmpty()) {
				return password.get(0);
			}
			return "NA";
			} catch (EmptyResultDataAccessException e) {
			return "NA";
		}

	}
	@Override
	public String getCountryIdByName(String countryName){

		try {
			StringBuilder sb = new StringBuilder(" SELECT country_id from ref_country where country_name = ? ");
			
			Object[] arguments = new Object[] { countryName};

			
			List<String> countryId = getJDBC().query(sb.toString(), new SingleColumnRowMapper<String>(String.class), arguments);

			if (countryId != null && !countryId.isEmpty()) {
				return countryId.get(0);
			}
			return "NA";
			} catch (EmptyResultDataAccessException e) {
			return "NA";
		}

	}
	

	@Override
	public User loadUserByEmail(String emailId) {

		StringBuilder query = new StringBuilder(
				"SELECT tbluser.*, refcount.country_id, refcount.country_name FROM user tbluser, ref_country refcount "
						+ "WHERE tbluser.email=? AND tbluser.social_user='N' AND tbluser.country_id=refcount.country_id AND tbluser.account_enabled = '"
						+ Constants.DISPLAY_STATUS_ACTIVE + "'");
		List<User> users = getJDBC().query(query.toString(), new Object[] { emailId }, this);
		if (users != null && !users.isEmpty()) {
			return users.get(0);
		}
		return null;
	}

	@Override
	public boolean mapUserSiteAccount(String instCode, String userId) {
		try {
			StringBuilder insertQuery = new StringBuilder();
			String approved = "N";
			insertQuery.append("INSERT INTO map_site_account_user ").append("(site_id, user_id)").append("values((select site_id from site_account where institute_code=? ) , ?)");
			
			Object[] arguments = new Object[] { instCode, userId };
			int count = getJDBC().update(insertQuery.toString(), arguments);
			getJDBC().update("UPDATE user SET  approved = ? where user_id = ? ", new Object[] { approved, userId  });
			if (count > 0) {
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			return false;
		}
	}
}



