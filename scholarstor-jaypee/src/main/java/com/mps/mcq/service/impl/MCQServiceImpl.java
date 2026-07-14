package com.mps.mcq.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.mcq.dao.MCQDao;
import com.mps.mcq.dao.MCQExamResultDAO;
import com.mps.mcq.model.MCQ;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQExamQuestion;
import com.mps.mcq.model.MCQExamResult;
import com.mps.mcq.model.MCQSubject;
import com.mps.mcq.service.MCQService;

@Service("mcqService")
public class MCQServiceImpl implements MCQService {

	private static final Logger log = LogManager.getLogger(MCQServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Autowired
	private MCQDao mcqDAO;

	@Autowired
	private MCQExamResultDAO mcqExamResultDAO;

	@Override
	public List<MCQSubject> getMCQSubjects(SessionTrackingObject sto) {
		return mcqDAO.getMCQSubjects(sto);
	}

	@Override
	public List<MCQAnswer> getMCQAnswersOptions(Long mcqId) {
		return mcqDAO.getMCQAnswersOptions(mcqId);
	}

	@Override
	public List<MCQ> getQuestionList(long subId, long numberOfQues, String useAWSS3, String cloudfrontUrl,SessionTrackingObject sto) {
		List<MCQ> questionList = null;
		try {
			questionList = mcqDAO.getQuestionList(subId, numberOfQues,sto);
			if (CollectionUtils.isNotEmpty(questionList)) {

				questionList.stream().forEach(mcq -> {
					List<MCQAnswer> mcqAnswer = mcqDAO.getMCQAnswersOptions(mcq.getMcqId());
					for (MCQAnswer answerImage : mcqAnswer) {
						if (StringUtils.isNoneEmpty(answerImage.getAnswerImages())) {
							String imagePath = mcq.getMcqId() + "/answer/" + answerImage.getAnswerImages();
							answerImage.setAnswerImages(ScholarStorResourceAccessUtil.getMCQLImageUrl(imagePath, publisherCode, useAWSS3, cloudfrontUrl));
						}
					}

					mcq.setAnswerList(mcqAnswer);
					if (CollectionUtils.isNotEmpty(mcq.getQuestionImages())) {
						List<String> imageList = new ArrayList<>();
						for (String questionImage : mcq.getQuestionImages()) {
							String imagePath = mcq.getMcqId() + "/" + questionImage;
							imageList.add(ScholarStorResourceAccessUtil.getMCQLImageUrl(imagePath, publisherCode, useAWSS3, cloudfrontUrl));
						}
						mcq.setQuestionImages(imageList);
					}

				});

				/*for (MCQ question : questionList) {
					question.setAnswerList(mcqDAO.getMCQAnswersOptions(question.getMcqId()));
					if (CollectionUtils.isNotEmpty(question.getQuestionImages())) {
				
						List<String> imageList = new ArrayList<>();
						for (String questionImage : question.getQuestionImages()) {
							imageList.add("/" + publisherCode + "/" + Constants.STATIC_CONTENT_FOLDER + "/mcqs/" + question.getMcqId() + "/" + questionImage);
						}
						question.setQuestionImages(imageList);
					}
				}*/

			}
		} catch (Exception e) {
			log.error("Class MCQServiceImpl : method getQuestionList()");
		}
		return questionList;
	}

	@Override
	public MCQExamResult getMCQExamResultDetails(long examId) {
		return mcqExamResultDAO.getMCQExamResultDetails(examId);
	}

	@Override
	public List<MCQExamQuestion> getMCQExamQuestions(long examId, String useAWSS3, String cloudfrontUrl) {
		List<MCQExamQuestion> questionList = null;
		try {
			questionList = mcqExamResultDAO.getMCQExamQuestions(examId);

			if (CollectionUtils.isNotEmpty(questionList)) {
				questionList.stream().forEach(mcqExamQuestion -> {
					List<MCQAnswer> mcqAnswer = mcqDAO.getMCQAnswersOptions(mcqExamQuestion.getMcqId());
					for (MCQAnswer answerImage : mcqAnswer) {
						if (StringUtils.isNoneEmpty(answerImage.getAnswerImages())) {
							String imagePath = mcqExamQuestion.getMcqId() + "/answer/" + answerImage.getAnswerImages();
							answerImage.setAnswerImages(ScholarStorResourceAccessUtil.getMCQLImageUrl(imagePath, publisherCode, useAWSS3, cloudfrontUrl));
						}
					}

					mcqExamQuestion.setAnswerList(mcqAnswer);

					if (CollectionUtils.isNotEmpty(mcqExamQuestion.getQuestionImages())) {
						List<String> imageList = new ArrayList<>();
						for (String questionImage : mcqExamQuestion.getQuestionImages()) {
							String imagePath = mcqExamQuestion.getMcqId() + "/" + questionImage;
							imageList.add(ScholarStorResourceAccessUtil.getMCQLImageUrl(imagePath, publisherCode, useAWSS3, cloudfrontUrl));
						}
						mcqExamQuestion.setQuestionImages(imageList);
					}

				});
				/*for (MCQExamQuestion question : questionList) {
					question.setAnswerList(mcqDAO.getMCQAnswersOptions(question.getMcqId()));
					if (CollectionUtils.isNotEmpty(question.getQuestionImages())) {
						List<String> imageList = new ArrayList<>();
						for (String qI : question.getQuestionImages()) {
							imageList.add("/" + publisherCode + "/" + Constants.STATIC_CONTENT_FOLDER + "/mcqs/" + question.getMcqId() + "/" + qI);
						}
						question.setQuestionImages(imageList);
					}
				}*/
			}
		} catch (Exception e) {
			log.error("Class MCQServiceImpl : method getQuestionList()");
		}
		return questionList;
	}

	@Override
	public long saveMCQExamResult(MCQExamResult mcqExamResult) {
		long examResultId;
		examResultId = mcqExamResultDAO.saveMCQExamResult(mcqExamResult);
		return examResultId;
	}

	@Override
	public void saveMCQExamResultMap(Long examResultId, List<MCQAnswer> mcqAnswerMapList) {
		mcqExamResultDAO.saveMCQExamResultMap(examResultId, mcqAnswerMapList);
	}

	/**
	 * @author Maheshwar.Prasad
	 */
	@Override
	public List<MCQExamResult> getMCQPreviousExamResultDetails(long userId, int startCount, int itemPerPage, SessionTrackingObject sto) {

		List<MCQExamResult> examsList = null;
		try {
			examsList = mcqExamResultDAO.getMCQPreviousExamResultDetails(userId, startCount, itemPerPage, sto);
		} catch (Exception e) {
			log.error("Class MCQServiceImpl getMCQPreviousExamResultDetails() " + e.getMessage());
		}
		return examsList;
	}

	@Override
	public List<MCQExamResult> getExamResultCount(long userId,SessionTrackingObject sto) {

		List<MCQExamResult> examsList = null;
		try {
			examsList = mcqExamResultDAO.getExamResultCount(userId, sto);
		} catch (Exception e) {
			log.error("Class MCQServiceImpl getExamResultCount() " + e.getMessage());
		}
		return examsList;
	}

	@Override
	public List<MCQSubject> getMCQSubjectByCategory(SessionTrackingObject sto, String category) {
		return mcqDAO.getMCQSubjectByCategory(sto,category);
	}

	@Override
	public List<MCQ> getQuestionListOfIBQ(long subId, long numberOfQues, String useAWSS3, String cloudfrontUrl,	SessionTrackingObject sto) {		
		List<MCQ> questionList = null;
			try {
				questionList = mcqDAO.getQuestionList(subId, numberOfQues,sto);
				if (CollectionUtils.isNotEmpty(questionList)) {

					questionList.stream().forEach(mcq -> {
						List<MCQAnswer> mcqAnswer = mcqDAO.getMCQAnswersOptions(mcq.getMcqId());
						for (MCQAnswer answerImage : mcqAnswer) {
							if (StringUtils.isNoneEmpty(answerImage.getAnswerImages())) {
								String imagePath = mcq.getMcqId() + "/answer/" + answerImage.getAnswerImages();
								answerImage.setAnswerImages(ScholarStorResourceAccessUtil.getMCQLImageUrl(imagePath, publisherCode, useAWSS3, cloudfrontUrl));
							}
						}

						mcq.setAnswerList(mcqAnswer);
						if (CollectionUtils.isNotEmpty(mcq.getQuestionImages())) {
							List<String> imageList = new ArrayList<>();
							for (String questionImage : mcq.getQuestionImages()) {
								String imagePath = mcq.getMcqId() + "/" + questionImage;
								imageList.add(ScholarStorResourceAccessUtil.getMCQLImageUrl(imagePath, publisherCode, useAWSS3, cloudfrontUrl));
							}
							mcq.setQuestionImages(imageList);
						}

					});

					/*for (MCQ question : questionList) {
						question.setAnswerList(mcqDAO.getMCQAnswersOptions(question.getMcqId()));
						if (CollectionUtils.isNotEmpty(question.getQuestionImages())) {
					
							List<String> imageList = new ArrayList<>();
							for (String questionImage : question.getQuestionImages()) {
								imageList.add("/" + publisherCode + "/" + Constants.STATIC_CONTENT_FOLDER + "/mcqs/" + question.getMcqId() + "/" + questionImage);
							}
							question.setQuestionImages(imageList);
						}
					}*/

				}
			} catch (Exception e) {
				log.error("Class MCQServiceImpl : method getQuestionList()");
			}
			return questionList;
		}

	@Override
	public long getImageBasedQuestionsCount(String category) {
	   long	imageBasedQuestionsCount = mcqDAO.getImageBasedQuestionsCount(category);
		return imageBasedQuestionsCount;
	}

	
	
	
	
	
	
	
	@Override
	public Long getCategoryIdByName(String category) {
	    return mcqDAO.getCategoryIdByName(category);
	}


}