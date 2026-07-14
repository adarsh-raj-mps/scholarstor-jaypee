package com.mps.journal.webapp.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.PaymentDetailsDTO;
import com.mps.common.model.PaymentGatewayDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.service.ContentBrowseService;
import com.mps.common.service.IPaymentService;
import com.mps.common.service.IShoppingCartService;
import com.mps.common.service.ISubscriptionService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Article;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.SubscriptionOrderDTO;
import com.mps.journal.service.JournalService;

public class PaymentGatewayAction extends BaseAction {

	private static final long serialVersionUID = 17363636363636L;
	private static final Logger log = LogManager.getLogger(PaymentGatewayAction.class);

	@Autowired
	private ContentBrowseService contentBrowseService;

	@Resource
	private JournalService journalService;

	@Autowired
	private IPaymentService paymentService;

	@Autowired
	private ISubscriptionService subscriptionService;

	@Autowired
	private IShoppingCartService shoppingCartService;

	private SessionTrackingObject sto;

	private List<ArticlePriceDTO> articlePriceDTOList;

	@Value("${payment.gateway.url}")
	private String paymentGatewayUrl;

	@Value("${payment.gateway.status.url}")
	private String paymentGatewayStatusUrl;

	@Value("${payment.gateway.customerId}")
	private String paymentGatewayCustomerId;

	@Value("${payment.gateway.currencyId}")
	private String paymentGatewayCurrencyId;

	private String paymentSuccessUrl;
	private String redirectPaymentGatewayUrl;
	private static String journalCode;

	public static String getJournalCode() {
		return journalCode;
	}

	public static void setJournalCode(String journalCode) {
		PaymentGatewayAction.journalCode = journalCode;
	}

	public String getPaymentSuccessUrl() {
		return paymentSuccessUrl;
	}

	public void setPaymentSuccessUrl(String paymentSuccessUrl) {
		this.paymentSuccessUrl = paymentSuccessUrl;
	}

	public String getRedirectPaymentGatewayUrl() {
		return redirectPaymentGatewayUrl;
	}

	public void setRedirectPaymentGatewayUrl(String redirectPaymentGatewayUrl) {
		this.redirectPaymentGatewayUrl = redirectPaymentGatewayUrl;
	}

	@Action(value = "redirectToPaymentGateway", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/subscription/billingDetails.ftl") })
	public String redirectToPaymentGateway() {

		HttpServletRequest request = getRequest();
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(getRequest());

		if (request.getParameter("address") != null) {
			PaymentDetailsDTO paymentDetailsDTO = new PaymentDetailsDTO();
			paymentDetailsDTO.setAddress(request.getParameter("address"));
			paymentDetailsDTO.setCity(request.getParameter("city"));
			paymentDetailsDTO.setPostcode(request.getParameter("postcode"));
			paymentDetailsDTO.setCountry(request.getParameter("country"));
			paymentDetailsDTO.setPhone(request.getParameter("phone"));
			sto.getUser().setPaymentDetailsDTO(paymentDetailsDTO);
			request.setAttribute("paymentDetails", paymentDetailsDTO);
		} else {
			request.setAttribute("paymentDetails", sto.getUser().getPaymentDetailsDTO());
			request.setAttribute("paymentFailMsg", Constants.TRANSACTION_FAILED_TRY_AGAIN);
		}

		ScholarStorResourceAccessUtil.setSessionTrackingObject(getRequest(), sto);

		SubscriptionOrderDTO subscriptionOrderDTO;
		subscriptionOrderDTO = paymentService.getSubscriptionOrderDTO(ScholarStorResourceAccessUtil.getShoppingCartFromSession(getRequest()));
		sto.getUser().setSubscriptionOrderDTO(subscriptionOrderDTO);

		String customerOrderNumber = subscriptionService.saveCustomerOrder(sto.getUser());
		subscriptionOrderDTO.setOrderNumber(customerOrderNumber);
		sto.getUser().setSubscriptionOrderDTO(subscriptionOrderDTO);

		PaymentGatewayDTO paymentGatewayDTO = new PaymentGatewayDTO();
		paymentGatewayDTO.setUrl(paymentGatewayUrl);
		paymentGatewayDTO.setCustomerId(paymentGatewayCustomerId);
		paymentGatewayDTO.setTransactionCurrency(paymentGatewayCurrencyId);
		paymentGatewayDTO.setTransactionAmount(String.valueOf(sto.getShoppingCart().getSubTotal()));
		paymentGatewayDTO.setNotes(customerOrderNumber);
		paymentGatewayDTO.setRedirectorSuccess(getHomePageUrl() + "/paymentResult/" + customerOrderNumber);
		paymentGatewayDTO.setRedirectorFailed(getHomePageUrl() + "/paymentResult/" + customerOrderNumber);
		request.setAttribute("paymentGatewayDTO", paymentGatewayDTO);
		request.setAttribute("totalAmount", sto.getShoppingCart().getSubTotal());
		request.setAttribute("customerOrderNumber", customerOrderNumber);
		String jCode = request.getParameter("jrCode");
		//Journal Details
		if (!StringUtils.isEmpty(jCode)) {

			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			setJournalCode(jCode);
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
			}
			request.setAttribute("journal", journalDetails);
			Long journalId = journalDetails.getJournalId();

			// Journal Menu
			List<MenuDetail> menuList = iBrowseService.getMenuList(journalId);
			Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
			Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
			request.setAttribute("parentMenuMap", parentMenuMap);
			request.setAttribute("menuListMap", menuListMap);
			request.setAttribute("jCode", jCode);

		}
		request.setAttribute("showSearchBar", "Y");
		return SUCCESS;
	}

	@Action(value = "cardDetails", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/subscription/billingDetails.ftl") })
	public String cardDetails() {
		HttpServletRequest request = getRequest();
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(getRequest());
		PaymentDetailsDTO paymentDetailsDTO = sto.getUser().getPaymentDetailsDTO();
		paymentDetailsDTO.setNameOnCard(request.getParameter("nameOnCard"));
		paymentDetailsDTO.setCardNumber(request.getParameter("cardNumber"));
		paymentDetailsDTO.setExpirationMonth(Integer.valueOf(request.getParameter("expirationMonth")));
		paymentDetailsDTO.setExpirationYear(Integer.valueOf(request.getParameter("expirationYear")));
		paymentDetailsDTO.setCvvNumber(Integer.valueOf(request.getParameter("cvvNumber")));
		sto.getUser().setPaymentDetailsDTO(paymentDetailsDTO);
		request.setAttribute("paymentDetails", paymentDetailsDTO);

		String customerOrderNumber = subscriptionService.saveCustomerOrder(sto.getUser());
		PaymentGatewayDTO paymentGatewayDTO = new PaymentGatewayDTO();
		paymentGatewayDTO.setUrl(paymentGatewayUrl);
		paymentGatewayDTO.setCustomerId(paymentGatewayCustomerId);
		paymentGatewayDTO.setTransactionCurrency(paymentGatewayCurrencyId);
		paymentGatewayDTO.setTransactionAmount(String.valueOf(sto.getShoppingCart().getSubTotal()));
		paymentGatewayDTO.setNotes(customerOrderNumber);
		paymentGatewayDTO.setRedirectorSuccess(getHomePageUrl() + "/paymentResult/" + customerOrderNumber);
		paymentGatewayDTO.setRedirectorFailed(getHomePageUrl() + "/paymentResult/" + customerOrderNumber);
		request.setAttribute("paymentGatewayDTO", paymentGatewayDTO);
		request.setAttribute("totalAmount", sto.getShoppingCart().getSubTotal());
		request.setAttribute("customerOrderNumber", customerOrderNumber);
		request.setAttribute("migratedId", sto.getUser().getMigratedId());

		return SUCCESS;
	}

	@Action(value = "validatePayment", results = { @Result(name = SUCCESS, type = "redirect", location = "${paymentSuccessUrl}") })
	//	@Action(value = "validatePayment", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/subscription/paymentConfirmation.ftl") })
	public String validatePayment() {
		HttpServletRequest request = getRequest();
		setPaymentSuccessUrl(getHomePageUrl());//this is default home page url
		String customerOrderNo = request.getParameter("customerOrderNo");
		log.info("Customer Order No : " + customerOrderNo);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		if (sto == null) {
			log.info("********************session is expired in validatePayment for order " + customerOrderNo + " *********");
			return SUCCESS;
		}

		ShoppingCartDTO shoppingCartDTO = ScholarStorResourceAccessUtil.getShoppingCartFromSession(request);
		//		journalSubsciptionDTOList = shoppingCartDTO.getJournalSubsciptionDTO();
		articlePriceDTOList = shoppingCartDTO.getArticlePriceDTO();
		PaymentGatewayDTO paymentGatewayDTO = new PaymentGatewayDTO();
		paymentGatewayDTO.setUrl(paymentGatewayStatusUrl);
		paymentGatewayDTO.setCustomerId(paymentGatewayCustomerId);
		paymentGatewayDTO.setNotes(customerOrderNo);
		String response = request.getParameter("response");/*iPaymentGatewayServiceImpl.getPaymentStatus(paymentGatewayDTO);*/
		log.info("in validatePayment() method customerOrderNo:" + customerOrderNo + " response:::" + response);

		if (response != null && response.contains(Constants.PAYMENT_STATUS_SUCCESS)) {
			//STEP 1:Save order and subscription  
			String transactionId = response.split("~~~")[1];
			int savedCount = subscriptionService.saveOrderAndSubscriptions(sto, customerOrderNo, transactionId);
			log.info("in validatePayment savedCount:" + savedCount);
			if (savedCount > 0) {
				//STEP 2:Now set transaction status to SUCCESS in customer_order table
				subscriptionService.updateTransactionStatus(sto, customerOrderNo, Constants.TRANSACTION_SUCCESS);

				//STEP 3:Now delete the items from shopping cart	 
				//shoppingCartService.setUpdatedCart(journalSubsciptionDTOList, request);
				//request.setAttribute("JournalSubsciptionDTO", journalSubsciptionDTOList);

				shoppingCartService.setArticleUpdatedCart(articlePriceDTOList, request);
				/*List<SubscriptionDTO> newList = new ArrayList<>();
				sto.getShoppingCart().setJournalSubsciptionDTO(newList);*/
				List<ArticlePriceDTO> newList = new ArrayList<>();
				sto.getShoppingCart().setArticlePriceDTO(newList);
				sto.getShoppingCart().setSubTotal(0);
				sto.setShoppingCartCount(0);
				/*if (journalSubsciptionDTOList.get(0).getArticlePriceId() != 0) {
					sto.getResourceBean().setStrategyType(Constants.ARTICLE_STRATEGY_TYPE_SUBSCRIBED);
				}*/

				// List Article
				List<Article> purchasedArticleList = contentBrowseService.getPurchasedArticleData(customerOrderNo);

				// Email Notification
				String templateName = "receipt.ftl";
				Map<String, Object> model = new HashMap<>();
				model.put("article", purchasedArticleList);
				model.put("username", sto.getUser().getFirstName());
				String subject = "Article(s) purchase on ScholarStor : " + customerOrderNo;

				Properties properties = getMailProperties();
				getMailEngine().sendEmail(properties, getAppFromEmail(), getAppFromEmail(), subject, templateName, model);

				//STEP 4:Now set success URL for redirection

				if (CollectionUtils.isNotEmpty(articlePriceDTOList) && articlePriceDTOList.get(0).getArticleId() != null) {
					setPaymentSuccessUrl(getHomePageUrl() + contentBrowseService.getArticleSuccessUrl(articlePriceDTOList.get(0).getArticleId()) + "/full");
				} else {
					setPaymentSuccessUrl(getHomePageUrl() + "/" + articlePriceDTOList.get(0).getJournalCode());
				}

			} else {
				log.info("****Transaction for order " + customerOrderNo + " failed ...**** ");
				subscriptionService.updateTransactionStatus(sto, customerOrderNo, Constants.TRANSACTION_FAILED);
				//Set Back page url in case of payment fail 
				setPaymentSuccessUrl(getHomePageUrl() + "/" + "redirectToPaymentGateway" + "/" + getJournalCode());
				log.info("Payment failed by savedCount::" + savedCount);
				return SUCCESS;
			}
		} else {
			log.info("******Transaction for order " + customerOrderNo + " failed as order could not be verified on payment gateway");
			subscriptionService.updateTransactionStatus(sto, customerOrderNo, Constants.TRANSACTION_FAILED);
			//Set Back page url in case of payment fail
			setPaymentSuccessUrl(getHomePageUrl() + "/" + "redirectToPaymentGateway" + "/" + getJournalCode());
			log.info("Payment failed by response::" + response);
			return SUCCESS;
		}
		log.info("finally paymentSuccessUrl::" + paymentSuccessUrl);
		return SUCCESS;
	}

}
