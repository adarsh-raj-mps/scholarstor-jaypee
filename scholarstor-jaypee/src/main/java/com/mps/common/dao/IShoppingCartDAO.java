package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.LabelValue;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionPriceDTO;

public interface IShoppingCartDAO extends GenericDao<SubscriptionDTO, Long> {

	Long setCartItems(SubscriptionDTO journalSubsciptionDTO, Long userID, String sessionId);

	void deleteFromCart(SubscriptionDTO journalSubsciptionDTO, Long userId);

	void updateUserIdAndSession(long userId, String newSessionid, String sessionId);

	void removeCartItems(String shoppingCartIds);

	void deleteFromCart(Long shoppingCartId);

	List<SubscriptionDTO> getCartItemsByArticleId(Long userId);

	List<SubscriptionDTO> getCartItemsBySubjectId(Long userId);

	List<SubscriptionDTO> getCartItemsByPublisherId(Long userId);

	Long getCustomerOrderId(Long userId);

	List<Long> getShoppingCartIds(String sessionId);

	Long getArticleIdByArticleDoi(String articleDoi);

	List<LabelValue> getCartArticleItems(String cartIds);

	boolean updateCartItems(Long userId, String newSessionId, String addCartItemIds);

	boolean removeCartItem(String removeArticleIds);

	List<SubscriptionDTO> getCartItemsByShoppingCartIds(String addCartItemIds);

	public Long addCartItems(ArticlePriceDTO articlePriceDTO, final Long userId, String sessionId);

	List<ArticlePriceDTO> getArticleCartItemsByShoppingCartIds(String addCartItemIds);

	void deleteArticleFromCart(Long articleId, long userId);

	List<ArticlePriceDTO> getArticleCartItems(Long userId);

	List<SubscriptionPriceDTO> addBookToCart(long userId, String sessionId, String artifactPriceId, SubscriptionPriceDTO subscriptionPriceDTO);

	public List<SubscriptionPriceDTO> getShoppingCartItems(long userId, String sessionId);

	List<SubscriptionPriceDTO> addArtifactToCart(long userId, String sessionId, String artifactPriceId, SubscriptionPriceDTO subscriptionPriceDTO, String operation);

	int checkArtifactAvailabilityToCart(long userId, String sessionId, String artifactPriceId, SubscriptionPriceDTO subscriptionPriceDTO);

	int isAlreadyPayment(String sessionId, String paymentId);

}
