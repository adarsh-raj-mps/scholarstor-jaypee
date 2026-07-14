package com.mps.journal.webapp.rest;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.mps.common.model.LabelValue;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@RestController
@RequestMapping("/api")
public class JournalListController {

	@Autowired
	private JournalService journalService;

	@RequestMapping(value = "/journalList", method = RequestMethod.GET, headers = "Accept=application/json")
	public ResponseEntity<List<Journal>> getAllJournals() {
		List<Journal> journals = journalService.getAllJournal();
		if (journals.isEmpty()) {
			return new ResponseEntity<List<Journal>>(HttpStatus.NO_CONTENT);
		}
		return new ResponseEntity<List<Journal>>(journals, HttpStatus.OK);
	}

	@RequestMapping(value = "/fetchJournalSubscriptionPrice/{jCode}/{regionId}/{subTypeId}/{formatTypeId}/{priceTypeId}", produces = "application/json")
	public LabelValue fetchBookPrice(@PathVariable("jCode") String jCode, @PathVariable("regionId") long regionId, @PathVariable("subTypeId") long subTypeId, @PathVariable("formatTypeId") long formatTypeId, @PathVariable("priceTypeId") long priceTypeId) {
		return null;
	}

}
