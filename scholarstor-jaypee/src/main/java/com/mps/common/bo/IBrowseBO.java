package com.mps.common.bo;

import java.util.List;
import java.util.Map;

import com.mps.journal.model.Journal;

public interface IBrowseBO {
	Map<Character, List<String>> getPublications(List<String> journals);

	Map<String, Journal> getJournalDetails(List<Journal> journalList);

	Map<String, Journal> getJournalDetailsSub(List<Journal> journalList);
}
