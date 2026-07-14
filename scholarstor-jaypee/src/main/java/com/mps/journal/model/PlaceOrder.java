package com.mps.journal.model;

import java.io.Serializable;

public class PlaceOrder implements Serializable{
	private static final long serialVersionUID = 8694234561334931831L;

	private long publisherId;
	private String userId;
	private String customerType;
	private String invoiceCode;
	private String orderId;
	private String title;
	private String firstName;
	private String lastName;
	private String address;
	private String city;
	private String zip;
	private String state;
	private String country;
	private String email;
	private String currencySymbol;
	private String subTotal;
	private String contactNumber;
	private String delvAddress;
	private String delvCity;
	private String delvZip;
	private String delvState;
	private String delvCountry;
	private String delvEmail;	
	private String delvContactNumber;
	private String delvMobile;	
	private String orderExpired;
	private String updatedBy;
	private String registrationId;
	private String deliveryPersonname;
	
	public String getCurrencySymbol() {
		return currencySymbol;
	}

	public void setCurrencySymbol(String currencySymbol) {
		this.currencySymbol = currencySymbol;
	}

	public String getSubTotal() {
		return subTotal;
	}

	public void setSubTotal(String subTotal) {
		this.subTotal = subTotal;
	}

	public long getPublisherId() {
		return publisherId;
	}

	public void setPublisherId(long publisherId) {
		this.publisherId = publisherId;
	}

	
	
	public PlaceOrder() {
		super();
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	public String getInvoiceCode() {
		return invoiceCode;
	}

	public void setInvoiceCode(String invoiceCode) {
		this.invoiceCode = invoiceCode;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getZip() {
		return zip;
	}

	public void setZip(String zip) {
		this.zip = zip;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getContactNumber() {
		return contactNumber;
	}

	public void setContactNumber(String contactNumber) {
		this.contactNumber = contactNumber;
	}

	public String getDelvAddress() {
		return delvAddress;
	}

	public void setDelvAddress(String delvAddress) {
		this.delvAddress = delvAddress;
	}

	public String getDelvCity() {
		return delvCity;
	}

	public void setDelvCity(String delvCity) {
		this.delvCity = delvCity;
	}

	public String getDelvZip() {
		return delvZip;
	}

	public void setDelvZip(String delvZip) {
		this.delvZip = delvZip;
	}

	public String getDelvState() {
		return delvState;
	}

	public void setDelvState(String delvState) {
		this.delvState = delvState;
	}

	public String getDelvCountry() {
		return delvCountry;
	}

	public void setDelvCountry(String delvCountry) {
		this.delvCountry = delvCountry;
	}

	public String getDelvEmail() {
		return delvEmail;
	}

	public void setDelvEmail(String delvEmail) {
		this.delvEmail = delvEmail;
	}

	public String getDelvContactNumber() {
		return delvContactNumber;
	}

	public void setDelvContactNumber(String delvContactNumber) {
		this.delvContactNumber = delvContactNumber;
	}

	public String getDelvMobile() {
		return delvMobile;
	}

	public void setDelvMobile(String delvMobile) {
		this.delvMobile = delvMobile;
	}

	public String getOrderExpired() {
		return orderExpired;
	}

	public void setOrderExpired(String orderExpired) {
		this.orderExpired = orderExpired;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String getRegistrationId() {
		return registrationId;
	}

	public void setRegistrationId(String registrationId) {
		this.registrationId = registrationId;
	}

	public String getDeliveryPersonname() {
		return deliveryPersonname;
	}

	public void setDeliveryPersonname(String deliveryPersonname) {
		this.deliveryPersonname = deliveryPersonname;
	}
	
	
}
