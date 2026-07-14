package com.mps.common.service;

import java.util.List;
import java.util.Map;

import com.mps.book.model.BookFormat;
import com.mps.book.model.BookResourceBean;
import com.mps.common.model.LabelValue;
import com.mps.common.model.PriceType;
import com.mps.common.model.ResourceBean;
import com.mps.journal.model.SubscriptionPriceDTO;

public interface ISubscriptionPriceService {

	List<SubscriptionPriceDTO> getArticlePriceDetails(ResourceBean resourceBean);

	Map<String, String> getJournalPriceDetails(ResourceBean resourceBean);

	List<SubscriptionPriceDTO> getBookPriceDetails(BookResourceBean bookResourceBean);

	List<PriceType> getPriceType();

	List<BookFormat> getBookFormat();

	LabelValue fetchBookPrice(String isbn, long regionId, long subTypeId, long bookFormatId, long priceTypeId);

	Map<String, String> getIssuePriceDetails(ResourceBean resourceBeanData);

	LabelValue fetchJournalPrice(String jCode, long regionId, long subTypeId, long formatId, String years);

	LabelValue fetchIssuePrice(Long journalId, long regionId, long subTypeId, long formatId, String years);

}
