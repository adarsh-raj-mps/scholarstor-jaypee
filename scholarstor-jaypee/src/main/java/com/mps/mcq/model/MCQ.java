package com.mps.mcq.model;

import java.io.Serializable;
import java.util.List;

public class MCQ implements Serializable {
	private static final long serialVersionUID = 3668494551686710379L;

	private Long mcqId;
	private String questionTitle;
	private List<MCQAnswer> answerList;
	private String imageBased;
	private List<String> questionImages;
	private String multipleAnswer;
	
	private Long chapterId;
	private String isbn;
	private String fileNamePrefix;
	

	public Long getMcqId() {
		return mcqId;
	}

	public void setMcqId(Long mcqId) {
		this.mcqId = mcqId;
	}

	public String getQuestionTitle() {
		return questionTitle;
	}

	public void setQuestionTitle(String questionTitle) {
		this.questionTitle = questionTitle;
	}

	public List<MCQAnswer> getAnswerList() {
		return answerList;
	}

	public void setAnswerList(List<MCQAnswer> answerList) {
		this.answerList = answerList;
	}

	public String getImageBased() {
		return imageBased;
	}

	public void setImageBased(String imageBased) {
		this.imageBased = imageBased;
	}

	public List<String> getQuestionImages() {
		return questionImages;
	}

	public void setQuestionImages(List<String> questionImages) {
		this.questionImages = questionImages;
	}

	public String getMultipleAnswer() {
		return multipleAnswer;
	}

	public void setMultipleAnswer(String multipleAnswer) {
		this.multipleAnswer = multipleAnswer;
	}

	public Long getChapterId() {
		return chapterId;
	}

	public void setChapterId(Long chapterId) {
		this.chapterId = chapterId;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getFileNamePrefix() {
		return fileNamePrefix;
	}

	public void setFileNamePrefix(String fileNamePrefix) {
		this.fileNamePrefix = fileNamePrefix;
	}

}
