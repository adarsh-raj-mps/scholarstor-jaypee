package com.mps.common.dao;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.exceptions.EmailExistsException;
import com.mps.common.exceptions.UserEmailExistsException;
import com.mps.common.exceptions.UserExistsException;
import com.mps.common.exceptions.UserSaveException;
import com.mps.common.model.Role;
import com.mps.common.model.User;

/**
 * User Data Access Object (GenericDao) interface.
 *
 * @author Deepak Garg
 */
public interface UserDao extends GenericDao<User, Long> {

	/**
	 * Gets users information based on login name.
	 *
	 * @param username
	 *            the user's username
	 * @return userDetails populated userDetails object
	 * @throws org.springframework.security.core.userdetails.
	 *             UsernameNotFoundException thrown when user not found in
	 *             database
	 */
	@Transactional
	UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;

	/**
	 * Gets a list of users ordered by the uppercase version of their username.
	 *
	 * @return List populated list of users
	 */
	List<User> getUsers();

	/**
	 * Saves a user's information.
	 *
	 * @param user
	 *            the object to be saved
	 * @return the persisted User object
	 * @throws EmailExistsException
	 * @throws UserExistsException
	 * @throws Exception
	 */
	User saveUser(User user) throws UserSaveException, UserEmailExistsException;

	/**
	 * Retrieves the password in DB for a user
	 *
	 * @param userId
	 *            the user's id
	 * @return the password in DB, if the user is already persisted
	 */
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	String getUserPassword(Long userId);

	User forgotPasswordAction(User user, String username, String password);

	boolean changePasswordAction(User user, long id1, String username);

	boolean editProfile(User user);

	String getUsernameByUserId(long userId);

	User getUserByEmailId(String emailId);

	String getUserMigratedId(Long userId);

	String getUserCoundryID(String publisherCode) throws DataAccessException;

	UserDetails loadUserForMasqueradeUser(String username) throws UsernameNotFoundException;

	List<Role> getRolesByUserName(String emailid);

	void updateDateLastLogin(User user);

	UserDetails loadCiplaUserByUsername(String username) throws UsernameNotFoundException;

	boolean ciplaEditProfile(User user) throws DataAccessException;

	boolean verifyRedeemCode(String reedemedCode, String userType);

	User updateFirstLoginStatus(User user);

	User updateUserType(User user);

	User registerUser(User user,String customerType) throws UserSaveException, UserEmailExistsException;

	boolean redeemCodeStatus(String couponCode, User user);

	boolean updateUserMapping(String instCode, User user);

	User updateCiplaFirstLogin(User user);

	User getUserDetailByEmail(String email, String type);

	String getInstitutenameByUserId(long userId) throws DataAccessException;
	
	boolean verifyCiplaUser(User user) throws DataAccessException;
	
	String getPasswordCode(String month, String year,String customerType); 
	
	User loadUserByEmail(String username) ;

	boolean mapUserSiteAccount(String instCode, String userId);

	String isUserNameExist(String Username) throws DataAccessException;
	
	User updateJaypeeUserActivationStatus(User user);
	
	String getCountryIdByName(String countryName);

	String getInstitutenameByInstituteId(Long instituteId); 

}
