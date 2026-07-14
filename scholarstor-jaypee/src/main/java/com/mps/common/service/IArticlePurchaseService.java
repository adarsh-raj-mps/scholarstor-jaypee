package com.mps.common.service;

import com.mps.common.model.ResourceBean;
import com.mps.journal.model.ArticlePriceDTO;

public interface IArticlePurchaseService {

	int getArticlePurchaseDetail(String articleDoi, Long userId);

	ArticlePriceDTO getArticlePriceDetail(ResourceBean resourceBean);

	ArticlePriceDTO getJournalPriceDetail(ResourceBean resourceBeanData);

	int getJournalPurchaseDetail(String journalCode, Long userId);

	// New Addition

	/*SubscriptionPriceDTO getArticlePriceDetails(ResourceBean resourceBean);
	
	SubscriptionPriceDTO getJournalPriceDetails(ResourceBean resourceBean);
	
	SubscriptionPriceDTO getBookPriceDetails(BookResourceBean bookResourceBean);*/

}
