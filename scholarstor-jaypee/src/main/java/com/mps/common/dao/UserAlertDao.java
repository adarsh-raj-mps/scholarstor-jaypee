package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.AlertType;
import com.mps.common.model.UserAlertDTO;
import com.mps.journal.model.JournalAlertDTO;

public interface UserAlertDao extends GenericDao<UserAlertDTO, Long> {
	public List<UserAlertDTO> getUserAlertsForSubjects(Long userId);

	public void deleteAllUserAlerts(Long userId);

	public int[] saveUpdateUserAlerts(List<UserAlertDTO> userAlerts, Long userId) throws Exception;

	public int[] saveUserAlerts(UserAlertDTO userAlertDTO, Long userId);

	public List<AlertType> getAllAlertTypes();

	public int checkUserSubscribedJournalAlert(UserAlertDTO userAlertDTO);

	public int insertUserSubscribedJournalAlert(UserAlertDTO userAlertDTO);

	public int saveJournalAlert(List<UserAlertDTO> userAlertDTO);

	public int saveJournalEAlert(JournalAlertDTO journalAlertDTO);

	public int saveHomeEAlert(String name, String email, String presentAffiliation, String[] eAlertSpeciality, String isCiplaUser);
}
