package com.mps.common.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.model.PaymentGatewayDTO;
import com.mps.common.service.IPaymentGatewayService;
import com.mps.common.service.webservice.PaymentGatewayService;

@Service("iPaymentGatewayServiceImpl")
public class IPaymentGatewayServiceImpl implements IPaymentGatewayService {

	@Autowired
	private PaymentGatewayService paymentGatewayServiceImpl;

	@Override
	public String getPaymentStatus(PaymentGatewayDTO paymentGatewayDTO) {
		return paymentGatewayServiceImpl.getPaymentStatus(paymentGatewayDTO);
	}

}
