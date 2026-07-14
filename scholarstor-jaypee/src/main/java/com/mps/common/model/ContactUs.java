package com.mps.common.model;

import java.io.Serializable;

public class ContactUs implements Serializable {
	private static final long serialVersionUID = 3832626162173359411L;

	private String name;
	private String email;
	private String phoneNumber;
	private String company;
	private String message;
	private int publisherId;
	private int createdBy;
	private String contactUsType;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(int publisherId) {
		this.publisherId = publisherId;
	}

	public int getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}

	public String getContactUsType() {
		return contactUsType;
	}

	public void setContactUsType(String contactUsType) {
		this.contactUsType = contactUsType;
	}

}
