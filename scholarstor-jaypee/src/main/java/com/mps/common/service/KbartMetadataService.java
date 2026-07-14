package com.mps.common.service;

import java.util.List;

import com.mps.journal.model.Journal;

public interface KbartMetadataService {

	public String getKbartMetadata(String journalId);

	public List<Journal> getJournalDetailsForKbart();

}
