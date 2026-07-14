package com.mps.common.webapp.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class SessionHandlingUtility {
	/*
	 * private Institute institute=null; private List<Article>
	 * articlesList=null;
	 */

	public static void setInSession(String objKey, Object objVal) {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		session.setAttribute(objKey, objVal);

	}

	public static Object getFromSession(String objKey) {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		return session.getAttribute(objKey);

	}

	protected static HttpServletRequest getRequest() {
		return null;
	}

	/**
	 * Convenience method to get the response
	 * 
	 * @return current response
	 */
	protected HttpServletResponse getResponse() {
		return null;
	}

	protected HttpSession getSession() {
		return getRequest().getSession();
	}
}
