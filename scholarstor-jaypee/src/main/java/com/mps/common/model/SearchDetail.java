package com.mps.common.model;

import java.io.Serializable;
import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({ "publisherId" })
public class SearchDetail implements Serializable {
	private static final long serialVersionUID = -365914037314175710L;
	private long _version_;
	private String title;
	private String id;
	private String description;
	private String[] subject;
	private String[] author;
	private String articleType;
	private String subjectCategory;
	private String publisher_id;
	private String publisherName;
	private String issn;
	private String eissn;
	private String volume;
	private String issue;
	private String first_page;
	private String last_page;

	private String totalPage;

	private String jtitle;
	private String[] content;
	private String[] keywords;

	private String pub_date;
	private String[] type;

	private String[] journalName;
	private String jCode;

	/*
	 * public SearchDetail() {
	 * setTotalPage(""+addResult(Integer.parseInt(this.first_page),
	 * Integer.parseInt(this.last_page))); }
	 * 
	 * public int addResult(int first_page, int last_page) { return last_page -
	 * first_page; }
	 */

	public String[] getType() {

		if (type != null) {
			return Arrays.copyOf(type, type.length);
		} else {
			return null;
		}
	}

	public String getjCode() {
		return jCode;
	}

	public void setjCode(String jCode) {
		this.jCode = jCode;
	}

	public String[] getJournalName() {
		if (journalName != null) {
			return Arrays.copyOf(journalName, journalName.length);
		} else {
			return null;
		}
	}

	public void setJournalName(String[] journalName) {
		this.journalName = Arrays.copyOf(journalName, journalName.length);
	}

	public void setType(String[] type) {
		this.type = Arrays.copyOf(type, type.length);

	}

	public long get_version_() {
		return _version_;
	}

	public void set_version_(long _version_) {
		this._version_ = _version_;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String[] getSubject() {
		if (subject != null) {
			return Arrays.copyOf(subject, subject.length);
		} else {
			return null;
		}
	}

	public void setSubject(String[] subject) {
		this.subject = Arrays.copyOf(subject, subject.length);
	}

	public String[] getAuthor() {
		if (author != null) {
			return Arrays.copyOf(author, author.length);
		} else {
			return null;
		}
	}

	public void setAuthor(String[] author) {
		this.author = Arrays.copyOf(author, author.length);
	}

	public String getArticleType() {
		return articleType;
	}

	public void setArticleType(String articleType) {
		this.articleType = articleType;
	}

	public String getSubjectCategory() {
		return subjectCategory;
	}

	public void setSubjectCategory(String subjectCategory) {
		this.subjectCategory = subjectCategory;
	}

	public String getPublisher_id() {
		return publisher_id;
	}

	public void setPublisher_id(String publisher_id) {
		this.publisher_id = publisher_id;
	}

	public String getPublisherName() {
		return publisherName;
	}

	public void setPublisherName(String publisherName) {
		this.publisherName = publisherName;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getEissn() {
		return eissn;
	}

	public void setEissn(String eissn) {
		this.eissn = eissn;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getIssue() {
		return issue;
	}

	public void setIssue(String issue) {
		this.issue = issue;
	}

	public String getJtitle() {
		return jtitle;
	}

	public void setJtitle(String jtitle) {
		this.jtitle = jtitle;
	}

	public String[] getContent() {
		if (content != null) {
			return Arrays.copyOf(content, content.length);
		} else {
			return null;
		}
	}

	public void setContent(String[] content) {
		this.content = Arrays.copyOf(content, content.length);
	}

	public String[] getKeywords() {
		if (keywords != null) {
			return Arrays.copyOf(keywords, keywords.length);
		} else {
			return null;
		}
	}

	public void setKeywords(String[] keywords) {
		this.keywords = Arrays.copyOf(keywords, keywords.length);
	}

	public String getFirst_page() {
		return first_page;
	}

	public void setFirst_page(String first_page) {
		this.first_page = first_page;
	}

	public String getLast_page() {
		return last_page;
	}

	public void setLast_page(String last_page) {
		this.last_page = last_page;
	}

	public String getPub_date() {
		return pub_date;
	}

	public void setPub_date(String pub_date) {
		this.pub_date = pub_date;
	}

	public String getTotalPage() {
		return totalPage;
	}

	public void setTotalPage(String totalPage) {
		this.totalPage = totalPage;
	}

}
