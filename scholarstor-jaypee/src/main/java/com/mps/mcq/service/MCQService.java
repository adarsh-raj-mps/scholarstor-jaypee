package com.mps.mcq.service;

import java.util.List;

import com.mps.common.model.SessionTrackingObject;
import com.mps.mcq.model.MCQ;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQExamQuestion;
import com.mps.mcq.model.MCQExamResult;
import com.mps.mcq.model.MCQSubject;

public interface MCQService {

	List<MCQSubject> getMCQSubjects(SessionTrackingObject sto);

	List<MCQAnswer> getMCQAnswersOptions(Long mcqId);

	//List<MCQ> getQuestionList(long subId, long numberOfQues);

	MCQExamResult getMCQExamResultDetails(long examId);

	long saveMCQExamResult(MCQExamResult mcqExamResult);

	void saveMCQExamResultMap(Long examResultId, List<MCQAnswer> mcqAnswerMapList);

	List<MCQ> getQuestionList(long subId, long numberOfQues, String useAWSS3, String cloudfrontUrl,SessionTrackingObject sto);

	List<MCQExamQuestion> getMCQExamQuestions(long examId, String useAWSS3, String cloudfrontUrl);

	List<MCQExamResult> getMCQPreviousExamResultDetails(long userId, int startCount, int itemPerPage, SessionTrackingObject sto);

	List<MCQExamResult> getExamResultCount(long userId,SessionTrackingObject sto);
	
	List<MCQSubject> getMCQSubjectByCategory(SessionTrackingObject sto,String category);

	List<MCQ> getQuestionListOfIBQ(long specialityId, long numberOfQues, String useAWSS3, String cloudfrontURL,
			SessionTrackingObject sto);

	long getImageBasedQuestionsCount(String category);
	
	Long getCategoryIdByName(String category);
}
