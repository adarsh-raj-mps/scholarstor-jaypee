package com.mps.common.authentication;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.mps.common.dao.UserDao;
import com.mps.common.exceptions.UserEmailExistsException;
import com.mps.common.exceptions.UserSaveException;
import com.mps.common.model.User;
import com.mps.common.service.impl.GenericManagerImpl;

/**
 * Implementation of UserManager interface.
 *
 */
@Service("userManager")
public class UserManagerImpl extends GenericManagerImpl<User, Long> implements UserManager {
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private UserDao userDao;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public User getUser(String userId) {
		return userDao.get(new Long(userId));
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<User> getUsers() {
		return userDao.getAllDistinct();
	}

	/**
	 * {@inheritDoc}
	 *
	 * @throws Exception
	 */
	@Override
	public User saveUser(User user) throws UserSaveException, UserEmailExistsException {
		// if new user, lowercase userId
		user.setUsername(user.getUsername().toLowerCase());

		// Get and prepare password management-related artifacts
		boolean passwordChanged = false;
		if (passwordEncoder != null) {
				user.setEncryptedPassword(passwordEncoder.encode(user.getPassword()));
		} else {
			getLog().warn("PasswordEncoder not set, skipping password encryption...");
		}

		try {
			user.setDateRegistered(LocalDateTime.now());
			user.setDateLastLogin(LocalDateTime.now());
			user.setUpdatedBy(0);
			return userDao.saveUser(user);
		} catch (UserEmailExistsException ex) {
			getLog().error(ex);
			getLog().warn(ex.getMessage());
			throw new UserEmailExistsException("User email '" + user.getEmail() + "' already exists!", ex);
		} catch (Exception e) {
			getLog().error(e);
			getLog().warn(e.getMessage());
			throw new UserSaveException("Error while registering user");
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void removeUser(String userId) {
		getLog().debug("removing user: " + userId);
		userDao.remove(new Long(userId));
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param username
	 *            the login name of the human
	 * @return User the populated user object
	 * @throws UsernameNotFoundException
	 *             thrown when username not found
	 */
	@Override
	public User getUserByUsername(String username) throws UsernameNotFoundException {
		return (User) userDao.loadUserByUsername(username);
	}

	@Override
	public User getCiplaUserByUsername(String username) throws UsernameNotFoundException {
		return (User) userDao.loadCiplaUserByUsername(username);
	}

	@Override
	public User forgotPassword(User user, long userId, String password) {
		String username = userDao.getUsernameByUserId(userId);
		user.setNewPassword(passwordEncoder.encode(password));
		return userDao.forgotPasswordAction(user, username, password);
	}

	@Override
	public boolean changePasswordAction(User user, long id1, String username) {
		user.setEncryptedPassword(passwordEncoder.encode(user.getNewPassword()));
		return userDao.changePasswordAction(user, id1, username);
	}

	@Override
	public boolean editProfile(User user) {
		return userDao.editProfile(user);
	}

	@Override
	public boolean ciplaEditProfile(User user) {
		return userDao.ciplaEditProfile(user);
	}

	@Override
	public User saveMigratedUser(User user) throws UserSaveException, UserEmailExistsException {
		return userDao.saveUser(user);
	}

	@Override
	public User getUserByEmailId(String emailid) {
		return userDao.getUserByEmailId(emailid);
	}

	@Override
	public String getUserMigratedId(Long userId) {
		return userDao.getUserMigratedId(userId);
	}

	@Override
	public String getCountryID(String publisherCode) {
		return userDao.getUserCoundryID(publisherCode);
	}

	@Override
	public void updateDateLastLogin(User user) {
		userDao.updateDateLastLogin(user);
	}

	@Override
	public User registerUser(User user, String customerType ) throws UserSaveException, UserEmailExistsException {
		// Get and prepare password management-related artifacts
		//boolean passwordChanged = false;
		if (passwordEncoder != null) {
			/*
			 * if (user.getUserId() == null) { // New user, always encrypt passwordChanged =
			 * true; } else { // Existing user, check password in DB String currentPassword
			 * = userDao.getUserPassword(user.getUserId()); if (currentPassword == null) {
			 * passwordChanged = true; } }
			 * 
			 * // If password was changed (or new user), encrypt it if (passwordChanged) {
			 */
				user.setEncryptedPassword(passwordEncoder.encode(user.getPassword()));
			//}
		} else {
			getLog().warn("PasswordEncoder not set, skipping password encryption...");
		}

		try {
			user.setDateRegistered(LocalDateTime.now());
			user.setDateLastLogin(LocalDateTime.now());
			user.setUpdatedBy(0);
			return userDao.registerUser(user,customerType);
		} catch (UserEmailExistsException ex) {
			getLog().error(ex);
			getLog().warn(ex.getMessage());
			throw new UserEmailExistsException("User email '" + user.getEmail() + "' already exists!", ex);
		} catch (Exception e) {
			getLog().error(e);
			getLog().warn(e.getMessage());
			throw new UserSaveException("Error while registering user");
		}
	}

	@Override
	public boolean redeemCodeVerification(String reedemedCode, String userType) {
		// TODO Auto-generated method stub
		return userDao.verifyRedeemCode(reedemedCode, userType);
	}

	@Override
	public boolean changeRedeemCodeStatus(String couponCode, User user) {
		return userDao.redeemCodeStatus(couponCode, user);
	}

	@Override
	public boolean mapUserSiteAccount(String instCode, String userId) {
		return userDao.mapUserSiteAccount(instCode, userId);
	}

	@Override
	public User getUserDetailByMailId(String email, String type) {
		return userDao.getUserDetailByEmail(email, type);
	}
	
	@Override
	public String getPasswordCode(String month, String year,String customerType) {
		// TODO Auto-generated method stub
		return userDao.getPasswordCode(month, year, customerType);
	}
	@Override
	public boolean updateUserSiteAccount(String instCode, User user) {
		return userDao.updateUserMapping(instCode, user);
	}
	
	@Override
	public String getCountryIdByName(String countryName) {
		return userDao.getCountryIdByName(countryName);
	}
}
