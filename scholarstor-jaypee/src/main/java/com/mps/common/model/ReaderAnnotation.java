package com.mps.common.model;

import java.io.Serializable;

public class ReaderAnnotation implements Serializable {
	private static final long serialVersionUID = 2596849802252158811L;

	private Long annotationId;
	private String annotationFor;
	private String annotationType;
	private Long userId;
	private Long genericId;
	private String divId;
	private String selectedText;
	private String annotationText;

	public Long getAnnotationId() {
		return annotationId;
	}

	public void setAnnotationId(Long annotationId) {
		this.annotationId = annotationId;
	}

	public String getAnnotationFor() {
		return annotationFor;
	}

	public void setAnnotationFor(String annotationFor) {
		this.annotationFor = annotationFor;
	}

	public String getAnnotationType() {
		return annotationType;
	}

	public void setAnnotationType(String annotationType) {
		this.annotationType = annotationType;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getGenericId() {
		return genericId;
	}

	public void setGenericId(Long genericId) {
		this.genericId = genericId;
	}

	public String getDivId() {
		return divId;
	}

	public void setDivId(String divId) {
		this.divId = divId;
	}

	public String getSelectedText() {
		return selectedText;
	}

	public void setSelectedText(String selectedText) {
		this.selectedText = selectedText;
	}

	public String getAnnotationText() {
		return annotationText;
	}

	public void setAnnotationText(String annotationText) {
		this.annotationText = annotationText;
	}

}
