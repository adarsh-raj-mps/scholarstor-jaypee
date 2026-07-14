package com.mps.common.model;

import java.io.Serializable;
import java.util.List;

public class Author implements Serializable {

	private static final long serialVersionUID = -3246089555073354152L;
	private Long authorId;
	private String saluation;
	private String fname;
	private String lname;
	private String mname;
	private String authorName;
	private String email;
	private String country;
	private Long articleId;
	private String aff;
	private List<String> affiliations;
	private String corresp;
	private String orcid;
	private String role;
	private String authorNameCss;
	private LabelValue uri;
	private String phonenumber;
	public String getSaluation() {
		return saluation;
	}

	public void setSaluation(String saluation) {
		this.saluation = saluation;
	}

	public String getAuthorName() {
		return authorName;
	}

	public void setAuthorName(String authorName) {
		this.authorName = authorName;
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

	public String getAff() {
		return aff;
	}

	public void setAff(String aff) {
		this.aff = aff;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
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

	public Long getAuthorId() {
		return authorId;
	}

	public void setAuthorId(Long authorId) {
		this.authorId = authorId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	public String getAuthorNameCss() {
		return authorNameCss;
	}

	public void setAuthorNameCss(String authorNameCss) {
		this.authorNameCss = authorNameCss;
	}

	public Long getArticleId() {
		return articleId;
	}

	public void setArticleId(Long articleId) {
		this.articleId = articleId;
	}

	public LabelValue getUri() {
		return uri;
	}

	public void setUri(LabelValue uri) {
		this.uri = uri;
	}

	@Override
	public String toString() {
		return "Author [fname=" + fname + ", lname=" + lname + ", authorName=" + authorName + "]";
	}

	public String getPhonenumber() {
		return phonenumber;
	}

	public void setPhonenumber(String phonenumber) {
		this.phonenumber = phonenumber;
	}

	
}
