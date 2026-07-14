package com.mps.common.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentGatewayResult implements Serializable {

	private static final long serialVersionUID = -111234283003937316L;

}
