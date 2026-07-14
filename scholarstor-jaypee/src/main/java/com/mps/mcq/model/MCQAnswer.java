package com.mps.mcq.model;

import java.io.Serializable;

public class MCQAnswer implements Serializable {
	private static final long serialVersionUID = 1430245314321016875L;

	private Long answerId;
	private Long mcqId;
	private String answerText;
	private String correctAnswer;
	private String answerSequence;
	private Long mcqAnswerImageId;
	private String imageBased;
	private String answerImages;

	@Override
	public String toString() {
		return "MCQAnswer [answerId=" + answerId + ", mcqId=" + mcqId + ", answerText=" + answerText + ", correctAnswer=" + correctAnswer + ", answerSequence=" + answerSequence + ", mcqAnswerImageId=" + mcqAnswerImageId + ", imageBased=" + imageBased + ", answerImages=" + answerImages + "]";
	}

	public Long getAnswerId() {
		return answerId;
	}

	public void setAnswerId(Long answerId) {
		this.answerId = answerId;
	}

	public Long getMcqId() {
		return mcqId;
	}

	public void setMcqId(Long mcqId) {
		this.mcqId = mcqId;
	}

	public String getAnswerText() {
		return answerText;
	}

	public void setAnswerText(String answerText) {
		this.answerText = answerText;
	}

	public String getCorrectAnswer() {
		return correctAnswer;
	}

	public void setCorrectAnswer(String correctAnswer) {
		this.correctAnswer = correctAnswer;
	}

	public String getAnswerSequence() {
		return answerSequence;
	}

	public void setAnswerSequence(String answerSequence) {
		this.answerSequence = answerSequence;
	}

	public Long getMcqAnswerImageId() {
		return mcqAnswerImageId;
	}

	public void setMcqAnswerImageId(Long mcqAnswerImageId) {
		this.mcqAnswerImageId = mcqAnswerImageId;
	}

	public String getImageBased() {
		return imageBased;
	}

	public void setImageBased(String imageBased) {
		this.imageBased = imageBased;
	}

	public String getAnswerImages() {
		return answerImages;
	}

	public void setAnswerImages(String answerImages) {
		this.answerImages = answerImages;
	}

}
