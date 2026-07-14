package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletContext;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.journal.model.JournalMetricsImpactFactor;
import com.mps.journal.model.JournalMetricsSearchDTO;
import com.mps.journal.service.webservice.JournalMetricsService;

@Service("journalMetricsService")
public class JournalMetricsServiceImpl implements JournalMetricsService {
	private static final Logger log = LogManager.getLogger(JournalMetricsServiceImpl.class);

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Override
	public Map<String, List<JournalMetricsImpactFactor>> getJournalMetricsData(JournalMetricsSearchDTO jmSearchDTO, ServletContext servletContext) {
		Map<String, List<JournalMetricsImpactFactor>> journalMetricsData = new LinkedHashMap<>();

		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(jmSearchDTO);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);

			JSONObject resp = (JSONObject) new JSONObject(jsonResultString).get("serial-metadata-response");
			if (resp != null) {
				JSONArray dataArrayContainingObject = resp.getJSONArray("entry");
				JSONObject singleObject = dataArrayContainingObject.getJSONObject(0);

				//Sniplist Data
				JSONObject listData = singleObject.getJSONObject("SNIPList");
				JSONArray listArray = listData.getJSONArray("SNIP");
				List<JournalMetricsImpactFactor> journalMetricList = new ArrayList<>();
				JournalMetricsImpactFactor journalMetricsImpactFactor = null;
				JSONObject dataObject;
				for (int i = 0; i < listArray.length(); i++) {
					journalMetricsImpactFactor = new JournalMetricsImpactFactor();
					dataObject = listArray.getJSONObject(i);
					journalMetricsImpactFactor.setYear(dataObject.getString("@year"));
					journalMetricsImpactFactor.setValue(dataObject.getString("$"));
					journalMetricList.add(journalMetricsImpactFactor);
				}

				journalMetricsData.put("SNIPList", journalMetricList);

				//SjrList Data
				listData = singleObject.getJSONObject("SJRList");
				listArray = listData.getJSONArray("SJR");
				journalMetricList = new ArrayList<>();
				for (int i = 0; i < listArray.length(); i++) {
					journalMetricsImpactFactor = new JournalMetricsImpactFactor();
					dataObject = listArray.getJSONObject(i);
					journalMetricsImpactFactor.setYear(dataObject.getString("@year"));
					journalMetricsImpactFactor.setValue(dataObject.getString("$"));
					journalMetricList.add(journalMetricsImpactFactor);
				}

				journalMetricsData.put("SJRList", journalMetricList);

				//IppList Data
				JSONObject ippListData = singleObject.getJSONObject("IPPList");
				JSONArray ippArray = ippListData.getJSONArray("IPP");
				journalMetricList = new ArrayList<>();
				for (int i = 0; i < ippArray.length(); i++) {
					journalMetricsImpactFactor = new JournalMetricsImpactFactor();
					dataObject = ippArray.getJSONObject(i);
					journalMetricsImpactFactor.setYear(dataObject.getString("@year"));
					journalMetricsImpactFactor.setValue(dataObject.getString("$"));
					journalMetricList.add(journalMetricsImpactFactor);
				}

				journalMetricsData.put("IPPList", journalMetricList);
			}

		} catch (HttpCommunicationException e) {
			log.error(e);
		}

		return journalMetricsData;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(JournalMetricsSearchDTO jmSearchDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(jmSearchDTO.getUrl());
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameteres(jmSearchDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildParameteres(JournalMetricsSearchDTO jmSearchDTO) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();

		nameValuePairs.add(new BasicNameValuePair("issn", jmSearchDTO.getIssn()));
		nameValuePairs.add(new BasicNameValuePair("field", "SJR,SNIP,IPP"));
		nameValuePairs.add(new BasicNameValuePair("view", "STANDARD"));
		nameValuePairs.add(new BasicNameValuePair("httpAccept", "application/json"));
		nameValuePairs.add(new BasicNameValuePair("apiKey", jmSearchDTO.getApiKey()));

		return nameValuePairs;
	}

}
