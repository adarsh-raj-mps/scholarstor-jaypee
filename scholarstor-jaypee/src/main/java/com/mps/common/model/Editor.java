package com.mps.common.model;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class Editor implements Serializable {

	private static final long serialVersionUID = -1280079984071534910L;

	private Long publisherId;
	private Long editorId;
	private Long journalId;
	private String journalCode;
	private String journalTitle;
	private String title;
	private String firstName;
	private String middleName;
	private String lastName;
	private int editorTypeSeqNo;
	private Long editorTypeId;
	private String editorType;
	private String designation;
	private String institute;
	private String email;
	private String url;
	private String editorImage;
	private String phone;
	private String mailingAddress;
	private String orcid;
	private String fieldsOfInterest;
	private String recentPublications;
	private String biography;
	private String organisationDivision;
	private String qualification;
	private List<String> InstituteListAffs;

	public Long getEditorId() {
		return editorId;
	}

	public void setEditorId(Long editorId) {
		this.editorId = editorId;
	}

	public Long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(Long publisherId) {
		this.publisherId = publisherId;
	}

	public Long getJournalId() {
		return journalId;
	}

	public void setJournalId(Long journalId) {
		this.journalId = journalId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public int getEditorTypeSeqNo() {
		return editorTypeSeqNo;
	}

	public void setEditorTypeSeqNo(int editorTypeSeqNo) {
		this.editorTypeSeqNo = editorTypeSeqNo;
	}

	public Long getEditorTypeId() {
		return editorTypeId;
	}

	public void setEditorTypeId(Long editorTypeId) {
		this.editorTypeId = editorTypeId;
	}

	public String getEditorType() {
		return editorType;
	}

	public void setEditorType(String editorType) {
		this.editorType = editorType;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getInstitute() {
		return institute;
	}

	public void setInstitute(String institute) {
		this.institute = institute;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getEditorImage() {
		return editorImage;
	}

	public void setEditorImage(String editorImage) {
		this.editorImage = editorImage;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getMailingAddress() {
		return mailingAddress;
	}

	public void setMailingAddress(String mailingAddress) {
		this.mailingAddress = mailingAddress;
	}

	public String getOrcid() {
		return orcid;
	}

	public void setOrcid(String orcid) {
		this.orcid = orcid;
	}

	public String getFieldsOfInterest() {
		return fieldsOfInterest;
	}

	public void setFieldsOfInterest(String fieldsOfInterest) {
		this.fieldsOfInterest = fieldsOfInterest;
	}

	public String getRecentPublications() {
		return recentPublications;
	}

	public void setRecentPublications(String recentPublications) {
		this.recentPublications = recentPublications;
	}

	public String getBiography() {
		return biography;
	}

	public void setBiography(String biography) {
		this.biography = biography;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getJournalTitle() {
		return journalTitle;
	}

	public void setJournalTitle(String journalTitle) {
		this.journalTitle = journalTitle;
	}

	public String getOrganisationDivision() {
		return organisationDivision;
	}

	public void setOrganisationDivision(String organisationDivision) {
		this.organisationDivision = organisationDivision;
	}

	public String getQualification() {
		return qualification;
	}

	public void setQualification(String qualification) {
		this.qualification = qualification;
	}

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public List<String> getInstituteListAffs() {
		return InstituteListAffs;
	}

	public void setInstituteListAffs(List<String> instituteListAffs) {
		InstituteListAffs = instituteListAffs;
	}
	
	public String getDisplayName() {
		String displayName = "";
		if (StringUtils.isNotBlank(lastName)) {
			displayName = lastName;
		}
		if (StringUtils.isNotBlank(firstName)) {
			displayName = displayName + " " + firstName;
		}
		if (StringUtils.isNotBlank(middleName)) {
			displayName = displayName + " " + middleName;
		}
		return displayName.trim();
	}
}
