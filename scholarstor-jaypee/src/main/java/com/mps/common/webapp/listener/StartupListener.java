package com.mps.common.webapp.listener;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.RememberMeAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.context.support.WebApplicationContextUtils;

import com.mps.common.Constants;
import com.mps.common.service.URLRewriteRuleService;

/**
 * <p>
 * StartupListener class used to initialize and database settings and populate
 * any application-wide drop-downs.
 * <p/>
 * <p>
 * Keep in mind that this listener is executed outside of
 * OpenSessionInViewFilter, so if you're using Hibernate you'll have to
 * explicitly initialize all loaded data at the GenericDao or service level to
 * avoid LazyInitializationException. Hibernate.initialize() works well for
 * doing this.
 * 
 * @author Deepak Garg
 */
public class StartupListener implements ServletContextListener {

	private static final Logger log = LogManager.getLogger(StartupListener.class);

	/**
	 * {@inheritDoc}
	 */
	@Override
	@SuppressWarnings("unchecked")
	public void contextInitialized(ServletContextEvent event) {
		log.debug("Initializing context...");

		ServletContext context = event.getServletContext();

		// Orion starts Servlets before Listeners, so check if the config
		// object already exists
		Map<String, Object> config = (HashMap<String, Object>) context.getAttribute(Constants.CONFIG);

		if (config == null) {
			config = new HashMap<>();
		}

		ApplicationContext ctx = WebApplicationContextUtils.getRequiredWebApplicationContext(context);

		BCryptPasswordEncoder passwordEncoder = null;
		try {
			ProviderManager provider = (ProviderManager) ctx.getBean("org.springframework.security.authentication.ProviderManager#0");
			for (Object o : provider.getProviders()) {
				AuthenticationProvider p = (AuthenticationProvider) o;
				if (p instanceof RememberMeAuthenticationProvider) {
					config.put("rememberMeEnabled", Boolean.TRUE);
				} else if (ctx.getBean("passwordEncoder") != null) {
					passwordEncoder = (BCryptPasswordEncoder) ctx.getBean("passwordEncoder");
				}
			}
		} catch (NoSuchBeanDefinitionException n) {
			log.debug("authenticationManager bean not found, assuming test and ignoring..." + n);
			// ignore, should only happen when testing
		}

		log.info("===========CONTEXT Set===========");

		context.setAttribute(Constants.CONFIG, config);

		// output the retrieved values for the Init and Context Parameters
		if (log.isDebugEnabled()) {
			log.debug("Remember Me Enabled? " + config.get("rememberMeEnabled"));
			if (passwordEncoder != null) {
				log.debug("Password Encoder: " + passwordEncoder.getClass().getSimpleName());
			}
		}

		//		setupContext(context);
	}

	/**
	 * This method uses the LookupManager to lookup available roles from the
	 * data layer.
	 * 
	 * @param context
	 *            The servlet context
	 */
	public static void setupContext(ServletContext context) {
		ApplicationContext ctx = WebApplicationContextUtils.getRequiredWebApplicationContext(context);
		URLRewriteRuleService urlRewriteRuleService = (URLRewriteRuleService) ctx.getBean("urlRewriteRuleService");

		// get list of possible roles
		context.setAttribute(Constants.AVAILABLE_RULES, urlRewriteRuleService.retrieveAll());

	}

	/**
	 * Shutdown servlet context (currently a no-op method).
	 * 
	 * @param servletContextEvent
	 *            The servlet context event
	 */
	@Override
	public void contextDestroyed(ServletContextEvent servletContextEvent) {
	}

}
