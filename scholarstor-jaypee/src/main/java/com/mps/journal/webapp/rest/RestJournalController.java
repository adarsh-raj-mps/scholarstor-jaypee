package com.mps.journal.webapp.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@RestController
public class RestJournalController {

	@Autowired
	private JournalService journalService;

	@RequestMapping("/api/journal")
	@ResponseBody
	public Journal journalDeatils(@RequestParam(value = "jCode") String jCode) {
		Journal journal = journalService.getJournalDetailByCode(jCode);
		return journal;
	}
}
