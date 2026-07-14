package com.mps.ciplamed.model;

import java.io.Serializable;

public class Speciality implements Serializable {
	private static final long serialVersionUID = 3950066625574002039L;

	private Long specialityId;
	private String specialityName;
	private String specialityLogo;

	public Long getSpecialityId() {
		return specialityId;
	}

	public void setSpecialityId(Long specialityId) {
		this.specialityId = specialityId;
	}

	public String getSpecialityName() {
		return specialityName;
	}

	public void setSpecialityName(String specialityName) {
		this.specialityName = specialityName;
	}

	public String getSpecialityLogo() {
		return specialityLogo;
	}

	public void setSpecialityLogo(String specialityLogo) {
		this.specialityLogo = specialityLogo;
	}

}
