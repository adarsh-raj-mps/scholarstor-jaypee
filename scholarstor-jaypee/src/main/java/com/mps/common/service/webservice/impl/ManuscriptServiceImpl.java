package com.mps.common.service.webservice.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpHeaders;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.mps.common.Constants;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.ManuscriptService;
import com.mps.journal.model.ManuscriptDetail;
import com.mps.journal.model.ManuscriptHeadofPrint;

@Service("manuscriptService")
public class ManuscriptServiceImpl implements ManuscriptService {
	private static final Logger log = LogManager.getLogger(ManuscriptServiceImpl.class);

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Value("${manuscript.api.url}")
	private String manauscriptAPIUrl;

	@Value("${manuscript.api.token}")
	private String manuscriptAPIToken;

	@Value("${manuscript.total.count.url}")
	private String manuscriptTotalCountUrl;

	@Override
	public ManuscriptDetail getManuscriptDetail(String manuscriptNumber, String jCode) {
		log.info("In function getManuscriptDetail");
		ManuscriptDetail manuscriptDetail = null;
		try {
			//create request
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			String manuscriptAPIUrl = manauscriptAPIUrl + jCode + "/" + manuscriptNumber;
			requestInfo.setRequestUri(manuscriptAPIUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.GET);
			requestInfo.getHeaders().put("MPS-API-TOKEN", manuscriptAPIToken);
			requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);

			//call web services and get the result string}
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);

			if (StringUtils.isNotBlank(jsonResultString) && jsonResultString.startsWith("[")) {
				jsonResultString = jsonResultString.substring(1, jsonResultString.length() - 1);
			}
			log.info("in getManuscriptDetail jsonResultString:" + jsonResultString);

			JsonTransformer jsonTransformer = new JsonTransformer();
			if (StringUtils.isNotEmpty(jsonResultString) && !"UnSuccessful".equals(jsonResultString)) {
				manuscriptDetail = jsonTransformer.fromJson(jsonResultString, ManuscriptDetail.class);
			}
		} catch (JSONException | HttpCommunicationException | JsonTransformerException je) {
			log.error("Exception caught in getManuscriptDetail() : " + je);
		}

		return manuscriptDetail;
	}

	@Override
	public ManuscriptDetail getManuscriptTotalCountDetail(String jCode) {
		log.info("In function getManuscriptTotalCountDetail");
		ManuscriptDetail manuscriptDetail = null;
		try {
			//create request
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			String manuscriptAPIUrl = manuscriptTotalCountUrl + (StringUtils.isNotEmpty(jCode) ? "journalCode/" + jCode : "manuscript");
			requestInfo.setRequestUri(manuscriptAPIUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.GET);
			requestInfo.getHeaders().put("MPS-API-TOKEN", manuscriptAPIToken);
			requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);

			//call web services and get the result string}
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);

			if (StringUtils.isNotBlank(jsonResultString) && jsonResultString.startsWith("[")) {
				jsonResultString = jsonResultString.substring(1, jsonResultString.length() - 1);
			}
			log.info("in getManuscriptTotalCountDetail jsonResultString:" + jsonResultString);

			JsonTransformer jsonTransformer = new JsonTransformer();
			if (StringUtils.isNotEmpty(jsonResultString) && !"UnSuccessful".equalsIgnoreCase(jsonResultString)) {
				manuscriptDetail = jsonTransformer.fromJson(jsonResultString, ManuscriptDetail.class);
			}
		} catch (JSONException | HttpCommunicationException | JsonTransformerException je) {
			log.error("Exception caught in getManuscriptTotalCountDetail() : " + je);
		}

		return manuscriptDetail;
	}

	@Override
	public List<ManuscriptHeadofPrint> getManuscriptDetailList(String jCode, int startIndex, int endIndex, String status) {
		log.info("In function getManuscriptDetail");
		List<ManuscriptHeadofPrint> manuscriptDetails = new ArrayList<ManuscriptHeadofPrint>();
		ManuscriptHeadofPrint mdhp = null;
		try {
			//create request
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			String manuscriptAPIUrl = null;
			
			if(status!=null && status.contains(Constants.REF_IP_STATUS_PENDING)) {
				if(StringUtils.isNotBlank(status) && status.contains("false")) {
					manuscriptAPIUrl = manauscriptAPIUrl + "pending/"+ jCode + "/" + startIndex + "/" + endIndex;
				}
				else {
					manuscriptAPIUrl = manauscriptAPIUrl + "onlineFirst/pending/" + jCode + "/" + startIndex + "/" + endIndex;
				}
			}
			else {
				manuscriptAPIUrl = getmanuscriptAPIUrl(requestInfo, jCode, startIndex, endIndex, status);
			}
			
			requestInfo.setRequestUri(manuscriptAPIUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.GET);
			requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);
			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			if(StringUtils.isNotBlank(jsonResultString) && jsonResultString.equals("220")) {
				return manuscriptDetails;
			}
			log.info("in getManuscriptDetail jsonResultString:" + jsonResultString);
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
			if (StringUtils.isNotEmpty(jsonResultString) && !"UnSuccessful".equals(jsonResultString)) {
				try {
					TypeReference<List<ManuscriptHeadofPrint>> mapType = new TypeReference<List<ManuscriptHeadofPrint>>() {
					};

					manuscriptDetails = objectMapper.readValue(jsonResultString, mapType);
				} catch (Exception e) {
					log.error("Exception caught in getManuscriptDetail() and Convert to Array Liat manuscriptDetailList : " + e.getMessage());
				}
			}

		} catch (JSONException | HttpCommunicationException je) {
			log.error("Exception caught in getManuscriptDetail() : " + je);
		}
		if (CollectionUtils.isEmpty(manuscriptDetails)) {
			log.error("getManuscriptDetail() Is empty : ");
			return null;
		}

		return manuscriptDetails;

	}


	public int getManuscriptDetailCount(String jCode, int startIndex, int endIndex, String status) {
		log.info("In function getManuscriptDetailCount");
		int totalCount = 0;
		try {
			//create request
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			//SCHOLARSTOR-1114
			String manuscriptCountAPIUrl = null;
			if(status!=null && status.contains(Constants.REF_IP_STATUS_PENDING)) {
				if(StringUtils.isNotBlank(status) && status.contains("false")) {
					manuscriptCountAPIUrl = manauscriptAPIUrl + "pending/"+ jCode;
				}
				else {
					manuscriptCountAPIUrl = manauscriptAPIUrl + "onlineFirst/pending/" + jCode;
				}
			}
			else {
				
					manuscriptCountAPIUrl = getmanuscriptCountAPIUrl(requestInfo, jCode, status);
			}
		
			requestInfo.setRequestUri(manuscriptCountAPIUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.GET);
			requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);

			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			log.info("in getManuscriptDetail jsonResultString:" + jsonResultString);
			JSONObject ob = new JSONObject(jsonResultString);
			totalCount = ob.getInt("totalCount");

		} catch (JSONException | HttpCommunicationException je) {
			log.error("Exception caught in getManuscriptDetail() : " + je);
		}
		return totalCount;
	}
	
	private String getmanuscriptAPIUrl(HttpGatewayRequestInfo requestInfo, String jCode, int startIndex, int endIndex, String status) throws HttpCommunicationException {
		String manuscriptAPIUrl = null;
		int totalCount = 0;
		manuscriptAPIUrl = manauscriptAPIUrl + jCode ;
		
		requestInfo.setRequestUri(manuscriptAPIUrl);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);
		String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
		
		log.info("Journal article counts excluding pending articles :" + jsonResultString);
		JSONObject ob = new JSONObject(jsonResultString);
		totalCount = ob.getInt("totalCount");
		
		if(totalCount > 0) {
			if(StringUtils.isNotBlank(status) && status.equals("false")) {
				manuscriptAPIUrl = manauscriptAPIUrl + jCode + "/" + startIndex + "/" + endIndex;
			}
			else {
				manuscriptAPIUrl = manauscriptAPIUrl + "onlineFirst/" + jCode + "/" + startIndex + "/" + endIndex;
			}
		}else {
			if(StringUtils.isNotBlank(status) && status.equals("false")) {
				manuscriptAPIUrl = manauscriptAPIUrl + "pending/"+ jCode + "/" + startIndex + "/" + endIndex;
			}
			else {
				manuscriptAPIUrl = manauscriptAPIUrl + "onlineFirst/pending/" + jCode + "/" + startIndex + "/" + endIndex;
			}
		}
		
		return manuscriptAPIUrl;
	}
	
	private String getmanuscriptCountAPIUrl(HttpGatewayRequestInfo requestInfo, String jCode, String status) throws HttpCommunicationException {
		String manuscriptAPIUrl = null;
		int totalCount = 0;
		manuscriptAPIUrl = manauscriptAPIUrl + jCode ;
		
		requestInfo.setRequestUri(manuscriptAPIUrl);
		requestInfo.setCharset(Constants.DEFAULT_CHARSET);
		requestInfo.setMethodType(Constants.GET);
		requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);
		String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
		
		log.info("Journal article counts excluding pending articles :" + jsonResultString);
		JSONObject ob = new JSONObject(jsonResultString);
		totalCount = ob.getInt("totalCount");
		
		if(totalCount > 0) {
			if(StringUtils.isNotBlank(status) && status.equals("false")) {
				manuscriptAPIUrl = manauscriptAPIUrl + jCode;
			}
			else {
				manuscriptAPIUrl = manauscriptAPIUrl + "onlineFirst/" + jCode;
			}
		}else {
			if(StringUtils.isNotBlank(status) && status.equals("false")) {
				manuscriptAPIUrl = manauscriptAPIUrl + "pending/"+ jCode;
			}
			else {
				manuscriptAPIUrl = manauscriptAPIUrl + "onlineFirst/pending/" + jCode;
			}
		}
		
		return manuscriptAPIUrl;
	}

	@Override
	public int getyetToBeAssignedCount(String jCode, int startCount, int paginationListCount, String status) {
		log.info("In function getManuscriptDetailCount");
		int totalCount = 0;
		try {
			//create request
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			//SCHOLARSTOR-1114
			String manuscriptCountAPIUrl = null;
				if(StringUtils.isNotBlank(status) && status.contains("false")) {
					manuscriptCountAPIUrl = manauscriptAPIUrl + jCode;
				}
				else {
					manuscriptCountAPIUrl = manauscriptAPIUrl + "onlineFirst/" + jCode;
				}
		
			requestInfo.setRequestUri(manuscriptCountAPIUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.GET);
			requestInfo.getHeaders().put(HttpHeaders.CONTENT_TYPE, Constants.REQ_TYPE_JASON);

			String jsonResultString = httpGatewayImpl.callGETService(requestInfo);
			log.info("in getManuscriptDetail jsonResultString:" + jsonResultString);
			JSONObject ob = new JSONObject(jsonResultString);
			totalCount = ob.getInt("totalCount");

		} catch (JSONException | HttpCommunicationException je) {
			log.error("Exception caught in getManuscriptDetail() : " + je);
		}
		return totalCount;
	}
}
