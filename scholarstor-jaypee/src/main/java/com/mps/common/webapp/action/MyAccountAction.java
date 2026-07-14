package com.mps.common.webapp.action;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.amazonaws.http.HttpResponse;
import com.mps.book.dao.BookDao;
import com.mps.book.model.Chapter;
import com.mps.book.service.ChapterService;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.ReaderNotes;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserAlertDTO;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.common.model.UserSavedSearch;
import com.mps.common.model.UserSubscriptionDTO;
import com.mps.common.service.EalertService;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.service.ReaderService;
import com.mps.common.service.UserAccountService;
import com.mps.common.service.webservice.FavouriteService;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;
import com.mps.mcq.model.MCQExamResult;
import com.mps.mcq.service.MCQService;

@InterceptorRef(value = "cacheControl")
public class MyAccountAction extends BaseAction {
	private static final long serialVersionUID = 1L;

	@Autowired
	private ISubscriptionService subscriptionService;

	@Autowired
	EalertService ealertService;

	@Autowired
	ReaderService readerService;

	@Autowired
	BookDao BookService;

	@Autowired
	private ChapterService chapterService;

	@Autowired
	private UserAccountService userAccountService;

	@Autowired
	private FavouriteService favouriteService;

	@Autowired
	private MCQService mcqService;

	private List<FavouriteDTO> favouriteDTOList;

	public List<FavouriteDTO> getFavouriteDTOList() {
		return favouriteDTOList;
	}

	public void setFavouriteDTOList(List<FavouriteDTO> favouriteDTOList) {
		this.favouriteDTOList = favouriteDTOList;
	}

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	//private List<FavouriteDTO> favouriteDTOList;

	@Action(value = "myAccount", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/myAccount.ftl") })
	public String myAccount() {
		getRequest().setAttribute("favouritesTab", "Book");
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		myAccountloadData();
		if(sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			getRequest().setAttribute("isEntcase", "Y");
			}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "myAccount/Videofavourites", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String userVideoFavourites() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "Video");
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		myAccountloadData();
		if(sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			request.setAttribute("isEntcase", "Y");
			}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "myAccount/VideoAtlasFavourites", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String userVideoAtlasFavourites() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "VideoAltas");
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		myAccountloadData();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		if(sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			request.setAttribute("isEntcase", "Y");
			}
		
		return SUCCESS;
	}

	@Action(value = "myAccount/BookCaseFavourites", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String userBookCaseFavourites() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "Case");
		myAccountloadData();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if(sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
		request.setAttribute("isEntcase", "Y");
		}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	
	/*SCHOLARSTOR-1362*/
	@Action(value = "myAccount/journalAddToFavourites", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String userJournalFavourites() {
		HttpServletRequest request = getRequest();
		myAccountFavTab();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if(sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
		request.setAttribute("isEntcase", "Y");
		}
		return SUCCESS;
	}

	//@Action(value = "ciplaUserAccount/journalAddToFavourites", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	@Action(value = "ciplaUserAccount/journalAddToFavourites",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	
	public String ciplaUserJournalFavourites() {
		HttpServletRequest request = getRequest();
		myAccountFavTab();
		request.setAttribute("isCipla", "Y");
		return SUCCESS;
	}
	public void myAccountFavTab() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "Journal");
		myAccountloadData();
		}
	/*End*/
	@Action(value = "myAccount/favourites", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String userFavourites() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonUserFavourite();
		if(sto != null && (sto.getUser() != null) && (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ENTPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.IMEDICINE.toString())) || (sto.getUser().getCustomerType().equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			getRequest().setAttribute("isEntcase", "Y");
			}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "fetchFavouriteBooksBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchFavBookBrowse.ftl") })
	public String fetchFavouriteBooksBrowse() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonFetchFavouriteBooksBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "fetchFavouriteVideosBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteVideoBrowse.ftl") })
	public String fetchFavouriteVideosBrowse() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonFetchFavouriteVideosBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "fetchFavouriteVideoAtlasBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteVideoAtlasBrowse.ftl") })
	public String fetchFavouriteVideoAtlasBrowse() {
		commonFetchFavouriteVideoAtlasBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "fetchFavouriteCaseBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteCaseBrowse.ftl") })
	public String fetchFavouriteCaseBrowse() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonfetchFavouriteCaseBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "myAccount/notes", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/savedNotes.ftl") })
	public String userNotes() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonUserNotes();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "saveNotesSetBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchSaveBookNotes.ftl") })
	public String saveNotesSetBrowse() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonSaveNotesSetBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "myAccount/bookmarks", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/bookmarks.ftl") })
	public String userBookmarks() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonBookmarks();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "bookMarksSetBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchBookMarksDetails.ftl") })
	public String bookMarksSetBrowse() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonBookMarksSetBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "myAccount/savedSearches", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/savedSearches.ftl") })
	public String userSavedSearches() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonUserSavedSearches();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	/*Browsing the SaveSearch */

	@Action(value = "saveSearchSetBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchSaveSearchDetails.ftl") })
	public String saveSearchSetBrowse() {
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonSaveSearchSetbrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "myAccount/mcqResults", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/mcqResults.ftl") })
	public String userMCQResults() {
		HttpServletRequest request = getRequest();
		HttpServletResponse response = getResponse();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if(sto!=null && sto.getUser()!=null && sto.getUser().getCustomerType().equalsIgnoreCase("SUNPHARMA")) {
			try {
				response.sendRedirect("/home");
				}catch (Exception e) {
					getLogger().debug(" Wrong URLs detected : "+e.getMessage());
				}
		}
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		getRequest().setAttribute("userId", userId);
		getRequest().setAttribute("startCount", defaultNoOfItems);
		getCommonMCQResults(request);
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	/*Browsing the ResultSet*/

	@Action(value = "myAccount/examResultSetBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchExamResultDetails.ftl") })
	public String examResultSetBrowse() {

		HttpServletRequest request = getRequest();
		commonExamResultSetBrowse(request);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "showSubscriptions", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/mySubscription.ftl") })
	public String showSubscriptions() {
		List<UserSubscriptionDTO> userSubscriptionDTO = subscriptionService.showSubscriptions(ScholarStorUtilities.getUserId(getRequest()));

		List<UserArticlePurchaseDTO> userArticlePurchaseDTO = subscriptionService.showArticlePurchase(ScholarStorUtilities.getUserId(getRequest()));

		getRequest().setAttribute("userSubscriptions", userSubscriptionDTO);
		getRequest().setAttribute("userArticlePurchaseDTO", userArticlePurchaseDTO);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}

	@Action(value = "showAlerts", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/showAlerts.ftl") })
	public String showAlerts() {
		Map<String, Set<UserAlertDTO>> userAlertMap = ealertService.getRegisteredAlertsByUserId(ScholarStorUtilities.getUserId(getRequest()));
		getRequest().setAttribute("userAlertMap", userAlertMap);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}

	@Action(value = "modifyAlerts", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/alert.ftl") })
	public String modifyAlerts() {
		Map<String, Set<UserAlertDTO>> userAlertMap = ealertService.getAllAlertsByUserId(ScholarStorUtilities.getUserId(getRequest()));
		getRequest().setAttribute("userAlertMap", userAlertMap);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "showOrders", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/order.ftl") })
	public String showOrders() {
		List<SubscriptionOrderDTO> subscriptionOrderDTOList = subscriptionService.showOrders(getRequest());
		getRequest().getSession().setAttribute("SubscriptionOrderDTOList", subscriptionOrderDTOList);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "showOrderDetail", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/order.ftl") })
	public String showOrderDetail() {
		String orderNo = getRequest().getParameter("orderNo");
		List<SubscriptionDTO> journalSubsciptionDTO = subscriptionService.showOrderDetail(orderNo);
		getRequest().setAttribute("JournalSubsciptionDTO", journalSubsciptionDTO);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		getRequest().setAttribute("staticPageMap", staticPageMap);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	/*public String fetchUserFavouriteJournals() {
		long userId = ScholarStorUtilities.getUserId(getRequest());
		setFavouriteDTOList(favouriteService.fetchUserFavouriteJournals(userId));
		return SUCCESS;
	}*/

	public String deleteFavouriteBook() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String bookId = request.getParameter("favouriteTypeId");
		bookId = bookId.replace(",", "");
		Long bkId = Long.parseLong(bookId);
		favouriteService.deleteFavouriteBook(bkId, userId);

		return SUCCESS;
	}

	public String deleteFavouriteJournals() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		Long journalId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteJournal(journalId, userId);

		return SUCCESS;
	}

	public String deleteFavouriteVideoAtlas() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long vdoAtlsId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteVideoAtlas(vdoAtlsId, userId);

		return SUCCESS;
	}

	public String deleteFavouriteVideo() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long videoId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteVideo(videoId, userId);

		return SUCCESS;
	}

	public String deleteSavedSearch() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		String searchId = request.getParameter("searchId");
		Long userSearchId = Long.parseLong(searchId);
		userAccountService.deleteSavedSearch(userId, userSearchId);

		return SUCCESS;
	}

	public String deleteBookMarks() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String bookId = request.getParameter("chapterId");
		bookId = bookId.replace(",", "");
		Long bkId = Long.parseLong(bookId);
		chapterService.deleteBookMarks(bkId, userId);

		return SUCCESS;
	}

	public String deleteFavouriteCase() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long bookCaseId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteCase(bookCaseId, userId);

		return SUCCESS;
	}
/*SCHOLARSTOR-1362*/
	
	public String deleteFavouriteJournal() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long journalId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteJournal(journalId, userId);

		return SUCCESS;
	}
	
	//Common Method
	private void getCommonMCQResults(HttpServletRequest request) {
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		
		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<MCQExamResult> examResult = mcqService.getMCQPreviousExamResultDetails(userId, startCount, itemPerPage, sto);
		request.setAttribute("previousExamList", examResult);
		if (CollectionUtils.isNotEmpty(examResult)) {
		int total = 0;
		List<MCQExamResult> totalsize = mcqService.getExamResultCount(userId, sto);
			total = totalsize.size();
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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	public void commonExamResultSetBrowse(HttpServletRequest request) {
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		
		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<MCQExamResult> examResult = mcqService.getMCQPreviousExamResultDetails(userId, startCount, itemPerPage, sto);
		request.setAttribute("previousExamList", examResult);

		if (CollectionUtils.isNotEmpty(examResult)) {

			List<MCQExamResult> totalsize = mcqService.getExamResultCount(userId, sto);
			int total = totalsize.size();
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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonUserFavourite() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		getRequest().setAttribute("userId", userId);
		getRequest().setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int vdoAtlPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int casePageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int videoPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int journalPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		int vdoAtlstartCount = Constants.LOOP_INT_0;
		int videoStartCount = Constants.LOOP_INT_0;
		int caseStartCount = Constants.LOOP_INT_0;
		int jrnStartCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;

		} else if (vdoAtlPageNumber > Constants.LOOP_INT_1) {
			vdoAtlstartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		} else if (videoPageNumber > Constants.LOOP_INT_1) {
			videoStartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		} else if (casePageNumber > Constants.LOOP_INT_1) {
			caseStartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		} else if (journalPageNumber > Constants.LOOP_INT_1) {
			jrnStartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
		List<FavouriteDTO> favouritesBooks = favouriteService.getUserBookFavouriteList(userId, startCount, itemPerPage, sto);
		request.setAttribute("favouritesBooks", favouritesBooks);
		request.setAttribute("favouritesTab", "Book");

		List<FavouriteDTO> favAtlasVideo = favouriteService.fetchUserFavouriteVideoAtlas(userId, vdoAtlstartCount, itemPerPage, sto);
		request.setAttribute("favAtlasVideo", favAtlasVideo);
		//request.setAttribute("favouritesTab", "VideoAltas");

		List<FavouriteDTO> favouritesVideo = favouriteService.fetchUserFavouriteVideo(userId, videoStartCount, itemPerPage, sto);
		request.setAttribute("favouritesVideo", favouritesVideo);
		//request.setAttribute("favouritesTab", "Video");

		List<FavouriteDTO> favouritesCase = favouriteService.fetchUserFavouriteCase(userId, caseStartCount, itemPerPage, sto);
		request.setAttribute("favouritesCase", favouritesCase);
		
		/*SCHOLARSTOR-1362(fetchUserFavouriteJournals)*/
		List<FavouriteDTO> favouritesJournal = favouriteService.fetchUserFavouriteJournals(userId, jrnStartCount, itemPerPage, sto);
		request.setAttribute("favouritesJournal", favouritesJournal);
		
		//request.setAttribute("favouritesTab", "Case");

		if (CollectionUtils.isNotEmpty(favouritesBooks)) {
			int total = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_BOOK,sto);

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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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
		if ((CollectionUtils.isNotEmpty(favAtlasVideo))) {

			int totalValue = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_VIDEOATLAS,sto);
			request.setAttribute("totalValue", totalValue);

			int nextValue = vdoAtlPageNumber + Constants.LOOP_INT_1;
			int previousValue = vdoAtlPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalValue > itemPerPage) {
				if (vdoAtlPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalValue / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (vdoAtlPageNumber >= Constants.LOOP_INT_5) {
					pageNo = vdoAtlPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (vdoAtlPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("AtlsizeResult", paginationMap);
			}

			request.setAttribute("vdoAtlPageNumber", vdoAtlPageNumber);

			vdoAtlstartCount = (vdoAtlPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("vdoAtlstartCount", vdoAtlstartCount);

			int vdoAtlendCount = totalValue < (vdoAtlPageNumber * itemPerPage) ? totalValue : (vdoAtlPageNumber * itemPerPage);

			request.setAttribute("vdoAtlendCount", vdoAtlendCount);
		} else {
			request.setAttribute("vdoAtlPageNumber", 0);
			request.setAttribute("vdoAtlstartCount", 0);
			request.setAttribute("vdoAtlendCount", 0);
			request.setAttribute("totalValue", 0);
		}
		if ((CollectionUtils.isNotEmpty(favouritesVideo))) {
			int totalVideo = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_VIDEO,sto);
			request.setAttribute("totalVideo", totalVideo);

			request.setAttribute("totalVideo", totalVideo);
			int nextValue = videoPageNumber + Constants.LOOP_INT_1;
			int previousValue = videoPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalVideo > itemPerPage) {
				if (videoPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalVideo / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (videoPageNumber >= Constants.LOOP_INT_5) {
					pageNo = videoPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (videoPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("VideosizeResult", paginationMap);
			}

			request.setAttribute("videoPageNumber", videoPageNumber);

			videoStartCount = (videoPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("videoStartCount", videoStartCount);

			int videoEndCount = totalVideo < (videoPageNumber * itemPerPage) ? totalVideo : (videoPageNumber * itemPerPage);

			request.setAttribute("videoEndCount", videoEndCount);
		} else {
			request.setAttribute("videoPageNumber", 0);
			request.setAttribute("videoStartCount", 0);
			request.setAttribute("videoEndCount", 0);
			request.setAttribute("totalVideo", 0);
		}

		if ((CollectionUtils.isNotEmpty(favouritesCase))) {
			int totalCase = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_CASE,sto);
			request.setAttribute("totalCase", totalCase);

			int nextValue = casePageNumber + Constants.LOOP_INT_1;
			int previousValue = casePageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalCase > itemPerPage) {
				if (casePageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalCase / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (casePageNumber >= Constants.LOOP_INT_5) {
					pageNo = casePageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (casePageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("CasesizeResult", paginationMap);
			}

			request.setAttribute("casePageNumber", casePageNumber);

			caseStartCount = (casePageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("caseStartCount", caseStartCount);

			int caseEndCount = totalCase < (casePageNumber * itemPerPage) ? totalCase : (casePageNumber * itemPerPage);

			request.setAttribute("caseEndCount", caseEndCount);
		} else {
			request.setAttribute("casePageNumber", 0);
			request.setAttribute("caseStartCount", 0);
			request.setAttribute("caseEndCount", 0);
			request.setAttribute("totalCase", 0);
		}
		
		/*SCHOLARSTOR-1362*/
		if ((CollectionUtils.isNotEmpty(favouritesJournal))) {
			int totalJournal = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_JOURNAL,sto);
			if (totalJournal != 0) {
			request.setAttribute("totalJournal", totalJournal);
			}
			int nextValue = vdoAtlPageNumber + Constants.LOOP_INT_1;
			int previousValue = journalPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalJournal > itemPerPage) {
				if (journalPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalJournal / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (journalPageNumber >= Constants.LOOP_INT_5) {
					pageNo = journalPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (journalPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("jrnSizeResult", paginationMap);
			}

			request.setAttribute("journalPageNumber", journalPageNumber);

			jrnStartCount = (journalPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("jrnStartCount", jrnStartCount);

			int jrnEndCount = totalJournal < (journalPageNumber * itemPerPage) ? totalJournal : (journalPageNumber * itemPerPage);
				System.out.println("The total end page of the journal is :"+jrnEndCount);
			request.setAttribute("jrnEndCount", jrnEndCount);
		} else {
			request.setAttribute("journalPageNumber", 0);
			request.setAttribute("jrnStartCount", 0);
			request.setAttribute("jrnEndCount", 0);
			request.setAttribute("totalJournal", 0);
		}
	}

	private void commonFetchFavouriteBooksBrowse() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());

		getRequest().setAttribute("userId", userId);
		getRequest().setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<FavouriteDTO> favouritesBooks = favouriteService.getUserBookFavouriteList(userId, startCount, itemPerPage, sto);
		request.setAttribute("favouritesBooks", favouritesBooks);
		request.setAttribute("favouritesTab", "Book");

		if (CollectionUtils.isNotEmpty(favouritesBooks)) {
			int total = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_BOOK,sto);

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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonFetchFavouriteVideosBrowse() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		getRequest().setAttribute("userId", userId);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		int videoPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int videoStartCount = Constants.LOOP_INT_0;
		if (videoPageNumber > Constants.LOOP_INT_1) {
			videoStartCount = (videoPageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<FavouriteDTO> favouritesVideo = favouriteService.fetchUserFavouriteVideo(userId, videoStartCount, itemPerPage, sto);
		request.setAttribute("favouritesVideo", favouritesVideo);

		if ((CollectionUtils.isNotEmpty(favouritesVideo))) {
			int totalVideo = favouriteService.fetchUserFavouriteVideoCount(userId, Constants.INFO_TYPE_VIDEO,sto);
			request.setAttribute("totalVideo", totalVideo);

			int nextValue = videoPageNumber + Constants.LOOP_INT_1;
			int previousValue = videoPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalVideo > itemPerPage) {
				if (videoPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalVideo / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (videoPageNumber >= Constants.LOOP_INT_5) {
					pageNo = videoPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (videoPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("VideosizeResult", paginationMap);
			}
			request.setAttribute("videoPageNumber", videoPageNumber);

			videoStartCount = (videoPageNumber * itemPerPage - itemPerPage + 1);
			request.setAttribute("videoStartCount", videoStartCount);

			int videoEndCount = totalVideo < (videoPageNumber * itemPerPage) ? totalVideo : (videoPageNumber * itemPerPage);
			request.setAttribute("videoEndCount", videoEndCount);
		} else {
			request.setAttribute("videoPageNumber", 0);
			request.setAttribute("videoStartCount", 0);
			request.setAttribute("videoEndCount", 0);
			request.setAttribute("totalVideo", 0);
		}
	}

	private void commonFetchFavouriteVideoAtlasBrowse() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		getRequest().setAttribute("userId", userId);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		int vdoAtlPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int vdoAtlstartCount = Constants.LOOP_INT_0;
		if (vdoAtlPageNumber > Constants.LOOP_INT_1) {
			vdoAtlstartCount = (vdoAtlPageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<FavouriteDTO> favAtlasVideo = favouriteService.fetchUserFavouriteVideoAtlas(userId, vdoAtlstartCount, itemPerPage, sto);
		request.setAttribute("favAtlasVideo", favAtlasVideo);
		request.setAttribute("favouritesTab", "VideoAltas");

		if ((CollectionUtils.isNotEmpty(favAtlasVideo))) {
			int totalValue = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_VIDEOATLAS,sto);

			request.setAttribute("totalValue", totalValue);
			int nextValue = vdoAtlPageNumber + Constants.LOOP_INT_1;
			int previousValue = vdoAtlPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalValue > itemPerPage) {
				if (vdoAtlPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalValue / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (vdoAtlPageNumber >= Constants.LOOP_INT_5) {
					pageNo = vdoAtlPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (vdoAtlPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("AtlsizeResult", paginationMap);
			}

			request.setAttribute("vdoAtlPageNumber", vdoAtlPageNumber);

			vdoAtlstartCount = (vdoAtlPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("vdoAtlstartCount", vdoAtlstartCount);

			int vdoAtlendCount = totalValue < (vdoAtlPageNumber * itemPerPage) ? totalValue : (vdoAtlPageNumber * itemPerPage);

			request.setAttribute("vdoAtlendCount", vdoAtlendCount);
		} else {
			request.setAttribute("vdoAtlPageNumber", 0);
			request.setAttribute("vdoAtlstartCount", 0);
			request.setAttribute("vdoAtlendCount", 0);
			request.setAttribute("totalValue", 0);
		}
	}

	private void commonfetchFavouriteCaseBrowse() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		getRequest().setAttribute("userId", userId);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		int casePageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int caseStartCount = Constants.LOOP_INT_0;
		if (casePageNumber > Constants.LOOP_INT_1) {
			caseStartCount = (casePageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<FavouriteDTO> favouritesCase = favouriteService.fetchUserFavouriteCase(userId, caseStartCount, itemPerPage, sto);
		request.setAttribute("favouritesCase", favouritesCase);

		if ((CollectionUtils.isNotEmpty(favouritesCase))) {
			int totalCase = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_CASE,sto);
			request.setAttribute("totalCase", totalCase);

			int nextValue = casePageNumber + Constants.LOOP_INT_1;
			int previousValue = casePageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalCase > itemPerPage) {
				if (casePageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalCase / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (casePageNumber >= Constants.LOOP_INT_5) {
					pageNo = casePageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (casePageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("CasesizeResult", paginationMap);
			}

			request.setAttribute("casePageNumber", casePageNumber);

			caseStartCount = (casePageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("caseStartCount", caseStartCount);

			int caseEndCount = totalCase < (casePageNumber * itemPerPage) ? totalCase : (casePageNumber * itemPerPage);

			request.setAttribute("caseEndCount", caseEndCount);
		} else {
			request.setAttribute("casePageNumber", 0);
			request.setAttribute("caseStartCount", 0);
			request.setAttribute("caseEndCount", 0);
			request.setAttribute("totalCase", 0);
		}
	}

	private void commonUserNotes() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());

		List<ReaderNotes> articleNotes = readerService.getUserReaderJournalNotes(userId);
		getRequest().setAttribute("userJournalNotes", articleNotes);
		getRequest().setAttribute("userId", userId);
		getRequest().setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<ReaderNotes> userReaderNotes = readerService.getUserReaderNotes(userId, startCount, itemPerPage);
		getRequest().setAttribute("userBookNotes", userReaderNotes);

		if (CollectionUtils.isNotEmpty(userReaderNotes)) {
			List<ReaderNotes> totalsize = readerService.getReaderNotesBookCount(userId);
			int total = totalsize.size();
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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonSaveNotesSetBrowse() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<ReaderNotes> userReaderNotes = readerService.getUserReaderNotes(userId, startCount, itemPerPage);
		getRequest().setAttribute("userBookNotes", userReaderNotes);
		if (CollectionUtils.isNotEmpty(userReaderNotes)) {
			List<ReaderNotes> totalsize = readerService.getReaderNotesBookCount(userId);
			int total = totalsize.size();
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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonBookmarks() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		getRequest().setAttribute("userId", userId);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<Chapter> favBookMarkes = chapterService.getFavBookMarksDetails(userId, startCount, itemPerPage, sto);
		getRequest().setAttribute("bookmarks", favBookMarkes);

		if (CollectionUtils.isNotEmpty(favBookMarkes)) {
			getRequest().setAttribute("bookmarks", favBookMarkes);
			List<Chapter> totalsize = chapterService.getBookMarksCount(userId, sto);
			int total = totalsize.size();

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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonBookMarksSetBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}

		List<Chapter> favBookMarkes = chapterService.getFavBookMarksDetails(userId, startCount, itemPerPage, sto);
		getRequest().setAttribute("bookmarks", favBookMarkes);

		if (CollectionUtils.isNotEmpty(favBookMarkes)) {
			getRequest().setAttribute("bookmarks", favBookMarkes);
			List<Chapter> totalsize = chapterService.getBookMarksCount(userId, sto);
			int total = totalsize.size();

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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonUserSavedSearches() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());

		getRequest().setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<UserSavedSearch> savedSearches = userAccountService.getSavedSearchesDetails(userId, startCount, itemPerPage);
		request.setAttribute("savedSearches", savedSearches);
		getRequest().setAttribute("userId", userId);
		if (CollectionUtils.isNotEmpty(savedSearches)) {
			List<UserSavedSearch> totalsize = userAccountService.getSaveSearchCount(userId);
			int total = totalsize.size();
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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	private void commonSaveSearchSetbrowse() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<UserSavedSearch> savedSearches = userAccountService.getSavedSearchesDetails(userId, startCount, itemPerPage);
		request.setAttribute("savedSearches", savedSearches);

		if (CollectionUtils.isNotEmpty(savedSearches)) {

			List<UserSavedSearch> totalsize = userAccountService.getSaveSearchCount(userId);
			int total = totalsize.size();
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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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

	//Cipla User

	/*@Action(value = "ciplaUserAccount", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/myAccount.ftl") })
	 * */
	@Action(value = "ciplaUserAccount",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/myAccount.ftl") })
	public String ciplaUserAccount() {
		myAccountloadData();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	/*@Action(value = "ciplaUserAccount/Videofavourites", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })*/
	@Action(value = "ciplaUserAccount/Videofavourites", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String ciplaUserVideoFavourites() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "Video");
		myAccountloadData();
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	/*@Action(value = "ciplaUserAccount/VideoAtlasFavourites", interceptorRefs = { @InterceptorRef("ciplaAuthenticationInterceptor") }, results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })*/
	@Action(value = "ciplaUserAccount/VideoAtlasFavourites", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String ciplaUserVideoAtlasFavourites() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "VideoAltas");
		myAccountloadData();
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/BookCaseFavourites",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String ciplaUserBookCaseFavourites() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", "Case");
		myAccountloadData();
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/favourites",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/favourites.ftl") })
	public String ciplaUserFavourites() {

		commonUserFavourite();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserFetchFavouriteBooksBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchFavBookBrowse.ftl") })
	public String ciplaUserFetchFavouriteBooksBrowse() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());

		request.setAttribute("userId", userId);
		request.setAttribute("startCount", defaultNoOfItems);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<FavouriteDTO> favouritesBooks = favouriteService.getUserBookFavouriteList(userId, startCount, itemPerPage, sto);
		request.setAttribute("favouritesBooks", favouritesBooks);
		request.setAttribute("favouritesTab", "Book");

		if (CollectionUtils.isNotEmpty(favouritesBooks)) {
			int total = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_BOOK,sto);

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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserFetchFavouriteVideosBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteVideoBrowse.ftl") })
	public String ciplaUserFetchFavouriteVideosBrowse() {
		commonFetchFavouriteVideosBrowse();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserFetchFavouriteVideoAtlasBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteVideoAtlasBrowse.ftl") })
	public String ciplaUserFetchFavouriteVideoAtlasBrowse() {
		commonFetchFavouriteVideoAtlasBrowse();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserFetchFavouriteJournalsBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteJournalBrowse.ftl") })
	public String ciplaUserFetchFavouriteJournalsBrowse() {
		commonfetchFavouriteJournalBrowse();
		getRequest().setAttribute("isCipla", "Y");
		return SUCCESS;
	}
	
	@Action(value = "ciplaUserFetchFavouriteCaseBrowse",results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteCaseBrowse.ftl") })
	public String ciplaUserFetchFavouriteCaseBrowse() {
		//commonfetchFavouriteCaseBrowse();
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		request.setAttribute("userId", userId);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		int casePageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int caseStartCount = Constants.LOOP_INT_0;
		if (casePageNumber > Constants.LOOP_INT_1) {
			caseStartCount = (casePageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
		List<FavouriteDTO> favouritesCase = favouriteService.fetchUserFavouriteCase(userId, caseStartCount, itemPerPage, sto);
		request.setAttribute("favouritesCase", favouritesCase);

		if ((CollectionUtils.isNotEmpty(favouritesCase))) {
			int totalCase = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_CASE,sto);
			request.setAttribute("totalCase", totalCase);

			int nextValue = casePageNumber + Constants.LOOP_INT_1;
			int previousValue = casePageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalCase > itemPerPage) {
				if (casePageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalCase / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (casePageNumber >= Constants.LOOP_INT_5) {
					pageNo = casePageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (casePageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("CasesizeResult", paginationMap);
			}

			request.setAttribute("casePageNumber", casePageNumber);

			caseStartCount = (casePageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("caseStartCount", caseStartCount);

			int caseEndCount = totalCase < (casePageNumber * itemPerPage) ? totalCase : (casePageNumber * itemPerPage);

			request.setAttribute("caseEndCount", caseEndCount);
		} else {
			request.setAttribute("casePageNumber", 0);
			request.setAttribute("caseStartCount", 0);
			request.setAttribute("caseEndCount", 0);
			request.setAttribute("totalCase", 0);
		}

		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/notes", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/savedNotes.ftl") })
	public String ciplaUserNotes() {
		commonUserNotes();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserSaveNotesSetBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchSaveBookNotes.ftl") })
	public String ciplaUserSaveNotesSetBrowse() {
		commonSaveNotesSetBrowse();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/bookmarks", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/bookmarks.ftl") })
	public String ciplaUserBookmarks() {
		commonBookmarks();
		getRequest().setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserBookMarksSetBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchBookMarksDetails.ftl") })
	public String ciplaUserBookMarksSetBrowse() {
		commonBookMarksSetBrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		getRequest().setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/savedSearches",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/savedSearches.ftl") })
	public String ciplaUserSavedSearches() {

		commonUserSavedSearches();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		getRequest().setAttribute("isCipla", "Y");
		return SUCCESS;
	}
	/*Browsing the SaveSearch */

	@Action(value = "ciplaUserSaveSearchSetBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchSaveSearchDetails.ftl") })
	public String ciplaUserSaveSearchSetBrowse() {

		commonSaveSearchSetbrowse();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		getRequest().setAttribute("isCipla", "Y");
		return SUCCESS;
	}

	@Action(value = "ciplaUserAccount/mcqResults",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/mcqResults.ftl") })
	public String ciplaUserUserMCQResults() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		request.setAttribute("userId", userId);
		request.setAttribute("startCount", defaultNoOfItems);
		getCommonMCQResults(request);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
	/*Browsing the ResultSet*/

	@Action(value = "ciplaUserAccount/examResultSetBrowse", results = { @Result(name = SUCCESS, location = "ftl/userAccount/fetchExamResultDetails.ftl") })
	public String ciplaUserExamResultSetBrowse() {
		HttpServletRequest request = getRequest();
		request.setAttribute("isCipla", "Y");
		commonExamResultSetBrowse(request);
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserShowSubscriptions",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/mySubscription.ftl") })
	public String ciplaUserShowSubscriptions() {
		HttpServletRequest request = getRequest();
		List<UserSubscriptionDTO> userSubscriptionDTO = subscriptionService.showSubscriptions(ScholarStorUtilities.getUserId(getRequest()));

		List<UserArticlePurchaseDTO> userArticlePurchaseDTO = subscriptionService.showArticlePurchase(ScholarStorUtilities.getUserId(getRequest()));

		request.setAttribute("userSubscriptions", userSubscriptionDTO);
		request.setAttribute("userArticlePurchaseDTO", userArticlePurchaseDTO);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}

	@Action(value = "ciplaUserShowAlerts", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/showAlerts.ftl") })
	public String ciplaUserShowAlerts() {
		HttpServletRequest request = getRequest();
		Map<String, Set<UserAlertDTO>> userAlertMap = ealertService.getRegisteredAlertsByUserId(ScholarStorUtilities.getUserId(getRequest()));
		request.setAttribute("userAlertMap", userAlertMap);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;

	}

	@Action(value = "ciplaUserModifyAlerts", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/alert.ftl") })
	public String ciplaUserModifyAlerts() {
		HttpServletRequest request = getRequest();
		Map<String, Set<UserAlertDTO>> userAlertMap = ealertService.getAllAlertsByUserId(ScholarStorUtilities.getUserId(getRequest()));
		request.setAttribute("userAlertMap", userAlertMap);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserShowOrders",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/order.ftl") })
	public String ciplaUserShowOrders() {
		HttpServletRequest request = getRequest();
		List<SubscriptionOrderDTO> subscriptionOrderDTOList = subscriptionService.showOrders(getRequest());
		request.getSession().setAttribute("SubscriptionOrderDTOList", subscriptionOrderDTOList);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	@Action(value = "ciplaUserShowOrderDetail",results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/userAccount/order.ftl") })
	public String ciplaUserShowOrderDetail() {
		HttpServletRequest request = getRequest();
		String orderNo = request.getParameter("orderNo");
		List<SubscriptionDTO> journalSubsciptionDTO = subscriptionService.showOrderDetail(orderNo);
		request.setAttribute("JournalSubsciptionDTO", journalSubsciptionDTO);
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);
		request.setAttribute("isCipla", "Y");
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	/*public String fetchUserFavouriteJournals() {
		long userId = ScholarStorUtilities.getUserId(getRequest());
		setFavouriteDTOList(favouriteService.fetchUserFavouriteJournals(userId));
		return SUCCESS;
	}
	
	public String deleteFavouriteBook() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String bookId = request.getParameter("favouriteTypeId");
		bookId = bookId.replace(",", "");
		Long bkId = Long.parseLong(bookId);
		favouriteService.deleteFavouriteBook(bkId, userId);
	
		return SUCCESS;
	}
	
	public String deleteFavouriteJournals() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		Long journalId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteJournal(journalId, userId);
	
		return SUCCESS;
	}
	
	public String deleteFavouriteVideoAtlas() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long vdoAtlsId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteVideoAtlas(vdoAtlsId, userId);
	
		return SUCCESS;
	}
	
	public String deleteFavouriteVideo() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long videoId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteVideo(videoId, userId);
		request.setAttribute("favouritesTab", "Video");
	
		return SUCCESS;
	}
	
	public String deleteSavedSearch() {
		HttpServletRequest request = getRequest();
		Long userId = ScholarStorUtilities.getUserId(getRequest());
		String searchId = request.getParameter("searchId");
		Long userSearchId = Long.parseLong(searchId);
		userAccountService.deleteSavedSearch(userId, userSearchId);
	
		return SUCCESS;
	}
	
	public String deleteBookMarks() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String bookId = request.getParameter("chapterId");
		bookId = bookId.replace(",", "");
		Long bkId = Long.parseLong(bookId);
		chapterService.deleteBookMarks(bkId, userId);
	
		return SUCCESS;
	}
	
	public String deleteFavouriteCase() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		String favouriteTypeId = request.getParameter("favouriteTypeId");
		favouriteTypeId = favouriteTypeId.replace(",", "");
		Long bookCaseId = Long.parseLong(favouriteTypeId);
		favouriteService.deleteFavouriteCase(bookCaseId, userId);
		request.setAttribute("favouritesTab", "Case");
		return SUCCESS;
	}*/

	@Action(value = "deleteMyAccountData", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/favourites.ftl") })
	public String deleteMyAccountData() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", request.getParameter("identifier"));

		myAccountloadData();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}

	/*@Action(value = "deleteMyAccountFavData", results = { @Result(name = SUCCESS, location = "ftl/userAccount/myAccount.ftl") })
	public String deleteMyAccountFavData() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", request.getParameter("identifier"));
		myAccountloadData();
		savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());
		return SUCCESS;
	}*/

	public void myAccountloadData() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}

		request.setAttribute("userId", userId);
		request.setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int vdoAtlPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int casePageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int videoPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		int journalPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		
		int startCount = Constants.LOOP_INT_0;
		int vdoAtlstartCount = Constants.LOOP_INT_0;
		int videoStartCount = Constants.LOOP_INT_0;
		int caseStartCount = Constants.LOOP_INT_0;
		int jrnStartCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;

		} else if (vdoAtlPageNumber > Constants.LOOP_INT_1) {
			vdoAtlstartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		} else if (videoPageNumber > Constants.LOOP_INT_1) {
			videoStartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		} else if (casePageNumber > Constants.LOOP_INT_1) {
			caseStartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		} else if (journalPageNumber > Constants.LOOP_INT_1) {
			jrnStartCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
			}
		List<FavouriteDTO> favouritesBooks = favouriteService.getUserBookFavouriteList(userId, startCount, itemPerPage, sto);
		request.setAttribute("favouritesBooks", favouritesBooks);

		List<FavouriteDTO> favAtlasVideo = favouriteService.fetchUserFavouriteVideoAtlas(userId, vdoAtlstartCount, itemPerPage, sto);
		request.setAttribute("favAtlasVideo", favAtlasVideo);
		//request.setAttribute("favouritesTab", "VideoAltas");

		List<FavouriteDTO> favouritesVideo = favouriteService.fetchUserFavouriteVideo(userId, videoStartCount, itemPerPage, sto);
		request.setAttribute("favouritesVideo", favouritesVideo);
		//request.setAttribute("favouritesTab", "Video");

		List<FavouriteDTO> favouritesCase = favouriteService.fetchUserFavouriteCase(userId, caseStartCount, itemPerPage, sto);
		request.setAttribute("favouritesCase", favouritesCase);
		
		/*SCHOLARSTOR-1362(fetchUserFavouriteJournals)*/
		List<FavouriteDTO> favouritesJournal = favouriteService.fetchUserFavouriteJournals(userId, jrnStartCount, itemPerPage,sto);
		request.setAttribute("favouritesJournal", favouritesJournal);
		
		//request.setAttribute("favouritesTab", "Case");

		if (CollectionUtils.isNotEmpty(favouritesBooks)) {
			int total = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_BOOK,sto);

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
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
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
		if ((CollectionUtils.isNotEmpty(favAtlasVideo))) {
			int totalValue = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_VIDEOATLAS,sto);

			request.setAttribute("totalValue", totalValue);
			int nextValue = vdoAtlPageNumber + Constants.LOOP_INT_1;
			int previousValue = vdoAtlPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalValue > itemPerPage) {
				if (vdoAtlPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalValue / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (vdoAtlPageNumber >= Constants.LOOP_INT_5) {
					pageNo = vdoAtlPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (vdoAtlPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("AtlsizeResult", paginationMap);
			}

			request.setAttribute("vdoAtlPageNumber", vdoAtlPageNumber);

			vdoAtlstartCount = (vdoAtlPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("vdoAtlstartCount", vdoAtlstartCount);

			int vdoAtlendCount = totalValue < (vdoAtlPageNumber * itemPerPage) ? totalValue : (vdoAtlPageNumber * itemPerPage);

			request.setAttribute("vdoAtlendCount", vdoAtlendCount);
		} else {
			request.setAttribute("vdoAtlPageNumber", 0);
			request.setAttribute("vdoAtlstartCount", 0);
			request.setAttribute("vdoAtlendCount", 0);
			request.setAttribute("totalValue", 0);
		}
		if ((CollectionUtils.isNotEmpty(favouritesVideo))) {
			int totalVideo = favouriteService.fetchUserFavouriteVideoCount(userId, Constants.INFO_TYPE_VIDEO, sto);
			request.setAttribute("totalVideo", totalVideo);

			request.setAttribute("totalVideo", totalVideo);
			int nextValue = videoPageNumber + Constants.LOOP_INT_1;
			int previousValue = videoPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalVideo > itemPerPage) {
				if (videoPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalVideo / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (videoPageNumber >= Constants.LOOP_INT_5) {
					pageNo = videoPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (videoPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("VideosizeResult", paginationMap);
			}

			request.setAttribute("videoPageNumber", videoPageNumber);

			videoStartCount = (videoPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("videoStartCount", videoStartCount);

			int videoEndCount = totalVideo < (videoPageNumber * itemPerPage) ? totalVideo : (videoPageNumber * itemPerPage);

			request.setAttribute("videoEndCount", videoEndCount);
		} else {
			request.setAttribute("videoPageNumber", 0);
			request.setAttribute("videoStartCount", 0);
			request.setAttribute("videoEndCount", 0);
			request.setAttribute("totalVideo", 0);
		}
		if ((CollectionUtils.isNotEmpty(favouritesCase))) {
			int totalCase = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_CASE, sto);
			request.setAttribute("totalCase", totalCase);

			int nextValue = casePageNumber + Constants.LOOP_INT_1;
			int previousValue = casePageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalCase > itemPerPage) {
				if (casePageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalCase / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (casePageNumber >= Constants.LOOP_INT_5) {
					pageNo = casePageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (casePageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("CasesizeResult", paginationMap);
			}

			request.setAttribute("casePageNumber", casePageNumber);

			caseStartCount = (casePageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("caseStartCount", caseStartCount);

			int caseEndCount = totalCase < (casePageNumber * itemPerPage) ? totalCase : (casePageNumber * itemPerPage);

			request.setAttribute("caseEndCount", caseEndCount);
		} else {
			request.setAttribute("casePageNumber", 0);
			request.setAttribute("caseStartCount", 0);
			request.setAttribute("caseEndCount", 0);
			request.setAttribute("totalCase", 0);
		}
		
		/*SCHOLARSTOR-1362(Journal Tab added)*/
		if ((CollectionUtils.isNotEmpty(favouritesJournal))) {
			int totalJournal = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_JOURNAL, sto);
			if (totalJournal != 0) {
			request.setAttribute("totalJournal", totalJournal);
			}
			int nextValue = vdoAtlPageNumber + Constants.LOOP_INT_1;
			int previousValue = journalPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalJournal > itemPerPage) {
				if (journalPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalJournal / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (journalPageNumber >= Constants.LOOP_INT_5) {
					pageNo = journalPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (journalPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("jrnSizeResult", paginationMap);
			}

			request.setAttribute("journalPageNumber", journalPageNumber);

			jrnStartCount = (journalPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("jrnStartCount", jrnStartCount);

			int jrnEndCount = totalJournal < (journalPageNumber * itemPerPage) ? totalJournal : (journalPageNumber * itemPerPage);
			request.setAttribute("jrnEndCount", jrnEndCount);
		} else {
			request.setAttribute("journalPageNumber", 0);
			request.setAttribute("jrnStartCount", 0);
			request.setAttribute("jrnEndCount", 0);
			request.setAttribute("totalJournal", 0);
		}
	}
	/*SCHOLARSTOR-1362*/
	@Action(value = "fetchFavouriteJournalBrowse", interceptorRefs = { @InterceptorRef("fetchCommonData") }, results = { @Result(name = SUCCESS, location = "ftl/userAccount/favouriteJournalBrowse.ftl") })
	public String fetchFavouriteJournalBrowse() {
		HttpServletRequest request=getRequest();
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		if (sto.getUser() != null || sto.getInstitutes() != null) {
			if (sto.getUser() != null) {
				getRequest().setAttribute("customerType", sto.getUser().getCustomerType());
			}
		}
		commonfetchFavouriteJournalBrowse();
		return SUCCESS;
	}
	
	private void commonfetchFavouriteJournalBrowse() {
		HttpServletRequest request = getRequest();
		long userId = ScholarStorUtilities.getUserId(getRequest());

		request.setAttribute("userId", userId);
		request.setAttribute("startCount", defaultNoOfItems);

		int itemPerPage = getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);
		SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
		//int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;
		

		int journalPageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int jrnStartCount = Constants.LOOP_INT_0;
		 if (journalPageNumber > Constants.LOOP_INT_1) {
				jrnStartCount = (journalPageNumber - Constants.LOOP_INT_1) * itemPerPage;
				}
		List<FavouriteDTO> favouritesJournal = favouriteService.fetchUserFavouriteJournals(userId, jrnStartCount, itemPerPage, sto);
			request.setAttribute("favouritesJournal", favouritesJournal);

		if ((CollectionUtils.isNotEmpty(favouritesJournal))) {
			int totalJournal = favouriteService.getFavouritesAllTabCount(userId, Constants.INFO_TYPE_JOURNAL, sto);

			request.setAttribute("totalJournal", totalJournal);
			int nextValue = journalPageNumber + Constants.LOOP_INT_1;
			int previousValue = journalPageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (totalJournal > itemPerPage) {
				if (journalPageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) totalJournal / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (journalPageNumber >= Constants.LOOP_INT_5) {
					pageNo = journalPageNumber - Constants.LOOP_INT_3;
				}
				int loopResult = Constants.LOOP_INT_9 + pageNo;
				if ((loopResult) > count) {
					loopResult = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopResult; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (journalPageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("jrnSizeResult", paginationMap);
			}

			request.setAttribute("journalPageNumber", journalPageNumber);

			jrnStartCount = (journalPageNumber * itemPerPage - itemPerPage + 1);

			request.setAttribute("jrnStartCount", jrnStartCount);

			int jrnEndCount = totalJournal < (journalPageNumber * itemPerPage) ? totalJournal : (journalPageNumber * itemPerPage);
			request.setAttribute("jrnEndCount", jrnEndCount);
		} else {
			request.setAttribute("journalPageNumber", 0);
			request.setAttribute("jrnStartCount", 0);
			request.setAttribute("jrnEndCount", 0);
			request.setAttribute("totalJournal", 0);
		}

	}
	
	@Action(value = "ciplaUserReloadMyAccount", results = { @Result(name = SUCCESS, location = "ftl/userAccount/favourites.ftl") })
	public String ciplaUserReloadMyAccount() {
		HttpServletRequest request = getRequest();
		request.setAttribute("favouritesTab", request.getParameter("identifier"));
		request.setAttribute("isCipla", "Y");
		myAccountloadData();
		/*savePropertiesInSession(getRequest());
		fetchCommonData(getRequest());*/
		return SUCCESS;
	}
}