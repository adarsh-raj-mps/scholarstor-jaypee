package com.mps.common.service;

import java.util.List;
import java.util.Map;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;

public interface SubjectCategoryService {

	Map<String, List<SubjectCategoryData>> getCategorySpecialityMap();

	Map<String, String> getSubjectCategoryMap();

	String getSubjectParentCatCode(String subjectCatCode);

	List<SubjectCategoryData> getFirstLevelSubjectCategories();

	List<SubjectCategoryData> getSecondLevelSubjectCategories(boolean featured);

	List<SubjectCategoryData> getJournalspecialities();

	List<SubjectCategoryData> getSubjectCategoriesForCase(SessionTrackingObject sto);

	List<SubjectCategoryData> getSunPharmaSubjectCategories(boolean featured, String category, SessionTrackingObject sto);

	List<SubjectCategoryData> getSubjectCategoriesForOSCEs(SessionTrackingObject sto);

}
