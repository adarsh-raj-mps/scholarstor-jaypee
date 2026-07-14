package com.mps.common.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.dao.UserAlertDao;
import com.mps.common.model.AlertType;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.UserAlertDTO;
import com.mps.common.service.EalertService;
import com.mps.journal.dao.JournalDao;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalAlertDTO;

@Service("ealertService")
public class EalertServiceImpl implements EalertService {
	private static final Logger log = LogManager.getLogger(EalertServiceImpl.class);
	@Autowired
	UserAlertDao userAlertDao;
	@Autowired
	JournalDao journalDao;
	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	/**
	 * Function to get list of all alerts, user have already registered Key is
	 * Subject Id Value is list of subject categories
	 */
	public Map<String, Set<UserAlertDTO>> getRegisteredAlertsByUserId(Long userId) {
		Map<String, Set<UserAlertDTO>> processedAlertsMap = new TreeMap<>();
		Map<Integer, String> alertSubjectMap = getAlertCategories();
		String subjectName = null;
		try {
			List<UserAlertDTO> userAlerts = userAlertDao.getUserAlertsForSubjects(userId);
			for (UserAlertDTO userAlertDTO : userAlerts) {
				subjectName = alertSubjectMap.get(userAlertDTO.getJournalSubjectId());
				if (processedAlertsMap.containsKey(subjectName)) {
					processedAlertsMap.get(subjectName).add(userAlertDTO);
				} else {
					Set<UserAlertDTO> userAlertList = new TreeSet<>();
					userAlertList.add(userAlertDTO);
					processedAlertsMap.put(subjectName, userAlertList);
				}
			}
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: getRegisteredAlertsByUserId() " + e);
		}

		return processedAlertsMap;
	}

	/**
	 * Function to get list of all possible alerts including one(s) that user
	 * have already registered Key is Subject Id value is list of Subject
	 * categories
	 */
	@Override
	public Map<String, Set<UserAlertDTO>> getAllAlertsByUserId(Long userId) {
		//		List<UserAlertDTO> userAlerts = new ArrayList<>();
		List<UserAlertDTO> userSubjectJournalAlerts = userAlertDao.getUserAlertsForSubjects(userId);

		List<UserAlertDTO> allSubjectJournalAlerts = getAllSubjectJournalAlerts();
		UserAlertDTO userJournalAlert = null;
		for (Iterator<UserAlertDTO> iterator = allSubjectJournalAlerts.iterator(); iterator.hasNext();) {
			userJournalAlert = iterator.next();
			if (alertAlreadyRegistered(userSubjectJournalAlerts, userJournalAlert)) {
				userJournalAlert.setRegistered(true);
			}
		}
		//		userAlerts.addAll(allSubjectJournalAlerts);

		return getSubjectJournalAlertsMap(allSubjectJournalAlerts);

		/*if (CollectionUtils.isNotEmpty(userSubjectJournalAlerts)) {
			
		} else {
			return null;
		}*/

	}

	/**
	 * Function to get map of all possible alerts. Key is Subject Value is list
	 * of UserAlertDTO with alerttType Journal
	 */
	public Map<String, Set<UserAlertDTO>> getAllAlerts() {
		List<UserAlertDTO> allSubjectJournalAlerts = getAllSubjectJournalAlerts();

		Map<String, Set<UserAlertDTO>> allAlertMap = new TreeMap<>();
		try {

			if (CollectionUtils.isNotEmpty(allSubjectJournalAlerts)) {
				for (UserAlertDTO currentUserAlertDTO : allSubjectJournalAlerts) {

					if (StringUtils.isNotEmpty(currentUserAlertDTO.getJournalSubjectName())) {
						if (allAlertMap.containsKey(currentUserAlertDTO.getJournalSubjectName())) {
							allAlertMap.get(currentUserAlertDTO.getJournalSubjectName()).add(currentUserAlertDTO);
						} else {
							Set<UserAlertDTO> userAlertList = new TreeSet<>();
							userAlertList.add(currentUserAlertDTO);
							allAlertMap.put(currentUserAlertDTO.getJournalSubjectName(), userAlertList);
						}
					}

				}
			}

		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: getAllAlerts() Exception" + e);
		}

		return allAlertMap;
	}

	private List<UserAlertDTO> getAllSubjectJournalAlerts() {
		List<UserAlertDTO> userAlerts = new ArrayList<>();

		UserAlertDTO userAlertDTO = null;
		try {
			List<Journal> allJournalList = journalDao.getAllPublications();
			for (Journal journal : allJournalList) {
				userAlertDTO = new UserAlertDTO();
				userAlertDTO.setAlertType(Constants.ALERT_TYPE_JOURNAL);
				userAlertDTO.setRegistered(false);
				userAlertDTO.setJournalId(journal.getJournalId());
				userAlertDTO.setJournalName(journal.getJournalTitle());
				userAlertDTO.setJournalSubjectId(journal.getJournalSubjectId());
				userAlertDTO.setJournalSubjectName(journal.getJournalSubject());
				userAlerts.add(userAlertDTO);
			}
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: getAllSubjectJournalAlerts() " + e);
		}
		return userAlerts;
	}

	@SuppressWarnings("unused")
	private List<UserAlertDTO> getAllSubjectCatAlerts() {
		List<UserAlertDTO> userAlerts = new ArrayList<>();

		UserAlertDTO userAlertDTO = null;
		List<SubjectCategoryData> allLevelSubjectCategoryList = iSubjectCategoryDAO.getAllSubjectCategories();
		for (SubjectCategoryData subjectCategoryData : allLevelSubjectCategoryList) {
			userAlertDTO = new UserAlertDTO();
			userAlertDTO.setAlertType(Constants.ALERT_TYPE_SUBJECT);
			userAlertDTO.setRegistered(false);
			userAlertDTO.setSubjectCatId(subjectCategoryData.getSubCatId());
			userAlertDTO.setSubjectCatName(subjectCategoryData.getSubCatName());
			userAlertDTO.setSubjectCatCode(subjectCategoryData.getSubCatCode());
			userAlertDTO.setSubjectCatLevel(subjectCategoryData.getLevel());
			userAlerts.add(userAlertDTO);
		}

		return userAlerts;
	}

	private boolean alertAlreadyRegistered(List<UserAlertDTO> userCategoryAlerts, UserAlertDTO userAlertDTO) {
		boolean exists = false;

		if (CollectionUtils.isNotEmpty(userCategoryAlerts)) {
			for (UserAlertDTO userAlert : userCategoryAlerts) {
				if (Constants.ALERT_TYPE_JOURNAL.equals(userAlert.getAlertType())) {
					if (userAlert.getJournalId().equals(userAlertDTO.getJournalId())) {
						exists = true;
						break;
					}
				} else {
					if (userAlert.getSubjectCatId().equals(userAlertDTO.getSubjectCatId())) {
						exists = true;
						break;
					}
				}
			}
		}

		return exists;
	}

	/**
	 * Function to get map of all first level Categories map
	 */
	private Map<Integer, String> getAlertCategories() {
		Map<Integer, String> alertSubjectMap = new HashMap<>();
		try {
			List<SubjectCategoryData> firstLevelSubjectCatList = iSubjectCategoryDAO.getFirstLevelSubjectCategories();
			for (SubjectCategoryData subjectCategoryData : firstLevelSubjectCatList) {
				alertSubjectMap.put(subjectCategoryData.getSubCatId(), subjectCategoryData.getSubCatName());
			}
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: getAlertCategories() " + e);
		}
		return alertSubjectMap;
	}

	public Map<String, Long> getAlertTypeMap() {
		Map<String, Long> alertTypMap = new HashMap<>();
		try {
			List<AlertType> alerTypeList = userAlertDao.getAllAlertTypes();
			for (AlertType alertType : alerTypeList) {
				alertTypMap.put(alertType.getAlertType(), alertType.getAlertTypeId());
			}
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: getAlertTypeMap() " + e);
		}
		return alertTypMap;
	}

	private Map<String, Set<UserAlertDTO>> getSubjectJournalAlertsMap(List<UserAlertDTO> allUserAlertList) {
		Map<String, Set<UserAlertDTO>> allAlertMap = new HashMap<>();

		for (UserAlertDTO currentUserAlertDTO : allUserAlertList) {
			if (allAlertMap.containsKey(currentUserAlertDTO.getJournalSubjectName())) {
				allAlertMap.get(currentUserAlertDTO.getJournalSubjectName()).add(currentUserAlertDTO);
			} else {
				Set<UserAlertDTO> userAlertList = new TreeSet<>();
				userAlertList.add(currentUserAlertDTO);
				allAlertMap.put(currentUserAlertDTO.getJournalSubjectName(), userAlertList);
			}
		}

		return allAlertMap;
	}

	public void deleteAllUserAlerts(Long userId) {
		try {
			userAlertDao.deleteAllUserAlerts(userId);
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: deleteAllUserAlerts() " + e);
		}

	}

	@Override
	@Transactional
	public int[] updateUserAlerts(List<UserAlertDTO> userAlerts, Long userId) throws Exception {
		int[] count = null;
		try {
			count = userAlertDao.saveUpdateUserAlerts(userAlerts, userId);
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: updateUserAlerts() Exception" + e);
		}
		return count;
	}

	@Override
	public String addUserAlertForJournal(Long journalId, long publisherId, long userId) {
		Map<String, Long> alertTypMap = getAlertTypeMap();

		StringBuilder sb = new StringBuilder();
		UserAlertDTO userAlertDTO = new UserAlertDTO();
		userAlertDTO.setUserAlertId(userId);
		userAlertDTO.setPublisherId(publisherId);
		userAlertDTO.setAlertType(Constants.ALERT_TYPE_JOURNAL);
		userAlertDTO.setAlertTypeId(alertTypMap.get(Constants.ALERT_TYPE_JOURNAL));
		userAlertDTO.setJournalId(journalId);
		userAlertDTO.setRegistered(true);
		int allLevelSubjectCategoryList = userAlertDao.checkUserSubscribedJournalAlert(userAlertDTO);
		if (allLevelSubjectCategoryList != 0) {
			sb.append("alreadySubscribed");
		} else {
			int insertcall = userAlertDao.insertUserSubscribedJournalAlert(userAlertDTO);
			if (insertcall != 0)
				sb.append("newSubscribed");
		}
		return sb.toString();
	}

	public String addJournalAlert(List<UserAlertDTO> userAlertDTO) {
		StringBuilder sb = new StringBuilder();
		int insertcall = 0;
		try {
			insertcall = userAlertDao.saveJournalAlert(userAlertDTO);
			if (insertcall > 0)
				sb.append("newSubscribed");
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: addJournalAlert() " + e);
		}
		return sb.toString();

	}

	@Override
	public List<UserAlertDTO> getAllJournalAlerts() {
		List<UserAlertDTO> userAlerts = new ArrayList<>();
		UserAlertDTO userAlertDTO = null;
		try {
			List<Journal> allJournalList = journalDao.getJournalDetailsByTitle();
			for (Journal journalDetails : allJournalList) {
				userAlertDTO = new UserAlertDTO();
				userAlertDTO.setAlertType(Constants.ALERT_TYPE_JOURNAL);
				userAlertDTO.setRegistered(false);
				userAlertDTO.setJournalId(journalDetails.getJournalId());
				userAlertDTO.setJournalName(journalDetails.getJournalTitle());
				userAlerts.add(userAlertDTO);
			}
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: getAllJournalAlerts() " + e);

		}
		return userAlerts;
	}

	@Override
	public int saveJournalEAlert(JournalAlertDTO journalAlertDTO) {
		try {
			return userAlertDao.saveJournalEAlert(journalAlertDTO);
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: saveJournalEAlert() " + e);
			return 0;
		}
	}

	@Override
	public int saveHomeEAlert(String name, String email, String presentAffiliation, String[] eAlertSpeciality, String isCiplaUser) {
		try {
			return userAlertDao.saveHomeEAlert(name, email, presentAffiliation, eAlertSpeciality, isCiplaUser);
		} catch (Exception e) {
			log.error("Class: EalertServiceImpl   Method: saveHomeEAlert(,,,) " + e);
			return 0;
		}
	}

}
