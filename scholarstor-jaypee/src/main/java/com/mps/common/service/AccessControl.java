package com.mps.common.service;

import java.util.List;

import com.mps.common.model.Institute;
import com.mps.journal.model.Subscription;

public interface AccessControl {
	List<Institute> getInstituteInfo(String ip);

	List<Subscription> getSubscriptions(List<Institute> institutes);

	List<Institute> getInstituteInfoByHttpRefferer(String httpReferrer);

	List<String> getAllContentBundle(String instituteId, String userId, int subsCount);

	List<Institute> getInstituteinfoByShibboleth(String entityId);

	List<Institute> getInstituteinfoByOpenAthens(String entityId);

	List<Institute> getInstituteinfoByAccessToken(String token);

	List<Institute> getInstituteinfoByInstUser(Long userId);

	List<Institute> getInstituteinfoByInstituteId(Long instituteId);

}
