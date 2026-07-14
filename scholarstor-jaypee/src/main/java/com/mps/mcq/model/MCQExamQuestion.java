package com.mps.mcq.model;

public class MCQExamQuestion extends MCQ {
	private static final long serialVersionUID = 4158230368494473088L;

	private Long examResultId;
	private String givenAnswer;
	private int sequenceNumber;
	private String multipleSequenceNumber;
	private String answersequence;

	public Long getExamResultId() {
		return examResultId;
	}

	public void setExamResultId(Long examResultId) {
		this.examResultId = examResultId;
	}

	public String getGivenAnswer() {
		return givenAnswer;
	}

	public void setGivenAnswer(String givenAnswer) {
		this.givenAnswer = givenAnswer;
	}

	public int getSequenceNumber() {
		return sequenceNumber;
	}

	public void setSequenceNumber(int sequenceNumber) {
		this.sequenceNumber = sequenceNumber;
	}

	public String getMultipleSequenceNumber() {
		return multipleSequenceNumber;
	}

	public void setMultipleSequenceNumber(String multipleSequenceNumber) {
		this.multipleSequenceNumber = multipleSequenceNumber;
	}

	public String getAnswersequence() {
		return answersequence;
	}

	public void setAnswersequence(String answersequence) {
		this.answersequence = answersequence;
	}

	
}
