package com.mps.common.model;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.mps.common.model.LabelValue;

public class Contributor implements Serializable {

	private static final long serialVersionUID = -3359856306461470683L;
	private Long bookId;
	private Long chapterId;
	private Long contributorId;
	private String saluation;
	private String firstName;
	private String lastName;
	private String middleName;
	private String email;
	private String country;
	private String aff;
	private List<String> affiliations;
	private String corresp;
	private String orcid;
	private String role;
	private LabelValue uri;
	private String suffix;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public Long getChapterId() {
		return chapterId;
	}

	public void setChapterId(Long chapterId) {
		this.chapterId = chapterId;
	}

	public Long getContributorId() {
		return contributorId;
	}

	public void setContributorId(Long contributorId) {
		this.contributorId = contributorId;
	}

	public String getSaluation() {
		return saluation;
	}

	public void setSaluation(String saluation) {
		this.saluation = saluation;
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

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getAff() {
		return aff;
	}

	public void setAff(String aff) {
		this.aff = aff;
	}

	public List<String> getAffiliations() {
		return affiliations;
	}

	public void setAffiliations(List<String> affiliations) {
		this.affiliations = affiliations;
	}

	public String getCorresp() {
		return corresp;
	}

	public void setCorresp(String corresp) {
		this.corresp = corresp;
	}

	public String getOrcid() {
		return orcid;
	}

	public void setOrcid(String orcid) {
		this.orcid = orcid;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public LabelValue getUri() {
		return uri;
	}

	public void setUri(LabelValue uri) {
		this.uri = uri;
	}

	public String getSuffix() {
		return suffix;
	}

	public void setSuffix(String suffix) {
		this.suffix = suffix;
	}

}
