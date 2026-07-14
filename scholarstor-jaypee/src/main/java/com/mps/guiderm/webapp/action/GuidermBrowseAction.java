package com.mps.guiderm.webapp.action;

import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import java.text.ParseException;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.HttpClient;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.itextpdf.text.pdf.codec.Base64.OutputStream;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.model.ImageBank;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.guiderm.service.GuidermBrowseService;

public class GuidermBrowseAction extends BaseAction {

	private static final long serialVersionUID = -5756262554792376216L;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	@Value("${recent.no.of.videos}")
	private String recentCount;

	@Value("${solr.url}")
	private String url;

	@Value("${use.aws.s3}")
	private String useAWSS3;
	
	@Value("${cloudfront.url}")
	private String cloudfrontURL;
	
	@Autowired
	private GuidermBrowseService guidermBrowseService;
	

	@Autowired
	FavouriteService favouriteService;

	public static final String FILE_SEP = "/";

	private String contentType;
	private String fileName;
	private InputStream inputStream;
	private String redirectionUrl;
	private List<SearchResultDTO> searchResult = new ArrayList<>();
	private List<SearchResultFacet> mainTitleFacetList = new ArrayList<>();
	private List<SearchResultFacet> keyWordFacetList = new ArrayList<>();
	private List<SearchResultFacet> authorFacetList = new ArrayList<>();
	private List<SearchResultFacet> subjectFacetList = new ArrayList<>();
	private List<SearchResultFacet> subjectCategoryFacetList = new ArrayList<>();
	private List<SearchResultFacet> documentTypeFacetList = new ArrayList<>();
	private User user;

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public InputStream getInputStream() {
		return inputStream;
	}

	public void setInputStream(InputStream inputStream) {
		this.inputStream = inputStream;
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}

	public List<SearchResultDTO> getSearchResult() {
		return searchResult;
	}

	public void setSearchResult(List<SearchResultDTO> searchResult) {
		this.searchResult = searchResult;
	}

	public List<SearchResultFacet> getMainTitleFacetList() {
		return mainTitleFacetList;
	}

	public void setMainTitleFacetList(List<SearchResultFacet> mainTitleFacetList) {
		this.mainTitleFacetList = mainTitleFacetList;
	}

	public List<SearchResultFacet> getKeyWordFacetList() {
		return keyWordFacetList;
	}

	public void setKeyWordFacetList(List<SearchResultFacet> keyWordFacetList) {
		this.keyWordFacetList = keyWordFacetList;
	}

	public List<SearchResultFacet> getAuthorFacetList() {
		return authorFacetList;
	}

	public void setAuthorFacetList(List<SearchResultFacet> authorFacetList) {
		this.authorFacetList = authorFacetList;
	}

	public List<SearchResultFacet> getSubjectFacetList() {
		return subjectFacetList;
	}

	public void setSubjectFacetList(List<SearchResultFacet> subjectFacetList) {
		this.subjectFacetList = subjectFacetList;
	}

	public List<SearchResultFacet> getSubjectCategoryFacetList() {
		return subjectCategoryFacetList;
	}

	public void setSubjectCategoryFacetList(List<SearchResultFacet> subjectCategoryFacetList) {
		this.subjectCategoryFacetList = subjectCategoryFacetList;
	}

	public List<SearchResultFacet> getDocumentTypeFacetList() {
		return documentTypeFacetList;
	}

	public void setDocumentTypeFacetList(List<SearchResultFacet> documentTypeFacetList) {
		this.documentTypeFacetList = documentTypeFacetList;
	}

	public List<SearchResultFacet> getPubYearFacetList() {
		return pubYearFacetList;
	}

	public void setPubYearFacetList(List<SearchResultFacet> pubYearFacetList) {
		this.pubYearFacetList = pubYearFacetList;
	}

	public List<SearchResultFacet> getBookTypeFacetList() {
		return bookTypeFacetList;
	}

	public void setBookTypeFacetList(List<SearchResultFacet> bookTypeFacetList) {
		this.bookTypeFacetList = bookTypeFacetList;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}
	 private int news_id; 

	    public void setNews_id(int news_id) {
	        this.news_id = news_id;
	    }

	private List<SearchResultFacet> pubYearFacetList = new ArrayList<>();
	private List<SearchResultFacet> bookTypeFacetList = new ArrayList<>();
	// for Image Bank POC 	
		@Action(value = "guidermImageBank",results = { @Result(name = SUCCESS, location = "ftl/imagebank/guidermImageBank.ftl") })
		public String guidermImageBank() {
			
			getLogger().debug("In GuidermBrowseAction  - GuidermImageBank -------------->");

			List<ImageBank> imageBankFirst = new ArrayList<>();
			List<ImageBank> imageBankSecound = new ArrayList<>();
			List<ImageBank> imageBankThird = new ArrayList<>();
			List<ImageBank> imageBankfourth = new ArrayList<>();
			List<ImageBank> imageBankFifth = new ArrayList<>();
			List<ImageBank> imageBankSixth = new ArrayList<>();
			//List<ImageBank> imageBankseventh = new ArrayList<>();
			
			List<String> keys = new ArrayList<>();
			ImageBank m= new ImageBank();
			HttpServletRequest request = getRequest();
			String[] elements= null;
			SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
			
			if (sto != null && sto.getUser() != null && sto.getUser().getCustomerType().equalsIgnoreCase(Constants.GUIDERM)) {
				String category = request.getParameter("category");
				
				
		        if(category==null) {
		        // category = "Guiderm_s";
				   category = "DERMATOLOGY";
			     }
				request.setAttribute("selectedCategory", category);
				String keywordSearch = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
				if(!keywordSearch.equals("all")) {
					request.setAttribute("keyword", keywordSearch);	
					request.setAttribute("speciality", convert(keywordSearch));
				}else {
					request.setAttribute("speciality", convert(category));
				}
				request.setAttribute("noheaderSearch", "Y");
				Set<String> list = new HashSet<>();
				String hh = "";
				String next= request.getParameter("next");
				String page= request.getParameter("nextPage");
				if(!StringUtils.isNotBlank(next) && next!="Y") {
				List<String> keySpecialities = guidermBrowseService.getAllGuidermKewords(category);
				if(CollectionUtils.isNotEmpty(keySpecialities)) {
					String keysCommaSeparated = String.join(",", keySpecialities);
					for(int s=0;s<keysCommaSeparated.length();s++) {
						elements = keysCommaSeparated.split(",");
					}
					TreeSet<String> sorted = new TreeSet<String>();
					for(String ss:elements) {
						sorted.add(ss.toLowerCase().trim());
					}
					List<String> fixedLenghtList = convertSetToList(sorted); 
					//List<String> fixedLenghtList = Arrays.asList(elements);
					fixedLenghtList.remove("ca2+ channel blocker");
					request.setAttribute("keyValue", fixedLenghtList);
				}
				request.setAttribute("bookSpecialities", keySpecialities);
				}
				

				String childCategory = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
				request.setAttribute("childCategory", childCategory);

				String sortBy = request.getParameter("sortBy");
				request.setAttribute("sortBy", sortBy);
				String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";

				String items = request.getParameter("items");
				int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : 24;
				request.setAttribute("itemPerPage", itemPerPage);

				int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
				request.setAttribute("nextPage", pageNumber+1);
				int startCount = Constants.LOOP_INT_0;
				if (pageNumber > Constants.LOOP_INT_1) {
					startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
				}

				List<ImageBank> imageBank = guidermBrowseService.getImageList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory);
				
				if (CollectionUtils.isNotEmpty(imageBank)) {
					request.setAttribute("books", imageBank);
					
					int total = guidermBrowseService.getCiplaImagesCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory);
					request.setAttribute("total", total);
					if(imageBank.size()>3) {
						for(int i=0 ;i<4 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankFirst.add(m);
						}
					}else {
						for(int i=0 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankFirst.add(m);
						}
					}
					if(imageBank.size()>3 && imageBank.size()>7) {
						for(int i=4 ;i<8 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankSecound.add(m);
						}
					}else {
						for(int i=4 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankSecound.add(m);
						}
					}
					if(imageBank.size()>7 && imageBank.size()>11) {
						for(int i=8 ;i<12 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankThird.add(m);
						}
					}else {
						for(int i=7 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankThird.add(m);
						}
					}
					if(imageBank.size()>11 && imageBank.size()>15) {
						for(int i=12 ;i<16 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankfourth.add(m);
						}
					}else {
						for(int i=11 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankfourth.add(m);
						}
					}
					if(imageBank.size()>15 && imageBank.size()>19) {
						for(int i=16 ;i<20 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankFifth.add(m);
						}
					}else {
						for(int i=15 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankFifth.add(m);
						}
					}
					if(imageBank.size()>19 && imageBank.size()>23) {
						for(int i=20 ;i<24 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankSixth.add(m);
						}
					}else {
						for(int i=19 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankSixth.add(m);
						}
					}
					request.setAttribute("imageBankFirst", imageBankFirst);
					request.setAttribute("imageBankSecound", imageBankSecound);
					request.setAttribute("imageBankThird", imageBankThird);
					request.setAttribute("imageBankfourth", imageBankfourth);
					request.setAttribute("imageBankFifth", imageBankFifth);
					request.setAttribute("imageBankSixth", imageBankSixth);
					int nextValue = pageNumber + Constants.LOOP_INT_1;
					int previousValue = pageNumber - Constants.LOOP_INT_1;
					Map<String, String> paginationMap = new LinkedHashMap<>();
					if (total > itemPerPage) {
						if (pageNumber > 1) {
							paginationMap.put(Constants.PAGINATION_FIRST, "1");
							paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
						}
						int count = (int) Math.ceil((float) total / itemPerPage);
						int pageNo = Constants.LOOP_INT_0;
						if (pageNumber >= Constants.LOOP_INT_5) {
							pageNo = pageNumber - Constants.LOOP_INT_3;
						}
						int loopArticle = Constants.LOOP_INT_1 + pageNo;
						if ((loopArticle) > count) {
							loopArticle = count;
						}
						/*for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
							paginationMap.put(String.valueOf(i), String.valueOf(i));
						}*/
						paginationMap.put(String.valueOf(pageNumber), String.valueOf(pageNumber));
						request.setAttribute("totalPageCount", count);
						if (pageNumber < count) {
							paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
							paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
						}
						request.setAttribute("sizeResult", paginationMap);
						
						if(pageNumber == count) {
							request.setAttribute("nextPage", count);
						}else {
							request.setAttribute("nextPage", pageNumber+1);
						}
					}
					
					request.setAttribute("pageNumber", pageNumber);
					
					startCount = (pageNumber * itemPerPage - itemPerPage + 1);
					request.setAttribute("startCount", startCount);

					int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
					request.setAttribute("endCount", endCount);
				} else {
					request.setAttribute("pageNumber", 0);
					request.setAttribute("startCount", 0);
					request.setAttribute("endCount", 0);
					request.setAttribute("total", 0);
				}
			}
			
			request.setAttribute("isCipla", "Y");
			return SUCCESS;
		}
		
		
		//@Action(value = "browseCiplaImageBank", interceptorRefs = { @InterceptorRef("ciplaSessionTrackingInterceptor") }, results = { @Result(name = SUCCESS,type = FREEMARKER, location = "ftl/imagebank/imagesBrowse.ftl") })
		 @Action(value = "browseGuidermImageBank",results = { @Result(name = SUCCESS,type = FREEMARKER, location = "ftl/imagebank/imagesBrowse.ftl") })
		public String browseGuidermImageBank() {
			
			List<ImageBank> imageBankFirst = new ArrayList<>();
			List<ImageBank> imageBankSecound = new ArrayList<>();
			List<ImageBank> imageBankThird = new ArrayList<>();
			ImageBank m= new ImageBank();
			String[] elements= null;
			HttpServletRequest request = getRequest();
			getLogger().debug("In GuidermBrowseAction  - browseGuidermImageBank -------------->");
			SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
			if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase(Constants.IS_CIPLA)) {
				String category = sto.getUser().getSpeciality();
				request.setAttribute("selectedCategory", category);
				String keywordSearch = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
				if(!keywordSearch.equals("all")) {
					request.setAttribute("keyword", keywordSearch);	
					request.setAttribute("speciality", convert(keywordSearch));
				}else {
					request.setAttribute("keyword", keywordSearch);	
					request.setAttribute("speciality", convert(category));
				}
				request.setAttribute("noheaderSearch", "Y");
				List<String> keySpecialities = guidermBrowseService.getAllGuidermKewords(category);
				if(CollectionUtils.isNotEmpty(keySpecialities)) {
					String keysCommaSeparated = String.join(",", keySpecialities);
					for(int s=0;s<keysCommaSeparated.length();s++) {
						elements = keysCommaSeparated.split(",");
						
					}
					// step two : convert String array to list of String
					List<String> fixedLenghtList = Arrays.asList(elements);
					Collections.sort(fixedLenghtList);
					request.setAttribute("keyValue", fixedLenghtList);
				}
				
				String childCategory = StringUtils.isNotBlank(request.getParameter("documentType")) ? request.getParameter("documentType") : "all";
				request.setAttribute("childCategory", childCategory);

				String sortBy = request.getParameter("sortBy");
				request.setAttribute("sortBy", sortBy);
				String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "publishing_year";

				String items = request.getParameter("items");
				int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
				request.setAttribute("itemPerPage", itemPerPage);

				int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
				int startCount = Constants.LOOP_INT_0;
				if (pageNumber > Constants.LOOP_INT_1) {
					startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
				}
				
				List<ImageBank> imageBank = guidermBrowseService.getImageList(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory);
				getLogger().debug("In imageBank Length  - imageBank -------------->");
				if (CollectionUtils.isNotEmpty(imageBank)) {
					getLogger().debug("In imageBank Length  - imageBank not null -------------->");
					request.setAttribute("books", imageBank);
					request.setAttribute("size", imageBank.size());
					if(imageBank.size()>3) {
						for(int i=0 ;i<4 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankFirst.add(m);
						}
					}else {
						for(int i=0 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankFirst.add(m);
						}
					}
					if(imageBank.size()>3 && imageBank.size()>7) {
						for(int i=4 ;i<8 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankSecound.add(m);
						}
					}else {
						for(int i=4 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankSecound.add(m);
						}
					}
					if(imageBank.size()>7 && imageBank.size()>11) {
						for(int i=8 ;i<12 ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankThird.add(m);
						}
					}else {
						for(int i=7 ;i<imageBank.size() ;i++) {
							m= new ImageBank();
							m.setImageLogo(imageBank.get(i).getImageLogo());
							m.setCaption(imageBank.get(i).getCaption());
							imageBankThird.add(m);
						}
					}
					request.setAttribute("imageBankFirst", imageBankFirst);
					request.setAttribute("imageBankSecound", imageBankSecound);
					request.setAttribute("imageBankThird", imageBankThird);
					int total = guidermBrowseService.getCiplaImagesCount(getPublisherCode(), category, Constants.INFO_TYPE_BOOK, childCategory);
					request.setAttribute("total", total);

					int nextValue = pageNumber + Constants.LOOP_INT_1;
					int previousValue = pageNumber - Constants.LOOP_INT_1;
					Map<String, String> paginationMap = new LinkedHashMap<>();
					if (total > itemPerPage) {
						if (pageNumber > 1) {
							paginationMap.put(Constants.PAGINATION_FIRST, "1");
							paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
						}
						int count = (int) Math.ceil((float) total / itemPerPage);
						request.setAttribute("totalPageCount", count);
						int pageNo = Constants.LOOP_INT_0;
						if (pageNumber >= Constants.LOOP_INT_1) {
							pageNo = pageNumber - Constants.LOOP_INT_0;
						}
						int loopArticle = Constants.LOOP_INT_1 + pageNo;
						if ((loopArticle) > count) {
							loopArticle = count;
						}
						paginationMap.put(String.valueOf(pageNumber), String.valueOf(pageNumber));
						/*for (int i = pageNumber + pageNo; i <= loopArticle; i++) {
							paginationMap.put(String.valueOf(i), String.valueOf(i));
						}*/

						if (pageNumber < count) {
							paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
							paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
						}
						request.setAttribute("sizeResult", paginationMap);
						if(pageNumber == count) {
							request.setAttribute("nextPage", count);
						}else {
							request.setAttribute("nextPage", pageNumber+1);
						}
					}

					request.setAttribute("pageNumber", pageNumber);

					startCount = (pageNumber * itemPerPage - itemPerPage + 1);
					request.setAttribute("startCount", startCount);

					int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
					request.setAttribute("endCount", endCount);
				} else {
					request.setAttribute("pageNumber", 0);
					request.setAttribute("startCount", 0);
					request.setAttribute("endCount", 0);
					request.setAttribute("total", 0);
				}
			}
			request.setAttribute("isCipla", "Y");
			return SUCCESS;
		}
		
		 public String convert(String str) 
		    { 
		        char ch[] = str.toCharArray(); 
		        for (int i = 0; i < str.length(); i++) { 
		        	if (i == 0 && ch[i] != ' ' ||  
		                ch[i] != ' ' && ch[i - 1] == ' ') { 
		        		if (ch[i] >= 'a' && ch[i] <= 'z') { 
		        			ch[i] = (char)(ch[i] - 'a' + 'A'); 
		                } 
		            } 
		        	else if (ch[i] >= 'A' && ch[i] <= 'Z')  
		        		ch[i] = (char)(ch[i] + 'a' - 'A');             
		        } 
		        String st = new String(ch); 
		        return st; 
		    } 
		 public static <String> List<String> convertSetToList(Set<String> set) 
		    { 
		        // create an empty list 
		        List<String> list = new ArrayList<>(); 
		  
		        // push each element in the set into the list 
		        for (String t : set) 
		            list.add(t); 
		  
		        // return the list 
		        return list; 
		    } 
		 
		 
		 @Action(value = "guidermNews",results = {@Result(name = SUCCESS, location = "common/guidermnews.jsp"),@Result(name = "redirectHome", type = "redirect", location = "/guidermHome")})
				public String guidermNews() {
				    HttpServletRequest request = ServletActionContext.getRequest();
				    SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
				    System.out.println("Start In guidermNews API with news_id = " + news_id);
				    String newsIdStr = request.getParameter("newsId");
					request.setAttribute("newsId", newsIdStr);
					
					Long userId=sto.getUser().getUserId();
					Integer news_id=Integer.parseInt(newsIdStr);
					
					System.out.println("Start In guidermNews API with newsid = " + newsIdStr);

				    if (sto != null && sto.getUser() != null &&
				        Constants.GUIDERM.equalsIgnoreCase(sto.getUser().getCustomerType())) {

				        try {
				            String apiUrl = "https://gmapi.mpstechnologies.com/api/getNewsById";				            
				            String jsonInput = String.format("{\"user_id\":%d,\"news_id\":%d}", userId, news_id);


				            URL url = new URL(apiUrl);
				            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

				            conn.setRequestMethod("POST");
				            conn.setRequestProperty("Content-Type", "application/json");
				            conn.setDoOutput(true);

				            try (BufferedWriter writer = new BufferedWriter(
				                    new OutputStreamWriter(conn.getOutputStream(), StandardCharsets.UTF_8))) {
				                writer.write(jsonInput);
				                writer.flush();
				            }

				            int responseCode = conn.getResponseCode();
				            System.out.println("Response Code: " + responseCode);

				            InputStream responseStream = (responseCode == HttpURLConnection.HTTP_OK)
				                    ? conn.getInputStream()
				                    : conn.getErrorStream();

				            String responseBody;
				            try (Scanner scanner = new Scanner(responseStream, StandardCharsets.UTF_8.name())) {
				                responseBody = scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
				            }

				            JSONObject jsonObj = new JSONObject(responseBody);
				            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

				            if (jsonObj.has("News")) {
				                JSONArray newsArray = jsonObj.getJSONArray("News");
				                if (newsArray.length() > 0) {
				                    JSONObject newsItem = newsArray.getJSONObject(0);
				                    request.setAttribute("thumbnail", newsItem.optString("thumbnail"));
				                    request.setAttribute("news_title", newsItem.optString("news_title"));
				                    request.setAttribute("author", newsItem.optString("author_name"));
				                    request.setAttribute("highlights", newsItem.optString("highlights"));
				                    request.setAttribute("news", newsItem.optString("news"));
				                    request.setAttribute("viewCount", newsItem.optInt("views_cnt"));
				                    request.setAttribute("likes_cnt", newsItem.optInt("likes_cnt"));

				                    try {
				                        Date publishDate = dateFormat.parse(newsItem.optString("publish_date"));
				                        request.setAttribute("publish_date", publishDate);
				                    } catch (ParseException e) {
				                        e.printStackTrace();
				                    }
				                }
				            }

				            if (jsonObj.has("RelatedNews")) {
				                JSONArray relatedNewsArray = jsonObj.getJSONArray("RelatedNews");
				                List<Map<String, Object>> relatedNewsList = new ArrayList<>();

				                for (int i = 0; i < relatedNewsArray.length(); i++) {
				                    JSONObject obj = relatedNewsArray.getJSONObject(i);
				                    Map<String, Object> map = obj.toMap();

				                    if (obj.has("publish_date")) {
				                        try {
				                            Date date = dateFormat.parse(obj.getString("publish_date"));
				                            map.put("publish_date", date);
				                        } catch (ParseException e) {
				                            e.printStackTrace();
				                        }
				                    }
				                    relatedNewsList.add(map);
				                }
				                request.setAttribute("relatedNews", relatedNewsList);
				            }
				            conn.disconnect();
				        } catch (Exception e) {
				            e.printStackTrace();
				        }

				        System.out.println("End In guidermNews API — Returning SUCCESS");
				        return SUCCESS;

				    } else {
				        System.out.println("User not authorized — Redirecting to Home");
				        return "redirectHome";
				    }
				}
		 
				
			// Show All the list of recentNews
			@Action( value = "recentNews",results = {@Result(name = SUCCESS, location = "common/guidermnewsall.jsp"),@Result(name = "redirectHome", type = "redirect", location = "/guidermHome")})
			    public String guidermnewsall() {
				HttpServletRequest request = ServletActionContext.getRequest();
			    SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
				  if (sto != null && sto.getUser() != null &&
					        Constants.GUIDERM.equalsIgnoreCase(sto.getUser().getCustomerType())) {
			        System.out.println("In RecentNews API — Returning SUCCESS");
			        return SUCCESS;

			    } else {
			        System.out.println("User not authorized — Redirecting to Home");
			        return "redirectHome";
			    }

			    }


}


