package com.mps.common.model;

import java.io.Serializable;
import java.util.List;

import com.mps.journal.model.Subscription;

public class Institute implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 8124405062506849485L;
	private String instituteName;
	private String instituteCode;
	private String instituteId;
	private String instituteLogo;
	private String status;
	private String openAthensId;
	private String shibbolethEntityId;
	private Address address;
	private List<Subscription> subscriptions;
	private String openUrl;
	private String openUrlLogo;
	private String displayName;
	private String belongsConsortia;
	private String mcqStatus;

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public String getInstituteName() {
		return instituteName;
	}

	public void setInstituteName(String instituteName) {
		this.instituteName = instituteName;
	}

	public String getInstituteId() {
		return instituteId;
	}

	public void setInstituteId(String instituteId) {
		this.instituteId = instituteId;
	}

	public String getInstituteLogo() {
		return instituteLogo;
	}

	public void setInstituteLogo(String instituteLogo) {
		this.instituteLogo = instituteLogo;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public List<Subscription> getSubscriptions() {
		return subscriptions;
	}

	public void setSubscriptions(List<Subscription> subscriptions) {
		this.subscriptions = subscriptions;
	}

	public String getOpenAthensId() {
		return openAthensId;
	}

	public void setOpenAthensId(String openAthensId) {
		this.openAthensId = openAthensId;
	}

	public String getShibbolethEntityId() {
		return shibbolethEntityId;
	}

	public void setShibbolethEntityId(String shibbolethEntityId) {
		this.shibbolethEntityId = shibbolethEntityId;
	}

	public String getOpenUrl() {
		return openUrl;
	}

	public void setOpenUrl(String openUrl) {
		this.openUrl = openUrl;
	}

	public String getOpenUrlLogo() {
		return openUrlLogo;
	}

	public void setOpenUrlLogo(String openUrlLogo) {
		this.openUrlLogo = openUrlLogo;
	}

	public String getInstituteCode() {
		return instituteCode;
	}

	public void setInstituteCode(String instituteCode) {
		this.instituteCode = instituteCode;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getBelongsConsortia() {
		return belongsConsortia;
	}

	public void setBelongsConsortia(String belongsConsortia) {
		this.belongsConsortia = belongsConsortia;
	}

	public String getMcqStatus() {
		return mcqStatus;
	}

	public void setMcqStatus(String mcqStatus) {
		this.mcqStatus = mcqStatus;
	}
	

}
