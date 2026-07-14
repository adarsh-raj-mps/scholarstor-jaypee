package com.mps.common.exceptions;

/**
 * An exception that is thrown while some isseu saving user.
 * 
 */
public class UserSaveException extends Exception {
	private static final long serialVersionUID = 6801417828826596720L;

	/**
	 * Constructor for UserSaveException.
	 * 
	 * @param message
	 *            exception message
	 */
	public UserSaveException(final String message) {
		super(message);
	}

	/**
	 * Constructor for UserSaveException.
	 * 
	 * @param message
	 *            exception message
	 */
	public UserSaveException(final String message, Exception e) {
		super(message, e);
	}
}
