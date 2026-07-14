package com.mps.common.service.impl;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.SubjectCategoryService;

@Service("subjectCategoryService")
public class SubjectCategoryServiceImpl implements SubjectCategoryService {

	private static final Logger log = LogManager.getLogger(SubjectCategoryServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Autowired
	private IBrowseDao iBrowseDao;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Override
	public Map<String, List<SubjectCategoryData>> getCategorySpecialityMap() {
		List<SubjectCategoryData> specialities = iSubjectCategoryDAO.getSubjectCategories(false);
		Map<String, List<SubjectCategoryData>> subjectCategoryMap = specialities.stream().collect(Collectors.groupingBy(SubjectCategoryData::getParentSubject));
		subjectCategoryMap.values().forEach(list -> Collections.sort(list));

		return subjectCategoryMap;
	}

	@Override
	public List<SubjectCategoryData> getFirstLevelSubjectCategories() {
		List<SubjectCategoryData> firstLevelSubjectCatList = null;
		try {
			firstLevelSubjectCatList = iSubjectCategoryDAO.getFirstLevelSubjectCategories();
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getFirstLevelSubjectCategories() " + e);
		}
		return firstLevelSubjectCatList;
	}

	@Override
	public List<SubjectCategoryData> getSecondLevelSubjectCategories(boolean featured) {
		List<SubjectCategoryData> specialtyList = null;
		try {
			specialtyList = iSubjectCategoryDAO.getSpecialities(featured);
			specialtyList = specialtyList.stream().sorted((s1, s2) -> s1.compareTo(s2)).collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSecondLevelSubjectCategories() " + e);
		}
		return specialtyList;
	}

	@Override
	public Map<String, String> getSubjectCategoryMap() {
		Map<String, String> map = new TreeMap<>();
		try {
			List<SubjectCategoryData> subjectCategoryList = iBrowseDao.getSubjectCategoryList();
			for (SubjectCategoryData subjectCategory : subjectCategoryList) {
				map.put(subjectCategory.getSubCatCode(), subjectCategory.getSubCatName());
			}
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getArticleTypes() " + e);
		}

		return map;
	}

	@Override
	public List<SubjectCategoryData> getJournalspecialities() {
		List<SubjectCategoryData> secondLevelSubjectCatList = null;
		try {
			secondLevelSubjectCatList = iSubjectCategoryDAO.getJournalspecialities();
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getJournalspecialities() " + e);
		}
		return secondLevelSubjectCatList;
	}

	public String getSubjectParentCatCode(String subjectCatCode) {
		String subjectParentCode = "";
		try {
			subjectParentCode = iBrowseDao.getSubjectParentCatCode(subjectCatCode);
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSubjectParentCatCode() " + e);
		}
		return subjectParentCode;
	}

	@Override
	public List<SubjectCategoryData> getSubjectCategoriesForCase(SessionTrackingObject sto) {
		List<SubjectCategoryData> secondLevelSubjectCatList = null;
		try {
			secondLevelSubjectCatList = iSubjectCategoryDAO.getCategoriesForCase(sto);
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSecondLevelSubjectCategoriesBytxId() " + e);
		}
		return secondLevelSubjectCatList;
	}

	@Override
	public List<SubjectCategoryData> getSunPharmaSubjectCategories(boolean featured, String category, SessionTrackingObject sto) {
		List<SubjectCategoryData> specialtyList = null;
		try {
			specialtyList = iSubjectCategoryDAO.getSunPharmaSpecialities(featured, category, sto);
			specialtyList = specialtyList.stream().sorted((s1, s2) -> s1.compareTo(s2)).collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSecondLevelSubjectCategories() " + e);
		}
		return specialtyList;
	}

	@Override
	public List<SubjectCategoryData> getSubjectCategoriesForOSCEs(SessionTrackingObject sto) {
		List<SubjectCategoryData> secondLevelSubjectCatList = null;
		try {
			secondLevelSubjectCatList = iSubjectCategoryDAO.getCategoriesForOSCEs(sto);
		} catch (Exception e) {
			log.error("Class: SubjectCategoryServiceImpl   Method: getSubjectCategoriesForOSCEs() " + e);
		}
		return secondLevelSubjectCatList;
	}
}