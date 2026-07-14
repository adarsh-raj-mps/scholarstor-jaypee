package com.mps.common.model;

import java.io.Serializable;

public class CollectionContent implements Serializable {
	private static final long serialVersionUID = -183306575670787389L;

	private Long collectionId;
	private Long collContentId;
	private String collContentType;
	private String collContentTitle;
	private String collContentSubtitle;
	private String collContentLogo;

	public Long getCollectionId() {
		return collectionId;
	}

	public void setCollectionId(Long collectionId) {
		this.collectionId = collectionId;
	}

	public Long getCollContentId() {
		return collContentId;
	}

	public void setCollContentId(Long collContentId) {
		this.collContentId = collContentId;
	}

	public String getCollContentType() {
		return collContentType;
	}

	public void setCollContentType(String collContentType) {
		this.collContentType = collContentType;
	}

	public String getCollContentTitle() {
		return collContentTitle;
	}

	public void setCollContentTitle(String collContentTitle) {
		this.collContentTitle = collContentTitle;
	}

	public String getCollContentSubtitle() {
		return collContentSubtitle;
	}

	public void setCollContentSubtitle(String collContentSubtitle) {
		this.collContentSubtitle = collContentSubtitle;
	}

	public String getCollContentLogo() {
		return collContentLogo;
	}

	public void setCollContentLogo(String collContentLogo) {
		this.collContentLogo = collContentLogo;
	}

}
