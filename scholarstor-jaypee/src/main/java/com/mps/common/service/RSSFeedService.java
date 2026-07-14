package com.mps.common.service;

import java.util.List;

import com.mps.journal.model.Journal;

public interface RSSFeedService {

	public String getRSSFeed(String journalId);

	public List<Journal> getJournalDetailsForFeed();

}
