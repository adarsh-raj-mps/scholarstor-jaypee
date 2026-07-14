package com.mps.common.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionDetailDTO;
import com.mps.journal.model.SubscriptionPriceDTO;
import com.mps.journal.model.SubscriptionSet;

public class SessionTrackingObject implements Serializable {

	private static final long serialVersionUID = -3411215746713032172L;

	private List<Institute> institutes = new ArrayList<>();
	private User user;
	private List<Subscription> subscriptions = new ArrayList<>();
	private String ipAddr;
	private List<SubscriptionSet> subscriptionSet = new ArrayList<>();
	private SubscriptionDetailDTO subscriptionDetailDTO = new SubscriptionDetailDTO();
	private ShoppingCartDTO shoppingCart;
	private int shoppingCartCount;
	private String sessionId;
	private String httpReffererUrl;
	private List<String> contentBundleList;
	private Map<String, ArticlePriceDTO> articlePriceDTO;
	private int fullTextDownloadCounter;
	private boolean referrelVal= false;

	private Map<String, List<SubscriptionPriceDTO>> subscriptionPriceDTO;

	public List<Institute> getInstitutes() {
		return institutes;
	}

	public void setInstitutes(List<Institute> institutes) {
		this.institutes = institutes;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public List<Subscription> getSubscriptions() {
		return subscriptions;
	}

	public void setSubscriptions(List<Subscription> subscriptions) {
		this.subscriptions = subscriptions;
	}

	public String getIpAddr() {
		return ipAddr;
	}

	public void setIpAddr(String ipAddr) {
		this.ipAddr = ipAddr;
	}

	public List<SubscriptionSet> getSubscriptionSet() {
		return subscriptionSet;
	}

	public void setSubscriptionSet(List<SubscriptionSet> subscriptionSet) {
		this.subscriptionSet = subscriptionSet;
	}

	public SubscriptionDetailDTO getSubscriptionDetailDTO() {
		return subscriptionDetailDTO;
	}

	public void setSubscriptionDetailDTO(SubscriptionDetailDTO subscriptionDetailDTO) {
		this.subscriptionDetailDTO = subscriptionDetailDTO;
	}

	public ShoppingCartDTO getShoppingCart() {
		return shoppingCart;
	}

	public void setShoppingCart(ShoppingCartDTO shoppingCart) {
		this.shoppingCart = shoppingCart;
	}

	public int getShoppingCartCount() {
		return shoppingCartCount;
	}

	public void setShoppingCartCount(int shoppingCartCount) {
		this.shoppingCartCount = shoppingCartCount;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getHttpReffererUrl() {
		return httpReffererUrl;
	}

	public void setHttpReffererUrl(String httpReffererUrl) {
		this.httpReffererUrl = httpReffererUrl;
	}

	public List<String> getContentBundleList() {
		return contentBundleList;
	}

	public void setContentBundleList(List<String> contentBundleList) {
		this.contentBundleList = contentBundleList;
	}

	public Map<String, ArticlePriceDTO> getArticlePriceDTO() {
		return articlePriceDTO;
	}

	public void setArticlePriceDTO(Map<String, ArticlePriceDTO> articlePriceDTO) {
		this.articlePriceDTO = articlePriceDTO;
	}

	public int getFullTextDownloadCounter() {
		return fullTextDownloadCounter;
	}

	public void setFullTextDownloadCounter(int fullTextDownloadCounter) {
		this.fullTextDownloadCounter = fullTextDownloadCounter;
	}

	public Map<String, List<SubscriptionPriceDTO>> getSubscriptionPriceDTO() {
		return subscriptionPriceDTO;
	}

	public void setSubscriptionPriceDTO(Map<String, List<SubscriptionPriceDTO>> subscriptionPriceDTO) {
		this.subscriptionPriceDTO = subscriptionPriceDTO;
	}

	@Override
	public String toString() {
		return "SessionTrackingObject [institutes=" + institutes + ", user=" + user + ", subscriptions=" + subscriptions + ", ipAddr=" + ipAddr + ", subscriptionSet=" + subscriptionSet + ", subscriptionDetailDTO=" + subscriptionDetailDTO + ", shoppingCart=" + shoppingCart + ", shoppingCartCount="
				+ shoppingCartCount + ", sessionId=" + sessionId + ", httpReffererUrl=" + httpReffererUrl + ", contentBundleList=" + contentBundleList + ", articlePriceDTO=" + articlePriceDTO + ", fullTextDownloadCounter=" + fullTextDownloadCounter + ", subscriptionPriceDTO=" + subscriptionPriceDTO
				+ "]";
	}

	public boolean isReferrelVal() {
		return referrelVal;
	}

	public void setReferrelVal(boolean referrelVal) {
		this.referrelVal = referrelVal;
	}
	

}
