package com.mps.common.dao;

import java.util.List;

import org.springframework.dao.DataAccessException;

import com.mps.common.model.SearchResultFacet;
import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.common.model.UserSubscriptionDTO;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;

public interface ISubscriptionDao extends GenericDao<Subscription, Long> {
	List<Subscription> getSubscription(String csinstitueId);

	List<UserSubscriptionDTO> getUserSubscriptions(Long userId);

	int getIssueCount(String jcode);

	List<SubscriptionDTO> getSubscriptionDetails(String jcode, String countryCode);

	List<SubscriptionOrderDTO> showOrders(Long userId) throws DataAccessException;

	List<SubscriptionDTO> showOrderDetail(String orderNo);

	List<UserArticlePurchaseDTO> getUserArticlePurchase(Long user_id);

	int saveOrderAndSubscriptions(ShoppingCartDTO shoppingCartDTO, SubscriptionOrderDTO subscriptionOrderDTO, Long userId, String customerOrderNo, String transactionId) throws DataAccessException;

	String saveCustomerOrder(User user);

	int getSubscriptionCategoryId(String subscriptionTypeIndividual);

	boolean updateTransactionStatus(User user, String customerOrderNo, String transactionStatus);

	List<String> getUserPurchasedArticleList(Long userId);

	List<String> getOpenAccessArticleList();

	int getBookPurchaseCount(Long bookId, Long instituteId);

	List<Long> getChapterPurchaseList(Long bookId, Long instituteId);

	int getChapterPurchaseCount(Long chapterId, Long instituteId);

	int getUserBookPurchaseCount(Long bookId, long userId);

	List<Long> getUserChapterPurchaseList(Long bookId, long userId);

	public int getUserChapterPurchaseCount(Long chapterId, long userId);

	//int getSubscriptionCount(String csinstituteId, String jCode) throws DataAccessException;

	//List<SubscriptionContent> getBookSubscriptionContent(long instituteId,int startCount ,int itemPerPage);

	//	List<SubscriptionContent> getJournalSubscriptionContent(long instituteId);

	List<SubscriptionContent> getSubscriptionContent(SubscriptionContent subscribedContent, String sortBy);

	int getSubscriptionContentCount(SubscriptionContent subscribedContent);
	
	List<Integer> getAbstractSubscriptionContentCountList(SubscriptionContent subscriptionContent);

	List<SearchResultFacet> getDocumentFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getBookTypeFacetCount(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getSubjectFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getSpecialityFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getAuthorFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getYearFacet(SubscriptionContent subscribedContent);

	List<SubscriptionContent> getCiplaSubscriptionContent(SubscriptionContent subscribedContent, String sortBy);

	int getCiplaSubscriptionContentCount(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getCiplaDocumentFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getCiplaBookTypeFacetCount(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getCiplaYearFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getCiplaAuthorFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getCiplaSubjectFacet(SubscriptionContent subscribedContent);

	List<SearchResultFacet> getCiplaSpecialityFacet(SubscriptionContent subscribedContent);

	int getBookCasePurchaseCount(Long bookId, Long instituteId);
	
	List<SubscriptionContent> getPubMetCitationTypeAndLogo(String articelId);
}
