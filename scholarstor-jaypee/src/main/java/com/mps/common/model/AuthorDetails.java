package com.mps.common.model;

import java.io.Serializable;

public class AuthorDetails implements Serializable {
	private static final long serialVersionUID = -5919327140827277498L;
	
	private String author;
	private String email;
	private String phonenumber;
	private String title;
	private String settingvalue;
	
		public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhonenumber() {
		return phonenumber;
	}
	public void setPhonenumber(String phonenumber) {
		this.phonenumber = phonenumber;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getSettingvalue() {
		return settingvalue;
	}
	public void setSettingvalue(String settingvalue) {
		this.settingvalue = settingvalue;
	}
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}	
	
}

