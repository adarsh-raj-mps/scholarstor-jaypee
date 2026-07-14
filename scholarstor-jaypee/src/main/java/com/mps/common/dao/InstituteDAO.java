package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Institute;

public interface InstituteDAO extends GenericDao<Institute, Long> {
	List<Institute> getInstituteDetail(String ip);

	List<Institute> getInstituteDetailByHttpReferrer(String httpReferrer);

	List<String> getAllContentBundle(String instituteId, String userId, int subsCount);

	List<Institute> getAllInstituteDetail(int countryid);

	List<Institute> getInstituteDetailByShibbolethid(String shibdEntityId);

	List<Institute> getInstituteDetailByOpenAthens(String openAthensId);

	List<Institute> getAllInstituteDetailByKeyword(String instituteName);

	List<Institute> getInstituteDetailByAccessToken(String token);

	Long getSiteIdByInstituteAdmin(Long userId);

	List<Institute> getInstituteDetailByInstituteUser(Long userid);
	
	List<Institute> getSelfRegisteredInstitute();

	String getInstitutenameByInstCode(String insCode);

	List<String> getInstituteAdminMailId(String instCode);

	String getInstituteIdByInstCode(String insCode);

	//JAYP-393
	List<Institute> getInstituteDetailByInstituteId(Long instituteId);

	String getMCQStatusByInstituteId(long instituteId); 

}
