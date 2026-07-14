package com.mps.common.model;

import java.io.Serializable;

public class Newsletter implements Serializable {

	private static final long serialVersionUID = 2691670545816168302L;

	private String newsletterId;
	private String userName;
	private String emailId;
	private String isCiplaUser;
	private String status;

	public String getNewsletterId() {
		return newsletterId;
	}

	public void setNewsletterId(String newsletterId) {
		this.newsletterId = newsletterId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String isCiplaUser() {
		return isCiplaUser;
	}

	public void setCiplaUser(String isCiplaUser) {
		this.isCiplaUser = isCiplaUser;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

}
