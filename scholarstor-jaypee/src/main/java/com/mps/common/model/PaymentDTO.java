package com.mps.common.model;

import java.io.Serializable;

public class PaymentDTO implements Serializable {

	private static final long serialVersionUID = -5865735444685246073L;

	private String CustomerID;
	private Long TransactionCurrency;
	private Double TransactionAmount;
	private String Notes;
	private String RedirectorSuccess;
	private String RedirectorFailed;

	public String getCustomerID() {
		return CustomerID;
	}

	public void setCustomerID(String customerID) {
		CustomerID = customerID;
	}

	public Long getTransactionCurrency() {
		return TransactionCurrency;
	}

	public void setTransactionCurrency(Long transactionCurrency) {
		TransactionCurrency = transactionCurrency;
	}

	public Double getTransactionAmount() {
		return TransactionAmount;
	}

	public void setTransactionAmount(Double transactionAmount) {
		TransactionAmount = transactionAmount;
	}

	public String getNotes() {
		return Notes;
	}

	public void setNotes(String notes) {
		Notes = notes;
	}

	public String getRedirectorSuccess() {
		return RedirectorSuccess;
	}

	public void setRedirectorSuccess(String redirectorSuccess) {
		RedirectorSuccess = redirectorSuccess;
	}

	public String getRedirectorFailed() {
		return RedirectorFailed;
	}

	public void setRedirectorFailed(String redirectorFailed) {
		RedirectorFailed = redirectorFailed;
	}

}
