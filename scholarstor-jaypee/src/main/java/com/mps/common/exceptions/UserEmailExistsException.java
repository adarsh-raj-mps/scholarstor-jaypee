package com.mps.common.exceptions;

/**
 * An exception that is thrown while saving user if email already exists.
 * 
 */
public class UserEmailExistsException extends Exception {
	private static final long serialVersionUID = 6801417828826596720L;

	/**
	 * Constructor for UserExistsException.
	 * 
	 * @param message
	 *            exception message
	 */
	public UserEmailExistsException(final String message) {
		super(message);
	}
	
	/**
	 * Constructor for UserExistsException.
	 * 
	 * @param message
	 *            exception message
	 */
	public UserEmailExistsException(final String message, Exception e) {
		super(message, e);
	}
}
