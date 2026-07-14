package com.mps.common.service.webservice;

import com.mps.common.model.PaymentGatewayDTO;

public interface PaymentGatewayService {

	String getPaymentStatus(PaymentGatewayDTO paymentGatewayDTO);
}
