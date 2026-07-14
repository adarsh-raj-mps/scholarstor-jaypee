package com.mps.common.webapp.filter;

import javax.servlet.ServletContext;

import org.tuckey.web.filters.urlrewrite.OutboundRule;

public final class CustomOutboundRule extends OutboundRule {

	public CustomOutboundRule(int ruleId, String matchType, String from, String to, String last, boolean encodeURL) {
		super();

		setId(ruleId);
		setMatchType(matchType);
		setToLast(last);
		setEncodeToUrl(encodeURL);

		setFrom(from);
		setTo(to);
	}

	@Override
	public boolean initialise(ServletContext context) {
		super.initialise(context);
		return true;
	}

}