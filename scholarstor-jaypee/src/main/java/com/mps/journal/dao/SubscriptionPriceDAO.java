package com.mps.journal.dao;

import java.util.List;

import com.mps.book.model.BookFormat;
import com.mps.common.model.LabelValue;
import com.mps.common.model.PriceType;
import com.mps.journal.model.SubscriptionPriceDTO;

public interface SubscriptionPriceDAO {

	List<SubscriptionPriceDTO> getArticlePriceByTypes(String infoType, Long id, long regionId);

	List<SubscriptionPriceDTO> getJournalPriceByType(long journalId);

	List<SubscriptionPriceDTO> getBookPrice(long bookId, long regionId);

	List<PriceType> getPriceType();

	List<BookFormat> getBookFormat();

	LabelValue fetchBookPrice(String isbn, long regionId, long bookFormatId, long priceTypeId, long subTypeId);

	List<SubscriptionPriceDTO> getIssuePriceByType(long journalId);

	SubscriptionPriceDTO fetchJournalPrice(String jCode, long regionId, long subTypeId, long formatId, String years);

	LabelValue fetchIssuePrice(Long journalId, long regionId, long subTypeId, long formatId, String years);

}
