package com.mps.common.util;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

public class News implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@JsonProperty
	private String news_id;

	@JsonProperty
	private String news_title;
	
	@JsonProperty
	private String news_subtitle;
	
	@JsonProperty
	private String subject_id;
	
	@JsonProperty
	private String subject_name;
	
	@JsonProperty
	private String category_id;
	
	@JsonProperty
	private String category_name;
	
	@JsonProperty
	private String title_image;
	
	@JsonProperty
	private String thumbnail;
	
	@JsonProperty
	private Date publish_date;
	
	@JsonProperty
	private String author_name;
	
	@JsonProperty
	private String highlights;
	
	@JsonProperty
	private String views_cnt;
	
	@JsonProperty
	private String likes_cnt;
	
	@JsonProperty
	private String video_link;
	
	@JsonProperty
	private String quote;
	
	@JsonProperty
	private String keywords;
	
	@JsonProperty
	private String created_by_user;
	
	@JsonProperty
	private String news;

	public String getNews_id() {
		return news_id;
	}
	public void setNews_id(String news_id) {
		this.news_id = news_id;
	}
	public String getNews_title() {
		return news_title;
	}
	public void setNews_title(String news_title) {
		this.news_title = news_title;
	}
	public String getNews_subtitle() {
		return news_subtitle;
	}
	public void setNews_subtitle(String news_subtitle) {
		this.news_subtitle = news_subtitle;
	}
	public String getSubject_id() {
		return subject_id;
	}
	public void setSubject_id(String subject_id) {
		this.subject_id = subject_id;
	}
	public String getSubject_name() {
		return subject_name;
	}
	public void setSubject_name(String subject_name) {
		this.subject_name = subject_name;
	}
	public String getCategory_id() {
		return category_id;
	}
	public void setCategory_id(String category_id) {
		this.category_id = category_id;
	}
	public String getCategory_name() {
		return category_name;
	}
	public void setCategory_name(String category_name) {
		this.category_name = category_name;
	}
	public String getTitle_image() {
		return title_image;
	}
	public void setTitle_image(String title_image) {
		this.title_image = title_image;
	}
	public String getThumbnail() {
		return thumbnail;
	}
	public void setThumbnail(String thumbnail) {
		this.thumbnail = thumbnail;
	}
	
	public Date getPublish_date() {
		return publish_date;
	}
	public void setPublish_date(Date publish_date) {
		this.publish_date = publish_date;
	}
	public String getAuthor_name() {
		return author_name;
	}
	public void setAuthor_name(String author_name) {
		this.author_name = author_name;
	}
	public String getHighlights() {
		return highlights;
	}
	public void setHighlights(String highlights) {
		this.highlights = highlights;
	}
	public String getViews_cnt() {
		return views_cnt;
	}
	public void setViews_cnt(String views_cnt) {
		this.views_cnt = views_cnt;
	}
	public String getLikes_cnt() {
		return likes_cnt;
	}
	public void setLikes_cnt(String likes_cnt) {
		this.likes_cnt = likes_cnt;
	}
	public String getVideo_link() {
		return video_link;
	}
	public void setVideo_link(String video_link) {
		this.video_link = video_link;
	}
	public String getQuote() {
		return quote;
	}
	public void setQuote(String quote) {
		this.quote = quote;
	}
	public String getKeywords() {
		return keywords;
	}
	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}
	public String getCreated_by_user() {
		return created_by_user;
	}
	public void setCreated_by_user(String created_by_user) {
		this.created_by_user = created_by_user;
	}
	public String getNews() {
		return news;
	}
	public void setNews(String news) {
		this.news = news;
	}
	@Override
	public String toString() {
		return "Data [news_id=" + news_id + ", news_title=" + news_title + ", news_subtitle=" + news_subtitle
				+ ", subject_id=" + subject_id + ", subject_name=" + subject_name + ", category_id=" + category_id
				+ ", category_name=" + category_name + ", title_image=" + title_image + ", thumbnail=" + thumbnail
				+ ", publish_date=" + publish_date + ", author_name=" + author_name + ", highlights=" + highlights
				+ ", views_cnt=" + views_cnt + ", likes_cnt=" + likes_cnt + ", video_link=" + video_link + ", quote="
				+ quote + ", keywords=" + keywords + ", created_by_user=" + created_by_user + ", news=" + news + "]";
	}
	
	
}