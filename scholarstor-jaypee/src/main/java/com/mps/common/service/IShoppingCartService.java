package com.mps.common.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.mps.common.exceptions.SubscriptionException;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.ShoppingCartDTO;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionPriceDTO;

public interface IShoppingCartService {
	ShoppingCartDTO addJournalToCart(SubscriptionDTO journalSubsciptionDTO, ShoppingCartDTO shoppingCartDTO, HttpServletRequest request, String sessionId) throws SubscriptionException;

	ShoppingCartDTO deleteFromCart(ShoppingCartDTO ShoppingCartDTO, String id, HttpServletRequest request, String sessionId);

	SessionTrackingObject getCartItems(SessionTrackingObject sto, HttpServletRequest request);

	ShoppingCartDTO getUpdatedCart(List<SubscriptionDTO> journalSubsciptionDTOList);

	void setUpdatedCart(List<SubscriptionDTO> journalSubsciptionDTOList, HttpServletRequest request);

	int getCartCount(int count, boolean flag);

	void updateUserIdAndSession(Long userId, String newSessionId, String sessionId);

	Long getCustomerOrderId(Long userId);

	List<Long> getShoppingCartIds(String sessionId);

	List<SubscriptionDTO> updateCartItems(Long userId, String newSessionId, String addCartItemIds, String removeArticleIds);

	Long getArticleIdByArticleDoi(String articleDoi);

	Map<String, LabelValue> getCartArticleItems(String decryptedCartItemCookieValue);

	List<SubscriptionDTO> getCartItemsByShoppingCartIds(String addCartItemIds);

	float getUpdatedArticlePrice(SubscriptionDTO journalSubscriptionDTO);

	// Article Adding In Cart
	ShoppingCartDTO addArticleToCart(ArticlePriceDTO articlePriceDTO, ShoppingCartDTO shoppingCartFromSession, HttpServletRequest request, String sessionId, Long userId);

	float getUpdateArticlePrice(ArticlePriceDTO articlePriceDTO);

	List<ArticlePriceDTO> updateArticleCartItems(Long userId, String newSessionId, String convertToShoppingCartId, String convertToShoppingCartId2);

	void setArticleUpdatedCart(List<ArticlePriceDTO> articlePriceDTOList, HttpServletRequest request);

	SessionTrackingObject getArticleCartItems(SessionTrackingObject sto, HttpServletRequest request);

	void deleteArticleFromCart(List<Long> shoppingCartIds);

	ShoppingCartDTO addBookToCart(long userId, String sessionId, String artifactPriceId, HttpServletRequest request, SubscriptionPriceDTO subscriptionPriceDTO);

	ShoppingCartDTO removeFromCart(ShoppingCartDTO shoppingCartFromSession, String id, HttpServletRequest request, String sessionId);

	ShoppingCartDTO addArtifactToCart(long userId, String sessionId, String artifactPriceId, HttpServletRequest request, SubscriptionPriceDTO subscriptionPriceDTO, String operation);

	int checkArtifactAvailabilityToCart(long userId, String sessionId, String artifactPriceId, HttpServletRequest request, SubscriptionPriceDTO subscriptionPriceDTO);

}
