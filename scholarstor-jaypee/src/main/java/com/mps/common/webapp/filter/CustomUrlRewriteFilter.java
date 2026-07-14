package com.mps.common.webapp.filter;

import java.util.List;

import javax.servlet.FilterChain;
import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;
import org.tuckey.web.filters.urlrewrite.Conf;
import org.tuckey.web.filters.urlrewrite.UrlRewriteFilter;
import org.tuckey.web.filters.urlrewrite.UrlRewriter;

import com.mps.common.model.RedirectRule;
import com.mps.common.service.URLRewriteRuleService;

public class CustomUrlRewriteFilter extends UrlRewriteFilter {

	@Override
	protected UrlRewriter getUrlRewriter(ServletRequest request, ServletResponse response, FilterChain chain) {
		//		UrlRewriter urlRewriter = super.getUrlRewriter(request, response, chain);

		ServletContext context = request.getServletContext();
		ApplicationContext ctx = WebApplicationContextUtils.getRequiredWebApplicationContext(context);
		URLRewriteRuleService urlRewriteRuleService = (URLRewriteRuleService) ctx.getBean("urlRewriteRuleService");

		List<RedirectRule> redirects = urlRewriteRuleService.retrieveAll();

		Conf conf = new Conf();

		CustomNormalRule rule;
		CustomOutboundRule outBoundRule;

		for (RedirectRule redirect : redirects) {
			if (redirect.isEncodeURL()) {
				outBoundRule = new CustomOutboundRule(redirect.getRedirectRuleId(), redirect.getMatchType(), redirect.getFrom(), redirect.getTo(), redirect.getLast(), redirect.isEncodeURL());
				conf.addOutboundRule(outBoundRule);
			} else {
				rule = new CustomNormalRule(redirect.getRedirectRuleId(), redirect.getRedirectType(), redirect.getMatchType(), redirect.getFrom(), redirect.getTo(), redirect.getLast(), redirect.isEncodeURL());
				conf.addRule(rule);
			}
		}

		//		conf.setUseQueryString(true);
		//		conf.setUseContext(true);

		conf.initialise();

		UrlRewriter urlRewriter = new UrlRewriter(conf);

		return urlRewriter;
	}
	/*
		@PostConstruct
		public void initUrlRewriter() {
			//		ServletContext context = request.getServletContext();
			//		List<RedirectRule> redirects = (List<RedirectRule>) context.getAttribute(Constants.AVAILABLE_RULES);
	
			List<RedirectRule> redirects = urlRewriteRuleService.retrieveAll();
	
			Conf conf = new Conf();
	
			CustomNormalRule rule;
			CustomOutboundRule outBoundRule;
	
			for (RedirectRule redirect : redirects) {
				if (redirect.isEncodeURL()) {
					outBoundRule = new CustomOutboundRule(redirect.getRedirectRuleId(), redirect.getMatchType(), redirect.getFrom(), redirect.getTo(), redirect.getLast(), redirect.isEncodeURL());
					conf.addOutboundRule(outBoundRule);
				} else {
					rule = new CustomNormalRule(redirect.getRedirectRuleId(), redirect.getRedirectType(), redirect.getMatchType(), redirect.getFrom(), redirect.getTo(), redirect.getLast(), redirect.isEncodeURL());
					conf.addRule(rule);
				}
			}
	
			conf.setUseQueryString(true);
			//		conf.setUseContext(true);
	
			conf.initialise();
	
			urlRewriter = new UrlRewriter(conf);
	
		}*/

}