package com.mps.common.webapp.filter;

import javax.servlet.ServletContext;

import org.tuckey.web.filters.urlrewrite.NormalRule;

public final class CustomNormalRule extends NormalRule {

	public CustomNormalRule(int ruleId, String redirectType, String matchType, String from, String to, String last, boolean encodeURL) {
		super();

		setMatchType(matchType);
		setToType(redirectType);
		setToLast(last);
		setEncodeToUrl(encodeURL);

		setFrom(from);
		setTo(to);
		//		setQueryStringAppend("true");
		setId(ruleId);
	}

	@Override
	public boolean initialise(ServletContext context) {
		super.initialise(context);
		return true;
	}

}