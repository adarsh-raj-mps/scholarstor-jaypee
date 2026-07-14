package com.mps.common.service.webservice.impl;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.ciplamed.model.SessionTracking;
import com.mps.common.Constants;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.service.webservice.CiplaSessionTrackingService;
import com.mps.common.service.webservice.HttpGateway;

@Service("ciplaSessionTrackingService")
public class CiplaSessionTrackingServiceImpl implements CiplaSessionTrackingService {
	private static final Logger log = LogManager.getLogger(CiplaSessionTrackingServiceImpl.class);
	@Value("${cipla.session.tracking.url}")
	private String ciplaSessionTrackingUrl;
	@Value("${cipla.home.page.url}")
	private String ciplaHomePage;
	@Autowired
	private HttpGateway httpGatewayImpl;

	@Override
	public SessionTracking getCiplaSessionTrackingService(String sessionId) {
		JsonTransformer jsontransformer = new JsonTransformer();
		String jsonResultString = null;
		SessionTracking sessionInformation = null;
		try {
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			String ciplaSessionTrackingAPIUrl = (ciplaSessionTrackingUrl + "source=" + ciplaHomePage + "&session=" + sessionId);

			log.debug("in cipla SessionTracking API final url is " + ciplaSessionTrackingAPIUrl);
			requestInfo.setRequestUri(ciplaSessionTrackingAPIUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.GET);
			log.info("in cipla SessionTracking service" + ciplaSessionTrackingAPIUrl);
			jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			log.info("in cipla SessionTracking  the response from API is " + jsonResultString);
			if (StringUtils.isNotEmpty(jsonResultString)) {
				sessionInformation = jsontransformer.fromJson(jsonResultString, SessionTracking.class);
			}

		} catch (HttpCommunicationException e) {

			log.error("in cipla SessionTracking service" + e.getMessage());
		} catch (JsonTransformerException e) {
			// TODO Auto-generated catch block
			log.error("in cipla SessionTracking service" + e.getMessage());
		}

		return sessionInformation;
	}
}
