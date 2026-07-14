package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.ArrayUtils;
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
import com.mps.common.model.FacebookDTO;
import com.mps.common.model.FacebookModel;
import com.mps.common.model.SocialMediaAddThisSearchDTO;
import com.mps.common.model.SocialMediaShare;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.SocialMediaShareService;

@Service("socialMediaShareService")
public class SocialMediaShareServiceImpl implements SocialMediaShareService {

	private static final Logger log = LogManager.getLogger(SocialMediaShareServiceImpl.class);

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Override
	public List<SocialMediaShare> getSocialMediaShareCount(SocialMediaAddThisSearchDTO socialMediaAddThisDTO) {

		JsonTransformer jsontransformer = new JsonTransformer();
		List<SocialMediaShare> socialMediaShareList = new ArrayList<>();
		JSONArray jsonArray;
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo(socialMediaAddThisDTO);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			if (jsonResultString.startsWith("[")) {
				jsonArray = new JSONArray(jsonResultString);
				SocialMediaShare[] socialMediaShare = jsontransformer.fromJson(jsonArray.toString(), SocialMediaShare[].class);
				if (ArrayUtils.isNotEmpty(socialMediaShare)) {
					socialMediaShareList = Arrays.asList(socialMediaShare);
				}
			}
		} catch (JsonTransformerException | JSONException | HttpCommunicationException je) {
			socialMediaShareList = new ArrayList<>();
			log.error(je);
		}

		return socialMediaShareList;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo(SocialMediaAddThisSearchDTO socialMediaAddThisDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(socialMediaAddThisDTO.getUrl());
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameters(socialMediaAddThisDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildParameters(SocialMediaAddThisSearchDTO socialMediaAddThisDTO) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();
		nameValuePairs.add(new BasicNameValuePair("username", socialMediaAddThisDTO.getUsername()));
		nameValuePairs.add(new BasicNameValuePair("password", socialMediaAddThisDTO.getPassword()));
		nameValuePairs.add(new BasicNameValuePair("url", socialMediaAddThisDTO.getArticleUrl()));
		nameValuePairs.add(new BasicNameValuePair("period", socialMediaAddThisDTO.getPeriod()));
		nameValuePairs.add(new BasicNameValuePair("pubid", socialMediaAddThisDTO.getPubid()));
		return nameValuePairs;
	}

	public List<FacebookModel> getFacebookCount(FacebookDTO facebookDTO) {
		JsonTransformer jsontransformer = new JsonTransformer();
		List<FacebookModel> facebookPostsData = null;
		JSONArray jsonArray;
		try {
			HttpGatewayRequestInfo requestInfo = getHttpGatewayRequestInfo1(facebookDTO);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			if (jsonResultString.startsWith("[")) {
				jsonArray = new JSONArray(jsonResultString);
				FacebookModel[] facebookPostDataa = jsontransformer.fromJson(jsonArray.toString(), FacebookModel[].class);
				if (ArrayUtils.isNotEmpty(facebookPostDataa)) {
					facebookPostsData = Arrays.asList(facebookPostDataa);
				}
			} else {
				JSONObject jsonObject = new JSONObject(jsonResultString);
				String[] fieldNames = JSONObject.getNames(jsonObject);
				if (ArrayUtils.isNotEmpty(fieldNames)) {
					jsonArray = jsonObject.getJSONArray(fieldNames[0]);

					if (jsonArray.length() != 0) {
						jsonResultString = jsonArray.toString();

						FacebookModel[] facebookPostDataa = jsontransformer.fromJson(jsonResultString, FacebookModel[].class);
						if (ArrayUtils.isNotEmpty(facebookPostDataa)) {
							facebookPostsData = Arrays.asList(facebookPostDataa);
						}
					}
				}

			}
		} catch (JsonTransformerException | JSONException | HttpCommunicationException je) {
			log.error(je);
		}

		return facebookPostsData;
	}

	private HttpGatewayRequestInfo getHttpGatewayRequestInfo1(FacebookDTO facebookDTO) {
		HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
		requestInfo.setRequestUri(facebookDTO.getFacebookPostsUrl());
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.setQueryStringParameters(buildParameters1(facebookDTO));
		return requestInfo;
	}

	private List<NameValuePair> buildParameters1(FacebookDTO facebookDTO) {
		List<NameValuePair> nameValuePairs = new ArrayList<>();
		nameValuePairs.add(new BasicNameValuePair("access_token", facebookDTO.getFacebookAppId() + "|" + facebookDTO.getFacebookApiSecret()));
		nameValuePairs.add(new BasicNameValuePair("limit", facebookDTO.getLimit()));
		return nameValuePairs;
	}

}
