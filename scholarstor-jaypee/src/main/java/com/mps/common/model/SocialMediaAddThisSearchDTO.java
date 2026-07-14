package com.mps.common.model;

import java.io.Serializable;

public class SocialMediaAddThisSearchDTO implements Serializable {

	private static final long serialVersionUID = -6639493585058557033L;

	private String username;
	private String password;
	private String articleUrl;
	private String url;
	private String pubid;
	private String period;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getArticleUrl() {
		return articleUrl;
	}

	public void setArticleUrl(String articleUrl) {
		this.articleUrl = articleUrl;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getPubid() {
		return pubid;
	}

	public void setPubid(String pubid) {
		this.pubid = pubid;
	}

	public String getPeriod() {
		return period;
	}

	public void setPeriod(String period) {
		this.period = period;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((articleUrl == null) ? 0 : articleUrl.hashCode());
		result = prime * result + ((pubid == null) ? 0 : pubid.hashCode());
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
		SocialMediaAddThisSearchDTO other = (SocialMediaAddThisSearchDTO) obj;
		if (articleUrl == null) {
			if (other.articleUrl != null)
				return false;
		} else if (!articleUrl.equals(other.articleUrl))
			return false;
		if (pubid == null) {
			if (other.pubid != null)
				return false;
		} else if (!pubid.equals(other.pubid))
			return false;
		return true;
	}

}
