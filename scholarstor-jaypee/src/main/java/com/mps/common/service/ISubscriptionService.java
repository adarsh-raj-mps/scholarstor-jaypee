package com.mps.common.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.mps.common.model.SearchResultResponse;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.model.User;
import com.mps.common.model.UserArticlePurchaseDTO;
import com.mps.common.model.UserSubscriptionDTO;
import com.mps.common.webapp.util.S3Detail;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionOrderDTO;

public interface ISubscriptionService {

	List<UserSubscriptionDTO> showSubscriptions(Long userId);

	List<SubscriptionDTO> showOrderDetail(String orderNo);

	List<UserArticlePurchaseDTO> showArticlePurchase(Long user_id);

	List<SubscriptionOrderDTO> showOrders(HttpServletRequest request);

	int saveOrderAndSubscriptions(SessionTrackingObject sto, String customerOrderNo, String transactionId);

	String saveCustomerOrder(User user);

	boolean updateTransactionStatus(SessionTrackingObject sto, String customerOrderNo, String transactionStatus);

	List<String> getUserPurchasedArticleList(Long userId);

	List<String> getOpenAccessArticleList();

	//	List<SubscriptionContent> getSubscriptionContent(long instituteId,int startCount ,int itemPerPage);

	int getSubscriptionContentCount(SubscriptionContent subscriptionContent);
	
	List<Integer> getAbstractSubscriptionContentCountList(SubscriptionContent subscriptionContent);

	SearchResultResponse getSubscriptionContentResult(HttpServletRequest request, List<SubscriptionContent> subscriptinContent, SubscriptionContent subscribedContent);

	List<SubscriptionContent> getSubscriptionContent(SessionTrackingObject sto, SubscriptionContent subscribedContent, String useAWSS3, String cloudFrontUrl, String publisherCode, String sortBy ,S3Detail s3Detail);

	List<SubscriptionContent> getCiplaSubscriptionContent(SubscriptionContent subscribedContent, String useAWSS3, String cloudFrontUrl, String publisherCode, String sortBy);

	int getCiplaSubscriptionContentCount(SubscriptionContent subscriptionContent);

	SearchResultResponse getSubscriptionContentResultForCipla(HttpServletRequest request, List<SubscriptionContent> subscriptinContent, SubscriptionContent subscribedContent);
	
	List<SubscriptionContent> getExportSubscriptionContent(SubscriptionContent subscribedContent, String useAWSS3, String cloudFrontUrl, String publisherCode, String sortBy ,S3Detail s3Detail);
	
	List<SubscriptionContent> getPubMetCitationTypeAndLogo(String articelId);

}
