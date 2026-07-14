package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.model.CrossrefData;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.ICitationDataService;

@Service("citationDataService")
public class CitationDataServiceImpl implements ICitationDataService {
	private static final Logger log = LogManager.getLogger(CitationDataServiceImpl.class);
	@Autowired
	private HttpGateway httpGatewayImpl;

	@Override
	public CrossrefData getCrossRefData(String url) {

		JsonTransformer jsontransformer = new JsonTransformer();
		String referenceCount = "";
		CrossrefData crossRefData = null;
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(url);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			JSONObject resp = (JSONObject) new JSONObject(jsonResultString).get("message");
			jsonResultString = resp.toString();
			if (resp != null) {
				referenceCount = String.valueOf(resp.getInt("reference-count"));
			}
			crossRefData = new CrossrefData();
			crossRefData = jsontransformer.fromJson(jsonResultString, CrossrefData.class);
			crossRefData.setReferenceCount(referenceCount);
		} catch (HttpCommunicationException | JsonTransformerException | JSONException e) {
			log.error(e);
		}

		return crossRefData;

	}

	@Override
	public String getCrossrefCitationCount(String url) {
		String referenceCount = "";
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(url);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			JSONObject resp = (JSONObject) new JSONObject(jsonResultString).get("message");
			if (resp != null) {
				referenceCount = String.valueOf(resp.getInt("reference-count"));
			}
		} catch (HttpCommunicationException | JSONException e) {
			referenceCount = Constants.RES_NO_DATA_FOUND;
			log.debug(e);
		}

		return referenceCount;

	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(String url) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(url);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		return requestInfo;
	}

	@Override
	public String getScopusCitationCount(String url, String doi, String apiKey) {
		String referenceCount = "";
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(url, doi, apiKey);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			JSONObject resp = (JSONObject) new JSONObject(jsonResultString).get("search-results");
			JSONObject entry = (JSONObject) resp.getJSONArray("entry").get(0);
			if (entry != null) {
				referenceCount = String.valueOf(entry.getInt("citedby-count"));
			}
		} catch (HttpCommunicationException | JSONException e) {
			referenceCount = Constants.RES_NO_DATA_FOUND;
			log.debug(e);
		}

		return referenceCount;

	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(String url, String doi, String apiKey) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(url);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameteres(doi, apiKey));
		return requestInfo;
	}

	private List<NameValuePair> buildParameteres(String doi, String apiKey) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();
		nameValuePairs.add(new BasicNameValuePair("query", "DOI(" + doi + ")"));
		nameValuePairs.add(new BasicNameValuePair("field", "citedby-count"));
		nameValuePairs.add(new BasicNameValuePair("apiKey", apiKey));
		nameValuePairs.add(new BasicNameValuePair("httpAccept", "application/json"));
		return nameValuePairs;
	}

	@Override
	public String getReferenceLinkingInfo(String url, String link) {
		String doi = "";
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfoForReferenceLink(url, link);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			JSONArray jsonArray = new JSONArray(jsonResultString);
			JSONObject obj = jsonArray.getJSONObject(0);
			doi = obj.getString("doi");
		} catch (HttpCommunicationException | JSONException e) {
			doi = Constants.RES_NO_DATA_FOUND;
			log.debug(e);
		}

		return doi;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfoForReferenceLink(String url, String link) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(url);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameteres(link));
		return requestInfo;
	}

	private List<NameValuePair> buildParameteres(String link) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();
		nameValuePairs.add(new BasicNameValuePair("q", link));
		nameValuePairs.add(new BasicNameValuePair("row", "1"));
		return nameValuePairs;
	}

}
