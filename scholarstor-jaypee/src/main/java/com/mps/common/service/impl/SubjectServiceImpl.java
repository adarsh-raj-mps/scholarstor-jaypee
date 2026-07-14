package com.mps.common.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.service.SubjectService;

@Service("subjectService")
public class SubjectServiceImpl implements SubjectService {

	@Autowired
	ISubjectCategoryDAO iSubjectCategoryDAO;

	@Override
	public String getSubjectNameById(String subId) {
		try {
			return iSubjectCategoryDAO.getSubjectNameById(subId);
		} catch (Exception e) {
			return null;
		}
	}

}
