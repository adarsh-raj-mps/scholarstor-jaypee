package com.mps.common.util;

public class Data {

	private Integer news_id;
	private Integer user_id;

	public Data(int userid, Integer newsid) {
		this.news_id = newsid;
		this.user_id = userid;
	}

	public Integer getNews_id() {
		return news_id;
	}

	public void setNews_id(Integer news_id) {
		this.news_id = news_id;
	}

	public Integer getUser_id() {
		return user_id;
	}

	public void setUser_id(Integer user_id) {
		this.user_id = user_id;
	}

	@Override
	public String toString() {
		return "Data [news_id=" + news_id + ", user_id=" + user_id + "]";
	}

}
