package com.mps.common.model;

import java.io.Serializable;

public class PaymentGatewayDTO implements Serializable {

	private static final long serialVersionUID = -5865735444685246073L;

	private String url;
	private String customerId;
	private String transactionCurrency;
	private String transactionAmount;
	private String notes;
	private String redirectorSuccess;
	private String redirectorFailed;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getTransactionCurrency() {
		return transactionCurrency;
	}

	public void setTransactionCurrency(String transactionCurrency) {
		this.transactionCurrency = transactionCurrency;
	}

	public String getTransactionAmount() {
		return transactionAmount;
	}

	public void setTransactionAmount(String transactionAmount) {
		this.transactionAmount = transactionAmount;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public String getRedirectorSuccess() {
		return redirectorSuccess;
	}

	public void setRedirectorSuccess(String redirectorSuccess) {
		this.redirectorSuccess = redirectorSuccess;
	}

	public String getRedirectorFailed() {
		return redirectorFailed;
	}

	public void setRedirectorFailed(String redirectorFailed) {
		this.redirectorFailed = redirectorFailed;
	}

}
