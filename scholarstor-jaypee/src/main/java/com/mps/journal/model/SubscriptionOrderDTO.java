package com.mps.journal.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class SubscriptionOrderDTO implements Serializable {
	private static final long serialVersionUID = -738743149924519001L;

	private String orderNumber;
	private String currency;
	private int currencyId;
	private float totalAmount;
	private String status;
	private int orderId;
	private LocalDateTime orderDate;
	private String orderPurchaseType;

	public String getOrderNumber() {
		return orderNumber;
	}

	public void setOrderNumber(String orderNumber) {
		this.orderNumber = orderNumber;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public float getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(float totalAmount) {
		this.totalAmount = totalAmount;
	}

	public int getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(int currenctId) {
		this.currencyId = currenctId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public String getOrderPurchaseType() {
		return orderPurchaseType;
	}

	public void setOrderPurchaseType(String orderPurchaseType) {
		this.orderPurchaseType = orderPurchaseType;
	}

}
