package com.mps.common.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * This class is used to retrieve session token etc form user login API call result
 *
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public class APIUser implements Serializable {
	private static final long serialVersionUID = 8441510988204158421L;

	private String sessid;
	private String session_name;
	private String token;

	public String getSessid() {
		return sessid;
	}

	public void setSessid(String sessid) {
		this.sessid = sessid;
	}

	public String getSession_name() {
		return session_name;
	}

	public void setSession_name(String session_name) {
		this.session_name = session_name;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	@Override
	public String toString() {
		return "APIUser [sessid=" + sessid + ", session_name=" + session_name + ", token=" + token + "]";
	}

}
