
package com.mps.common.service.webservice.impl;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mps.common.Constants;
import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.service.webservice.HttpGateway;
import com.mps.common.service.webservice.LensMatricsService;
import com.mps.journal.utils.LensMatricsDetail;

@Service("lensMatricsService")
public class LensMatricsServiceImpl implements LensMatricsService {
	private static final Logger log = LogManager.getLogger(LensMatricsServiceImpl.class);

	

	@Autowired
	private HttpGateway httpGatewayImpl;

	@Value("${lens.search.url}")
	private String lensSearchUrl;

	@Value("${lens.aggregate.url}")
	private String lensAggregateUrl;

	@Value("${lens.api.token}")
	private  String lensAPIToken;

	@Override
	public LensMatricsDetail getDocumnetsCountAndPublicationYear(List<String> journalTitle) {
		log.info("In function getDocumnetsCountAndPublicationYear");		
		
		LensMatricsDetail lensMatricsDetail=getDocumnetsCountAndPublicationYearforGraph(journalTitle,0);
		return lensMatricsDetail;
	}
	private LensMatricsDetail getDocumnetsCountAndPublicationYearforGraph(List<String> journalTitleList, int size) {
		log.info("In function getDocumnetsCountAndPublicationYearforGraph");
		LensMatricsDetail lensMatricsDetail = null;
		try {
			HttpGatewayRequestInfo requestInfo = new HttpGatewayRequestInfo();
			String journalTitle ="\"" + String.join("\", \"", journalTitleList) + "\""; 
			
			String jsonBody = "{\r\n" + "    \"query\": {\r\n" + "        \"terms\": {\r\n"
					+ "            \"source.title.exact\": [\r\n" + "" + journalTitle + "\r\n" + "            ]\r\n"
					+ "        }\r\n" + "    },\r\n" + "    \"aggregations\": {\r\n" + "        \"date_histo\": {\r\n"
					+ "                \"date_histogram\": {\r\n" + "                 \"field\": \"date_published\"\r\n"
					+ "                }                  \r\n" + "            \r\n" + "        },        \r\n"
					+ "        \"scholarly_citations\": {\r\n" + "            \"sum\": {\r\n"
					+ "                \"field\": \"referenced_by_count\"\r\n" + "            }\r\n"
					+ "        },        \r\n" + "        \"author_count\": {\r\n" + "            \"sum\": {\r\n"
					+ "                \"field\": \"author_count\"\r\n" + "            }\r\n" + "        }\r\n"
					+ "    }\r\n" + "   ,\r\n" + "    \"size\": 0\r\n" + "}";
			requestInfo.setRequestUri(lensAggregateUrl);
			requestInfo.setCharset(Constants.DEFAULT_CHARSET);
			requestInfo.setMethodType(Constants.POST);
			requestInfo.setMediaType(Constants.REQ_TYPE_JASON);
			requestInfo.getHeaders().put("Authorization", "Bearer " + lensAPIToken);
			requestInfo.setRequestBody(jsonBody);
			String jsonResultString = httpGatewayImpl.callJsonPOSTService(requestInfo);
			log.info("in getDocumnetsCountAndPublicationYearforGraph jsonResultString:" + jsonResultString);
			JsonTransformer jsonTransformer = new JsonTransformer();
			if (StringUtils.isNotEmpty(jsonResultString) && !"UnSuccessful".equalsIgnoreCase(jsonResultString)) {
				lensMatricsDetail = jsonTransformer.fromJson(jsonResultString, LensMatricsDetail.class);
			}
		} catch (JSONException | HttpCommunicationException | JsonTransformerException je) {
			log.error("Exception caught in getDocumnetsCountAndPublicationYearforGraph() : " + je);
		}
		return lensMatricsDetail;
	}

	@Override
	public Integer getTotalScholarlyCitationsCount(String journalTitle) throws IOException {
		   
		log.info("In function getTotalScholarlyCitationsCount");

        Map<String, CitationOutput> output = new HashMap<>();
        AtomicLong recordCounter = new AtomicLong();

        LensApiClient client = new LensApiClient(new URL("https://api.lens.org/scholarly/search")) {
            /**
             * Writing the response to Map in this example. Could be a database write if required.
             * If it's a heavy operation, a non-blocking implementation might be required.
             * @param response response from the api call
             */
            @Override
            public void consumeResponse(JsonNode response) {
               long numRecords = response.get("results").longValue();
                ArrayNode records = (ArrayNode) response.get("data");
                records.forEach(record -> {
                    String lensId = record.get("lens_id").asText();
                    String sourceTitle = record.path("source").path("title").asText();
                    int scholarlyCitationCounts = record.has("scholarly_citations_count") ? record.get("scholarly_citations_count").asInt() : 0;
                    CitationOutput existing = output.getOrDefault(sourceTitle, new CitationOutput());
                    output.put(sourceTitle, existing.merge(lensId, scholarlyCitationCounts));
                });
                recordCounter.addAndGet(numRecords);
            }
        };
       // Call the API and handle the response. Pass scrollTime e.g. "1m" since we want to scroll.
        client.scrollAndConsume(createRequest(journalTitle), "1m");

       // System.out.println("Completed processing " + recordCounter.get() + " records.");
        output.forEach((k, v) ->
                System.out.println(k + ": (citation count: " + v.getCitationCount() + ", records count: " + v.getRecordsCount() + ")")
                );
        Integer result=null ;
        for(CitationOutput value: output.values()) {
        	result=value.getCitationCount();
         }
        
		return result;

	}
	
	 private static ObjectNode createRequest(String journalTitle) throws JsonParseException, JsonMappingException, IOException {
	        String request = "{\r\n" + 
	        		"    \"query\": {\r\n" + 
	        		"        \"terms\": {\r\n" + 
	        		"            \"source.title.exact\": [\r\n" + 
	        		"                \""+journalTitle+"\"\r\n" + 
	        		"            ]\r\n" + 
	        		"        }\r\n" + 
	        		"    },\r\n" + 
	        		"    \"include\": [\r\n" + 
	        		"        \"lens_id\",\r\n" + 
	        		"        \"scholarly_citations_count\",\r\n" + 
	        		"        \"source.title\"\r\n" + 
	        		"    ],\r\n" + 
	        		"    \"size\": 1000\r\n" + 
	        		"}";
	        
				return new ObjectMapper().readValue(request, ObjectNode.class);
		
	    }

	    private abstract class LensApiClient {
	        private final URL url;

	        private LensApiClient(URL url) {
	            this.url = url;
	        }

	        /**
	         * Perform http call and subsequent recursive calls for scrolling
	         * @param request request body
	         * @param scrollTime scroll context alive time e.g. 1m. Can be null if no scrolling is required
	         * @throws IOException
	         */
	        public void scrollAndConsume(ObjectNode request, String scrollTime) throws IOException {
	            if(scrollTime != null && !scrollTime.isEmpty()) {
	                request.put("scroll", scrollTime);
	            }
	            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	            try {
	                conn.setConnectTimeout(30000);
	                conn.setDoOutput(true);
	                conn.setRequestMethod("POST");
	                conn.setRequestProperty("Content-Type", "application/json");
	                conn.setRequestProperty("Authorization", "Bearer " + lensAPIToken);
	                conn.getOutputStream().write(new ObjectMapper().writeValueAsBytes(request));

	                //If rate-limited, wait until the next allowed call
	               /*//Old Code
	                * if (conn.getResponseCode() == 429) {
	                    int sleepSeconds = Integer.parseInt(conn.getHeaderField("x-rate-limit-retry-after-seconds"));
	                    System.out.println("Rate limited - sleeping for " + sleepSeconds + " seconds ...");
	                    Thread.sleep(sleepSeconds * 1000L);
	                    scrollAndConsume(request, scrollTime);
	                }*/ 
	                if (conn.getResponseCode() == 429) {
						log.info("Lens API is Not Working with "+ conn.getResponseMessage() +" Status : "+conn.getResponseCode());

					
	                }else if (conn.getResponseCode() == 200) {
	                    JsonNode output = new ObjectMapper().readTree(conn.getInputStream());
	                    consumeResponse(output);
	                    if (output.has("results") && output.get("results").intValue() > 0) {
	                        if(output.has("scroll_id")) {
	                            System.out.println("Fetched " + output.get("results") + " records. Scrolling next batch ...");
	                            String scrollId = output.get("scroll_id").asText();
	                            scrollAndConsume(createScrollRequest(request, scrollId), scrollTime);
	                        }
	                    }
					 log.info("Lens API is Working with "+ conn.getResponseMessage() +" Status : "+conn.getResponseCode());

	                } else if(conn.getResponseCode() == 204) {
	                    System.out.println("No more records found.");
	                } else {
	                    System.out.println("Failed with status: (" + conn.getResponseCode() + ")");
	                }
	                
	                // Print the x-rate-limit-remaining-request-per-month value
	                String remainingRequests = conn.getHeaderField("x-rate-limit-remaining-request-per-month");
	                if (remainingRequests != null) {
	                    log.info("Remaining Request Per Month : " + remainingRequests);
	                } else {                 
	                    log.info("x-rate-limit-remaining-request-per-month header is missing.");
	                }
	            } finally {
	                conn.disconnect();
	            }
	        }

	        /**
	         * Implement this to handle the response.
	         * Note: if the execution of implemented method is a heavy operation, the scroll context might get expired.
	         * In such case, you should make the implementation non-blocking
	         * @param response response from the api call
	         */
	        public abstract void consumeResponse(JsonNode response);

	        /**
	         * Create request for scroll based pagination
	         * @param originalRequest previous request required to copy over pagination to next scroll request
	         * @param scrollId scroll id from the response
	         * @return scroll request
	         */
	        private ObjectNode createScrollRequest(ObjectNode originalRequest, String scrollId) {
	            ObjectNode request = new ObjectMapper().createObjectNode();
	            JsonNode projection = originalRequest.get("include");
	            request.set("include", projection);
	            request.put("scroll_id", scrollId);
	            return request;
	        }
	    }

	    //Sample model schema to get citations count and records
	    public static class CitationOutput {
	        private Integer citationCount;
	        private List<String> lensIds;

	        public CitationOutput() {
	            this.citationCount = 0;
	            this.lensIds = new ArrayList<>();
	        }

	        public CitationOutput merge(String lensId, Integer citationCount) {
	            this.citationCount += citationCount;
	            this.lensIds.add(lensId);
	            return this;
	        }

	        public Integer getCitationCount() {
	            return citationCount;
	        }

	        public Integer getRecordsCount() {
	            return lensIds.size();
	        }
	    }
}
