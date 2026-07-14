package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.model.PaymentGatewayDTO;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.PaymentGatewayService;

@Service("paymentGatewayServiceImpl")
public class PaymentGatewayServiceImpl implements PaymentGatewayService {

	private static final Logger log = LogManager.getLogger(PaymentGatewayServiceImpl.class);

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Override
	public String getPaymentStatus(PaymentGatewayDTO paymentGatewayDTO) {

		String paymentStatus = Constants.PAYMENT_STATUS_FAIL;
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(paymentGatewayDTO);
			String resultString = httpGatewayImpl.callGETService(requestInfo);
			log.info("in getPaymentStatus resultString:" + resultString);
			//resultString.matches("/<p><font face=\"Arial\" color=\"green\"><strong>([A-Za-z0-9\\.]+)<\/strong><\/font><\/p>/gi");
			if (resultString != null && resultString.contains(Constants.PAYMENT_STATUS_SUCCESS)) {
				log.info("transaction Id:" + resultString.replace(Constants.PAYMENT_SUCCESS_STRING_REPLACE, "").split(Constants.PAYMENT_SUCCESS_STRING_SPLIT)[1].trim());
				paymentStatus = Constants.PAYMENT_STATUS_SUCCESS + "~~~" + resultString.replace(Constants.PAYMENT_SUCCESS_STRING_REPLACE, "").split(Constants.PAYMENT_SUCCESS_STRING_SPLIT)[1].trim();
			}
		} catch (HttpCommunicationException je) {
			log.error(je);
		}
		return paymentStatus;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(PaymentGatewayDTO paymentGatewayDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(paymentGatewayDTO.getUrl());
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameters(paymentGatewayDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildParameters(PaymentGatewayDTO paymentGatewayDTO) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();
		nameValuePairs.add(new BasicNameValuePair("CustomerID", paymentGatewayDTO.getCustomerId()));
		nameValuePairs.add(new BasicNameValuePair("Notes", paymentGatewayDTO.getNotes()));

		return nameValuePairs;
	}

}
