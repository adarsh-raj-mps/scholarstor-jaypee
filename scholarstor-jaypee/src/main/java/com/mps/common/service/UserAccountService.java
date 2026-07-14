package com.mps.common.service;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.security.core.userdetails.UserDetails;

import com.mps.common.model.Institute;
import com.mps.common.model.Role;
import com.mps.common.model.User;
import com.mps.common.model.UserSavedSearch;

public interface UserAccountService {

	List<UserSavedSearch> getSavedSearchesDetails(Long userId, int startCount, int itemPerPage);

	List<UserSavedSearch> deleteSavedSearch(Long userId, Long searchId);

	int userSavedSearch(UserSavedSearch userSaveSearch);

	List<UserSavedSearch> getSaveSearchCount(Long userId);
	
	String getInstitutenameByUserId(long userId) throws DataAccessException; //Scholarstor-1363
	
	List<Role> getRolesByUserName(String emailid);
	
	User loadUserByUsername(String username);
	
	List<Institute> getInstituteDetailByInstituteUser(Long userid);
	
	boolean getUserIdByUsername(String userId); 
	
	User updateJaypeeUserActivationStatus(User user);

	String getInstitutenameByInstituteId(Long instituteId);
}
