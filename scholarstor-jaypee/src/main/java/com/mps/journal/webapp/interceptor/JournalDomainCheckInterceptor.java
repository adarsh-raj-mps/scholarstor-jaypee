/**
 *
 */
package com.mps.journal.webapp.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

/**
 * @author shaweta.sharma
 *
 */
public class JournalDomainCheckInterceptor implements Interceptor {

	/**
	 *
	 */
	private static final long serialVersionUID = -4924903584181591417L;
	private static final Logger log = LogManager.getLogger(JournalDomainCheckInterceptor.class);

	@Autowired
	private JournalService journalService;

	@Override
	public void destroy() {
		log.debug("Domain Check destroy...");
	}

	@Override
	public void init() {
		log.debug("Domain Check init...");
	}

	@Override
	public String intercept(ActionInvocation actionInvok) throws Exception {

		HttpServletRequest request = ServletActionContext.getRequest();
		HttpServletResponse response = ServletActionContext.getResponse();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);

		if (StringUtils.isNotEmpty(request.getParameter("jCode"))) {

			String jCode = request.getParameter("jCode");

			// SCHOLARSTOR-1142 (For reflect Contact us page for Journal)
			if (!jCode.equals("all")) {
				request.setAttribute("jCode", jCode);
			}

			String url = request.getServerName();
			log.info(" Base URL ******************* :" + url);
			String urlPath = request.getRequestURL().toString();
			log.debug(" urlPath ****************** :" + urlPath);

			// NEW: Handle B-domain redirect logic only when needed
			
			try {
				  if (url.contains("jaypeejournals.com") ||
						  url.contains("jaypeejournals-staging.mpstechnologies.com")) {

				String bDomainUrl = journalService.getBDomainUrlForJournal(jCode);
				if (StringUtils.isNotBlank(bDomainUrl)) {
					log.info(" Found bDomainUrl for jCode {}: {}", jCode, bDomainUrl);

					// Skip redirect if it's base site or localhost (old behavior)
					if (bDomainUrl.contains("jaypeejournals.com") ||bDomainUrl.contains("jaypeejournals-staging.mpstechnologies.com") || bDomainUrl.contains("localhost")) {
						log.info(" B-domain is main domain or localhost — continue normal flow for {}", jCode);
					} else {
						log.info(" Redirecting to custom B-domain: {}", bDomainUrl);
						if (!bDomainUrl.startsWith("http")) {
							bDomainUrl = "https://" + bDomainUrl;
						}
						response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
						response.setHeader("Location", bDomainUrl);
						return null;
					}
				}
				  } else {
				        log.info("Skipping B-domain block — current domain {} is NOT allowed.", url);
				    }
			} catch (Exception e) {
				log.error("Error while checking B-domain URL for jCode {}: {}", jCode, e.getMessage());
			}
			//  NEW BLOCK END

			// ----------------- EXISTING LOGIC BELOW -----------------
       //			JAYP-2 *************added line 65-67 and its else part line 72-76***********
			if (!((urlPath.contains("localhost")|| urlPath.contains("jaypeejournals") || urlPath.contains("jaypeedigital")
					|| urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary")
					|| urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary")
					|| urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary")
					|| urlPath.contains("ciplamed") || urlPath.contains("obgynhub"))) {

				log.info("********************** Testing JPD URL******IF*******************");

				if (StringUtils.isNoneBlank(journalService.getJournalDomainDetail(jCode, url, sto))
						|| jCode.equalsIgnoreCase("all")) {
					log.info(" Journal Url with Journal Code Check Domain ----MAHI 417 Error not Occur Success--->");
					return actionInvok.invoke();
				}
			} else {
				log.info("********************** Testing JPD URL******else*******************");
				return actionInvok.invoke();
			}
			/* else {
				 //response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				 response.sendRedirect("https://www.jaypeejournals.com");
			} */
		} else {
			return actionInvok.invoke();
		}

		log.info(" Journal Url with Journal Code Check Domain ----MAHI 417 Error occur--->");
		response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
		return null;
	}
}
