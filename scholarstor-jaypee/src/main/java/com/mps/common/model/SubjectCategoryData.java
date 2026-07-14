package com.mps.common.model;

import java.io.Serializable;

public class SubjectCategoryData implements Serializable, Comparable<SubjectCategoryData> {

	private static final long serialVersionUID = 7198129516373863848L;

	private Integer subCatId;
	private String parentSubject;
	private Long publisherId;
	private int level;
	private String subCatName;
	private String subCatCode;
	private Integer count;

	public Integer getSubCatId() {
		return subCatId;
	}

	public void setSubCatId(Integer subCatId) {
		this.subCatId = subCatId;
	}

	public String getParentSubject() {
		return parentSubject;
	}

	public void setParentSubject(String parentSubject) {
		this.parentSubject = parentSubject;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public String getSubCatName() {
		return subCatName;
	}

	public void setSubCatName(String subCatName) {
		this.subCatName = subCatName;
	}

	public String getSubCatCode() {
		return subCatCode;
	}

	public void setSubCatCode(String subCatCode) {
		this.subCatCode = subCatCode;
	}

	@Override
	public int compareTo(SubjectCategoryData o) {
		return this.getSubCatName().compareToIgnoreCase(o.getSubCatName());
	}

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

}
