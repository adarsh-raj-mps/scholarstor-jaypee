package com.mps.common.service;

import com.mps.common.model.PaymentGatewayDTO;

public interface IPaymentGatewayService {

	String getPaymentStatus(PaymentGatewayDTO paymentGatewayDTO);

}
