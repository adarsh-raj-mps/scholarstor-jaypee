package com.mps.book.model;

import java.io.Serializable;
import java.util.List;

import com.mps.common.model.LabelValue;

public class BookContributor implements Serializable {

	private static final long serialVersionUID = -3359856306461470683L;
	private Long authorId;
	private Long bookId;
	private String fname;
	private String lname;
	private String mname;
	private String authorName;
	private String email;
	private String country;
	private String aff;
	private List<String> affiliations;
	private String corresp;
	private String orcid;
	private String role;
	private LabelValue uri;
	private String suffix;

	public Long getAuthorId() {
		return authorId;
	}

	public void setAuthorId(Long authorId) {
		this.authorId = authorId;
	}

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public String getFname() {
		return fname;
	}

	public void setFname(String fname) {
		this.fname = fname;
	}

	public String getLname() {
		return lname;
	}

	public void setLname(String lname) {
		this.lname = lname;
	}

	public String getMname() {
		return mname;
	}

	public void setMname(String mname) {
		this.mname = mname;
	}

	public String getAuthorName() {
		return authorName;
	}

	public void setAuthorName(String authorName) {
		this.authorName = authorName;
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
