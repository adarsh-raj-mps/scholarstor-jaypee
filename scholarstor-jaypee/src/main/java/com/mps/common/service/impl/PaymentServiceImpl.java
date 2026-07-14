package com.mps.common.service.impl;

import org.springframework.stereotype.Service;

import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.service.IPaymentService;
import com.mps.journal.model.SubscriptionOrderDTO;

@Service("paymentService")
public class PaymentServiceImpl implements IPaymentService {

	@Override
	public SubscriptionOrderDTO getSubscriptionOrderDTO(ShoppingCartDTO shoppingCartDTO) {
		SubscriptionOrderDTO orderDTO = new SubscriptionOrderDTO();
		orderDTO.setTotalAmount(shoppingCartDTO.getSubTotal());
		orderDTO.setCurrency(shoppingCartDTO.getArticlePriceDTO().get(0).getCurSymbol());
		orderDTO.setCurrencyId(shoppingCartDTO.getArticlePriceDTO().get(0).getCurrencyId());
		return orderDTO;

	}

}
