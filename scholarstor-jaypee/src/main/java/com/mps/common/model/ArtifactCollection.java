package com.mps.common.model;

import java.io.Serializable;

public class ArtifactCollection implements Serializable {
	private static final long serialVersionUID = -3881451636950192925L;

	private Long publisherId;
	private Long collectionId;
	private String publisherCode;
	private String collectionCode;
	private String collectionTitle;
	private String collectionType;
	private String collectionDescription;
	private String collectionLogo;

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getCollectionId() {
		return collectionId;
	}

	public void setCollectionId(Long collectionId) {
		this.collectionId = collectionId;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getCollectionCode() {
		return collectionCode;
	}

	public void setCollectionCode(String collectionCode) {
		this.collectionCode = collectionCode;
	}

	public String getCollectionTitle() {
		return collectionTitle;
	}

	public void setCollectionTitle(String collectionTitle) {
		this.collectionTitle = collectionTitle;
	}

	public String getCollectionType() {
		return collectionType;
	}

	public void setCollectionType(String collectionType) {
		this.collectionType = collectionType;
	}

	public String getCollectionDescription() {
		return collectionDescription;
	}

	public void setCollectionDescription(String collectionDescription) {
		this.collectionDescription = collectionDescription;
	}

	public String getCollectionLogo() {
		return collectionLogo;
	}

	public void setCollectionLogo(String collectionLogo) {
		this.collectionLogo = collectionLogo;
	}

}
