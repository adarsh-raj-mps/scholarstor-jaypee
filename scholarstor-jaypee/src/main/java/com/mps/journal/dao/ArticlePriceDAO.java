package com.mps.journal.dao;

import com.mps.common.dao.GenericDao;
import com.mps.journal.model.ArticlePriceDTO;

public interface ArticlePriceDAO extends GenericDao<ArticlePriceDTO, Long> {

	ArticlePriceDTO getArticlePriceByPubId(long articlePubId, long regionId);

	ArticlePriceDTO getArticlePriceBySubjectId(long journalId, long regionId);

	ArticlePriceDTO getArticlePriceByJournalId(long journalId, long regionId);

	ArticlePriceDTO getArticlePriceByArticleId(long articleId, long regionId);

	ArticlePriceDTO getJournalPriceByJournalId(long journalId, long regionId);

	ArticlePriceDTO getJournalPriceByPubId(long publisherId, long regionId);

}
