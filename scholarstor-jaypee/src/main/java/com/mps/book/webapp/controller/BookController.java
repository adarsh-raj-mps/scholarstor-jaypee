package com.mps.book.webapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mps.common.model.LabelValue;
import com.mps.common.service.ISubscriptionPriceService;

@RestController
@RequestMapping("/api")
public class BookController {

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;

	@RequestMapping(value = "/fetchBookPrice/{isbn}/{regionId}/{subTypeId}/{bookFormatId}/{priceTypeId}", produces = "application/json")
	public LabelValue fetchBookPrice(@PathVariable("isbn") String isbn, @PathVariable("regionId") long regionId, @PathVariable("subTypeId") long subTypeId, @PathVariable("bookFormatId") long bookFormatId, @PathVariable("priceTypeId") long priceTypeId) {
		LabelValue lbl = subscriptionPriceService.fetchBookPrice(isbn, regionId, subTypeId, bookFormatId, priceTypeId);
		return lbl;
	}

}
