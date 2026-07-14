package com.mps.common.model;

import java.io.Serializable;

public class FacebookModel implements Serializable {

	private static final long serialVersionUID = 1L;

	private String message;
	private String id;
	private String created_time;

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCreated_time() {
		return created_time;
	}

	public void setCreated_time(String created_time) {
		this.created_time = created_time;
	}

}
