package com.mps.journal.model;

import java.io.Serializable;

public class JournalStats implements Serializable {

	private static final long serialVersionUID = -5919327140827277498L;

	private int journalCount;
	private int articleCount;
	private int authorCount;
	private int pagesCount;

	public int getJournalCount() {
		return journalCount;
	}

	public void setJournalCount(int journalCount) {
		this.journalCount = journalCount;
	}

	public int getArticleCount() {
		return articleCount;
	}

	public void setArticleCount(int articleCount) {
		this.articleCount = articleCount;
	}

	public int getAuthorCount() {
		return authorCount;
	}

	public void setAuthorCount(int authorCount) {
		this.authorCount = authorCount;
	}

	public int getPagesCount() {
		return pagesCount;
	}

	public void setPagesCount(int pagesCount) {
		this.pagesCount = pagesCount;
	}

}
