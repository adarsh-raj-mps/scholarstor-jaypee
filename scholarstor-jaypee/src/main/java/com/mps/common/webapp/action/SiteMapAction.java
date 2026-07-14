package com.mps.common.webapp.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;

public class SiteMapAction extends BaseAction {
	private static final long serialVersionUID = 3001373067836724087L;

	@Action(value = "sitemapDisplay", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/sitemap.ftl") })
	public String sitemapPage() {
		return SUCCESS;
	}

}
