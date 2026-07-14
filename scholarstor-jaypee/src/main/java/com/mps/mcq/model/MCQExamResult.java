package com.mps.mcq.model;

import java.io.Serializable;

public class MCQExamResult implements Serializable {
	private static final long serialVersionUID = -5235551849254105192L;

	private Long examResultId;
	private Long userId;
	private String speciality;
	private Integer totalQuestions;
	private Integer unattemptedQuestions;
	private Integer attemptedQuestions;
	private Integer correctAnswers;
	private Integer incorrectAnswers;
	private String examDate;
	private Long instituteId;

	public Long getExamResultId() {
		return examResultId;
	}

	public void setExamResultId(Long examResultId) {
		this.examResultId = examResultId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getSpeciality() {
		return speciality;
	}

	public void setSpeciality(String speciality) {
		this.speciality = speciality;
	}

	public Integer getTotalQuestions() {
		return totalQuestions;
	}

	public void setTotalQuestions(Integer totalQuestions) {
		this.totalQuestions = totalQuestions;
	}

	public Integer getUnattemptedQuestions() {
		return unattemptedQuestions;
	}

	public void setUnattemptedQuestions(Integer unattemptedQuestions) {
		this.unattemptedQuestions = unattemptedQuestions;
	}

	public Integer getAttemptedQuestions() {
		return attemptedQuestions;
	}

	public void setAttemptedQuestions(Integer attemptedQuestions) {
		this.attemptedQuestions = attemptedQuestions;
	}

	public Integer getCorrectAnswers() {
		return correctAnswers;
	}

	public void setCorrectAnswers(Integer correctAnswers) {
		this.correctAnswers = correctAnswers;
	}

	public Integer getIncorrectAnswers() {
		return incorrectAnswers;
	}

	public void setIncorrectAnswers(Integer incorrectAnswers) {
		this.incorrectAnswers = incorrectAnswers;
	}

	public String getExamDate() {
		return examDate;
	}

	public void setExamDate(String examDate) {
		this.examDate = examDate;
	}

	public Long getInstituteId() {
		return instituteId;
	}

	public void setInstituteId(Long instituteId) {
		this.instituteId = instituteId;
	}
	

}
