package com.mps.common.exceptions;

public class SubscriptionException extends Exception {

	private static final long serialVersionUID = 1L;

	public SubscriptionException(String message) {
		super(message);
	}

	public SubscriptionException(String message, Throwable cause) {
		super(message, cause);
	}

	public SubscriptionException(Throwable cause) {
		super(cause);
	}

}
