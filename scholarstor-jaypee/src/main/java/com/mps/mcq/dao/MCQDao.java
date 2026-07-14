package com.mps.mcq.dao;

import java.util.List;

import com.mps.common.model.SessionTrackingObject;
import com.mps.mcq.model.MCQ;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQSubject;

public interface MCQDao {

	long getQuestionCount();

	List<MCQSubject> getMCQSubjects(SessionTrackingObject sto);

	List<MCQAnswer> getMCQAnswersOptions(Long mcqId);

	List<MCQ> getQuestionList(long subId, long numberOfQues,SessionTrackingObject sto);

	List<MCQSubject> getMCQSubjectsForCipla(String category);

	List<MCQSubject> getMCQSubjectByCategory(SessionTrackingObject sto, String category);

	long getImageBasedQuestionsCount(String category);
	


	Long getCategoryIdByName(String category);

}
