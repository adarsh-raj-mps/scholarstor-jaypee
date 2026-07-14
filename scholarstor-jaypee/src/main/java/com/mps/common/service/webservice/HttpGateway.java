package com.mps.common.service.webservice;

import com.mps.common.exceptions.HttpCommunicationException;
import com.mps.common.service.webservice.impl.HttpGatewayRequestInfo;

public interface HttpGateway {
	String callGETService(HttpGatewayRequestInfo requestInfo) throws HttpCommunicationException;

	String callPOSTService(HttpGatewayRequestInfo requestInfo) throws HttpCommunicationException;

	String callJsonPOSTService(HttpGatewayRequestInfo requestInfo) throws HttpCommunicationException;

	String callJsonPUTService(HttpGatewayRequestInfo requestInfo) throws HttpCommunicationException;
}
