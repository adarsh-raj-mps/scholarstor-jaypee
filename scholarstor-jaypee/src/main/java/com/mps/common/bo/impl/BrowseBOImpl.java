package com.mps.common.bo.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mps.common.bo.IBrowseBO;
import com.mps.journal.model.Journal;

public class BrowseBOImpl implements IBrowseBO {
	private static final int CHARACTERASCIISTART = 65;
	private static final int CHARACTERASCIIEND = 90;

	@Override
	public Map<Character, List<String>> getPublications(List<String> journals) {

		Collections.sort(journals);
		Map<Character, List<String>> map = new LinkedHashMap<>();
		for (int i = CHARACTERASCIISTART; i <= CHARACTERASCIIEND; i++) {
			char c = (char) i;
			map.put(c, new ArrayList<String>());
		}
		for (String journal : journals) {
			char firstCharacter = journal.toUpperCase().charAt(0);
			map.get(firstCharacter).add(journal);

		}
		for (int i = CHARACTERASCIISTART; i <= CHARACTERASCIIEND; i++) {
			char c = (char) i;
			ArrayList<String> jrnList = (ArrayList<String>) map.get(c);
			if (jrnList.isEmpty()) {
				map.remove(c);
			}
		}
		return map;
	}

	@Override
	public Map<String, Journal> getJournalDetails(List<Journal> jrnnameid) {
		Map<String, Journal> nameidMap = new LinkedHashMap<>();
		String key;
		Journal value;
		for (int i = 0; i < jrnnameid.size(); i++) {
			key = jrnnameid.get(i).getJournalTitle();
			value = jrnnameid.get(i);
			nameidMap.put(key, value);
		}
		return nameidMap;

	}

	@Override
	public Map<String, Journal> getJournalDetailsSub(List<Journal> journalList) {
		Map<String, Journal> nameidMap = new LinkedHashMap<>();
		String key;
		Journal value;
		for (int i = 0; i < journalList.size(); i++) {
			key = journalList.get(i).getJournalTitle();
			value = journalList.get(i);
			nameidMap.put(key, value);
		}
		return nameidMap;

	}
}
