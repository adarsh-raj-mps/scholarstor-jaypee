package com.mps.common.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.IPublisherDAO;
import com.mps.common.dao.IShoppingCartDAO;
import com.mps.common.exceptions.SubscriptionException;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.service.IShoppingCartService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.dao.ArticlePriceDAO;
import com.mps.journal.dao.IArticlePurchaseDAO;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionPriceDTO;

@Service("shoppingCartService")
public class ShoppingCartServiceImpl implements IShoppingCartService {
	private static final Logger log = LogManager.getLogger(ShoppingCartServiceImpl.class);

	private List<SubscriptionDTO> journalSubsciptionDTOList;
	private List<ArticlePriceDTO> articlePriceDTOList;

	private List<SubscriptionPriceDTO> subscriptionPriceDTOList;

	@Autowired
	private IShoppingCartDAO shoppingCartDAO;
	private ShoppingCartDTO shoppingCartDTO;

	@Autowired
	private IPublisherDAO publisherDAO;

	@Autowired
	private IArticlePurchaseDAO articlePurchaseDAO;

	@Autowired
	private ArticlePriceDAO articlePriceDAO;

	@Override
	public ShoppingCartDTO addJournalToCart(SubscriptionDTO journalSubsciptionDTO, ShoppingCartDTO shoppingCartDTO, HttpServletRequest request, String sessionId) throws SubscriptionException {
		// for first click of user
		if (shoppingCartDTO == null || shoppingCartDTO.getJournalSubsciptionDTO().isEmpty()) {
			return addFirstTime(journalSubsciptionDTO, request, sessionId);
		}
		// after first click
		journalSubsciptionDTOList = shoppingCartDTO.getJournalSubsciptionDTO();
		return addInNonEmptyCart(journalSubsciptionDTOList, journalSubsciptionDTO, shoppingCartDTO, request, sessionId);
	}

	private ShoppingCartDTO addFirstTime(SubscriptionDTO journalSubsciptionDTO, HttpServletRequest request, String sessionId) {
		float subTotal;

		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		Long shoppingCartId;
		if (sto.getUser() != null) {
			shoppingCartId = shoppingCartDAO.setCartItems(journalSubsciptionDTO, ScholarStorUtilities.getUserId(request), request.getSession().getId());
		} else {
			shoppingCartId = shoppingCartDAO.setCartItems(journalSubsciptionDTO, null, request.getSession().getId());
		}

		if (shoppingCartId != 0) {
			journalSubsciptionDTO.setShoppingCartId(shoppingCartId);
		}

		shoppingCartDTO = new ShoppingCartDTO();
		journalSubsciptionDTOList = new ArrayList<>();
		journalSubsciptionDTOList.add(journalSubsciptionDTO);

		if (journalSubsciptionDTO.getPrice() != 0) {
			subTotal = journalSubsciptionDTO.getPrice();
		} else {
			subTotal = journalSubsciptionDTO.getArticlePrice();
		}
		shoppingCartDTO.setSubTotal(subTotal);
		shoppingCartDTO.setJournalSubsciptionDTO(journalSubsciptionDTOList);
		return shoppingCartDTO;
	}

	private ShoppingCartDTO addInNonEmptyCart(List<SubscriptionDTO> journalSubsciptionDTOList, SubscriptionDTO journalSubsciptionDTO, ShoppingCartDTO shoppingCartDTO, HttpServletRequest request, String sessionId) throws SubscriptionException {
		float subTotal;
		List<Long> articleAlreadyInShoppingCart = new ArrayList<>();
		if (journalSubsciptionDTOList.size() > 1 || (journalSubsciptionDTOList.size() == 1 && journalSubsciptionDTOList.get(0) != null)) {
			for (SubscriptionDTO journalSubsciptionDTOTemp : journalSubsciptionDTOList) {
				if ((long) journalSubsciptionDTOTemp.getArticleId() == (long) journalSubsciptionDTO.getArticleId()) {
					articleAlreadyInShoppingCart.add(journalSubsciptionDTOTemp.getArticleId());
				}
			}
		}

		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		Long shoppingCartId;
		if (!articleAlreadyInShoppingCart.contains(journalSubsciptionDTO.getArticleId())) {
			if (sto.getUser() != null) {
				shoppingCartId = shoppingCartDAO.setCartItems(journalSubsciptionDTO, ScholarStorUtilities.getUserId(request), sessionId);
			} else {
				shoppingCartId = shoppingCartDAO.setCartItems(journalSubsciptionDTO, null, request.getSession().getId());
			}

			if (shoppingCartId != 0) {
				journalSubsciptionDTO.setShoppingCartId(shoppingCartId);
			}

			if (journalSubsciptionDTO.getPrice() != 0) {
				subTotal = shoppingCartDTO.getSubTotal() + journalSubsciptionDTO.getPrice();
			} else {
				subTotal = shoppingCartDTO.getSubTotal() + journalSubsciptionDTO.getArticlePrice();
			}
			journalSubsciptionDTOList.add(journalSubsciptionDTO);
			shoppingCartDTO.setSubTotal(subTotal);
			shoppingCartDTO.setJournalSubsciptionDTO(journalSubsciptionDTOList);
		} else {
			subTotal = 0;
			for (SubscriptionDTO journalSubsciptionDTOTemp : journalSubsciptionDTOList) {
				float updatedPrice = getUpdatedArticlePrice(journalSubsciptionDTOTemp);
				if (Math.round(updatedPrice) != 0) {
					journalSubsciptionDTOTemp.setArticlePrice(updatedPrice);
				}

				subTotal = subTotal + journalSubsciptionDTOTemp.getArticlePrice();
			}
			shoppingCartDTO.setSubTotal(subTotal);
			shoppingCartDTO.setJournalSubsciptionDTO(journalSubsciptionDTOList);
		}
		return shoppingCartDTO;
	}

	@Override
	public ShoppingCartDTO deleteFromCart(ShoppingCartDTO ShoppingCartDTO, String id, HttpServletRequest request, String sessionId) {
		float subTotal = 0;
		/*journalSubsciptionDTOList = ShoppingCartDTO.getJournalSubsciptionDTO();
		for (SubscriptionDTO journalSubsciptionDTOTemp : journalSubsciptionDTOList) {
			if (journalSubsciptionDTOTemp.getPrice() != 0) {
				subTotal = ShoppingCartDTO.getSubTotal() - journalSubsciptionDTOTemp.getPrice();
				journalSubsciptionDTOList.remove(journalSubsciptionDTOTemp);
				shoppingCartDAO.deleteFromCart(Long.valueOf(id));
				break;
			} else if (journalSubsciptionDTOTemp.getArticlePrice() != 0) {
				subTotal = ShoppingCartDTO.getSubTotal() - journalSubsciptionDTOTemp.getArticlePrice();
				journalSubsciptionDTOList.remove(journalSubsciptionDTOTemp);
				shoppingCartDAO.deleteFromCart(Long.valueOf(id));
				break;
			}
		}
		ShoppingCartDTO.setSubTotal(subTotal);
		ShoppingCartDTO.setJournalSubsciptionDTO(journalSubsciptionDTOList);*/

		articlePriceDTOList = ShoppingCartDTO.getArticlePriceDTO();
		for (ArticlePriceDTO articlePriceDTOTemp : articlePriceDTOList) {

			if (id.equals(String.valueOf(articlePriceDTOTemp.getShoppingCartId()))) {
				if (articlePriceDTOTemp.getArticlePrice() != 0) {
					subTotal = ShoppingCartDTO.getSubTotal() - articlePriceDTOTemp.getArticlePrice();
					articlePriceDTOList.remove(articlePriceDTOTemp);
					shoppingCartDAO.deleteFromCart(Long.valueOf(id));
					break;
				} else {
					/*subTotal = ShoppingCartDTO.getSubTotal() - articlePriceDTOTemp.getPrice();
					journalSubsciptionDTOList.remove(articlePriceDTOTemp);
					shoppingCartDAO.deleteFromCart(Long.valueOf(id));
					break;*/
				}
			}
		}
		ShoppingCartDTO.setSubTotal(subTotal);
		ShoppingCartDTO.setArticlePriceDTO(articlePriceDTOList);
		return ShoppingCartDTO;
	}

	@Override
	public SessionTrackingObject getCartItems(SessionTrackingObject sto, HttpServletRequest request) {
		List<SubscriptionDTO> journalSubsciptionDTOSessionList = new ArrayList<>();
		journalSubsciptionDTOList = new ArrayList<>();

		journalSubsciptionDTOSessionList = shoppingCartDAO.getCartItemsByArticleId(sto.getUser().getUserId());

		if (CollectionUtils.isEmpty(journalSubsciptionDTOSessionList)) {
			journalSubsciptionDTOSessionList = shoppingCartDAO.getCartItemsBySubjectId(sto.getUser().getUserId());
		}

		if (CollectionUtils.isEmpty(journalSubsciptionDTOSessionList)) {
			journalSubsciptionDTOSessionList = shoppingCartDAO.getCartItemsByPublisherId(sto.getUser().getUserId());
		}

		if (journalSubsciptionDTOSessionList.size() > 0) {
			for (SubscriptionDTO journalSubsciptionDTOSession : journalSubsciptionDTOSessionList) {
				journalSubsciptionDTOList.add(journalSubsciptionDTOSession);
			}
		}

		shoppingCartDTO = getUpdatedCart(journalSubsciptionDTOList);
		sto.setShoppingCart(shoppingCartDTO);
		sto.setShoppingCartCount(journalSubsciptionDTOList.size());
		return sto;
	}

	@Override
	public ShoppingCartDTO getUpdatedCart(List<SubscriptionDTO> journalSubsciptionDTOList) {
		float subTotal = 0;
		List<SubscriptionDTO> journalSubsciptionDTOListTemp = new ArrayList<>();
		shoppingCartDTO = new ShoppingCartDTO();
		for (SubscriptionDTO journalSubsciptionDTO : journalSubsciptionDTOList) {
			journalSubsciptionDTOListTemp.add(journalSubsciptionDTO);
			subTotal = subTotal + journalSubsciptionDTO.getArticlePrice();
		}
		shoppingCartDTO.setJournalSubsciptionDTO(journalSubsciptionDTOListTemp);
		shoppingCartDTO.setSubTotal(subTotal);
		return shoppingCartDTO;
	}

	@Override
	public void setUpdatedCart(List<SubscriptionDTO> journalSubsciptionDTOList, HttpServletRequest request) {
		for (SubscriptionDTO journalSubsciptionDTO : journalSubsciptionDTOList) {
			shoppingCartDAO.deleteFromCart(journalSubsciptionDTO, ScholarStorUtilities.getUserId(request));
		}

	}

	@Override
	public int getCartCount(int count, boolean flag) {

		if (flag) {
			count++;
		} else {
			count--;
		}
		return count;
	}

	@Override
	public void updateUserIdAndSession(Long userId, String newSessionId, String sessionId) {
		shoppingCartDAO.updateUserIdAndSession(userId, newSessionId, sessionId);

		removeDuplicateCartIems(userId);
	}

	private void removeDuplicateCartIems(long userId) {

		try {
			List<SubscriptionDTO> cartItems = shoppingCartDAO.getCartItemsByArticleId(userId);

			if (CollectionUtils.isEmpty(cartItems)) {
				cartItems = shoppingCartDAO.getCartItemsBySubjectId(userId);
			}

			if (CollectionUtils.isEmpty(cartItems)) {
				cartItems = shoppingCartDAO.getCartItemsByPublisherId(userId);
			}

			Set<Long> shoppingCartIds = new HashSet<>();
			List<Long> articleIds = new ArrayList<>();
			List<Long> journalIds = new ArrayList<>();

			for (SubscriptionDTO cartItem : cartItems) {
				if (Constants.INFO_TYPE_JOURNAL.equals(cartItem.getArtifactType())) {
					if (journalIds != null && journalIds.size() == 0) {
						journalIds.add(cartItem.getJournalId());
					} else if (!journalIds.contains(cartItem.getJournalId())) {
						shoppingCartIds.add(cartItem.getShoppingCartId());
					} else {
						journalIds.add(cartItem.getJournalId());
					}
				} else {
					if (articleIds != null && articleIds.size() == 0) {
						articleIds.add(cartItem.getArticleId());
					} else if (!articleIds.contains(cartItem.getArticleId())) {
						articleIds.add(cartItem.getArticleId());
					} else if (articleIds.contains(cartItem.getArticleId())) {
						shoppingCartIds.add(cartItem.getShoppingCartId());
					}
				}
			}

			if (shoppingCartIds.size() > 0) {
				String ids = ScholarStorUtilities.convertSetToString(shoppingCartIds);
				log.info("in removeDuplicateCartIems for userId:" + userId + " cart ids to delete are:" + ids);
				shoppingCartDAO.removeCartItems(ids);
			}
		} catch (Exception e) {
			log.info("Exception caught in removeDuplicateCartIems() :" + e);
		}
	}

	@Override
	public Long getCustomerOrderId(Long userId) {
		return shoppingCartDAO.getCustomerOrderId(userId);
	}

	@Override
	public List<Long> getShoppingCartIds(String sessionId) {
		return shoppingCartDAO.getShoppingCartIds(sessionId);
	}

	@Override
	public List<SubscriptionDTO> updateCartItems(Long userId, String newSessionId, String addCartItemIds, String removeArticleIds) {
		List<SubscriptionDTO> items = new ArrayList<>();
		try {
			if (!StringUtils.isEmpty(addCartItemIds)) {
				shoppingCartDAO.updateCartItems(userId, newSessionId, addCartItemIds);
				items = shoppingCartDAO.getCartItemsByShoppingCartIds(addCartItemIds);
			}
			if (!StringUtils.isEmpty(removeArticleIds)) {
				shoppingCartDAO.removeCartItem(removeArticleIds);
			}
			removeDuplicateCartIems(userId);
		} catch (Exception e) {
			log.info("Exception caught in updateCartItems():" + e);
		}
		return items;

	}

	@Override
	public Long getArticleIdByArticleDoi(String articleDoi) {
		Long articleId = null;
		try {
			articleId = shoppingCartDAO.getArticleIdByArticleDoi(articleDoi);
		} catch (Exception e) {
			log.info("Exception caught in getArticleIdByArticleDoi():" + e);
		}
		return articleId;
	}

	@Override
	public Map<String, LabelValue> getCartArticleItems(String cartIds) {
		Map<String, LabelValue> articleDois = new HashMap<String, LabelValue>();
		List<LabelValue> articleDoi = new ArrayList<>();
		try {
			articleDoi = shoppingCartDAO.getCartArticleItems(cartIds);
			for (LabelValue article : articleDoi) {
				String[] art = article.getValue().split("~~~");
				articleDois.put(art[0], new LabelValue(article.getLabel(), art[1]));
			}
		} catch (Exception e) {
			log.info("Exception caught in getCartArticleItems():" + e);
		}
		return articleDois;
	}

	@Override
	public List<SubscriptionDTO> getCartItemsByShoppingCartIds(String addCartItemIds) {
		List<SubscriptionDTO> cartItems = new ArrayList<>();
		try {
			cartItems = shoppingCartDAO.getCartItemsByShoppingCartIds(addCartItemIds);
		} catch (Exception e) {
			log.info("Exception caught in getCartItemsByShoppingCartIds():" + e);
		}
		return cartItems;
	}

	@Override
	public float getUpdatedArticlePrice(SubscriptionDTO journalSubscriptionDTO) {
		float price = 0f;
		List<SubscriptionDTO> articlePurchaseDTO;

		log.info("getUpdatedArticlePrice(): Publisher Id : " + journalSubscriptionDTO.getPublisherId());

		String regId = publisherDAO.getPublisherDetailWithRegion(journalSubscriptionDTO.getPublisherId()).get(0);
		log.info("Region Id : " + regId);
		long regionId = Long.parseLong(regId);

		articlePurchaseDTO = articlePurchaseDAO.getArticlePurchaseDetailsByArticleId(journalSubscriptionDTO.getArticleId(), regionId);

		if (CollectionUtils.isEmpty(articlePurchaseDTO)) {
			articlePurchaseDTO = articlePurchaseDAO.getArticlePurchaseDetailsBySubjectId(journalSubscriptionDTO.getSubjectId(), regionId);
		}
		if (CollectionUtils.isEmpty(articlePurchaseDTO)) {
			articlePurchaseDTO = articlePurchaseDAO.getArticlePurchaseDetailsByPubId(journalSubscriptionDTO.getPublisherId(), regionId);
		}

		if (articlePurchaseDTO != null && !articlePurchaseDTO.isEmpty()) {
			price = articlePurchaseDTO.get(0).getArticlePrice();
		}
		return price;
	}

	// Article

	@Override
	public ShoppingCartDTO addArticleToCart(ArticlePriceDTO articlePriceDTO, ShoppingCartDTO shoppingCartDTO, HttpServletRequest request, String sessionId, Long userId) {
		if (shoppingCartDTO == null || shoppingCartDTO.getArticlePriceDTO() == null) {
			return addArticleFirstTime(articlePriceDTO, request, sessionId, userId);
		}
		// after first click
		articlePriceDTOList = shoppingCartDTO.getArticlePriceDTO();
		try {
			return addArticleInNonEmptyCart(articlePriceDTOList, articlePriceDTO, shoppingCartDTO, request, sessionId, userId);
		} catch (SubscriptionException e) {
			e.printStackTrace();
		}
		return shoppingCartDTO;
	}

	private ShoppingCartDTO addArticleFirstTime(ArticlePriceDTO articlePriceDTO, HttpServletRequest request, String sessionId, Long userId) {
		float subTotal = 0;

		Long shoppingCartId;
		if (userId != 0) {
			shoppingCartId = shoppingCartDAO.addCartItems(articlePriceDTO, userId, request.getSession().getId());
		} else {
			shoppingCartId = shoppingCartDAO.addCartItems(articlePriceDTO, null, request.getSession().getId());
		}

		if (shoppingCartId != 0) {
			articlePriceDTO.setShoppingCartId(shoppingCartId);
		}

		shoppingCartDTO = new ShoppingCartDTO();
		articlePriceDTOList = new ArrayList<>();
		articlePriceDTOList.add(articlePriceDTO);

		if (articlePriceDTO.getArticlePrice() != 0) {
			subTotal = articlePriceDTO.getArticlePrice();
		}
		shoppingCartDTO.setSubTotal(subTotal);
		shoppingCartDTO.setArticlePriceDTO(articlePriceDTOList);
		return shoppingCartDTO;
	}

	private ShoppingCartDTO addArticleInNonEmptyCart(List<ArticlePriceDTO> articlePriceDTOList, ArticlePriceDTO articlePriceDTO, ShoppingCartDTO shoppingCartDTO, HttpServletRequest request, String sessionId, Long userId) throws SubscriptionException {
		float subTotal = 0;
		List<Long> articleAlreadyInShoppingCart = new ArrayList<>();
		if (articlePriceDTOList.size() > 1 || (articlePriceDTOList.size() == 1 && articlePriceDTOList.get(0) != null)) {
			for (ArticlePriceDTO articlePriceDTOTemp : articlePriceDTOList) {

				if (Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTOTemp.getArtifactType())) {
					if ((articlePriceDTO.getArticleId() != null && (long) articlePriceDTOTemp.getArticleId() == (long) articlePriceDTO.getArticleId())) {
						articleAlreadyInShoppingCart.add(articlePriceDTOTemp.getArticleId());
					}
				} else {
					if ((articlePriceDTO.getJournalId() != null && (long) articlePriceDTOTemp.getJournalId() == (long) articlePriceDTO.getJournalId())) {
						articleAlreadyInShoppingCart.add(articlePriceDTOTemp.getJournalId());
					}
				}

			}
		}

		Long shoppingCartId;
		if ((Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTO.getArtifactType()) && !articleAlreadyInShoppingCart.contains(articlePriceDTO.getArticleId()))
				|| (Constants.INFO_TYPE_JOURNAL.equals(articlePriceDTO.getArtifactType()) && !articleAlreadyInShoppingCart.contains(articlePriceDTO.getJournalId()))) {
			if (userId != 0) {
				shoppingCartId = shoppingCartDAO.addCartItems(articlePriceDTO, userId, request.getSession().getId());
			} else {
				shoppingCartId = shoppingCartDAO.addCartItems(articlePriceDTO, null, request.getSession().getId());
			}

			if (shoppingCartId != 0) {
				articlePriceDTO.setShoppingCartId(shoppingCartId);
			}
			subTotal = shoppingCartDTO.getSubTotal() + articlePriceDTO.getArticlePrice();
			/*if (Constants.INFO_TYPE_ARTICLE.equals(articlePriceDTOTemp.getArtifactType())) {
				
			} else {
				subTotal = shoppingCartDTO.getSubTotal() + articlePriceDTO.getJOuArticlePrice();
			}*/
			articlePriceDTOList.add(articlePriceDTO);
			shoppingCartDTO.setSubTotal(subTotal);
			shoppingCartDTO.setArticlePriceDTO(articlePriceDTOList);
		} else {
			subTotal = 0;
			for (ArticlePriceDTO articlePriceDTOTemp : articlePriceDTOList) {
				float updatedPrice = getUpdateArticlePrice(articlePriceDTOTemp);
				if (Math.round(updatedPrice) != 0) {
					articlePriceDTOTemp.setArticlePrice(updatedPrice);
				}

				subTotal = subTotal + articlePriceDTOTemp.getArticlePrice();
			}
			shoppingCartDTO.setSubTotal(subTotal);
			shoppingCartDTO.setArticlePriceDTO(articlePriceDTOList);
		}
		return shoppingCartDTO;
	}

	@Override
	public float getUpdateArticlePrice(ArticlePriceDTO articlePriceDTO) {

		String regId = publisherDAO.getPublisherDetailWithRegion(articlePriceDTO.getPublisherId()).get(0);
		log.info("Region Id : " + regId);
		long regionId = Long.parseLong(regId);

		float price = 0f;
		ArticlePriceDTO articlePrice;

		if (Constants.INFO_TYPE_JOURNAL.equals(articlePriceDTO.getArtifactType())) {
			articlePrice = articlePriceDAO.getJournalPriceByJournalId(articlePriceDTO.getJournalId(), regionId);

			if (articlePrice == null) {
				articlePrice = articlePriceDAO.getJournalPriceByPubId(articlePriceDTO.getPublisherId(), regionId);
			}
		} else {
			articlePrice = articlePriceDAO.getArticlePriceByArticleId(articlePriceDTO.getArticleId(), regionId);

			if (articlePrice == null) {
				articlePrice = articlePriceDAO.getArticlePriceBySubjectId(articlePriceDTO.getSubjectId(), regionId);
			}
			if (articlePrice == null) {
				articlePrice = articlePriceDAO.getArticlePriceByPubId(articlePriceDTO.getPublisherId(), regionId);
			}
		}

		if (articlePrice != null) {
			price = articlePrice.getArticlePrice();
		}

		return price;
	}

	@Override
	public List<ArticlePriceDTO> updateArticleCartItems(Long userId, String newSessionId, String addCartItemIds, String removeArticleIds) {
		List<ArticlePriceDTO> items = new ArrayList<>();
		try {
			if (!StringUtils.isEmpty(addCartItemIds)) {
				shoppingCartDAO.updateCartItems(userId, newSessionId, addCartItemIds);
				//				items = shoppingCartDAO.getArticleCartItemsByShoppingCartIds(addCartItemIds);
			}
			if (!StringUtils.isEmpty(removeArticleIds)) {
				shoppingCartDAO.removeCartItem(removeArticleIds);
			}
			items = removeDuplicateArticleCartIems(userId);
		} catch (Exception e) {
			log.info("Exception caught in updateCartItems():" + e);
		}
		return items;

	}

	private List<ArticlePriceDTO> removeDuplicateArticleCartIems(long userId) {

		try {
			List<ArticlePriceDTO> userItems = new ArrayList<>();
			List<ArticlePriceDTO> cartItems = shoppingCartDAO.getArticleCartItems(userId);

			Set<Long> shoppingCartIds = new HashSet<>();
			List<Long> articleIds = new ArrayList<>();
			List<Long> journalIds = new ArrayList<>();

			for (ArticlePriceDTO cartItem : cartItems) {
				if (Constants.INFO_TYPE_JOURNAL.equals(cartItem.getArtifactType())) {
					if (journalIds != null && journalIds.size() == 0) {
						journalIds.add(cartItem.getJournalId());
					} else if (!journalIds.contains(cartItem.getJournalId())) {
						shoppingCartIds.add(cartItem.getShoppingCartId());
					} else {
						journalIds.add(cartItem.getJournalId());
					}
				} else {
					if (articleIds != null && articleIds.size() == 0) {
						articleIds.add(cartItem.getArticleId());
					} else if (!articleIds.contains(cartItem.getArticleId())) {
						articleIds.add(cartItem.getArticleId());
					} else if (articleIds.contains(cartItem.getArticleId())) {
						shoppingCartIds.add(cartItem.getShoppingCartId());
					}
				}
			}
			if (shoppingCartIds.size() > 0) {
				String ids = ScholarStorUtilities.convertSetToString(shoppingCartIds);
				log.info("in removeDuplicateCartIems for userId:" + userId + " cart ids to delete are:" + ids);
				shoppingCartDAO.removeCartItem(ids);
			}

			for (ArticlePriceDTO cartItem : cartItems) {
				for (Long articleId : articleIds) {
					if (articleId == cartItem.getArticleId()) {
						userItems.add(cartItem);
					}
				}
			}
			return userItems;
		} catch (Exception e) {
			log.info("Exception caught in removeDuplicateCartIems() :" + e);
		}
		return null;
	}

	@Override
	public void setArticleUpdatedCart(List<ArticlePriceDTO> articlePriceDTOList, HttpServletRequest request) {
		for (ArticlePriceDTO articlePriceDTO : articlePriceDTOList) {
			shoppingCartDAO.deleteArticleFromCart(articlePriceDTO.getArticleId(), ScholarStorUtilities.getUserId(request));
		}
	}

	@Override
	public SessionTrackingObject getArticleCartItems(SessionTrackingObject sto, HttpServletRequest request) {
		List<ArticlePriceDTO> articlePriceDTOSessionList = new ArrayList<>();
		articlePriceDTOList = new ArrayList<>();

		articlePriceDTOSessionList = shoppingCartDAO.getArticleCartItems(sto.getUser().getUserId());

		if (articlePriceDTOSessionList.size() > 0) {
			for (ArticlePriceDTO articlePriceDTOSession : articlePriceDTOSessionList) {
				articlePriceDTOList.add(articlePriceDTOSession);
			}
		}

		shoppingCartDTO = getUpdatedArticleCart(articlePriceDTOList);
		sto.setShoppingCart(shoppingCartDTO);
		sto.setShoppingCartCount(articlePriceDTOList.size());
		return sto;
	}

	private ShoppingCartDTO getUpdatedArticleCart(List<ArticlePriceDTO> articlePriceDTOList) {
		float subTotal = 0;
		List<ArticlePriceDTO> articlePriceDTOListTemp = new ArrayList<>();
		shoppingCartDTO = new ShoppingCartDTO();
		for (ArticlePriceDTO articlePriceDTO : articlePriceDTOList) {
			articlePriceDTOListTemp.add(articlePriceDTO);
			subTotal = subTotal + articlePriceDTO.getArticlePrice();
		}
		shoppingCartDTO.setArticlePriceDTO(articlePriceDTOListTemp);
		shoppingCartDTO.setSubTotal(subTotal);
		return shoppingCartDTO;
	}

	@Override
	public void deleteArticleFromCart(List<Long> shoppingCartIds) {
		for (Long shoppingCartId : shoppingCartIds) {
			shoppingCartDAO.deleteFromCart(shoppingCartId);
		}
	}

	@Override
	public ShoppingCartDTO addBookToCart(long userId, String sessionId, String artifactPriceId, HttpServletRequest request, SubscriptionPriceDTO subscriptionPriceDTO) {

		ShoppingCartDTO shoppingCart = ScholarStorResourceAccessUtil.getShoppingCartFromSession(request) != null ? ScholarStorResourceAccessUtil.getShoppingCartFromSession(request) : new ShoppingCartDTO();

		List<SubscriptionPriceDTO> shoppingCartDTO = shoppingCartDAO.addBookToCart(userId, sessionId, artifactPriceId, subscriptionPriceDTO);

		shoppingCart.setSubscriptionPriceDTO(shoppingCartDTO);
		float tot = 0.0f;
		for (SubscriptionPriceDTO dto : shoppingCartDTO) {
			tot = tot + dto.getPrice();
		}
		shoppingCart.setSubTotal(tot);

		return shoppingCart;
	}

	@Override
	public ShoppingCartDTO removeFromCart(ShoppingCartDTO shoppingCart, String id, HttpServletRequest request, String sessionId) {
		float subTotal = 0;

		subscriptionPriceDTOList = shoppingCart.getSubscriptionPriceDTO();

		articlePriceDTOList = shoppingCart.getArticlePriceDTO();
		for (SubscriptionPriceDTO subscriptionPriceDTOTemp : subscriptionPriceDTOList) {

			if (id.equals(String.valueOf(subscriptionPriceDTOTemp.getShoppingCartId()))) {
				if (subscriptionPriceDTOTemp.getPrice() != 0) {
					subTotal = shoppingCart.getSubTotal() - subscriptionPriceDTOTemp.getPrice();
					subscriptionPriceDTOList.remove(subscriptionPriceDTOTemp);
					shoppingCartDAO.deleteFromCart(Long.valueOf(id));
					break;
				}
			}
		}
		shoppingCart.setSubTotal(subTotal);
		shoppingCart.setArticlePriceDTO(articlePriceDTOList);
		return shoppingCart;
	}

	@Override
	public ShoppingCartDTO addArtifactToCart(long userId, String sessionId, String artifactPriceId, HttpServletRequest request, SubscriptionPriceDTO subscriptionPriceDTO, String operation) {

		ShoppingCartDTO shoppingCart = ScholarStorResourceAccessUtil.getShoppingCartFromSession(request) != null ? ScholarStorResourceAccessUtil.getShoppingCartFromSession(request) : new ShoppingCartDTO();
			List<SubscriptionPriceDTO> shoppingCartDTO = shoppingCartDTO = shoppingCartDAO.addArtifactToCart(userId, sessionId, artifactPriceId, subscriptionPriceDTO,  operation);
		for (SubscriptionPriceDTO priceDTO : shoppingCartDTO) {
			if (priceDTO.getPriceType() == null || !priceDTO.getPriceType().trim().equals("Period based")) {
				priceDTO.setPriceType("Single Copy");
			} else {
				priceDTO.setPriceType("Annually");
			}
		}

		shoppingCart.setSubscriptionPriceDTO(shoppingCartDTO);
		float tot = 0.0f;
		for (SubscriptionPriceDTO dto : shoppingCartDTO) {
			tot = tot + dto.getPrice();
		}
		shoppingCart.setSubTotal(tot);

		return shoppingCart;
	}

	@Override
	public int checkArtifactAvailabilityToCart(long userId, String sessionId, String artifactPriceId, HttpServletRequest request, SubscriptionPriceDTO subscriptionPriceDTO) {
		int availability = 0;
		try {
			availability = shoppingCartDAO.checkArtifactAvailabilityToCart(userId, sessionId, artifactPriceId, subscriptionPriceDTO);
		} catch (Exception e) {
			log.info("Exception caught in updateCartItems():" + e);
		}
		return availability;

	}
}
