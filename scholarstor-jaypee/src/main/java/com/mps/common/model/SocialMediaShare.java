package com.mps.common.model;

import java.io.Serializable;

public class SocialMediaShare implements Serializable {

	private static final long serialVersionUID = -6004990797696074935L;

	private String shares;
	private String service;

	public String getShares() {
		return shares;
	}

	public void setShares(String shares) {
		this.shares = shares;
	}

	public String getService() {
		return service;
	}

	public void setService(String service) {
		this.service = service;
	}

}
