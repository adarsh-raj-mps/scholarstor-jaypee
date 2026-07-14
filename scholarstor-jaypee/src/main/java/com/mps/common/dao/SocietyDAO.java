package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.Society;

public interface SocietyDAO {

	List<Society> getSocietyDetailByJournalId(Long journalId);

}
