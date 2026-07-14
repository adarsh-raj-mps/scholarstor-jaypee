package com.mps.common.model;

import java.io.Serializable;

public class ArtifactSubject implements Serializable {
	private static final long serialVersionUID = -7935533044107844468L;

	private Long publisherId;
	private Long subjectId;
	private String artifactType;
	private Long artifcatId;

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getSubjectId() {
		return subjectId;
	}

	public void setSubjectId(Long subjectId) {
		this.subjectId = subjectId;
	}

	public String getArtifactType() {
		return artifactType;
	}

	public void setArtifactType(String artifactType) {
		this.artifactType = artifactType;
	}

	public Long getArtifcatId() {
		return artifcatId;
	}

	public void setArtifcatId(Long artifcatId) {
		this.artifcatId = artifcatId;
	}

}
