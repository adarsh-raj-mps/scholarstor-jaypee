package com.mps.common.model;

import java.io.Serializable;

public class ArtifactEditor implements Serializable {
	private static final long serialVersionUID = -7935533044107844468L;

	private Long publisherId;
	private Long editorId;
	private String artifacatType;
	private Long artifcatId;

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getEditorId() {
		return editorId;
	}

	public void setEditorId(Long editorId) {
		this.editorId = editorId;
	}

	public String getArtifacatType() {
		return artifacatType;
	}

	public void setArtifacatType(String artifacatType) {
		this.artifacatType = artifacatType;
	}

	public Long getArtifcatId() {
		return artifcatId;
	}

	public void setArtifcatId(Long artifcatId) {
		this.artifcatId = artifcatId;
	}

}
