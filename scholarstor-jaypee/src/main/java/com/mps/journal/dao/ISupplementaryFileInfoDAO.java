package com.mps.journal.dao;

import java.util.List;

import com.mps.common.dao.GenericDao;
import com.mps.journal.model.SupplementaryFileInformation;

public interface ISupplementaryFileInfoDAO extends GenericDao<SupplementaryFileInformation, Long> {

	List<SupplementaryFileInformation> getJournalSuppFileInformation(Long jid);

	List<SupplementaryFileInformation> getArticleSuppFileInformation(Long articleId);

}
