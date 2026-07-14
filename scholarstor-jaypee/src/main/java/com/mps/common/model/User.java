package com.mps.common.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mps.journal.model.SubscriptionOrderDTO;

/**
 * This class represents the basic "user" object in ScholarStor that allows for
 * authentication and user management. It implements Spring Security's UserDetails interface.
 *
 */

public class User extends BaseObject implements Serializable, UserDetails {
	private static final long serialVersionUID = 3832626162173359411L;
	private Long userId;
	private int createdBy; // required
	private String username; // required
	private String password; // required
	private String confirmPassword; // required
	private String passwordHint;
	private String firstName; // required
	private String lastName; // required
	private String gender;
	private String email; // required; unique
	private String phoneNumber;
	private String website;
	private Address address = new Address();
	private LocalDateTime dateLastEmail;
	private LocalDateTime dateRegistered;
	private LocalDateTime dateValidated;
	private LocalDateTime dateLastLogin;
	private Set<Role> roles = new HashSet<>();
	private boolean enabled;
	private boolean accountExpired;
	private boolean accountLocked;
	private boolean credentialsExpired;
	private String currentPassword;
	private String newPassword;
	private String confirmNewPassword;
	private int updatedBy;
	private SubscriptionOrderDTO subscriptionOrderDTO;
	private String encryptedPassword;
	private String socialUser;
	private String userType;
	private String firstloginStatus;

	/* Social provider value : facebook, google, twitter */
	private String socialProvider;
	/* Social provider user id. */
	private String socialProviderUserId;
	private String migratedId;
	private String token;
	private String isCiplaUser;
	private String speciality;

	/*Variables for sunpharma*/
	private String scCode;
	private String headQuarter;
	private String region;

	private String customerType;
	private PaymentDetailsDTO paymentDetailsDTO;
    private String approved;
    private String active ;
    
    private String country;
    private String state;
    private String city;
    private Integer cityId;
    private Integer stateId;
    private Integer pinCode;
    private String qualification;
    private String mciRegno;
    private String glenMarkEmpID;
	
    public String getQualification() {
		return qualification;
	}

	public void setQualification(String qualification) {
		this.qualification = qualification;
	}

	public String getMciRegno() {
		return mciRegno;
	}

	public void setMciRegno(String mciRegno) {
		this.mciRegno = mciRegno;
	}

	public Integer getPinCode() {
		return pinCode;
	}

	public void setPinCode(Integer pinCode) {
		this.pinCode = pinCode;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getState() {
		return state;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public void setState(String state) {
		this.state = state;
	}

    
	public String getCurrentPassword() {
		return currentPassword;
	}

	public void setCurrentPassword(String currentPassword) {
		this.currentPassword = currentPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getConfirmNewPassword() {
		return confirmNewPassword;
	}

	public void setConfirmNewPassword(String confirmNewPassword) {
		this.confirmNewPassword = confirmNewPassword;
	}

	/**
	 * Default constructor - creates a new instance with no values set.
	 */
	public User() {
	}

	public User(String newPassword, String confirmNewPassword) {
		this.newPassword = newPassword;
		this.confirmNewPassword = confirmNewPassword;
	}

	/**
	 * Create a new instance and set the username.
	 *
	 * @param username
	 *            login name for user.
	 */
	public User(final String username) {
		this.username = username;
	}

	/**
	 * @return the user_id
	 */
	public Long getUserId() {
		return userId;
	}

	/**
	 * @param user_id
	 *            the user_id to set
	 */
	public void setUserId(Long userId) {
		this.userId = userId;
	}

	/**
	 * @return the created_by
	 */
	public int getCreatedBy() {
		return createdBy;
	}

	/**
	 * @param created_by
	 *            the created_by to set
	 */
	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}

	/**
	 * @return the dateLastEmail
	 */
	public LocalDateTime getDateLastEmail() {
		return dateLastEmail;
	}

	/**
	 * @param dateLastEmail
	 *            the dateLastEmail to set
	 */
	public void setDateLastEmail(LocalDateTime dateLastEmail) {
		this.dateLastEmail = dateLastEmail;
	}

	/**
	 * @return the dateRegistered
	 */
	public LocalDateTime getDateRegistered() {
		return dateRegistered;
	}

	/**
	 * @param dateRegistered
	 *            the dateRegistered to set
	 */
	public void setDateRegistered(LocalDateTime dateRegistered) {
		this.dateRegistered = dateRegistered;
	}

	/**
	 * @return the dateValidated
	 */
	public LocalDateTime getDateValidated() {
		return dateValidated;
	}

	/**
	 * @param dateValidated
	 *            the dateValidated to set
	 */
	public void setDateValidated(LocalDateTime dateValidated) {
		this.dateValidated = dateValidated;
	}

	/**
	 * @return the dateLastLogin
	 */
	public LocalDateTime getDateLastLogin() {
		return dateLastLogin;
	}

	/**
	 * @param dateLastLogin
	 *            the dateLastLogin to set
	 */
	public void setDateLastLogin(LocalDateTime dateLastLogin) {
		this.dateLastLogin = dateLastLogin;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public String getPassword() {
		return password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}

	public String getPasswordHint() {
		return passwordHint;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public String getEmail() {
		return email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public String getWebsite() {
		return website;
	}

	/**
	 * Returns the full name.
	 *
	 * @return firstName + ' ' + lastName
	 */
	public String getFullName() {
		return firstName + ' ' + lastName;
	}

	public Address getAddress() {
		return address;
	}

	public Set<Role> getRoles() {
		return roles;
	}

	/**
	 * Convert user roles to LabelValue objects for convenience.
	 *
	 * @return a list of LabelValue objects with role information
	 */
	public List<LabelValue> getRoleList() {
		List<LabelValue> userRoles = new ArrayList<>();

		if (this.roles != null) {
			for (Role role : roles) {
				// convert the user's roles to LabelValue Objects
				userRoles.add(new LabelValue(role.getRoleName(), role.getRoleName()));
			}
		}

		return userRoles;
	}

	/**
	 * Adds a role for the user
	 *
	 * @param role
	 *            the fully instantiated role
	 */
	public void addRole(Role role) {
		getRoles().add(role);
	}

	/**
	 * @return GrantedAuthority[] an array of roles.
	 * @see org.springframework.security.core.userdetails.UserDetails#getAuthorities()
	 */
	@Override
	public Set<GrantedAuthority> getAuthorities() {
		Set<GrantedAuthority> authorities = new LinkedHashSet<GrantedAuthority>();
		authorities.addAll(roles);
		return authorities;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}

	public boolean isAccountExpired() {
		return accountExpired;
	}

	/**
	 * @see org.springframework.security.core.userdetails.UserDetails#isAccountNonExpired()
	 * @return true if account is still active
	 */
	@Override
	public boolean isAccountNonExpired() {
		return !isAccountExpired();
	}

	public boolean isAccountLocked() {
		return accountLocked;
	}

	/**
	 * @see org.springframework.security.core.userdetails.UserDetails#isAccountNonLocked()
	 * @return false if account is locked
	 */
	@Override
	public boolean isAccountNonLocked() {
		return !isAccountLocked();
	}

	public boolean isCredentialsExpired() {
		return credentialsExpired;
	}

	/**
	 * @see org.springframework.security.core.userdetails.UserDetails#isCredentialsNonExpired()
	 * @return true if credentials haven't expired
	 */
	@Override
	public boolean isCredentialsNonExpired() {
		return !credentialsExpired;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setPasswordHint(String passwordHint) {
		this.passwordHint = passwordHint;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public void setWebsite(String website) {
		this.website = website;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public void setRoles(Set<Role> roles) {
		this.roles = roles;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public void setAccountExpired(boolean accountExpired) {
		this.accountExpired = accountExpired;
	}

	public void setAccountLocked(boolean accountLocked) {
		this.accountLocked = accountLocked;
	}

	public void setCredentialsExpired(boolean credentialsExpired) {
		this.credentialsExpired = credentialsExpired;
	}

	public int getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(int updatedBy) {
		this.updatedBy = updatedBy;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof User)) {
			return false;
		}

		final User user = (User) o;

		return !(username != null ? !username.equals(user.getUsername()) : user.getUsername() != null);

	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int hashCode() {
		return (username != null ? username.hashCode() : 0);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String toString() {
		return "User [userId=" + userId + ", createdBy=" + createdBy + ", username=" + username + ", password="
				+ password + ", confirmPassword=" + confirmPassword + ", passwordHint=" + passwordHint + ", firstName="
				+ firstName + ", lastName=" + lastName + ", gender=" + gender + ", email=" + email + ", phoneNumber="
				+ phoneNumber + ", website=" + website + ", address=" + address + ", dateLastEmail=" + dateLastEmail
				+ ", dateRegistered=" + dateRegistered + ", dateValidated=" + dateValidated + ", dateLastLogin="
				+ dateLastLogin + ", roles=" + roles + ", enabled=" + enabled + ", accountExpired=" + accountExpired
				+ ", accountLocked=" + accountLocked + ", credentialsExpired=" + credentialsExpired
				+ ", currentPassword=" + currentPassword + ", newPassword=" + newPassword + ", confirmNewPassword="
				+ confirmNewPassword + ", updatedBy=" + updatedBy + ", subscriptionOrderDTO=" + subscriptionOrderDTO
				+ ", encryptedPassword=" + encryptedPassword + ", socialUser=" + socialUser + ", userType=" + userType
				+ ", firstloginStatus=" + firstloginStatus + ", socialProvider=" + socialProvider
				+ ", socialProviderUserId=" + socialProviderUserId + ", migratedId=" + migratedId + ", token=" + token
				+ ", isCiplaUser=" + isCiplaUser + ", speciality=" + speciality + ", scCode=" + scCode
				+ ", headQuarter=" + headQuarter + ", region=" + region + ", customerType=" + customerType
				+ ", paymentDetailsDTO=" + paymentDetailsDTO + ", approved=" + approved + ", active=" + active
				+ ", country=" + country + ", state=" + state + ", city=" + city + ", cityId=" + cityId + ", stateId=" + stateId + ", pinCode=" + pinCode + ", qualification=" + qualification + ", mciRegno=" + mciRegno + "]";
	}

	public SubscriptionOrderDTO getSubscriptionOrderDTO() {
		return subscriptionOrderDTO;
	}

	public void setSubscriptionOrderDTO(SubscriptionOrderDTO subscriptionOrderDTO) {
		this.subscriptionOrderDTO = subscriptionOrderDTO;
	}

	public String getEncryptedPassword() {
		return encryptedPassword;
	}

	public void setEncryptedPassword(String encryptedPassword) {
		this.encryptedPassword = encryptedPassword;
	}

	public String getSocialUser() {
		return socialUser;
	}

	public void setSocialUser(String socialUser) {
		this.socialUser = socialUser;
	}

	public String getSocialProvider() {
		return socialProvider;
	}

	public void setSocialProvider(String socialProvider) {
		this.socialProvider = socialProvider;
	}

	public String getSocialProviderUserId() {
		return socialProviderUserId;
	}

	public void setSocialProviderUserId(String socialProviderUserId) {
		this.socialProviderUserId = socialProviderUserId;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getMigratedId() {
		return migratedId;
	}

	public void setMigratedId(String migratedId) {
		this.migratedId = migratedId;
	}

	public PaymentDetailsDTO getPaymentDetailsDTO() {
		return paymentDetailsDTO;
	}

	public void setPaymentDetailsDTO(PaymentDetailsDTO paymentDetailsDTO) {
		this.paymentDetailsDTO = paymentDetailsDTO;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getIsCiplaUser() {
		return isCiplaUser;
	}

	public void setIsCiplaUser(String isCiplaUser) {
		this.isCiplaUser = isCiplaUser;
	}

	public String getSpeciality() {
		return speciality;
	}

	public void setSpeciality(String speciality) {
		this.speciality = speciality;
	}

	public String getFirstloginStatus() {
		return firstloginStatus;
	}

	public void setFirstloginStatus(String firstloginStatus) {
		this.firstloginStatus = firstloginStatus;
	}

	public String getScCode() {
		return scCode;
	}

	public void setScCode(String scCode) {
		this.scCode = scCode;
	}

	public String getHeadQuarter() {
		return headQuarter;
	}

	public void setHeadQuarter(String headQuarter) {
		this.headQuarter = headQuarter;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	public String getApproved() {
		return approved;
	}

	public void setApproved(String approved) {
		this.approved = approved;
	}

	public String getActive() {
		return active;
	}

	public void setActive(String active) {
		this.active = active;
	}

	public Integer getCityId() {
		return cityId;
	}

	public void setCityId(Integer cityId) {
		this.cityId = cityId;
	}

	public Integer getStateId() {
		return stateId;
	}

	public void setStateId(Integer stateId) {
		this.stateId = stateId;
	}

	public String getGlenMarkEmpID() {
		return glenMarkEmpID;
	}

	public void setGlenMarkEmpID(String glenMarkEmpID) {
		this.glenMarkEmpID = glenMarkEmpID;
	}
	

}
