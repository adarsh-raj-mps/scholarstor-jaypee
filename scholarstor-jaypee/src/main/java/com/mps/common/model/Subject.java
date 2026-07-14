package com.mps.common.model;

import java.io.Serializable;

public class Subject implements Serializable {
	private static final long serialVersionUID = 8342520318186416356L;

	private Long subjectId;
	private String subjectName;
	private Long parentSubjectId;

	public Long getSubjectId() {
		return subjectId;
	}

	public void setSubjectId(Long subjectId) {
		this.subjectId = subjectId;
	}

	public String getSubjectName() {
		return subjectName;
	}

	public void setSubjectName(String subjectName) {
		this.subjectName = subjectName;
	}

	public Long getParentSubjectId() {
		return parentSubjectId;
	}

	public void setParentSubjectId(Long parentSubjectId) {
		this.parentSubjectId = parentSubjectId;
	}

}
