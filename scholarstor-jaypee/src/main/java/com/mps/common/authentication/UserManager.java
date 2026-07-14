package com.mps.common.authentication;

import java.util.List;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mps.common.exceptions.EmailExistsException;
import com.mps.common.exceptions.UserEmailExistsException;
import com.mps.common.exceptions.UserExistsException;
import com.mps.common.exceptions.UserSaveException;
import com.mps.common.model.User;

/**
 * Business Service Interface to handle communication between web and
 * persistence layer.
 *
 * @author Deepak Garg
 */
public interface UserManager extends GenericManager<User, Long> {
	/**
	 * Retrieves a user by userId. An exception is thrown if user not found
	 *
	 * @param userId
	 *            the identifier for the user
	 * @return User
	 */
	User getUser(String userId);

	/**
	 * Finds a user by their username.
	 *
	 * @param username
	 *            the user's username used to login
	 * @return User a populated user object
	 * @throws org.springframework.security.core.userdetails.
	 *             UsernameNotFoundException exception thrown when user not
	 *             found
	 */
	User getUserByUsername(String username) throws UsernameNotFoundException;

	User getUserByEmailId(String emailid);

	/**
	 * Retrieves a list of all users.
	 *
	 * @return List
	 */
	List<User> getUsers();

	/**
	 * Saves a user's information.
	 *
	 * @param user
	 *            the user's information
	 * @throws UserExistsException
	 *             thrown when user already exists
	 * @return user the updated user object
	 * @throws EmailExistsException
	 * @throws Exception
	 */
	User saveUser(User user) throws UserSaveException, UserEmailExistsException;

	User saveMigratedUser(User user) throws UserSaveException, UserEmailExistsException;

	/**
	 * Removes a user from the database by their userId
	 *
	 * @param userId
	 *            the user's id
	 */
	void removeUser(String userId);

	User forgotPassword(User user, long userId, String password);

	boolean changePasswordAction(User user, long id1, String username);

	boolean editProfile(User user);

	String getUserMigratedId(Long userId);

	String getCountryID(String publisherCode);

	void updateDateLastLogin(User user);

	User getCiplaUserByUsername(String username) throws UsernameNotFoundException;

	boolean ciplaEditProfile(User user);
	
	User registerUser(User user, String customerType) throws UserSaveException, UserEmailExistsException;

	boolean redeemCodeVerification(String reedemedCode, String userType);

	boolean changeRedeemCodeStatus(String couponCode, User user);

	boolean updateUserSiteAccount(String instCode, User user);

	boolean mapUserSiteAccount(String instCode, String userId);
	
	User getUserDetailByMailId(String email, String string);
	
	String getPasswordCode(String month, String year, String customerType);
	
	String getCountryIdByName(String countryName);

}
