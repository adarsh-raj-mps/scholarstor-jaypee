package com.mps.common.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.mps.common.dao.InstituteDAO;
import com.mps.common.dao.UserDao;
import com.mps.common.dao.UserSavedSearchDAO;
import com.mps.common.model.Institute;
import com.mps.common.model.Role;
import com.mps.common.model.User;
import com.mps.common.model.UserSavedSearch;
import com.mps.common.service.UserAccountService;

@Service("userAccountService")
public class UserAccountServiceImpl implements UserAccountService {

	private static final Logger log = LogManager.getLogger(UserAccountServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Autowired
	private UserSavedSearchDAO userSavedSearchDAO;
	
	@Autowired
	private UserDao userDao;
	
	@Autowired
	private InstituteDAO insDao;

	@Override
	public List<UserSavedSearch> getSavedSearchesDetails(Long userId, int startCount, int itemPerPage) {

		List<UserSavedSearch> searchList = null;
		try {
			searchList = userSavedSearchDAO.getSavedSearchesDetails(userId, startCount, itemPerPage);
		} catch (Exception e) {
			log.error("Class BrowseServiceImpl getSavedSearchesDetails() " + e.getMessage());
		}
		return searchList;
	}

	@Override
	public List<UserSavedSearch> getSaveSearchCount(Long userId) {

		List<UserSavedSearch> searchList = null;
		try {
			searchList = userSavedSearchDAO.getSaveSearchCount(userId);
		} catch (Exception e) {
			log.error("Class BrowseServiceImpl getSaveSearchCount() " + e.getMessage());
		}
		return searchList;
	}

	@Override
	public List<UserSavedSearch> deleteSavedSearch(Long userId, Long searchId) {

		return userSavedSearchDAO.deleteSavedSearch(userId, searchId);
	}

	@Override
	public int userSavedSearch(UserSavedSearch userSaveSearch) {

		return userSavedSearchDAO.userSavedSearch(userSaveSearch);
	}
	
	@Override //Scholarstor-1363
	public String getInstitutenameByUserId(long userId) {

		return userDao.getInstitutenameByUserId(userId);
	}
	
	@Override //JAYP-393
	public String getInstitutenameByInstituteId(Long instituteId) {
		// TODO Auto-generated method stub
		return userDao.getInstitutenameByInstituteId(instituteId);
	}

	@Override
	public List<Role> getRolesByUserName(String emailid) {
		List<Role> roles= null;
		try {
			roles= userDao.getRolesByUserName(emailid);
		}catch (Exception e) {
			log.error("Class UserAccountService : getUserRoleByEmail " + e.getMessage()); 
		}
		
		return roles;
	}

	@Override
	public User loadUserByUsername(String emailId) {
		
		User userDetails= null;
		try {
			userDetails= userDao.loadUserByEmail(emailId);
		}catch (Exception e) {
			log.error("Class UserAccountService : loadUserByUsername " + e.getMessage()); 
		}
		
		return userDetails;
	}

	@Override
	public List<Institute> getInstituteDetailByInstituteUser(Long userid) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetailByInstituteUser(userid);
		} catch (Exception e) {
			log.error("Class UserAccountService : getInstituteDetailByInstituteUser " + e.getMessage());
		}

		return insDtos;
	}

	@Override
	public boolean getUserIdByUsername(String userName) {
		
		String uName= null;
		boolean userNameExist =false;
		try {
			uName= userDao.isUserNameExist(userName);
			userNameExist = uName !=null ? true:false; 
		}catch (Exception e) {
			log.error("Class UserAccountService : loadUserByUsername " + e.getMessage()); 
		}
		
		return userNameExist;
	}
	
	@Override
	public	User updateJaypeeUserActivationStatus(User user) {

		User activatedUser = null;

		try {
			activatedUser = userDao.updateJaypeeUserActivationStatus(user);

		} catch (Exception e) {
			log.error("Class UserAccountService : loadUserByUsername " + e.getMessage());
		}

		return activatedUser;
	}	
}