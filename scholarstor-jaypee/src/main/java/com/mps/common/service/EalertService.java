package com.mps.common.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mps.common.model.UserAlertDTO;
import com.mps.journal.model.JournalAlertDTO;

public interface EalertService {

	public Map<String, Set<UserAlertDTO>> getRegisteredAlertsByUserId(Long userId);

	public Map<String, Set<UserAlertDTO>> getAllAlertsByUserId(Long userId);

	public Map<String, Set<UserAlertDTO>> getAllAlerts();

	public Map<String, Long> getAlertTypeMap();

	public void deleteAllUserAlerts(Long userId);

	public int[] updateUserAlerts(List<UserAlertDTO> userAlerts, Long userId) throws Exception;

	public String addUserAlertForJournal(Long journalId, long publisherId, long userId);

	public List<UserAlertDTO> getAllJournalAlerts();

	public String addJournalAlert(List<UserAlertDTO> userAlertDTO);

	public int saveJournalEAlert(JournalAlertDTO journalAlertDTO);

	public int saveHomeEAlert(String name, String email, String presentAffiliation, String[] eAlertSpeciality, String isCiplaUser);

}
