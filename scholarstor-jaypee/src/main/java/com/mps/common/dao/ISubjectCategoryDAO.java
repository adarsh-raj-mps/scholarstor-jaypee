package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;

public interface ISubjectCategoryDAO extends GenericDao<SubjectCategoryData, Long> {

	List<SubjectCategoryData> getSubjectCategoryData(String subCatCode);

	List<SubjectCategoryData> getAllSubjectCategories();

	List<SubjectCategoryData> getFirstLevelSubjectCategories();

	List<SubjectCategoryData> getSecondLevelSubjectCategories();

	public List<SubjectCategoryData> getSubjectCategories(boolean featured);

	List<SubjectCategoryData> getSpecialities(boolean featured);

	List<String> getAllBookSubjects(String category, SessionTrackingObject sto);

	String getSubjectNameById(String subId);

	List<SubjectCategoryData> getJournalspecialities();

	List<SubjectCategoryData> getCategoriesForCase(SessionTrackingObject sto);

	List<String> getAllBookCaseSubjects(String category);
	
	List<String> getAllJournalSubjects(String category, SessionTrackingObject sto );

	List<String> getAllVideoSubjects(String category, SessionTrackingObject sto);

	List<String> getAllCiplaBookSubjects(String category);

	List<String> getAllCiplaJournalSubjects(String category);

	List<String> getAllCiplaVideoSubjects(String category, String ciplaSpeciality);

	List<SubjectCategoryData> getCiplaCategoriesForCase(String category);

	List<SubjectCategoryData> getAllCiplaSpecialities(boolean featured, String category);

	List<String> getAllBookSeriesSubjects(Long categoryId, SessionTrackingObject sto);

	List<String> getAllCiplaBookSeriesSubjects(Long categoryId, String category);

	List<SubjectCategoryData> getSunPharmaSpecialities(boolean featured, String category, SessionTrackingObject sto);
	
	List<String> getAllCiplaKeywords(String category);

	List<SubjectCategoryData> getCategoriesForOSCEs(SessionTrackingObject sto);
}
