package com.mps.common.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.mps.common.Constants;

/**
 * This class is used to represent an address with address, city, province and
 * postal-code information.
 * 
 * @author Deepak Garg
 */
@Embeddable
public class Address extends BaseObject implements Serializable {
	private static final long serialVersionUID = 3617859655330969141L;
	private String address;
	private String city;
	private String locales;
	private String country;
	private String postalCode;

	@Column(length = Constants.ADDRESS_LENGTH)
	public String getAddress() {
		return address;
	}

	@Column(length = Constants.ADDRESS_CITY_LENGTH)
	public String getCity() {
		return city;
	}

	@Column(length = Constants.ADDRESS_LOCALE)
	public String getLocales() {
		return locales;
	}

	@Column(length = Constants.ADDRESS_COUNTRY)
	public String getCountry() {
		return country;
	}

	@Column(name = "postal_code", length = Constants.ADDRESS_POSTAL_CODE)
	public String getPostalCode() {
		return postalCode;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public void setLocales(String locales) {
		this.locales = locales;
	}

	/**
	 * Overridden equals method for object comparison. Compares based on
	 * hashCode.
	 * 
	 * @param o
	 *            Object to compare
	 * @return true/false based on hashCode
	 */
	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Address)) {
			return false;
		}

		final Address address1 = (Address) o;

		return this.hashCode() == address1.hashCode();
	}

	/**
	 * Overridden hashCode method - compares on address, city, province, country
	 * and postal code.
	 * 
	 * @return hashCode
	 */
	@Override
	public int hashCode() {
		int result;
		final int MULTIPLYINTEGER = 29;
		result = (address != null ? address.hashCode() : 0);
		result = MULTIPLYINTEGER * result + (city != null ? city.hashCode() : 0);
		result = MULTIPLYINTEGER * result + (locales != null ? locales.hashCode() : 0);
		result = MULTIPLYINTEGER * result + (country != null ? country.hashCode() : 0);
		result = MULTIPLYINTEGER * result + (postalCode != null ? postalCode.hashCode() : 0);
		return result;
	}

	/**
	 * Returns a multi-line String with key=value pairs.
	 * 
	 * @return a String representation of this class.
	 */
	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE).append("country", this.country).append("address", this.address).append("locales", this.locales).append("postalCode", this.postalCode).append("city", this.city).toString();
	}
}
