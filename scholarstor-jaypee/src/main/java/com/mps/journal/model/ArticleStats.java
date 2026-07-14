package com.mps.journal.model;

public class ArticleStats {
	private String doi;
	private String articleId;
	private Integer total_download;
	private String journalCode;
	private String journalDoi;

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getArticleId() {
		return articleId;
	}

	public void setArticleId(String articleId) {
		this.articleId = articleId;
	}

	public Integer getTotal_download() {
		return total_download;
	}

	public void setTotal_download(Integer total_download) {
		this.total_download = total_download;
	}

	public String getJournalCode() {
		return journalCode;
	}

	public void setJournalCode(String journalCode) {
		this.journalCode = journalCode;
	}

	public String getJournalDoi() {
		return journalDoi;
	}

	public void setJournalDoi(String journalDoi) {
		this.journalDoi = journalDoi;
	}

}
