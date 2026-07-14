package com.mps.journal.webapp.interceptor;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.Institute;
import com.mps.common.model.PublishedContentDetailDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.Recommendation;
import com.mps.common.model.Role;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.model.User;
import com.mps.common.service.AccessControl;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.MemcacheClient;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.service.UserAccountService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

public class FetchCommonDataInterceptor implements Interceptor {
	private static final long serialVersionUID = 6518179805003245483L;
	
	@Autowired
	private AccessControl accessControl;
	
	@Autowired
	private IBrowseService iBrowseService;
	
	@Autowired
	private UserAccountService userAccountService;

	@Resource
	private JournalService journalService;

	@Autowired
	SubjectCategoryService subjectCategoryService;
	
	@Autowired
	private InstituteDAO insDao;

	@Autowired
	private MemcacheClient memcacheClient;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Value("${environment.type}")
	private String environmentType;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Value("${home.page.url}")
	private String homePageUrl;

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${home.page.url}")
	private String appStaticUrl;

	@Value("${use.aws.s3}")
	private String useAWSS3;

	@Value("${cloudfront.url}")
	private String cloudfrontUrl;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	@Value("${page.no.of.videos}")
	private int defaultNoOfVideos;

	@Value("${admin.login.url}")
	private String adminLogin;

	private static final Logger log = LogManager.getLogger(FetchCommonDataInterceptor.class);

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Inside FetchCommonDataInterceptor");
		try {
			HttpServletRequest request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();

			if (session.getAttribute("homePageUrl") == null) {
				session.setAttribute("homePageUrl", homePageUrl);
			}

			if (session.getAttribute("environmentType") == null) {
				session.setAttribute("environmentType", environmentType);
			}

			if (session.getAttribute("cloudfrontUrl") == null) {
				session.setAttribute("cloudfrontUrl", cloudfrontUrl);
			}

			if (session.getAttribute("defaultNoOfItems") == null) {
				session.setAttribute("defaultNoOfItems", defaultNoOfItems);
			}

			if (session.getAttribute("defaultNoOfVideos") == null) {
				session.setAttribute("defaultNoOfVideos", defaultNoOfVideos);
			}

			PublisherDTO publisherDetail = null;
			String pubKey = CacheUtil.createCacheKey("PublisherDetail", publisherCode);
			if (cacheEnabled) {
				publisherDetail = (PublisherDTO) memcacheClient.get(pubKey);
			}
			if (publisherDetail == null) {
				log.debug("CACHE MISS → PublisherDetail, fetching from DB");
				publisherDetail = iBrowseService.getPublisherDetailByCode(publisherCode, useAWSS3, cloudfrontUrl);
				if (cacheEnabled && publisherDetail != null) {
					memcacheClient.setData(pubKey, 1, publisherDetail);
				}
			} else {
				log.debug("CACHE HIT  → PublisherDetail");
			}
			request.setAttribute("publisherDetail", publisherDetail);

			List<Recommendation> recommendations = null;
			String recKey = CacheUtil.createCacheKey("Recommendations", publisherCode);
			if (cacheEnabled) {
				recommendations = (List<Recommendation>) memcacheClient.get(recKey);
			}
			if (recommendations == null) {
				log.debug("CACHE MISS → Recommendations, fetching from DB");
				recommendations = iBrowseService.getRecommendations(true, true, useAWSS3, cloudfrontUrl);
				if (cacheEnabled && recommendations != null) {
					memcacheClient.setData(recKey, 1, recommendations);
				}
			} else {
				log.debug("CACHE HIT  → Recommendations");
			}
			request.setAttribute("recommendations", recommendations);
			SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
			if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
				/*List<SubjectCategoryData> specialityList = ciplaBrowseService.getSecondLevelSubjectCategories(true, sto.getUser().getSpeciality());
				request.setAttribute("specialityList", specialityList);*/
			} else {
				List<SubjectCategoryData> specialityList = null;
				String catKey = CacheUtil.createCacheKey("SubjectCategories", "level2");
				if (cacheEnabled) {
					specialityList = (List<SubjectCategoryData>) memcacheClient.get(catKey);
				}
				if (specialityList == null) {
					log.debug("CACHE MISS → SubjectCategories, fetching from DB");
					specialityList = subjectCategoryService.getSecondLevelSubjectCategories(true);
					if (cacheEnabled && specialityList != null) {
						memcacheClient.setData(catKey, 1, specialityList);
					}
				} else {
					log.debug("CACHE HIT  → SubjectCategories");
				}
				request.setAttribute("specialityList", specialityList);
			}

			PublishedContentDetailDTO publishedContentDetail = null;
			String contentKey = CacheUtil.createCacheKey("PublisherContentDetail", publisherCode);
			if (cacheEnabled) {
				publishedContentDetail = (PublishedContentDetailDTO) memcacheClient.get(contentKey);
			}
			if (publishedContentDetail == null) {
				log.debug("CACHE MISS → PublisherContentDetail (6 DB queries), fetching from DB");
				publishedContentDetail = iBrowseService.getPublisherContentDetail(publisherCode);
				if (cacheEnabled && publishedContentDetail != null) {
					memcacheClient.setData(contentKey, 1, publishedContentDetail);
				}
			} else {
				log.debug("CACHE HIT  → PublisherContentDetail");
			}
			request.setAttribute("publishedContentDetail", publishedContentDetail);
			request.setAttribute("adminLogin", adminLogin);
			request.setAttribute("requestUrl", request.getServerName());
			
			
                             
			
		if(sto!=null) {
			long instituteId = 0;
			String mcqStatus = null;
			if(sto.getInstitutes()!=null && !sto.getInstitutes().isEmpty()) {
				 instituteId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
				 // Cache MCQ status per institute — changes rarely
				 String mcqKey = CacheUtil.createCacheKey("MCQStatus", String.valueOf(instituteId));
				 if (cacheEnabled) {
					 mcqStatus = (String) memcacheClient.get(mcqKey);
				 }
				 if (mcqStatus == null) {
					 mcqStatus = insDao.getMCQStatusByInstituteId(instituteId).toLowerCase();
					 log.debug("CACHE MISS → MCQStatus for instituteId={}, fetching from DB", instituteId);
					 if (cacheEnabled && mcqStatus != null) {
						 memcacheClient.setData(mcqKey, 1, mcqStatus);
					 }
				 } else {
					 log.debug("CACHE HIT  → MCQStatus for instituteId={}", instituteId);
				 }
			}
			
			String institutename=null;
			List<Institute> institutes = null;
          if(sto.getUser()!=null) {    //Schoalrstor-1363
        	  Set<Role> roles = sto.getUser().getRoles();
        		for (Role role : roles) {	
        	    if(Constants.ROLE_INSR.equalsIgnoreCase(role.getRoleCode())){
        	    	try {
        	    	 institutename=userAccountService.getInstitutenameByUserId(sto.getUser().getUserId());
        	    	 institutes = accessControl.getInstituteinfoByInstUser(sto.getUser().getUserId());
        	    	 if (!CollectionUtils.isEmpty(institutes)) {
 					 sto.setInstitutes(institutes);
        	    	 }
        	    	}catch(EmptyResultDataAccessException e) {
        	    		request.setAttribute("map", "N");
        	    	}
					if(institutename!= null) {
        	    	request.setAttribute("instname", institutename);
        	    	request.setAttribute("map", "Y");
                   }
        	     }
        	    }
               }else if(sto.getInstitutes()!=null && !sto.getInstitutes().isEmpty() && mcqStatus != null && mcqStatus.equals(Constants.INSTITUTE_STATUS_FREE)) {    //Schoalrstor-1363
          	    try {
          	    	long institute_Id=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
          	    	 institutename=userAccountService.getInstitutenameByInstituteId(institute_Id);
          	    	 institutes = accessControl.getInstituteinfoByInstituteId(institute_Id);
          	    	 if (!CollectionUtils.isEmpty(institutes)) {
   					 sto.setInstitutes(institutes);
          	    	 }
          	    }catch(EmptyResultDataAccessException e) {
          	    	request.setAttribute("map", "N");
          	    }
  					if(institutename!= null) {
          	    	request.setAttribute("instname", institutename);
          	    	request.setAttribute("map", "Y");
                     }                
	          }
		}
			log.debug("Before return FetchCommonDataInterceptor");
			return invocation.invoke();

		} catch (Exception e) {
			log.debug("Error FetchCommonDataInterceptor :", e);
			return invocation.invoke();
		}
	}

	/**
	 * This method currently does nothing.
	 */
	@Override
	public void destroy() {
		log.debug("FetchCommonDataInterceptor destroy()");
	}

	/**
	 * This method currently does nothing.
	 */
	@Override
	public void init() {
		log.debug("FetchCommonDataInterceptor init()");
	}
}