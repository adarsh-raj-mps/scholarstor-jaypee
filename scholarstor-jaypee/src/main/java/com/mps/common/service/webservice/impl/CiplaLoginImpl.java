package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.message.BasicNameValuePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.model.CIplaUserApi;
import com.mps.common.service.webservice.CiplaLogin;
import com.mps.common.service.webservice.HttpGateway;

@Service("CiplaLoginImpl")
public class CiplaLoginImpl<NameValuePair> implements CiplaLogin {
	private static final Logger log = LogManager.getLogger(CiplaLoginImpl.class);

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Value("${ciplamed.login.api.url}")
	private String ciplaLoginurl;

	@Override
	public CIplaUserApi ciplaUserAuthentication(String userName, String password) {
		log.info("In function ciplaUserAuthentication");
		JsonTransformer jsontransformer = new JsonTransformer();
		CIplaUserApi cIplaUserApi = null;
		try {
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			requestInfo.setRequestUri(ciplaLoginurl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.POST);
			requestInfo.setMediaType(Constants.REQ_TYPE_JASON);
			//	requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);

			List<NameValuePair> nameValuePairs = new ArrayList<>();
			nameValuePairs.add((NameValuePair) new BasicNameValuePair("mail", userName));
			nameValuePairs.add((NameValuePair) new BasicNameValuePair("pass", password));
			requestInfo.setQueryStringParameters((List<org.apache.http.NameValuePair>) nameValuePairs);

			//call web services and get the result string
			String jsonResultString = httpGatewayImpl.callPOSTService(requestInfo);
			log.info("in ciplaUserAuthentication jsonResultString:" + jsonResultString);

			if (StringUtils.isNotEmpty(jsonResultString)) {
				//get token value
				cIplaUserApi = jsontransformer.fromJson(jsonResultString, CIplaUserApi.class);
			}

		} catch (Exception e) {
			log.error("Exception caught in ciplaUserAuthentication()  : " + e.getMessage());
		}
		return cIplaUserApi;
	}

}
