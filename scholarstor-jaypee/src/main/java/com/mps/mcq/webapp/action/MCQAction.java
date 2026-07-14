package com.mps.mcq.webapp.action;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.dao.BookDao;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.Institute;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.SubjectService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.mcq.model.MCQ;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQExamQuestion;
import com.mps.mcq.model.MCQExamResult;
import com.mps.mcq.model.MCQSubject;
import com.mps.mcq.service.MCQService;

public class MCQAction extends BaseAction {
	private static final long serialVersionUID = -8932992276562304934L;

	@Autowired
	private MCQService mcqService;

	@Autowired
	private SubjectService subjectService;

	@Autowired
	private InstituteDAO insDao;

	@Autowired
	private BookDao bookDao;

	private boolean saveSuccess;

	private String redirectionUrl;
	

	public boolean isSaveSuccess() {
		return saveSuccess;
	}

	public void setSaveSuccess(boolean saveSuccess) {
		this.saveSuccess = saveSuccess;
	}

	private String ajaxResponse;

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public long examResultId;

	public long getExamResultId() {
		return examResultId;
	}

	public void setExamResultId(long examResultId) {
		this.examResultId = examResultId;
	}
	


	@Action(value = "mcqs", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/mcq/mcqSubjects.ftl"), @Result(name = "goToHome", type = "redirect", location = "${redirectionUrl}") })
	public String fetchMCQCategories() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		 if(GoogleIndexingNonDoiAndJCodeValidation.mcqsUrlCheck(request, response, getLogger())==null) {
		 return null;
		 }
		 String category = request.getParameter("category");
		 category = category == null ? "" : category.trim();
		 request.setAttribute("category", category);

		 long imageBasedQuestionsCount = (!category.isEmpty())
		         ? mcqService.getImageBasedQuestionsCount(category)
		         : 0L;
		 request.setAttribute("imageBasedQuestionsCount", imageBasedQuestionsCount);
		 
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null) {
			//if (sto.getUser() != null || !sto.getInstitutes().isEmpty()) {
			List<MCQSubject> specialities = mcqService.getMCQSubjects(sto);
			request.setAttribute("specialities", specialities);
			if (sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			}
			/*if (sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
			} else if (!sto.getInstitutes().isEmpty()) {
				request.setAttribute("institute", sto.getInstitutes());
			}*/
			//}
		}

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return "goToHome";
	}
	
	
	//This Action for JAYPEE-1990
	@Action(value = "mcqsByCategory", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/mcq/mcqSubjects.ftl"), @Result(name = "goToHome", type = "redirect", location = "${redirectionUrl}") })
	public String fetchMCQByCategory() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
		 if(GoogleIndexingNonDoiAndJCodeValidation.mcqsUrlCheck(request, response, getLogger())==null) {
		 return null;
		 }
		 String category = request.getParameter("category");
		 category = category == null ? "" : category.trim();
		 
		 if("drug".equalsIgnoreCase(category)) {
			 category="Medicine";
		 }
		 request.setAttribute("category", category);
		 Long categoryId = mcqService.getCategoryIdByName(category);
		 request.setAttribute("categoryId", categoryId);

          long imageBasedQuestionsCount = (!category.isEmpty())
		         ? mcqService.getImageBasedQuestionsCount(category)
		         : 0L;
		 request.setAttribute("imageBasedQuestionsCount", imageBasedQuestionsCount);
		    
		 SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		 if (sto != null) {
			//if (sto.getUser() != null || !sto.getInstitutes().isEmpty()) {
			List<MCQSubject> specialities = mcqService.getMCQSubjectByCategory(sto,category);
			request.setAttribute("specialities", specialities);
			if (sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
				request.setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "quesSelection", interceptorRefs = {  @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/mcq/questionSelection.ftl") })
	public String quesSelection() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateExcludeNonSunPharma(request, response, getLogger(),"quesSelection","MCQAction.java","quesSelection()")==null) {
	   return null;
	   }
         
	   String categoryId = request.getParameter("categoryId");
	   String specialityId = request.getParameter("specialityId");

	   request.setAttribute("categoryId", categoryId);
	   request.setAttribute("specialityId", specialityId);
	   HttpSession sess = request.getSession();
	   sess.setAttribute("categoryId", categoryId);
	   sess.setAttribute("specialityId", specialityId);


		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto == null) {
			sto = new SessionTrackingObject();
		}
		HttpSession session = request.getSession();
		session.setAttribute("STO", sto);
		long instituteId = 0;
		String mcqStatus = null;
		if(sto.getInstitutes()!=null && !sto.getInstitutes().isEmpty()) {
			 instituteId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());		
			 mcqStatus = insDao.getMCQStatusByInstituteId(instituteId).toLowerCase();
			 request.setAttribute("mcqStatus", mcqStatus);
		}
		
		String servername = request.getServerName();
		if (servername.contains("ciplamed")) {
			if (sto != null && sto.getUser() != null) {
				request.setAttribute("user", sto.getUser());
				request.setAttribute("jaypeeCiplamed", "N");
			} else {
				request.setAttribute("jaypeeCiplamed", "Y");
			}
		} else {
			request.setAttribute("jaypeeCiplamed", "N");
		}
		return SUCCESS;
	}

	@Action(value = "examInstructions", results = { @Result(name = SUCCESS, location = "ftl/mcq/examInstructions.ftl") })
	public String examInstructions() {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();

		String categoryId = request.getParameter("categoryId");
		String specialityId = request.getParameter("specialityId");

		if (categoryId == null) {
		    categoryId = (String) session.getAttribute("categoryId");
		}
		if (specialityId == null) {
		    specialityId = (String) session.getAttribute("specialityId");
		}

		request.setAttribute("categoryId", categoryId);
		request.setAttribute("specialityId", specialityId);
		String numberOfQues = request.getParameter("numberOfQues");
		String subName = subjectService.getSubjectNameById(specialityId);

		long timeInMillies = Long.valueOf(numberOfQues) * 30 * 1000;
		long minutesPart = TimeUnit.MILLISECONDS.toMinutes(timeInMillies);
		long secondsPart = TimeUnit.MILLISECONDS.toSeconds(timeInMillies)
				- TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeInMillies));

		StringBuilder timerValue = new StringBuilder();
		timerValue.append(minutesPart);
		if (secondsPart != 0) {
			timerValue.append(".");
			timerValue.append(secondsPart);
		}
	
		request.setAttribute("subName", subName);
		request.setAttribute("categoryId", categoryId);
		request.setAttribute("specialityId", specialityId);
		request.setAttribute("numberOfQues", numberOfQues);
		request.setAttribute("timerValue", timerValue);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}
	
	@Action(value = "institutesExamInstructions", results = {@Result(name = SUCCESS, location = "ftl/mcq/examInstructions.ftl") })
	public String examInstructionsForIpInstitutes() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);

		String categoryId = request.getParameter("categoryId");
		request.setAttribute("categoryId", categoryId);
		String specialityId = request.getParameter("specialityId");
		String numberOfQues = request.getParameter("numberOfQues");
		String subName = subjectService.getSubjectNameById(specialityId);
		
		long instituteId = 0;
		String mcqStatus = null;
		if(sto.getInstitutes()!=null && !sto.getInstitutes().isEmpty()) {
			 instituteId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());		
			 mcqStatus = insDao.getMCQStatusByInstituteId(instituteId).toLowerCase();
			 request.setAttribute("mcqStatus", mcqStatus);
		}

		long timeInMillies = Long.valueOf(numberOfQues) * 30 * 1000;
		long minutesPart = TimeUnit.MILLISECONDS.toMinutes(timeInMillies);
		long secondsPart = TimeUnit.MILLISECONDS.toSeconds(timeInMillies) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeInMillies));

		StringBuilder timerValue = new StringBuilder();
		timerValue.append(minutesPart);
		if (secondsPart != 0) {
			timerValue.append(".");
			timerValue.append(secondsPart);
		}

		request.setAttribute("subName", subName);
		request.setAttribute("specialityId", specialityId);
		request.setAttribute("numberOfQues", numberOfQues);
		request.setAttribute("timerValue", timerValue);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "institutesMcqQuestion", results = {@Result(name = SUCCESS, location = "ftl/mcq/mcqQuestion.ftl") })
	public String mcqQuestionForIpInstitutes() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());
		long specialityId = Long.parseLong(request.getParameter("specialityId"));
		long numberOfQues = Integer.valueOf(request.getParameter("numberOfQues"));
		String categoryId = request.getParameter("categoryId");
		request.setAttribute("categoryId", categoryId);
		List<MCQ> questionList = mcqService.getQuestionList(specialityId, numberOfQues, getUseAWSS3(),getCloudfrontURL(), sto);
		request.setAttribute("questionList", questionList);

		request.setAttribute("specialityId", specialityId);
		request.setAttribute("numberOfQues", numberOfQues);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;
	}

	@Action(value = "mcqQuestion", results = { @Result(name = SUCCESS, location = "ftl/mcq/mcqQuestion.ftl") })
	public String mcqQuestion() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());
		long categoryId = Long.parseLong(request.getParameter("categoryId"));
		long specialityId = Long.parseLong(request.getParameter("specialityId"));
		long numberOfQues = Integer.valueOf(request.getParameter("numberOfQues"));
		List<MCQ> questionList=null;
		
		 String category = request.getParameter("category");
			request.setAttribute("category", category);
		// specialityId==158 of Image Based Questions in taxonomy table
		if(specialityId==158) {
			questionList=mcqService.getQuestionListOfIBQ(specialityId, numberOfQues, getUseAWSS3(), getCloudfrontURL(), sto);
		}else {
			questionList = mcqService.getQuestionList(specialityId, numberOfQues, getUseAWSS3(), getCloudfrontURL(), sto);
		} 
		request.setAttribute("questionList", questionList);
		request.setAttribute("categoryId", categoryId);
		request.setAttribute("specialityId", specialityId);
		request.setAttribute("numberOfQues", numberOfQues);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	//	@Action(value = "saveMCQResult", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/mcq/mcqExamResult.ftl") })
	public String saveMCQResult() {
		HttpServletRequest request = getRequest();

		MCQExamResult mcqExamResult = new MCQExamResult();
		SessionTrackingObject sto = ScholarStorUtilities.getSTO(request);
		HttpServletResponse response = getResponse();
		if(sto!=null && sto.getUser()!=null && sto.getUser().getCustomerType().equalsIgnoreCase("SUNPHARMA")) {
			try {
				response.sendRedirect("/home");
			} catch (Exception e) {
				getLogger().debug(" Wrong URLs detected : " + e.getMessage());
			}
		}

		if (sto != null) {
			long instituteId = 0;
			String mcqStatus = null;
			if(sto.getInstitutes()!=null && !sto.getInstitutes().isEmpty()) {
				 instituteId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());		
				 mcqStatus = insDao.getMCQStatusByInstituteId(instituteId).toLowerCase();
			}

			if (sto != null && sto.getUser() != null) {
				User user = sto.getUser();
				mcqExamResult.setInstituteId(1L);
				mcqExamResult.setUserId(user.getUserId());
			} else if (sto.getInstitutes() != null && mcqStatus.equals(Constants.INSTITUTE_STATUS_FREE)) { // added forJAYPEE-1657
				mcqExamResult.setUserId(1L);
				mcqExamResult.setInstituteId(instituteId);
			}
		}
		String specialityId = request.getParameter("specialityId");
		String speciality = subjectService.getSubjectNameById(specialityId);
		int totalQuestions = StringUtils.isNotBlank(request.getParameter("totalQuestions")) ? Integer.valueOf(request.getParameter("totalQuestions")) : 0;
		int attemptedQuestions = StringUtils.isNotBlank(request.getParameter("attemptedQuestions")) ? Integer.valueOf(request.getParameter("attemptedQuestions")) : 0;
		String answersJsonMainString = StringUtils.isNotBlank(request.getParameter("answersJsonMainString")) ? request.getParameter("answersJsonMainString") : "";
		String allLeftQuestionArrJsonString = StringUtils.isNotBlank(request.getParameter("allLeftQuestionArrJsonString")) ? request.getParameter("allLeftQuestionArrJsonString") : "";

		JSONObject obj = new JSONObject(answersJsonMainString);
		JSONArray answerList = obj.getJSONArray("answerListInJson");
		int answerListLength = answerList.length();

		int correctAnswers = 0;
		int incorrectAnswers = 0;
		List<MCQAnswer> mcqAnswerMapList = new ArrayList<>();

		for (int i = 0; i < answerListLength; ++i) {
			final JSONObject answer = answerList.getJSONObject(i);
			Long questionId = answer.getLong("questionId");
			int questionNo = answer.getInt("questionNo");
			JSONArray myAnswerJson = answer.getJSONArray("myAnswer");
			Long myAnswerVal = null;
			ArrayList<Long> myAnswerArr = new ArrayList<Long>();
			for (int j = 0; j < myAnswerJson.length(); ++j) {
				Object myAnswer = myAnswerJson.get(j);
				myAnswerVal = Long.parseLong(myAnswer.toString());
				myAnswerArr.add(myAnswerVal);
			}

			long[] myAnswerlongArray = new long[myAnswerArr.size()];
			for (int a = 0; a < myAnswerArr.size(); a++) {
				myAnswerlongArray[a] = myAnswerArr.get(a);
			}

			if (myAnswerlongArray.length > 0) {
				boolean correctFlag = false;
				int multiCorrectAnswers = 0;
				List<MCQAnswer> mcqAnswerList = mcqService.getMCQAnswersOptions(questionId);
				MCQAnswer mcqAnswerObjMultiple = null;
				for (int k = 0; k < mcqAnswerList.size(); k++) {
					mcqAnswerObjMultiple = mcqAnswerList.get(k);
					if (mcqAnswerObjMultiple.getCorrectAnswer().equalsIgnoreCase("Y")) {
						multiCorrectAnswers++;
					}
				}

				MCQAnswer mcqAnswerObj = null;
				for (int a = 0; a < mcqAnswerList.size(); a++) {
					mcqAnswerObj = mcqAnswerList.get(a);

					if (mcqAnswerObj.getCorrectAnswer().equalsIgnoreCase("Y")) {
						if (myAnswerlongArray.length == 1) {
							if (mcqAnswerObj.getAnswerId().longValue() == myAnswerlongArray[0]) {
								correctAnswers++;
								break;
							} else {
								incorrectAnswers++;
								break;
							}
						} else {
							if (multiCorrectAnswers == myAnswerlongArray.length) {
								for (int b = 0; b < myAnswerlongArray.length; b++) {
									if (mcqAnswerObj.getAnswerId().longValue() == myAnswerlongArray[b]) {
										correctFlag = true;
										break;
									} else {
										correctFlag = false;
									}
								}
							}
						}
					}
				}
				if (myAnswerlongArray.length > 1) {
					if (correctFlag) {
						correctAnswers++;
					} else {
						incorrectAnswers++;
					}
				}
			}
			MCQAnswer mcqMapAnswer = new MCQAnswer();
			mcqMapAnswer.setMcqId(questionId);
			mcqMapAnswer.setAnswerSequence(questionNo + "");
			StringBuilder answerStrBuilder = new StringBuilder();
			Long tempAnswer = 0L;
			for (int b = 0; b < myAnswerlongArray.length; b++) {
				tempAnswer = myAnswerlongArray[b];
				answerStrBuilder.append(",");
				answerStrBuilder.append(tempAnswer);
			}
			String answerStr = answerStrBuilder.toString().replaceFirst(",", "");

			if (answerStr.contains(",")) {
				String[] answerStrArr = answerStr.split(",");
				for (int c = 0; c < answerStrArr.length; c++) {
					String ans = answerStrArr[c];
					MCQAnswer mcqMapAnswerRepeat = new MCQAnswer();
					mcqMapAnswerRepeat.setMcqId(questionId);
					mcqMapAnswerRepeat.setAnswerSequence(questionNo + "");
					mcqMapAnswerRepeat.setCorrectAnswer(ans == "" ? 0 + "" : ans);
					mcqAnswerMapList.add(mcqMapAnswerRepeat);
				}
			} else {
				if (StringUtils.isEmpty(answerStr)) {
					mcqMapAnswer.setCorrectAnswer(0 + "");
				} else {
					mcqMapAnswer.setCorrectAnswer(answerStr);
				}
				mcqAnswerMapList.add(mcqMapAnswer);
			}

		}

		mcqExamResult.setSpeciality(speciality);
		mcqExamResult.setTotalQuestions(totalQuestions);
		mcqExamResult.setUnattemptedQuestions(totalQuestions - attemptedQuestions);
		mcqExamResult.setAttemptedQuestions(attemptedQuestions);
		mcqExamResult.setCorrectAnswers(correctAnswers);
		mcqExamResult.setIncorrectAnswers(incorrectAnswers);
		try {
			examResultId = mcqService.saveMCQExamResult(mcqExamResult);
			setSaveSuccess(true);
			setAjaxResponse("successfull");
			setExamResultId(examResultId);
			if (examResultId > 0) {
				JSONObject objAll = new JSONObject(allLeftQuestionArrJsonString);
				JSONArray allLeftQuestionList = objAll.getJSONArray("allLeftQuestionArr");
				int allLeftQuestionListLength = allLeftQuestionList.length();
				MCQAnswer mcqAnswer = null;
				for (int i = 0; i < allLeftQuestionListLength; ++i) {
					mcqAnswer = new MCQAnswer();
					final JSONObject question = allLeftQuestionList.getJSONObject(i);
					Long questionId = question.getLong("questionId");
					int questionNo = question.getInt("questionNo");

					mcqAnswer.setMcqId(questionId);
					mcqAnswer.setAnswerSequence(questionNo + "");
					mcqAnswer.setCorrectAnswer(0 + "");
					mcqAnswerMapList.add(mcqAnswer);
				}

				mcqService.saveMCQExamResultMap(examResultId, mcqAnswerMapList);
			}

		} catch (Exception e) {
			getLogger().error("Class: MCQAction   Method: saveMCQResult() " + e);
			setSaveSuccess(false);
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}

	@Action(value = "mcqExamResult", interceptorRefs = { @InterceptorRef("fetchCommonData"), @InterceptorRef("mCQAccessAnalyticsInterceptor") }, results = { @Result(name = SUCCESS, location = "ftl/mcq/mcqExamResult.ftl") })
	public String mcqExamResult() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(getRequest());
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateExcludeNonSunPharma(request, response, getLogger(),"quesSelection","MCQAction.java","quesSelection()")==null) {
	   return null;
	   }
	   	/* Redirect to home if "mcqExamResult" url use in SUNPHARMA site */ 
	   if(sto!=null && sto.getUser()!=null && sto.getUser().getCustomerType().equalsIgnoreCase("SUNPHARMA")) {
			try {
				response.sendRedirect("/home");
				}catch (Exception e) {
					getLogger().debug(" Wrong URLs detected : "+e.getMessage());
				}
		}
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
			request.setAttribute("isCipla", "Y");
		}

		long examId = Long.parseLong(request.getParameter("examResultId"));

		MCQExamResult mcqExamResult = mcqService.getMCQExamResultDetails(examId);
		request.setAttribute("examResult", mcqExamResult);

		List<MCQExamQuestion> examMCQList = mcqService.getMCQExamQuestions(examId, getUseAWSS3(), getCloudfrontURL());
		//JAYPEE-1761
		String bookStatus = null;

		for (MCQExamQuestion question : examMCQList) {
		    bookStatus = bookDao.checkBookExist(question.getIsbn());
		    System.out.println("current bookstatus: " + bookStatus);
		    System.out.println("Prefix before check 1: " + question.getFileNamePrefix());

		    String fileNamePrefix = question.getFileNamePrefix();
		    System.out.println("Prefix before check 2: " + fileNamePrefix);

		    if ("0".equals(bookStatus)) {
		        if (fileNamePrefix != null && !fileNamePrefix.isEmpty()) {
		            // Set the fileNamePrefix to null instead of trying to replace it
		            question.setFileNamePrefix(null);
		        }
		    }
		    System.out.println("Prefix After check: " + question.getFileNamePrefix());
		    System.out.println("ISBN: " + question.getIsbn());
		    System.out.println("MCQ ID: " + question.getMcqId());
		    System.out.println("Chapter ID: " + question.getChapterId());
		}
		request.setAttribute("questionList", examMCQList);		
		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

}
