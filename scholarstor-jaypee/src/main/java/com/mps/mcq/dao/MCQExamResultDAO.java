package com.mps.mcq.dao;

import java.util.List;

import com.mps.common.model.SessionTrackingObject;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQExamQuestion;
import com.mps.mcq.model.MCQExamResult;

public interface MCQExamResultDAO {

	MCQExamResult getMCQExamResultDetails(long examId);

	List<MCQExamQuestion> getMCQExamQuestions(long examId);

	long saveMCQExamResult(MCQExamResult mcqExamResult);

	void saveMCQExamResultMap(Long examResultId, List<MCQAnswer> mcqAnswerMapList);

	/**
	 * 
	 * @author Maheshwar.Prasad
	 * @return previous taken exam list
	 */
	List<MCQExamResult> getMCQPreviousExamResultDetails(long userId, int startCount, int itemPerPage, SessionTrackingObject sto);

	List<MCQExamResult> getExamResultCount(Long userId,SessionTrackingObject sto);

}
