package com.mps.common.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mps.common.model.SearchResultFacet;

public class SolarSearchCntrl {
	public static boolean isbookCaseNonCiplaEnabled=true;	
	public static boolean isOnlyBookCasaEnabled=true;		
	public static boolean isOnlyCiplaEnabled=true;
	
	//public static boolean a=false;
	//public static boolean b=true;
	
	/*private static String documentTypeForNonCipla="Case OR Bookcase";
	private static String documentTypeForNonCipla="VideoAtlas OR Video OR Journal OR Article OR Book OR Chapter OR Issue OR MCQ";

	completeQuery.append("!"+Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + documentTypeForNonCipla + ")" + AND);
	completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + documentTypeForNonCipla + ")" + AND);
	completeQuery.append(Constants.SOLR_FILTER_QUERY_DOCUMENT_TYPE + ":(" + "VideoAtlas OR Video OR Journal OR Article OR Book OR Chapter OR Issue OR MCQ" + ")" + AND);
	 */
	
	//col pant -174 -author
	/*if("authorFacet".equalsIgnoreCase(facet)) {
	//	System.out.println("facetJsonArray.length()--->"+facetJsonArray.length());
		System.out.println("resultList1--->"+resultList.toString());
		System.out.println("facetCounts2--->"+facetCounts.toString());
		System.out.println("facetFieldObject3--->"+facetFieldObject.toString());
		System.out.println("facetJsonArrayFinal4--->"+facetJsonArray.toString());
		System.out.println("Finish--->");
		for (int i = 0; i < facetJsonArray.length(); i++) {				
			if (i % 2 == 0 && StringUtils.isNotBlank(facetJsonArray.getString(i))) {
				facetObject = new SearchResultFacet();					
				System.out.println("Test12--->"+facetJsonArray.getString(i));
				facetObject.setFacetDisplayValue(facetJsonArray.getString(i));
				facetObject.setFacetCount(facetJsonArray.getInt(i + 1));
				facetList.add(facetObject);
			}			
		}
		else{
		//existing fact count code;
		}*/
	
	//todo		--Good
	/*JSONObject respn = (JSONObject) new JSONObject(jsonResultString).get("response");
	JSONArray jsonArray = respn.getJSONArray("docs");
	try {	
	if(searchDTO.getDocumentType()==null || searchDTO.getDocumentType()=="") {
	int count = jsonArray.length(); // get totalCount of all jsonObjects
	int eliminateCount=0;
	for(int i=0 ; i< count; i++){   
		JSONObject jsonObject = jsonArray.getJSONObject(i); 					
		String docType=jsonObject.getString("documentType");
		System.out.println(" value: " + docType);
		if("Video".equalsIgnoreCase(docType)) {
			eliminateCount++;
			System.out.println(" Remove current Json Object: "+eliminateCount);
			jsonArray.remove(i);
			count--;
            i--;
			}
		System.out.println("jsonObject " + i + ": " + jsonObject);
		}
	}//if
} catch (JSONException e) {
	e.printStackTrace();
}
	int newCountAfterRemoval = jsonArray.length(); 
	System.out.println(" newCountAfterRemoval: "+newCountAfterRemoval);				
	final JSONObject resultData = new JSONObject();
	String resultList = resultData.put("res", jsonArray).toString();*/
	
	//displaying the occurrence of each elements in the arraylist 
	//todo
	 public static List<SearchResultFacet> countFrequencies(ArrayList<String> list) 
    { 
	 List<SearchResultFacet> facetList = new ArrayList<>();
	 // hashmap to store the frequency of element 
        Map<String, Integer> hm = new HashMap<String, Integer>(); 
  
        for (String i : list) { 
            Integer j = hm.get(i); 
            hm.put(i, (j == null) ? 1 : j + 1); 
        } 
  
        // displaying the occurrence of elements in the arraylist 
        for (Map.Entry<String, Integer> val : hm.entrySet()) { 
            System.out.println("Element " + val.getKey() + " "   + "occurs" + ": " + val.getValue() + " times");             
            
    		SearchResultFacet facetObject;
    						facetObject = new SearchResultFacet();
    					facetObject.setFacetDisplayValue(val.getKey());
    					facetObject.setFacetCount(val.getValue());
    					facetList.add(facetObject);
        } 
        return facetList;
    } //method

}
