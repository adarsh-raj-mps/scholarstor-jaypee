package com.mps.common.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mps.common.webapp.interceptor.AuthenticationInterceptor;

/*Google Indexing
@Arun Bansal 17Oct19
	SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
*/
public class GoogleIndexingNonDoiAndJCodeValidation {	
	
	static boolean isAllEnabled=false;
	private static final Logger log = LogManager.getLogger(AuthenticationInterceptor.class);
	
	//method for all future developers
	//https://jaypee.mpstechnologies.com/video/9789350258668/10719 --->"video" is unique actionUniqueString in url.
	public static String urlValidateAll(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		log.debug("GoogleIndexingNonDoiAndJCodeValidation...****************** Mahi******************************");
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeejournals") || urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm") )  ) 
			//if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("digitallibrary") || urlPath.contains("ciplamed")) && urlPath.contains(actionUniqueString) )
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validUrlValidateAll";					
	}//urlValidateAll		
	
		
	public static String urlValidateAllExceptMainJournal(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if(!((urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("obgynhub") || urlPath.contains("guiderm"))  ) 
			{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validUrlValidateAll";					
	}//urlValidateAll	
	
	
	public static String onlyJPD(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( ! (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies") || urlPath.contains("guiderm")))			
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validUrlValidateAll";					
	}//onlyMainJournal		
	
	
	public static String onlyMainJournal(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( ! (urlPath.contains("jaypeejournals") || urlPath.contains("jaypee.mpstechnologies") || urlPath.contains("guiderm"))) 			
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validUrlValidateAll";					
	}//onlyMainJournal		
	
	//unused
	public static String onlySunPharmaCheck(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( ( urlPath.contains("digitallibrary") ))  ) 
			{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validonlySunPharmaCheck";					
	}//onlySunPharmaCheck		
	
	public static String onlyCiplaMedCheck(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !(  urlPath.contains("ciplamed"))  ) 
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validonlyCiplaMedCheck";					
	}//onlyCiplaMedCheck
	
	
	public static String urlValidateOnlyCipla_And_NotLogin(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( (urlPath.contains("ciplamed"))  ) 
			{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "urlValidateOnlyCipla_And_NotLogin";					
	}//urlValidateOnlyCipla_And_NotLogin	
	
	public static String mainJournal(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if(urlPath.contains("jaypeejournals") || urlPath.contains("guiderm")) 			
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validMainJournal";					
	}//onlyMainJournal		
	
		
	//For Non Sun Pharma
		
	//method for all future developers
	//https://jaypee.mpstechnologies.com/video/9789350258668/10719 --->"video" is unique actionUniqueString in url.
	public static String urlValidateExcludeNonSunPharma(HttpServletRequest request, HttpServletResponse response,Logger logger,String actionUniqueString,String actionClassName, String actionClassMethodName) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub") || urlPath.contains("guiderm")))		
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +actionClassName+"."+actionClassMethodName+e.getMessage());
			}
		}
		}//
		return "validUrlValidateExcludeNonSunPharma";					
	}//urlValidateExcludeNonSunPharma
	
	
	
	//For All including SunPharma
	
	//dsjuog.localhost.com/books
	//ciplamed.localhost.com/books
	//diabetesdigitallibrary.localhost.com/books
	//jaypeedigital.localhost.com/books
	//jaypeejournals.localhost.com/books
	//http://jaypee.mpstechnologies.localhost.com/books  QA is diif for JPD and Journal
	//BookBrowseAction.java:-->@Action(value = "books"--->public String fetchBooks()
	/*if(GoogleIndexingNonDoiAndJCodeValidation.booksUrlCheck(request, response, getLogger())==null) {
		return null;
	}*/
	public static String booksUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {		
		//if(sto.getUser()==null && urlPath.contains("books"))	
		
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && urlPath.contains("books") ) 
		{
			String serverName = request.getServerName();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);
				//response.sendRedirect("https://"+"www.jsaapd.com");
				//response.sendRedirect("https://"+serverName);
				//response.sendError(HttpServletResponse.SC_EXPECTATION_FAILED);
				//response.sendRedirect("https://"+"www.google.com");				
				//response.sendRedirect("http://www.google.com");
				//if("still journal url home problem--check jaypeejournals here in url") {//response.sendRedirect(redirectUrl+"/journalHome");}
				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"BookBrowseAction.fetchBooks()::"+e.getMessage());
			}
		}
	}//
		return "validBookURL";						
	}//booksUrlCheck
	
	//BookAction.java-->@Action(value = "bookDetails"--->bookDetails()
	/*if(GoogleIndexingNonDoiAndJCodeValidation.singBookUrlCheck(request, response, getLogger())==null) {
	return null;
	}*/
	public static String singBookUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && urlPath.contains("book") ) 
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"BookAction..bookDetails()::"+e.getMessage());
			}
		}
		}//
		return "validBookSeriesURL";					
	}//singBookUrlCheck
	
	//ChapterAction.java--->@Action(value = "chapterDetails"--->chapterDetails()
	/*if(GoogleIndexingNonDoiAndJCodeValidation.singChapterUrlCheck(request, response, getLogger())==null) {
	return null;
	}*/
	public static String singChapterUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && urlPath.contains("chapter") ) 
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"ChapterAction.chapterDetails()::"+e.getMessage());
			}
		}
		}//
		return "validChapterURL";					
	}//singChapterUrlCheck
	
	
	
	//BookBrowseAction.java:-->@Action(value = "bookSeries"-->	public String bookSeriesList()	
	/*if(GoogleIndexingNonDoiAndJCodeValidation.bookSeriesUrlCheck(request, response, getLogger())==null) {
		return null;
	}*/
	public static String bookSeriesUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && (urlPath.contains("bookSeries") || urlPath.contains("seriesBooks"))) 
		{
			String serverName = request.getServerName();
			//String protocol =request.getScheme();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"BookBrowseAction.bookSeriesList()()::"+e.getMessage());
			}
		}
		}//
		return "validBookSeriesURL";					
	}//bookSeriesUrlCheck
	
	//VideoAction.java-->@Action(value = "videoList"--->public String videoList()	-->For AllVideos
	/*if(GoogleIndexingNonDoiAndJCodeValidation.videoListUrlCheck(request, response, getLogger())==null) {
		return null;
	}*/
	public static String videoListUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && urlPath.contains("videoList") ) 
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"VideoAction.videoList()()::"+e.getMessage());
			}
		}
		}//
		return "validVideoListUrlCheckURL";					
	}//videoListUrlCheck
	
	//VideoAction.java--->@Action(value = "videoDetails"--->videoDetails()
	//https://jaypee.mpstechnologies.com/video/9789350258668/10719
	/*if(GoogleIndexingNonDoiAndJCodeValidation.videoUrlCheck(request, response, getLogger())==null) {
	return null;
	}*/
	public static String videoUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && urlPath.contains("video") ) 
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"VideoAction.videoDetails()()::"+e.getMessage());
			}
		}
		}//
		return "validVideoUrlCheckURL";					
	}//videoUrlCheck
	
	
	//ChapterReaderAction--->@Action(value = "chapterReader"--->chapterReader()
	public static String eRederChapterUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")))
		//if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("digitallibrary") || urlPath.contains("ciplamed")) && urlPath.contains("eReader/chapter") ) 
		{
			String serverName = request.getServerName();			
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"ChapterReaderAction.chapterReader()()::"+e.getMessage());
			}
		}
		}//
		return "validReaderChapterUrlCheckURL";					
	}//eRederChapterUrlCheck
	
	
		
		//For Non Sun Pharma
		
		
	//videos/1/12 --VIDEOATLAS --Action ?Seems no mapping like ??
	//VideoAction.java--->@Action(value = "videoAtlas"-->videoAtlas()
	//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
	 /* HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.videosUrlCheck(request, response, getLogger())==null) {
	   return null;
	   }*/
	public static String videosUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("digitallibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm") && urlPath.contains("videoAtlas")))
		{
			String serverName = request.getServerName();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"VideoAction.videoAtlas()()::"+e.getMessage());
			}
		}
		}//
		return "validVideostUrlCheckURL";					
	}//videosUrlCheck
	
	
	
	//BrowseAction.java---->@Action(value = "journals"--->public String journals()  journals/all/1/10 
	/*HttpServletResponse response = getResponse();
	 if(GoogleIndexingNonDoiAndJCodeValidation.allJournalsUrlCheck(request, response, getLogger())==null) {
	 return null;
	 }*/
	public static String allJournalsUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary")|| urlPath.contains("ciplamed")|| urlPath.contains("obgynhub") ||  urlPath.contains("guiderm")) && urlPath.contains("journals")   ) 
		{
			String serverName = request.getServerName();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"BrowseAction.journals()::"+e.getMessage());
			}
		}
		}//
		return "validAllJournalUrlCheckURL";					
	}//allJournalsUrlCheck
	
	//MCQAction.java---->@Action(value = "mcqs"--->public String fetchMCQCategories()
	/*HttpServletResponse response = getResponse();
	if(GoogleIndexingNonDoiAndJCodeValidation.mcqsUrlCheck(request, response, getLogger())==null) {
	return null;
	}*/
		public static String mcqsUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
			boolean isCurrEnabled=true;
			if(isAllEnabled && isCurrEnabled) {
			String urlPath=request.getRequestURL().toString();
			if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) && urlPath.contains("mcqs") ) 
			{
				String serverName = request.getServerName();
				String protocol =urlProtocolType(request);
				String redirectUrl =protocol+"://"+serverName;
				try {					
					response.sendRedirect(redirectUrl);				
					return null;		
				}catch (Exception e) {
					logger.debug("Exception while Redirect to : "+redirectUrl +"MCQAction.fetchMCQCategories()()::"+e.getMessage());
				}
			}
			}//
			return "validMCQStUrlCheckURL";					
		}//mcqsUrlCheck
		
		
	//BookBrowseAction.java---->@Action(value = "bookReview"---->fetchBookReview() ,bookReview/Doody/1/10 and bookReview/Other/1/10
		/*HttpServletResponse response = getResponse();
		if(GoogleIndexingNonDoiAndJCodeValidation.bookReviewUrlCheck(request, response, getLogger())==null) {
		return null;
		}*/
		public static String bookReviewUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
			boolean isCurrEnabled=true;
			if(isAllEnabled && isCurrEnabled) {
			String urlPath=request.getRequestURL().toString();
			if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ciplamed")|| urlPath.contains("guiderm")) && urlPath.contains("bookReview") ) 
			{
				String serverName = request.getServerName();
				String protocol =urlProtocolType(request);
				String redirectUrl =protocol+"://"+serverName;
				try {					
					response.sendRedirect(redirectUrl);				
					return null;		
				}catch (Exception e) {
					logger.debug("Exception while Redirect to : "+redirectUrl +"BookBrowseAction.bookReviewUrlCheck()()::"+e.getMessage());
				}
			}
			}//
			return "validBookReviewUrlCheck";					
		}//bookReviewUrlCheck
		
	
	//PartnerAction.java--->@Action(value = "partners"--->showPartners()
		/*HttpServletResponse response = getResponse();
		if(GoogleIndexingNonDoiAndJCodeValidation.partnersUrlCheck(request, response, getLogger())==null) {
		return null;
		}*/
		public static String partnersUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
			boolean isCurrEnabled=true;
			if(isAllEnabled && isCurrEnabled) {
			String urlPath=request.getRequestURL().toString();
			if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ciplamed")|| urlPath.contains("guiderm")) && urlPath.contains("partners") ) 
			{
				String serverName = request.getServerName();
				String protocol =urlProtocolType(request);
				String redirectUrl =protocol+"://"+serverName;
				try {					
					response.sendRedirect(redirectUrl);				
					return null;		
				}catch (Exception e) {
					logger.debug("Exception while Redirect to : "+redirectUrl +"PartnerAction.showPartners()()::"+e.getMessage());
				}
			}
			}//
			return "validPartnersUrlCheck";					
		}//partnersUrlCheck
		
		
	//LibrarianAction.java--->@Action(value = "librarian"-->subCategoryAction()
		/*HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		if(GoogleIndexingNonDoiAndJCodeValidation.librarianUrlCheck(request, response, getLogger())==null) {
		return null;
		}*/
	public static String librarianUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ciplamed")|| urlPath.contains("guiderm")) && urlPath.contains("librarian") ) 
		{
			String serverName = request.getServerName();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"LibrarianAction.subCategoryAction()()::"+e.getMessage());
			}
		}
		}//
		return "validLibrarianUrlCheck";					
	}//librarianUrlCheck
	
	
	/*https://jaypee.mpstechnologies.com/lockedJournalVideo/WJOLS/20140
		http://jaypee.ciplamed.mpstechnologies.com/lockedJournalVideo/WJOLS/20140
		"https://wjols.mpstechnologies.com/lockedJournalVideo/WJOLS/20143" 
	 */	
	/*
	HttpServletResponse response = getResponse();
	if(GoogleIndexingNonDoiAndJCodeValidation.lockedJournalVideoUrlCheck(request, response, getLogger())==null) {
	return null;
	}*/
	//PublicationAction.java--->@Action(value = "lockedJournalVideo"--->lockedJournalVideo()
	public static String lockedJournalVideoUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeedigital") || urlPath.contains("jaypee.mpstechnologies")) || urlPath.contains("ortholibrary") || urlPath.contains("entdigitallibrary") || urlPath.contains("respiratorydigitallibrary") || urlPath.contains("digitallibrary") || urlPath.contains("physicianlibrary") || urlPath.contains("ciplamed")|| urlPath.contains("obgynhub")|| urlPath.contains("guiderm")) ) 
		{
			String serverName = request.getServerName();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"PublicationAction.lockedJournalVideo()()::"+e.getMessage());
			}
		}
		}//
		return "validlockedJournalVideoUrlCheck";					
	}//lockedJournalVideoUrlCheck
	
	
	//Only for jaypeejournals
	
	
	//BrowseAction.java--->@Action(value = "publications"--->fetchPublications()
	//Done---->Only for journalHome
	//https://www.aijoc.com/publications/all/6
	//https://www.aijoc.com/publications/all
	/*
	if(GoogleIndexingNonDoiAndJCodeValidation.publicationsUrlCheck(request, response, getLogger())==null) {
	return null;
	}*/
	public static String publicationsUrlCheck(HttpServletRequest request, HttpServletResponse response,Logger logger) {
		boolean isCurrEnabled=true;
		if(isAllEnabled && isCurrEnabled) {
		String urlPath=request.getRequestURL().toString();
		if( !( (urlPath.contains("jaypeejournals") || urlPath.contains("jaypee.mpstechnologies")|| urlPath.contains("guiderm")) ) && urlPath.contains("publications") ) 
		{
			String serverName = request.getServerName();
			String protocol =urlProtocolType(request);
			String redirectUrl =protocol+"://"+serverName;
			try {					
				response.sendRedirect(redirectUrl);				
				return null;		
			}catch (Exception e) {
				logger.debug("Exception while Redirect to : "+redirectUrl +"PublicationAction.editorialBoard()::"+e.getMessage());
			}
		}
		}//
		return "validpublicationsUrlCheck";					
	}//publicationsUrlCheck
	
	
	public static String urlProtocolType(HttpServletRequest request) {
		String s="https";
		if(!request.isSecure()) {
			s="http";
		}
		return s;
	}

	public static String schemeType(HttpServletRequest request) {
		String protocol =request.getScheme();
		return protocol;
	}
	
}//class
