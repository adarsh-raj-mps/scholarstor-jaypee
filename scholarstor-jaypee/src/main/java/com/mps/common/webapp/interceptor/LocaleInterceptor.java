package com.mps.common.webapp.interceptor;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.interceptor.I18nInterceptor;

import com.mps.common.webapp.filter.LocaleRequestWrapper;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class LocaleInterceptor implements Interceptor {
	private static final long serialVersionUID = 5449192371459159706L;

	private static final Logger log = LogManager.getLogger(LocaleInterceptor.class);

	@Override
	public void destroy() {
		log.debug("LocaleInterceptor destroy...");
	}

	@Override
	public void init() {
		log.debug("LocaleInterceptor init...");
	}

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Start LocaleInterceptor intercept...");
		HttpServletRequest request = ServletActionContext.getRequest();

		HttpSession session = request.getSession(false);
		Locale preferredLocale = null;
		if (session != null) {
			if (preferredLocale == null) {
				preferredLocale = (Locale) session.getAttribute(I18nInterceptor.DEFAULT_SESSION_ATTRIBUTE);
			}
		}

		if (preferredLocale == null) {
			String locale = request.getLocale().toString();
			if (request.getParameter("request_locale") != null) {
				locale = request.getParameter("request_locale");
			}

			int indexOfUnderscore = locale.indexOf('_');
			if (indexOfUnderscore != -1) {
				String language = locale.substring(0, indexOfUnderscore);
				String country = locale.substring(indexOfUnderscore + 1);
				preferredLocale = new Locale(language, country);
			} else {
				preferredLocale = new Locale(locale);
			}
		}

		ServletActionContext.setRequest(new LocaleRequestWrapper(request, preferredLocale));

		log.debug("End LocaleInterceptor intercept...");
		return invocation.invoke();
	}
}
