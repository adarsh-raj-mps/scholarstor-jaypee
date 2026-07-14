package com.mps.journal.webapp.rest;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

import org.json.JSONML;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.mps.common.dao.CityDAO;
import com.mps.common.model.CityDTO;
import com.mps.common.model.LabelValue;
import com.mps.common.model.Response;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.journal.service.JournalService;

@RestController
@RequestMapping("/api")
public class JournalPriceController {

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;

	@Autowired
	private JournalService journalService;
	
	@Autowired
	private CityDAO cityDAO;
	
//	@Autowired
//	RestTemplate restTemplate;

	@RequestMapping(value = "/fetchJournalPrice/{jCode}/{regionId}/{subTypeId}/{formatId}/{years}", produces = "application/json")
	public LabelValue fetchJournalPrice(@PathVariable("jCode") String jCode, @PathVariable("regionId") long regionId, @PathVariable("subTypeId") long subTypeId, @PathVariable("formatId") long formatId, @PathVariable String years) {
		LabelValue lbl = subscriptionPriceService.fetchJournalPrice(jCode, regionId, subTypeId, formatId, years);
		return lbl;
	}

	@RequestMapping(value = "/fetchIssueList/{journalId}/{year}", produces = "application/json")
	public List<LabelValue> fetchIssueList(@PathVariable("journalId") Long journalId, @PathVariable("year") String year) {
		List<LabelValue> issueList = journalService.fetchIssueList(journalId, year);
		return issueList;
	}

//	@RequestMapping(value = "/fetchCityList/{stateId}", produces = "application/json")
//	public  ResponseEntity<List<CityDTO>> fetchBookPrice(@PathVariable("stateId") Integer stateId) {
//		List<CityDTO> cities =cityDAO.getCityDetailBystateId(stateId);
//		System.out.println("CITY" +cities );
//	//	return cities;
//		return new ResponseEntity<List<CityDTO>>(cities, HttpStatus.OK);
//	}
	
	@RequestMapping(value = "/fetchCityList/{stateId}", produces = "application/json")
	public ResponseEntity<Response> fetchBookPricee(@PathVariable("stateId") Integer stateId) {
		List<CityDTO> cities = cityDAO.getCityDetailBystateId(stateId);
		Response rs= new Response();
		System.out.println("CITY" + cities);
		StringBuilder sb = new StringBuilder();
		sb.append("  <option id=\"cityList\" value=\"\">Select City</option>");
		for (CityDTO cityDTO : cities) {
			sb.append("<Option value=" + cityDTO.getCityId() + ">" + cityDTO.getCityName() + "</Option>\n");
		}
		rs.setResposeText(sb.toString());
		return new ResponseEntity<Response>(rs, HttpStatus.OK);
	}
	
	@RequestMapping(value = "/fetchIssueListForHardCopy/{journalId}/{year}", produces = "application/json")
	public List<LabelValue> fetchIssueListForHardCopy(@PathVariable("journalId") Long journalId, @PathVariable("year") String year) {
		List<LabelValue> issueList = journalService.fetchIssueListForHardCopy(journalId, year);
		return issueList;
	}

	@RequestMapping(value = "/fetchIssuePrice/{journalId}/{regionId}/{subTypeId}/{formatId}/{years}", produces = "application/json")
	public LabelValue fetchIssuePrice(@PathVariable("journalId") Long journalId, @PathVariable("regionId") long regionId, @PathVariable("subTypeId") long subTypeId, @PathVariable("formatId") long formatId, @PathVariable String years) {
		LabelValue lbl = subscriptionPriceService.fetchIssuePrice(journalId, regionId, subTypeId, formatId, years);
		return lbl;
	}


	@RequestMapping(value = "/getNews")
	public List<Data> getProductList(Model model) throws IOException {
		HttpHeaders headers = new HttpHeaders();
		RestTemplate restTemplate = new RestTemplate();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<Object> entity = new HttpEntity<Object>(headers);//add the classs into the pakg
		Object obj = restTemplate
				.exchange("https://gmapi.mpstechnologies.com/api/getNews", HttpMethod.GET, entity, Object.class)
				.getBody();	
		
			LinkedHashMap<String, Object>  newsApi= (LinkedHashMap)obj;
			//ArrayList<ApiResponse> apiResponse=(ArrayList) newsApi.get("Data");
			Integer status=(Integer)newsApi.get("Status");
			String Message=(String) newsApi.get("Message");
			List<Data> apiData = (List<Data>) newsApi.get("Data");
			model.addAttribute("newsApi", newsApi);
			return apiData;	
	}
	
	@RequestMapping(value = "/getNewsar")	
	public ResponseEntity<JSONObject> getNews()  {
		HttpHeaders headers = new HttpHeaders();
		RestTemplate restTemplate = new RestTemplate();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<ApiResponse> entity = new HttpEntity<ApiResponse>(headers);
		String strNewsApi = restTemplate
				.exchange("https://gmapi.mpstechnologies.com/api/getNews", HttpMethod.GET, entity, String.class)
				.getBody();	
		//LinkedHashMap<String, List<ApiResponse>>  newsApi= (LinkedHashMap)obj;
			//ArrayList<ApiResponse> apiResponse=(ArrayList) newsApi.get("Data");
		JSONObject object = JSONML.toJSONObject(strNewsApi);
			return new ResponseEntity<>(object, HttpStatus.OK);
	}
}
