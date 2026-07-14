package com.mps.common.service;

import com.mps.common.model.ShoppingCartDTO;
import com.mps.journal.model.SubscriptionOrderDTO;

public interface IPaymentService {
	SubscriptionOrderDTO getSubscriptionOrderDTO(ShoppingCartDTO shoppingCartFromSession);
}
