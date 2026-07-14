package com.mps.journal.model;

import java.io.Serializable;

public class JournalMetrics implements Serializable {

	private static final long serialVersionUID = 8216276462608842254L;
	private String jCode;
	private int volumeCount;
	private int issueCount;
	private int articleCount;
	private int referenceCount;
	private int graphicsCount;
	private int viewsCount;
	private int uniqueViewsCount;

	public String getjCode() {
		return jCode;
	}

	public void setjCode(String jCode) {
		this.jCode = jCode;
	}

	public int getVolumeCount() {
		return volumeCount;
	}

	public void setVolumeCount(int volumeCount) {
		this.volumeCount = volumeCount;
	}

	public int getIssueCount() {
		return issueCount;
	}

	public void setIssueCount(int issueCount) {
		this.issueCount = issueCount;
	}

	public int getArticleCount() {
		return articleCount;
	}

	public void setArticleCount(int articleCount) {
		this.articleCount = articleCount;
	}

	public int getReferenceCount() {
		return referenceCount;
	}

	public void setReferenceCount(int referenceCount) {
		this.referenceCount = referenceCount;
	}

	public int getGraphicsCount() {
		return graphicsCount;
	}

	public void setGraphicsCount(int graphicsCount) {
		this.graphicsCount = graphicsCount;
	}

	public int getViewsCount() {
		return viewsCount;
	}

	public void setViewsCount(int viewsCount) {
		this.viewsCount = viewsCount;
	}

	public int getUniqueViewsCount() {
		return uniqueViewsCount;
	}

	public void setUniqueViewsCount(int uniqueViewsCount) {
		this.uniqueViewsCount = uniqueViewsCount;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((jCode == null) ? 0 : jCode.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		JournalMetrics other = (JournalMetrics) obj;
		if (jCode == null) {
			if (other.jCode != null)
				return false;
		} else if (!jCode.equals(other.jCode))
			return false;
		return true;
	}

}
