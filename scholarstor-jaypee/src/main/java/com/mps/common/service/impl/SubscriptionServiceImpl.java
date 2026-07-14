package com.mps.common.service.impl;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.amazonaws.util.CollectionUtils;
import com.mps.book.dao.BookDao;
import com.mps.book.model.Book;
import com.mps.book.model.BookReview;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.dao.IBrowseDao;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.model.HighlightedFigure;
import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.common.model.UserSubscriptionDTO;
import com.mps.common.service.ICitationService;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.service.webservice.ISearchService;
import com.mps.common.webapp.util.S3Detail;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.Issue;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;
import com.mps.video.util.VideoResourceUtil;

@Service("subscriptionService")
public class SubscriptionServiceImpl implements ISubscriptionService {
	private static final Logger log = LogManager.getLogger(SubscriptionServiceImpl.class);
	public static final String FILE_SEP = "/";
	@Autowired
	ArticlePurchaseServiceImpl articlePurchaseService;

	@Autowired
	private ISubscriptionDao subscriptionDaoImpl;

	@Autowired
	private ISubscriptionDao ISubscriptionDao;

	@Autowired
	private ISearchService searchService;
	
	@Autowired
	private IBrowseDao iBrowseDao;
	
	@Autowired
	private ICitationService iCitationService;
	
	@Autowired
	private BookDao bookDAO;


	@Override
	public int saveOrderAndSubscriptions(SessionTrackingObject sto, String customerOrderNo, String transactionId) {
		int count = 0;

		try {
			User user = sto.getUser();
			count = subscriptionDaoImpl.saveOrderAndSubscriptions(sto.getShoppingCart(), user.getSubscriptionOrderDTO(), user.getUserId(), customerOrderNo, transactionId);
		} catch (DataAccessException de) {
			log.info(de);
		}
		return count;
	}

	@Override
	public List<UserSubscriptionDTO> showSubscriptions(Long user_id) {
		return subscriptionDaoImpl.getUserSubscriptions(user_id);
	}

	@Override
	public List<UserArticlePurchaseDTO> showArticlePurchase(Long user_id) {
		return subscriptionDaoImpl.getUserArticlePurchase(user_id);
	}

	@Override
	public List<SubscriptionOrderDTO> showOrders(HttpServletRequest request) {
		List<SubscriptionOrderDTO> subscriptionOrderDTO = null;
		try {
			subscriptionOrderDTO = subscriptionDaoImpl.showOrders(ScholarStorUtilities.getUserId(request));
		} catch (DataAccessException de) {
			log.info(de);
		}
		return subscriptionOrderDTO;
	}

	@Override
	public List<SubscriptionDTO> showOrderDetail(String orderNo) {
		List<SubscriptionDTO> journalSubsciptionDTO = null;
		try {
			journalSubsciptionDTO = subscriptionDaoImpl.showOrderDetail(orderNo);
		} catch (DataAccessException de) {
			log.info("Exception Occured in Class:SubscriptionServiceImpl,Method:showOrderDetail,Exception:" + de);
		}
		return journalSubsciptionDTO;
	}

	@Override
	public String saveCustomerOrder(User user) {
		String customerOrderNumber = "";
		try {
			customerOrderNumber = subscriptionDaoImpl.saveCustomerOrder(user);
		} catch (DataAccessException de) {
			log.info(de);
		}
		return customerOrderNumber;
	}

	@Override
	public boolean updateTransactionStatus(SessionTrackingObject sto, String customerOrderNo, String transactionStatus) {
		boolean isUpdated = false;
		try {
			isUpdated = subscriptionDaoImpl.updateTransactionStatus(sto.getUser(), customerOrderNo, transactionStatus);
		} catch (DataAccessException de) {
			log.info(de);
		}
		return isUpdated;
	}

	@Override
	public List<String> getUserPurchasedArticleList(Long userId) {
		List<String> articleDois = new ArrayList<>();
		try {
			articleDois = subscriptionDaoImpl.getUserPurchasedArticleList(userId);
		} catch (DataAccessException de) {
			log.error("Exception Occured in Class:SubscriptionServiceImpl,getUserSubscriptionList,Exception:" + de);
			articleDois = null;
		}
		return articleDois;
	}

	@Override
	public List<String> getOpenAccessArticleList() {
		List<String> articleDois = new ArrayList<>();
		try {
			articleDois = subscriptionDaoImpl.getOpenAccessArticleList();
		} catch (DataAccessException de) {
			log.error("Exception Occured in Class:SubscriptionServiceImpl,getOpenAccessArticleList,Exception:" + de);
			articleDois = null;
		}
		return articleDois;
	}

	@Override
	public List<SubscriptionContent> getSubscriptionContent(SessionTrackingObject sto, SubscriptionContent subscribedContentss, String useAWSS3, String cloudFrontUrl, String publisherCode, String sortBy,S3Detail s3Details) {
		HttpServletRequest request = ServletActionContext.getRequest();
		List<SubscriptionContent> subscriptionContent = null;
		try {
			subscriptionContent = ISubscriptionDao.getSubscriptionContent(subscribedContentss, sortBy);
			subscriptionContent.stream().forEach(subscriptionContents -> {
				subscriptionContents.setContentDescription(ScholarStorUtilities.abbreviateStringByCharacters(subscriptionContents.getContentDescription().replaceAll("\\\\", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
				
				subscriptionContents.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK) || subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK_SERIES)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					String bookReview = bookDAO.getBookReview(Long.parseLong(subscriptionContents.getId()));
					subscriptionContents.setReviewType(bookReview);
					subscriptionContents.setArticleAccessUrl("book" + FILE_SEP + subscriptionContents.getDocumentCode());
				}
				if(subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOKCASE)) {
					Book b = bookDAO.getBookDetails(sto, subscriptionContents.getIsbn(), publisherCode);
					subscriptionContents.setArticleAccessUrl("caseDetail" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId() + FILE_SEP + b.getBookId());
					subscriptionContents.setParentAccessUrl("book" + FILE_SEP + subscriptionContents.getIsbn());
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
					subscriptionContents.setArticleAccessUrl("eReader" + FILE_SEP + "chapter" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getDocumentCode());
					subscriptionContents.setParentAccessUrl("book" + FILE_SEP + subscriptionContents.getIsbn());
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					//subscriptionContents.setLogo("/assets/img/default-chapter.png");
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
					subscriptionContents.setArticleAccessUrl(FILE_SEP + "browseJournal" + FILE_SEP + subscriptionContents.getContentType());
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorResourceAccessUtil.getSubscriptionContentJournalLogoUrlNew(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(VideoResourceUtil.getSubscriptionContentVideoThumbnailUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					if (subscriptionContents.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
						subscriptionContents.setParentAccessUrl("book" + FILE_SEP + subscriptionContents.getIsbn());
						subscriptionContents.setArticleAccessUrl("video" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
					} else if (subscriptionContents.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
						subscriptionContents.setArticleAccessUrl("video" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
						subscriptionContents.setParentAccessUrl("videoAtlas" + FILE_SEP + subscriptionContents.getIsbn());
					} else {

						subscriptionContents.setArticleAccessUrl("lockedJournalVideo" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
						subscriptionContents.setParentAccessUrl(FILE_SEP + "browseJournal" + FILE_SEP + subscriptionContents.getIsbn());
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
					subscriptionContents.setArticleCitation(ScholarStorUtilities.html2text(iCitationService.generateArticleCitation(Long.parseLong(subscriptionContents.getId()), "Text")));
					subscriptionContents.setArticleId(subscriptionContents.getId());					
					subscriptionContents.setId(subscriptionContents.getLogo());
					subscriptionContents.setArticleAccessUrl("doi" + FILE_SEP+subscriptionContents.getDocumentCode()+FILE_SEP + "pdf" + FILE_SEP + subscriptionContents.getDoi());
					subscriptionContents.setParentAccessUrl(FILE_SEP + "browseJournal" + FILE_SEP + subscriptionContents.getDocumentCode());
					subscriptionContents.setDoi(subscriptionContents.getDoi());
					//For Abstract Page
					if (StringUtils.isNotEmpty(subscribedContentss.getJournalId())) {
						if (StringUtils.isNotEmpty(subscriptionContents.getContentDescription()) && !"0".equals(subscriptionContents.getContentDescription())) {
							subscriptionContents.setContentDescription(subscriptionContents.getContentDescription());
					}
					String input=subscriptionContents.getPubYear();
					String[] words = input.split("-");
					StringBuilder reverseString = new StringBuilder();
					    for (int i = words.length - 1; i >= 0; i--) {
					        reverseString.append(words[i]).append("-");
					}
					input = reverseString.subSequence(0,reverseString.length()-1).toString();
					subscriptionContents.setPubYear(input);	
					//remove <p> on copyrightStatement
					if (StringUtils.isNotEmpty(subscriptionContents.getCopyrightStmt()) && !"0".equals(subscriptionContents.getCopyrightStmt())) {
					subscriptionContents.setCopyrightStmt(ScholarStorUtilities.abbreviateStringByCharacters(subscriptionContents.getCopyrightStmt().replaceAll("\\<.*?>", ""), 900000, ' ', ' ', Constants.ELLIPSIS));
					}
					if(StringUtils.isNotEmpty(request.getParameter("jpdAbstractArticle"))) {
						subscriptionContents.setParentAccessUrl("/" + "browseJournal" + "/" + subscriptionContents.getDocumentCode());
					}else if(StringUtils.isNotEmpty(request.getParameter("abstractArticle"))) {
						subscriptionContents.setParentAccessUrl("/" + "journalDetails" + "/" + subscriptionContents.getDocumentCode());
					}
					}
					else {
					if (StringUtils.isNotEmpty(subscriptionContents.getContentDescription()) && !"0".equals(subscriptionContents.getContentDescription())) {
							subscriptionContents.setContentDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(subscriptionContents.getContentDescription()), Constants.TEXT_LENGTH_60));
							}
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					subscriptionContents.setArticleAccessUrl("videoAtlas" + FILE_SEP + subscriptionContents.getDocumentCode());
				}
			});

		} catch (DataAccessException de) {
			log.info(de);
		}
		if (CollectionUtils.isNullOrEmpty(subscriptionContent)) {
			return null;
		}
		return subscriptionContent;
	}

	@Override
	public int getSubscriptionContentCount(SubscriptionContent subscriptionContent) {
		return ISubscriptionDao.getSubscriptionContentCount(subscriptionContent);
	}
	
	@Override
	public List<Integer> getAbstractSubscriptionContentCountList(SubscriptionContent subscriptionContent) {
		return ISubscriptionDao.getAbstractSubscriptionContentCountList(subscriptionContent);
		
	}
	

	@Override
	public SearchResultResponse getSubscriptionContentResult(HttpServletRequest request, List<SubscriptionContent> subscriptionContent, SubscriptionContent subsContent) {
		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		SearchResultResponse searchResultResp = getSubscriptionContentResults(request, subscriptionContent, subsContent);
		return searchResultResp;
	}

	public SearchResultResponse getSubscriptionContentResults(HttpServletRequest request, List<SubscriptionContent> subscription, SubscriptionContent subsContent) {
		SearchResultResponse searchResp = new SearchResultResponse();
		try {

			List<SearchResultFacet> mainTitleFacetList = null;
			List<SearchResultFacet> authorFacetList = null;
			List<SearchResultFacet> subjectFacetList = null;
			List<SearchResultFacet> subjectCategoryFacetList = null;
			List<SearchResultFacet> documentTypeFacetList = null;
			List<SearchResultFacet> pubYearFacetList = null;
			List<SearchResultFacet> bookTypeFacetList = null;
			
			  if (subsContent.getAuthor() == null) { 
				  System.out.println("Loading AuthorFacet");
				 // authorFacetList =ISubscriptionDao.getAuthorFacet(subsContent); 
				  }
			 
			if (subsContent.getSpeciality() == null) {
				System.out.println("Loading SubjectFacet");
				//subjectCategoryFacetList = ISubscriptionDao.getSubjectFacet(subsContent);
			}
			if (subsContent.getSubject() == null) {
				System.out.println("Loading SpecialityFacet");

				//subjectFacetList = ISubscriptionDao.getSpecialityFacet(subsContent);

			}
			if (subsContent.getDocumentType() == null) {
				System.out.println("Loading DocumentFacet");

				//documentTypeFacetList = ISubscriptionDao.getDocumentFacet(subsContent);

			}
			if (subsContent.getPubYear() == null) {
				System.out.println("Loading YearFacet");

				/*
				 * if (subsContent.getDocumentType() != null &&
				 * subsContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
				 * pubYearFacetList = null; } else { pubYearFacetList =
				 * ISubscriptionDao.getYearFacet(subsContent); }
				 */
			}
			if (subsContent.getType() == null) {
				System.out.println("Loading BookTypeFacetCount");

				//bookTypeFacetList = ISubscriptionDao.getBookTypeFacetCount(subsContent);
			}
			searchResp.setAuthorFacet(authorFacetList);
			searchResp.setSubjectFacet(subjectFacetList);
			searchResp.setSubjectCategoryFacet(subjectCategoryFacetList);
			searchResp.setDocumentTypeFacet(documentTypeFacetList);
			searchResp.setPubYearFacet(pubYearFacetList);
			searchResp.setBookTypeFacet(bookTypeFacetList);

		} catch (Exception e) {
			log.debug("getSubscriptionContentResults : Error --->" + e.getMessage());
		}

		return searchResp;
	}

	@Override
	public List<SubscriptionContent> getCiplaSubscriptionContent(SubscriptionContent subscribedContentss, String useAWSS3, String cloudFrontUrl, String publisherCode, String sortBy) {
		List<SubscriptionContent> subscriptionContent = null;
		try {
			subscriptionContent = ISubscriptionDao.getCiplaSubscriptionContent(subscribedContentss, sortBy);

			subscriptionContent.stream().forEach(subscriptionContents -> {
				subscriptionContents.setContentDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(subscriptionContents.getContentDescription()), 400, ' ', ' ', Constants.ELLIPSIS));

				subscriptionContents.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					subscriptionContents.setArticleAccessUrl("ciplaBooks" + FILE_SEP + subscriptionContents.getDocumentCode());
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_CASE)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					//subscriptionContents.setArticleAccessUrl("ciplaCaseDetail" + FILE_SEP + subscriptionContents.getDocumentCode() + FILE_SEP + subscriptionContents.getId() + FILE_SEP + subscriptionContents.getMainTitle());
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK_SERIES)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					subscriptionContents.setArticleAccessUrl("ciplaBooks" + FILE_SEP + subscriptionContents.getDocumentCode());
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
					subscriptionContents.setArticleAccessUrl("ciplaEReader" + FILE_SEP + "chapter" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getDocumentCode());
					subscriptionContents.setParentAccessUrl("ciplaBooks" + FILE_SEP + subscriptionContents.getIsbn());
					//subscriptionContents.setLogo("/assets/img/default-chapter.png");
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
					//subscriptionContents.setArticleAccessUrl(subscriptionContents.getDocumentCode() + FILE_SEP + "journalDetails" + FILE_SEP + subscriptionContents.getContentType());
					//subscriptionContents.setArticleAccessUrl(FILE_SEP + "jov" + FILE_SEP + subscriptionContents.getContentType());
					subscriptionContents.setArticleAccessUrl(FILE_SEP + "ciplaBrowseJournal" + FILE_SEP + subscriptionContents.getContentType());
					
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorResourceAccessUtil.getSubscriptionContentJournalLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(VideoResourceUtil.getSubscriptionContentVideoThumbnailUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					if (subscriptionContents.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
						subscriptionContents.setParentAccessUrl("ciplaBooks" + FILE_SEP + subscriptionContents.getIsbn());
						subscriptionContents.setArticleAccessUrl("ciplaVideo" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());

					} else if (subscriptionContents.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
						subscriptionContents.setParentAccessUrl("ciplaVideoAtlasDetail" + FILE_SEP + subscriptionContents.getIsbn());
						subscriptionContents.setArticleAccessUrl("ciplaVideo" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());

					} else {

						subscriptionContents.setArticleAccessUrl("ciplaJournalVideo" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
						subscriptionContents.setParentAccessUrl(FILE_SEP + "ciplaBrowseJournal" + FILE_SEP + subscriptionContents.getIsbn());
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
					subscriptionContents.setArticleAccessUrl(FILE_SEP+ "doi" + FILE_SEP + subscriptionContents.getDocumentCode() + FILE_SEP+ "pdf" + FILE_SEP + subscriptionContents.getDoi());
				//	subscriptionContents.setArticleAccessUrl("browseLockedJournal"+ "/" +subscriptionContents.getDocumentCode()+"/"+"article"+"/"+ subscriptionContents.getId());
					subscriptionContents.setParentAccessUrl(FILE_SEP + "ciplaBrowseJournal" + FILE_SEP + subscriptionContents.getDocumentCode());
					subscriptionContents.setDoi(subscriptionContents.getDoi());
					subscriptionContents.setId(subscriptionContents.getLogo());
				 if(StringUtils.isNotEmpty(subscriptionContents.getContentDescription()) && !"0".equals(subscriptionContents.getContentDescription())) {
						subscriptionContents.setContentDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(subscriptionContents.getContentDescription()), Constants.TEXT_LENGTH_60));
					}
				 
					
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					subscriptionContents.setArticleAccessUrl("ciplaVideoAtlasDetail" + FILE_SEP + subscriptionContents.getDocumentCode());
				}
			});

		} catch (DataAccessException de) {
			log.info(de);
		}
		if (CollectionUtils.isNullOrEmpty(subscriptionContent)) {
			log.info("*****************************SubscriptionContent size is null :: ***********************");
			return null;
		}
		return subscriptionContent;
	}

	@Override
	public int getCiplaSubscriptionContentCount(SubscriptionContent subscriptionContent) {
		return ISubscriptionDao.getCiplaSubscriptionContentCount(subscriptionContent);

	}

	@Override
	public SearchResultResponse getSubscriptionContentResultForCipla(HttpServletRequest request, List<SubscriptionContent> subscriptionContent, SubscriptionContent subsContent) {
		// Getting article Content Bundle List
		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		SearchResultResponse searchResultResp = getSubscriptionContentResultsForCipla(request, subscriptionContent, subsContent);
		return searchResultResp;
	}

	public SearchResultResponse getSubscriptionContentResultsForCipla(HttpServletRequest request, List<SubscriptionContent> subscription, SubscriptionContent subsContent) {
		SearchResultResponse searchResp = new SearchResultResponse();
		try {

			List<SearchResultFacet> mainTitleFacetList = null;
			List<SearchResultFacet> authorFacetList = null;
			List<SearchResultFacet> subjectFacetList = null;
			List<SearchResultFacet> subjectCategoryFacetList = null;
			List<SearchResultFacet> documentTypeFacetList = null;
			List<SearchResultFacet> pubYearFacetList = null;
			List<SearchResultFacet> bookTypeFacetList = null;
			if (subsContent.getDocumentType() == null) {
				documentTypeFacetList = ISubscriptionDao.getCiplaDocumentFacet(subsContent);

			}
			if (subsContent.getAuthor() == null) {
				authorFacetList = ISubscriptionDao.getCiplaAuthorFacet(subsContent);
			}
			if (subsContent.getSpeciality() == null) {
				subjectCategoryFacetList = ISubscriptionDao.getCiplaSubjectFacet(subsContent);
			}
			if (subsContent.getSubject() == null) {
				subjectFacetList = ISubscriptionDao.getCiplaSpecialityFacet(subsContent);

			}

			if (subsContent.getPubYear() == null) {
				if (subsContent.getDocumentType() != null && subsContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					pubYearFacetList = null;
				} else {
					pubYearFacetList = ISubscriptionDao.getCiplaYearFacet(subsContent);
				}
			} /*else {
				if (subsContent.getDocumentType() != null && !subsContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
					pubYearFacetList = null;
				} else {
					pubYearFacetList = ISubscriptionDao.getCiplaYearFacet(subsContent);
				}
				}*/
			if (subsContent.getType() == null) {
				if (subsContent.getDocumentType() != null) {
					if (subsContent.getDocumentType().equals(Constants.INFO_TYPE_JOURNAL)) {
						bookTypeFacetList = null;
					} else if (subsContent.getDocumentType().equals(Constants.INFO_TYPE_ARTICLE)) {
						bookTypeFacetList = null;
					} else {
				bookTypeFacetList = ISubscriptionDao.getCiplaBookTypeFacetCount(subsContent);
					}
				} else {
					bookTypeFacetList = ISubscriptionDao.getCiplaBookTypeFacetCount(subsContent);
				}

			}
			/*System.out.println(" Category Speciality : " + subsContent.getCiplaCategorySpeciality());*/
			searchResp.setAuthorFacet(authorFacetList);
			searchResp.setSubjectFacet(subjectFacetList);
			searchResp.setSubjectCategoryFacet(subjectCategoryFacetList);
			searchResp.setDocumentTypeFacet(documentTypeFacetList);
			searchResp.setPubYearFacet(pubYearFacetList);
			searchResp.setBookTypeFacet(bookTypeFacetList);

		} catch (Exception e) {
			log.debug("getSubscriptionContentResults : Error --->" + e.getMessage());
		}

		return searchResp;
	}

	// Export to Excel 
	@Override
	public List<SubscriptionContent> getExportSubscriptionContent(SubscriptionContent subscribedContentss, String useAWSS3, String cloudFrontUrl, String publisherCode, String sortBy,S3Detail s3Details) {
		List<SubscriptionContent> subscriptionContent = null;
		try {
			subscriptionContent = ISubscriptionDao.getSubscriptionContent(subscribedContentss, sortBy);
			/*subscriptionContent.stream().forEach(subscriptionContents -> {
				subscriptionContents.setContentDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(subscriptionContents.getContentDescription()), 400, ' ', ' ', Constants.ELLIPSIS));
				subscriptionContents.setAccessType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK) || subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK_SERIES)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					Book b = bookDAO.getBookContributors(Long.parseLong(subscriptionContents.getId()),"");
					if(b != null && StringUtils.isNotEmpty(b.getContributors())) {
						subscriptionContents.setAuthor(b.getContributors());
					}
					subscriptionContents.setArticleAccessUrl("book" + FILE_SEP + subscriptionContents.getDocumentCode());
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_CHAPTER)) {
					subscriptionContents.setArticleAccessUrl("eReader" + FILE_SEP + "chapter" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getDocumentCode());
					subscriptionContents.setParentAccessUrl("book" + FILE_SEP + subscriptionContents.getIsbn());
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					Book b = bookDAO.getChapterContributors(Long.parseLong(subscriptionContents.getId()),subscriptionContents.getIsbn());
					if(b != null && StringUtils.isNotEmpty(b.getContributors())) {
						subscriptionContents.setAuthor(b.getContributors());
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_JOURNAL)) {
					subscriptionContents.setArticleAccessUrl(FILE_SEP + "browseJournal" + FILE_SEP + subscriptionContents.getContentType());
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorResourceAccessUtil.getSubscriptionContentJournalLogoUrlNew(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEO)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(VideoResourceUtil.getSubscriptionContentVideoThumbnailUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					if (subscriptionContents.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
						subscriptionContents.setParentAccessUrl("book" + FILE_SEP + subscriptionContents.getIsbn());
						subscriptionContents.setArticleAccessUrl("video" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
						Book b = bookDAO.getBookContributors(Long.parseLong(subscriptionContents.getId()),subscriptionContents.getIsbn());
						if(b != null && StringUtils.isNotEmpty(b.getContributors())) {
							subscriptionContents.setAuthor(b.getContributors());
						}
					} else if (subscriptionContents.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
						subscriptionContents.setArticleAccessUrl("video" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
						subscriptionContents.setParentAccessUrl("videoAtlas" + FILE_SEP + subscriptionContents.getIsbn());
						Book b = bookDAO.getBookContributors(Long.parseLong(subscriptionContents.getId()),subscriptionContents.getIsbn());
						if(b != null && StringUtils.isNotEmpty(b.getContributors())) {
							subscriptionContents.setAuthor(b.getContributors());
						}
					} else {

						subscriptionContents.setArticleAccessUrl("lockedJournalVideo" + FILE_SEP + subscriptionContents.getIsbn() + FILE_SEP + subscriptionContents.getId());
						subscriptionContents.setParentAccessUrl(FILE_SEP + "browseJournal" + FILE_SEP + subscriptionContents.getIsbn());
					}
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_ARTICLE)) {
					Book b = bookDAO.getArticleContributors(Long.parseLong(subscriptionContents.getId()),"");
					if(b != null && StringUtils.isNotEmpty(b.getContributors())) {
						subscriptionContents.setAuthor(b.getContributors());
					}
					subscriptionContents.setId(subscriptionContents.getLogo());
					subscriptionContents.setArticleAccessUrl("doi" + FILE_SEP+subscriptionContents.getDocumentCode()+FILE_SEP + "pdf" + FILE_SEP + subscriptionContents.getDoi());
					subscriptionContents.setParentAccessUrl(FILE_SEP + "browseJournal" + FILE_SEP + subscriptionContents.getDocumentCode());
					subscriptionContents.setDoi(subscriptionContents.getDoi());
					if (StringUtils.isNotEmpty(subscriptionContents.getContentDescription()) && !"0".equals(subscriptionContents.getContentDescription())) {
						subscriptionContents.setContentDescription(StringUtils.abbreviate(ScholarStorUtilities.html2text(subscriptionContents.getContentDescription()), Constants.TEXT_LENGTH_60));
					}
					
				}
				if (subscriptionContents.getDocumentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
					if (StringUtils.isNotBlank(subscriptionContents.getLogo())) {
						subscriptionContents.setLogo(ScholarStorBookResourceAccessUtil.getSubscriptionContentLogoUrl(subscriptionContents, useAWSS3, cloudFrontUrl, publisherCode));
					}
					subscriptionContents.setArticleAccessUrl("videoAtlas" + FILE_SEP + subscriptionContents.getDocumentCode());
					Book b = bookDAO.getBookContributors(Long.parseLong(subscriptionContents.getId()),subscriptionContents.getIsbn());
					if(b != null && StringUtils.isNotBlank(b.getContributors())) {
						subscriptionContents.setAuthor(b.getContributors());
					}
				}
			});*/

		} catch (DataAccessException de) {
			log.info(de);
		}
		if (CollectionUtils.isNullOrEmpty(subscriptionContent)) {
			return null;
		}
		return subscriptionContent;
	}

	@Override
	public List<SubscriptionContent> getPubMetCitationTypeAndLogo(String articelId) {
		return subscriptionDaoImpl.getPubMetCitationTypeAndLogo(articelId);

	}

	
	
	
	
}
