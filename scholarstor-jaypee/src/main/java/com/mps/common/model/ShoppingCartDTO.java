package com.mps.common.model;

import java.io.Serializable;
import java.util.List;

import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionPriceDTO;

public class ShoppingCartDTO implements Serializable {
	private static final long serialVersionUID = 1L;
	private List<ArticlePriceDTO> articlePriceDTO;
	private List<SubscriptionDTO> journalSubsciptionDTO;
	private float subTotal;
	private List<SubscriptionPriceDTO> subscriptionPriceDTO;

	public List<SubscriptionDTO> getJournalSubsciptionDTO() {
		return journalSubsciptionDTO;
	}

	public void setJournalSubsciptionDTO(List<SubscriptionDTO> journalSubsciptionDTO) {
		this.journalSubsciptionDTO = journalSubsciptionDTO;
	}

	public float getSubTotal() {
		return subTotal;
	}

	public void setSubTotal(float subTotal) {
		this.subTotal = subTotal;
	}

	public List<ArticlePriceDTO> getArticlePriceDTO() {
		return articlePriceDTO;
	}

	public void setArticlePriceDTO(List<ArticlePriceDTO> articlePriceDTO) {
		this.articlePriceDTO = articlePriceDTO;
	}

	public List<SubscriptionPriceDTO> getSubscriptionPriceDTO() {
		return subscriptionPriceDTO;
	}

	public void setSubscriptionPriceDTO(List<SubscriptionPriceDTO> subscriptionPriceDTO) {
		this.subscriptionPriceDTO = subscriptionPriceDTO;
	}
}
