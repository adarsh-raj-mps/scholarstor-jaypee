package com.mps.common.webapp.servlet;

import java.io.*;  
import javax.servlet.*;  
import javax.servlet.http.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PaymentServlet extends HttpServlet {
	private static final long serialVersionUID = -48538059599983883L;
	private static final Logger log = LogManager.getLogger(PaymentServlet.class);
	
	private final String paymentGatewayUrl="https://secure.totalwebsecure.com/paypage/clear.asp";
	
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String customerId = request.getParameter("CustomerId");
		String transactionCurrency = request.getParameter("TransactionCurrency");
		String transactionAmount = request.getParameter("TransactionAmount");
		String notes = request.getParameter("Notes");
		String redirectorSuccess = request.getParameter("RedirectorSuccess");
		String redirectorFailed = request.getParameter("RedirectorFailed");
		log.info("in doGet method of PaymentServlet customerId:"+customerId+" transactionCurrency:"+transactionCurrency+" transactionAmount:"+transactionAmount+" notes:"+notes+" redirectorSuccess:"+redirectorSuccess+" redirectorFailed:"+redirectorFailed);
		response.setStatus(HttpServletResponse.SC_TEMPORARY_REDIRECT);
		response.setHeader("Location", paymentGatewayUrl);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

	
}