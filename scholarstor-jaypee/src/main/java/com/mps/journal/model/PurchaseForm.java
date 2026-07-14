package com.mps.journal.model;

import java.io.Serializable;

public class PurchaseForm implements Serializable {

	private static final long serialVersionUID = -239600159498273253L;
	
	private String title;
	private String firstName;
	private String lastName;
	private String userName;
	private String addressOne;
	private String addressTwo;
	private String addressThree;
	private String city;
	private String state;
	private String country;
	private String zipCode;
	private String email;
	private String confirmEmail;
	private String telephone;
	private String fax;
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
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getAddressOne() {
		return addressOne;
	}
	public void setAddressOne(String addressOne) {
		this.addressOne = addressOne;
	}
	public String getAddressTwo() {
		return addressTwo;
	}
	public void setAddressTwo(String addressTwo) {
		this.addressTwo = addressTwo;
	}
	public String getAddressThree() {
		return addressThree;
	}
	public void setAddressThree(String addressThree) {
		this.addressThree = addressThree;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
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
	public String getZipCode() {
		return zipCode;
	}
	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getConfirmEmail() {
		return confirmEmail;
	}
	public void setConfirmEmail(String confirmEmail) {
		this.confirmEmail = confirmEmail;
	}
	public String getTelephone() {
		return telephone;
	}
	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}
	public String getFax() {
		return fax;
	}
	public void setFax(String fax) {
		this.fax = fax;
	}
	@Override
	public String toString() {
		return "PurchaseForm [title=" + title + ", firstName=" + firstName + ", lastName=" + lastName + ", userName="
				+ userName + ", addressOne=" + addressOne + ", addressTwo=" + addressTwo + ", addressThree="
				+ addressThree + ", city=" + city + ", state=" + state + ", country=" + country + ", zipCode=" + zipCode
				+ ", email=" + email + ", confirmEmail=" + confirmEmail + ", telephone=" + telephone + ", fax=" + fax
				+ "]";
	}
	
	
}
