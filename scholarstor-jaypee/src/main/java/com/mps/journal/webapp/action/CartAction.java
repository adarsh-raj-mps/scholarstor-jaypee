package com.mps.journal.webapp.action;

import static com.mps.common.Constants.CART;

import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Random;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.mps.common.Constants;
import com.mps.common.enums.CustomerType;
import com.mps.common.dao.IShoppingCartDAO;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.Advertisement;
import com.mps.common.model.MenuDetail;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.ShoppingCartDTO;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.IShoppingCartService;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.ArticlePriceDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.PlaceOrder;
import com.mps.journal.model.SubscriptionPriceDTO;
import com.mps.journal.service.JournalService;

public class CartAction extends BaseAction {
	private static final long serialVersionUID = 8093636391550117040L;

	private static final Logger log = LogManager.getLogger(CartAction.class);

	@Resource
	private JournalService journalService;

	@Autowired
	private IShoppingCartService shoppingCartService;

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;
	
	@Autowired
	private IShoppingCartDAO iShoppingCartDAO;
	
	@Value("${default.cc.email}")
	private String appSubscriptionEmail;

	private ShoppingCartDTO shoppingCartDTO;
	private SessionTrackingObject sto;
	private static final String CARTFTL = "ftl/subscription/cart.ftl";
	private String showCart = "showCart";
	private int count;
	private String ajaxResponse;
	
	private String redirectionUrl;

	public String getShowCart() {
		return showCart;
	}

	public void setShowCart(String showCart) {
		this.showCart = showCart;
	}

	public String getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(String ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	@Autowired
	private IBrowseService iBrowseService;

	@Action(value = "addToCart", results = { @Result(name = SUCCESS, type = "redirectAction", location = "${showCart}"), @Result(name = ERROR, type = FREEMARKER, location = "ftl/subscription/subscription.ftl"), @Result(name = "${showCart}", type = "redirectAction", location = "${showCart}") })
	public String addToCart() {

		log.debug("In CartAction - addToCart:");
		HttpServletRequest request = getRequest();
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		ArticlePriceDTO articlePriceDTO = null;
		String type = request.getParameter("type");

		String article = request.getParameter("article");
		if (sto.getArticlePriceDTO() != null)
			articlePriceDTO = sto.getArticlePriceDTO().get(article);

		try {
			Long userId = sto.getUser() != null ? sto.getUser().getUserId() : 0L;

			if (articlePriceDTO != null)
				shoppingCartDTO = shoppingCartService.addArticleToCart(articlePriceDTO, ScholarStorResourceAccessUtil.getShoppingCartFromSession(request), request, sto.getSessionId(), userId);

		} catch (Exception e) {
			addActionError("Journal Already in Cart");
			return ERROR;
		}

		//Get Journal Code
		String journalCode = Constants.INFO_TYPE_JOURNAL.equals(type) ? article : journalService.getJournalCodeByArtDOI(article);
		if (StringUtils.isNotBlank(journalCode)) {
			setShowCart(getShowCart() + "/" + journalCode);
			request.setAttribute("jCode", journalCode);
		}

		count = sto.getShoppingCartCount();

		if (articlePriceDTO != null && count != shoppingCartDTO.getArticlePriceDTO().size()) {
			count = shoppingCartService.getCartCount(count, true);
		}

		updateSTO();

		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		return SUCCESS;
	}

	private void updateSTO() {
		sto.setShoppingCart(shoppingCartDTO);
		sto.setShoppingCartCount(count);
		ScholarStorResourceAccessUtil.setSessionTrackingObject(getRequest(), sto);
	}

	@Action(value = "deleteFromCart", results = { @Result(name = SUCCESS, type = "redirectAction", location = "${showCart}"), @Result(name = ERROR, type = FREEMARKER, location = CARTFTL) })
	public String deleteFromCart() {
		String id = getRequest().getParameter("shoppingCartId");
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(getRequest());
		shoppingCartDTO = shoppingCartService.deleteFromCart(ScholarStorResourceAccessUtil.getShoppingCartFromSession(getRequest()), id, getRequest(), sto.getSessionId());
		String journalCode = getRequest().getParameter("jrCode");
		if (StringUtils.isNotEmpty(journalCode)) {
			setShowCart(getShowCart() + "/" + journalCode);
			getRequest().setAttribute("jCode", journalCode);
		} else {
			setShowCart(getShowCart());
		}
		if (sto.getShoppingCartCount() > 0) {
			count = shoppingCartService.getCartCount(sto.getShoppingCartCount(), false);
		}
		updateSTO();

		return SUCCESS;
	}

	@Action(value = "showCart", results = { @Result(name = SUCCESS, type = FREEMARKER, location = "ftl/subscription/showCart.ftl") })
	public String showCart() {
		HttpServletRequest request = getRequest();
		retrieveJournalDetails(request);

		String jCode = request.getParameter("jrCode");
		request.setAttribute("jCode", jCode);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);

		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setJournalId(journalDetails.getJournalId());
		resourceBean.setJournalCode(jCode);
		resourceBean.setJournalTitle(journalDetails.getJournalTitle());

		Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
		request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

		Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService.getJournalPriceDetails(resourceBean);
		request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);
		fetchCommonDetails(request, journalDetails);

		//		ShoppingCartDTO shoppingCart = sto.getShoppingCart();

		/*if (shoppingCart != null) {
			List<ArticlePriceDTO> articlePriceDTOList = shoppingCart.getArticlePriceDTO();
		
			float subTotal = 0;
			int cartItems = 0;
			if (articlePriceDTOList != null && !articlePriceDTOList.isEmpty()) {
				for (ArticlePriceDTO articlePriceDTO : articlePriceDTOList) {
					float updatedPrice = shoppingCartService.getUpdateArticlePrice(articlePriceDTO);
					if (Math.round(updatedPrice) != 0) {
						articlePriceDTO.setArticlePrice(updatedPrice);
					}
					subTotal = subTotal + articlePriceDTO.getArticlePrice();
					cartItems++;
				}
				ShoppingCartDTO shoppingCartItemDTO = new ShoppingCartDTO();
				shoppingCartItemDTO.setArticlePriceDTO(articlePriceDTOList);
				shoppingCartItemDTO.setSubTotal(subTotal);
				sto.setShoppingCart(shoppingCartItemDTO);
				sto.setShoppingCartCount(cartItems);
			}
		}*/

		return SUCCESS;
	}

	@Action(value = "proceedToCheckout", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/subscription/checkout.ftl") })
	public String secureCheckOut() {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		shoppingCartDTO = ScholarStorResourceAccessUtil.getShoppingCartFromSession(getRequest());
		getRequest().setAttribute(CART, shoppingCartDTO);
		getRequest().setAttribute("USER", ScholarStorUtilities.getUser(getRequest()));
		session.removeAttribute("subscriptionDetailDTO");

		retrieveJournalDetails(request);
		return SUCCESS;

	}

	private void retrieveJournalDetails(HttpServletRequest request) {
		/*List<Journal> allJournalNames = iBrowseService.getAllJournal();
		request.setAttribute("allJournalName", allJournalNames);
		
		savePropertiesInSession(request);
		publisherSocialLinks(getPublisherCode());
		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);*/

		log.debug("CartAction.retrieveJournalDetails request.getParameter : jrCode :" + request.getAttribute("jCode"));
		log.debug("CartAction.retrieveJournalDetails request.getParameter : jrcode :" + request.getParameter("jrcode"));
		log.debug("CartAction.retrieveJournalDetails request.getParameter : jrcode :" + request.getParameter("jrCode"));
		if (StringUtils.isNotEmpty(request.getParameter("jrCode"))) {
			//Journal Details
			Journal journalDetails = journalService.getJournalDetailByCode(request.getParameter("jrCode"));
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

			Advertisement advertisementData = journalService.getAdvertisement(journalId);
			request.setAttribute("advertisementData", advertisementData);
			String journalCode = request.getParameter("jrCode");
			if (StringUtils.isNotEmpty(journalCode)) {

				request.setAttribute("jCode", journalCode);
			}
		} else {
			// Other Menu
			List<MenuDetail> menuList = iBrowseService.getMenuList(0L);
			Map<Integer, MenuDetail> parentMenuMap = iBrowseService.getParentMenuMap(menuList);
			Map<Integer, Set<MenuDetail>> menuListMap = iBrowseService.getChildMenuMap(menuList);
			request.setAttribute("parentMenuMap", parentMenuMap);
			request.setAttribute("menuListMap", menuListMap);

			Advertisement advertisementData = journalService.getAdvertisement(0L);
			request.setAttribute("advertisementData", advertisementData);
		}

	}

	// New Code For Cart

	@Action(value = "addBookToCart", results = { @Result(name = SUCCESS, type = "redirectAction", location = "${showCart}") })
	public String addBookToCart() {
		HttpServletRequest request = getRequest();

		String artifactPriceId = request.getParameter("artifactPriceId");
		String artifactType = request.getParameter("artifactType");
		String isbn = request.getParameter("formIsbn");
		String regionId = request.getParameter("formRgionId");
		String subTypeId = request.getParameter("formSubType");
		String bookFormatId = request.getParameter("formBookFormatId");
		String priceTypeId = request.getParameter("formPriceTypeId");

		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setArtifactType(artifactType);
		subscriptionPriceDTO.setArtifactCode(isbn);
		subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
		subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
		subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(bookFormatId));
		subscriptionPriceDTO.setPriceTypeId(Integer.valueOf(priceTypeId));
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		shoppingCartDTO = shoppingCartService.addBookToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO);

		count = sto.getShoppingCartCount();

		if (subscriptionPriceDTO != null && count != shoppingCartDTO.getSubscriptionPriceDTO().size()) {
			count = shoppingCartService.getCartCount(count, true);
		}

		sto.setShoppingCart(shoppingCartDTO);
		sto.setShoppingCartCount(count);
		ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
		setShowCart(getShowCart());
		return SUCCESS;
	}

	@Action(value = "addArtifactToCart", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/showCart.ftl") })
	public String addArtifactToCart() {
		HttpServletRequest request = getRequest();
		//TODO
		HttpSession session = request.getSession();
		String artifactPriceId = request.getParameter("artifactPriceId");
		String artifactType = request.getParameter("artifactType");
		String artifactId = request.getParameter("formArtifactId");
		String regionId = request.getParameter("formRgionId");
		String subTypeId = request.getParameter("formSubTypeId");
		String journalFormatId = request.getParameter("artifactFormatId");
		String jCode = request.getParameter("frmjCode");
		String pubyear = request.getParameter("subPeriodYear");
		int year = Integer.parseInt(pubyear);
       
		request.setAttribute("jCode", jCode);
			
		request.setAttribute("artifactPriceId", artifactPriceId);
		request.setAttribute("artifactType", artifactType);
		request.setAttribute("artifactId", artifactId);
		request.setAttribute("regionId", regionId);
		request.setAttribute("subTypeId", subTypeId);
		request.setAttribute("journalFormatId", journalFormatId);
		request.setAttribute("pubyear", year);
	
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setJournalId(journalDetails.getJournalId());
		resourceBean.setJournalCode(jCode);
		resourceBean.setJournalTitle(journalDetails.getJournalTitle());

		Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
		request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

		Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService.getJournalPriceDetails(resourceBean);
		request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);

		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setArtifactType(artifactType);
		subscriptionPriceDTO.setArtifactId(Long.valueOf(artifactId));
		subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
		subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
		subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(journalFormatId));
		subscriptionPriceDTO.setYear(year);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		shoppingCartDTO = shoppingCartService.addArtifactToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO,"");

		count = sto.getShoppingCartCount();

		updateSTO();
		setShowCart(getShowCart());
		fetchCommonDetails(request, journalDetails);
		 
		String pressBack = request.getParameter("isBackOk");
		String sessionVal = (String) session.getAttribute("paySuccess");
		if(sessionVal == null) {
			session.setAttribute("paySuccess","0");
		}
		if(!"".equals("pressBack") && session.getAttribute("paySuccess").equals("0") && pressBack.equals("draftData") && shoppingCartDTO.getSubTotal() > 0) {
			PlaceOrder placeOrder= new PlaceOrder();
			if(placeOrder != null) {
			 placeOrder = journalService.getPlaceOrderDetails(request.getSession().getId());
			 request.setAttribute("placeOrder", placeOrder);
			 request.setAttribute("preData", pressBack);
			}
			
		}
		
		
		if (subscriptionPriceDTO != null && count != shoppingCartDTO.getSubscriptionPriceDTO().size()) {
			count = shoppingCartService.getCartCount(count, true);
			return SUCCESS;
		} else {
			count = shoppingCartService.getCartCount(count, true);
			return NONE;
		}
	}

	public String checkArtifactAvailabilityToCart() {

		HttpServletRequest request = getRequest();

		String artifactPriceId = request.getParameter("artifactPriceId");
		String artifactType = request.getParameter("artifactType");
		String artifactId = request.getParameter("formArtifactId");
		String regionId = request.getParameter("formRgionId");
		String subTypeId = request.getParameter("formSubTypeId");
		String journalFormatId = request.getParameter("artifactFormatId");
		String pubyear = request.getParameter("subPeriodYear");
		int year = Integer.parseInt(pubyear);

		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setArtifactType(artifactType);
		subscriptionPriceDTO.setArtifactId(Long.valueOf(artifactId));
		subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
		subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
		subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(journalFormatId));
		subscriptionPriceDTO.setYear(year);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		int availability = 1;
		if (sto != null) {
			availability = shoppingCartService.checkArtifactAvailabilityToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO);

			if (availability == 0) {
				setAjaxResponse("successfull");
			} else {
				setAjaxResponse("unsuccessfull");
			}
		} else {
			availability = shoppingCartService.checkArtifactAvailabilityToCart(0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO);

			if (availability == 0) {
				setAjaxResponse("successfull");
			} else {
				setAjaxResponse("unsuccessfull");
			}
		}

		return SUCCESS;
	}

	@Action(value = "removeFromCart", results = { @Result(name = SUCCESS, type = "redirectAction", location = "${showCart}"), @Result(name = ERROR, type = FREEMARKER, location = CARTFTL) })
	public String removeFromCart() {
		String id = getRequest().getParameter("shoppingCartId");
		String journalCode = getRequest().getParameter("jid");
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(getRequest());
		shoppingCartDTO = shoppingCartService.removeFromCart(ScholarStorResourceAccessUtil.getShoppingCartFromSession(getRequest()), id, getRequest(), sto.getSessionId());
		//	String journalCode = getRequest().getParameter("jrCode");
		if (StringUtils.isNotEmpty(journalCode)) {
			setShowCart(getShowCart() + "/" + journalCode);
			getRequest().setAttribute("jCode", journalCode);
		} else {
			setShowCart(getShowCart());
		}

		if (sto.getShoppingCartCount() > 0) {
			count = shoppingCartService.getCartCount(sto.getShoppingCartCount(), false);
		}
		updateSTO();

		return SUCCESS;
	}
	private void fetchCommonDetails(HttpServletRequest request, Journal journalDetails) {
		Long journalId = journalDetails.getJournalId();

		Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
		request.setAttribute("journalSettingMap", journalSettingMap);

		if (StringUtils.isNotBlank(journalSettingMap.get("overview"))) {
			request.setAttribute("shortOverview", ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalSettingMap.get("overview")), 200, ' ', ' ', " "));
		}

		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.JOURNAL_LOGO))) {
			getRequest().setAttribute("JournalLogo", ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(), journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL()) + journalSettingMap.get(Constants.JOURNAL_LOGO));
		} else {
			getRequest().setAttribute("JournalLogo", "NAT");
		}
		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.SOCIETY_LOGO))) {
			getRequest().setAttribute("societyLogon", ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(), journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL()) + journalSettingMap.get(Constants.SOCIETY_LOGO));
		} else {
			getRequest().setAttribute("societyLogon", "NAT");
		}
		if (StringUtils.isNotBlank(journalSettingMap.get(Constants.SOCIETY_LOGO1))) {
			getRequest().setAttribute("societyLogon1", ScholarStorResourceAccessUtil.getImagePrefixUrlNew(getPublisherCode(), journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL()) + journalSettingMap.get(Constants.SOCIETY_LOGO1));
		} else {
			getRequest().setAttribute("societyLogon1", "NAT");
		}

		if (StringUtils.isNotBlank(journalDetails.getLicenseLogo())) {
			getRequest().setAttribute("licenseLogo", ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.LICENSE.getFolderName(), getUseAWSS3(), getCloudfrontURL()) + journalDetails.getLicenseLogo());
		}
		//fetchSocietyLogo(journalId);

	}
	
	public String savePlaceOrderRegistration() {

		HttpServletRequest request = getRequest();
		
		try {
			PlaceOrder placeOrder = new PlaceOrder();
			SessionTrackingObject sto = (SessionTrackingObject) getRequest().getSession().getAttribute("STO");
			placeOrder.setTitle(request.getParameter("formTitle"));
			placeOrder.setFirstName(request.getParameter("formFname"));
			placeOrder.setLastName(request.getParameter("formLName"));
			placeOrder.setAddress(request.getParameter("formAddress"));
			placeOrder.setCity(request.getParameter("formCity"));
			placeOrder.setZip(request.getParameter("formZip"));
			placeOrder.setState(request.getParameter("formState"));
			placeOrder.setCountry(request.getParameter("formCountry"));
			placeOrder.setEmail(request.getParameter("formEmail"));
			placeOrder.setContactNumber(request.getParameter("formContactNo"));
			/*DeliveryAddress*/
			placeOrder.setDeliveryPersonname(request.getParameter("dPersonName"));
			placeOrder.setDelvAddress(request.getParameter("formDAddress"));
			placeOrder.setDelvCity(request.getParameter("formDCity"));
			placeOrder.setDelvZip(request.getParameter("formDZip"));
			placeOrder.setDelvState(request.getParameter("formDState"));
			placeOrder.setDelvCountry(request.getParameter("formDCountry"));
			placeOrder.setDelvEmail(request.getParameter("formDEmail"));
			placeOrder.setDelvContactNumber(request.getParameter("formDContactNo"));
			placeOrder.setDelvMobile(request.getParameter("formDMobileNo"));
			placeOrder.setOrderId(request.getSession().getId());
			//journalService.savePlaceOrderRegistration(placeOrder);
			setAjaxResponse("successfull");
		} catch (Exception e) {
			getLogger().error("Class CartAction : savePlaceOrderRegistration " + e.getMessage());
			setAjaxResponse("unsuccessfull");
		}
		return SUCCESS;
	}
	
	// for placed Order 
	@Action(value = "confirmOrderDetails", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/orderConfirmDetails.ftl") })
	public String confirmOrderDetails() {
		PlaceOrder placeOrder= new PlaceOrder();
	return	retriveValueList(placeOrder,"Y");
	}
	@Action(value = "confirmOrderMail", results = { @Result(name = "success", type = "redirect", location = "${redirectionUrl}" )})
	public String confirmOrderMail() {
		HttpServletRequest request = getRequest();
		String jCode = request.getParameter("frmjCode");
		getLogger().error("confirmOrderMail---- :");
		try {
		int result1= journalService.updateShoppingCart(request.getSession().getId());
		}catch (Exception e) {
			log.debug("Exception Occur: "+e.getMessage());
			setRedirectionUrl("/confirmOrderDetails");
		}
		
		setRedirectionUrl("/subscribeJournal"+"/"+jCode);
		
		return	SUCCESS;
	}
	
	
	@Action(value = "cancelOrder", results = { @Result(name = "success", type = "redirect", location = "${redirectionUrl}" )})
	public String cancelOrder() {
		HttpServletRequest request = getRequest();
		String jCode = request.getParameter("jCode");
		String jCodes = null;
		if(jCode != null) {
		  jCodes = jCode.split("/")[0];
		}
		
		getLogger().error("confirmCancelOrder---- :"+jCodes);
		try {
		}catch (Exception e) {
			log.debug("Exception Occur: "+e.getMessage());
			setRedirectionUrl("/subscribeJournal"+"/"+jCodes);
		}
		
		setRedirectionUrl("/subscribeJournal"+"/"+jCodes);
		
		return	SUCCESS;
	}
	
	/*For Mail Trigger */
	
	public String placeOrderMail() {
		try {
		HttpServletRequest request=getRequest();
		//String customerServiceTemplateName = "orderDetails.ftl";
		PlaceOrder placeOrder= new PlaceOrder();
		
		
		//retriveValueList(placeOrder,"N");
		String recipientEmail=request.getParameter("formDEmail");
		Map<String, Object> model = new HashMap<>();
		
		
		String artifactPriceId = request.getParameter("artifactPriceId");
		String artifactType = request.getParameter("artifactType");
		String artifactId = request.getParameter("formArtifactId");
		String regionId = request.getParameter("formRgionId");
		String subTypeId = request.getParameter("formSubTypeId");
		String journalFormatId = request.getParameter("artifactFormatId");
		String jCode = request.getParameter("frmjCode");
		String pubyear = request.getParameter("subPeriodYear");
		String currencySymbol= request.getParameter("priceSymbol");
		String subtotal= request.getParameter("totalPriceValue");
		/*placeOrder.setCurrencySymbol(currencySymbol);
		placeOrder.setSubTotal(subtotal);*/
		int year = Integer.parseInt(pubyear);
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setJournalId(journalDetails.getJournalId());
		resourceBean.setJournalCode(jCode);
		resourceBean.setJournalTitle(journalDetails.getJournalTitle());

		Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
		request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

		Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService.getJournalPriceDetails(resourceBean);
		request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);

		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setArtifactType(artifactType);
		subscriptionPriceDTO.setArtifactId(Long.valueOf(artifactId));
		subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
		subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
		subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(journalFormatId));
		subscriptionPriceDTO.setYear(year);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		shoppingCartDTO = shoppingCartService.addArtifactToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO,"Remove");

		count = sto.getShoppingCartCount();

		updateSTO();
		setShowCart(getShowCart());
		fetchCommonDetails(request, journalDetails);
		 placeOrder=journalService.getPlaceOrderDetails(request.getSession().getId());
			placeOrder.setCurrencySymbol(currencySymbol);
			placeOrder.setSubTotal(subtotal);
		if (subscriptionPriceDTO != null && count != shoppingCartDTO.getSubscriptionPriceDTO().size()) {
			count = shoppingCartService.getCartCount(count, true);
			//return SUCCESS;
		} else {
			count = shoppingCartService.getCartCount(count, true);
			return NONE;
		}
		model.put("STO", sto);
		model.put("placeOrder", placeOrder);
		model.put("senderName", placeOrder.getFirstName());
		model.put("senderEmail", placeOrder.getDelvEmail());
		model.put("recipientName",  placeOrder.getFirstName());
		model.put("recipientEmail", recipientEmail);
		model.put("message", "Order received");
		model.put("subject", "Place Order Details");
		Properties properties = getMailProperties();
		int result=	getMailEngine().sendPlaceOrderEmail(properties, getAppFromEmail(),placeOrder.getFirstName() + "<" + placeOrder.getDelvEmail() + ">" , "Order Details", mailBody(sto, placeOrder,journalDetails),model, getAppCCEmail());
		getMailEngine().sendPlaceOrderEmail(properties, getAppFromEmail(), appSubscriptionEmail, "Order Details", mailBody(sto, placeOrder,journalDetails),model, getAppCCEmail());
		if(result==1) {
			setAjaxResponse("successfull");			
		}else {
			setAjaxResponse("unsuccessfull");
		}	

		} catch (Exception e) {
			setAjaxResponse("unsuccessfull");
		}

		return SUCCESS;
	}
	
	public String prePlaceOrderMail() {
		try {
			HttpServletRequest request=getRequest();
			PlaceOrder placeOrder= new PlaceOrder();
			String recipientEmail = request.getParameter("formDEmail");
			
			//TODO
			HttpSession setGlobalObject = request.getSession();
			setGlobalObject.setAttribute("formDEmailSession", recipientEmail);
			
			Map<String, Object> model = new HashMap<>();
			String artifactPriceId = request.getParameter("artifactPriceId");
			String artifactType = request.getParameter("artifactType");
			String artifactId = request.getParameter("formArtifactId");
			String regionId = request.getParameter("formRgionId");
			String subTypeId = request.getParameter("formSubTypeId");
			String journalFormatId = request.getParameter("artifactFormatId");
			String jCode = request.getParameter("frmjCode");
			String pubyear = request.getParameter("subPeriodYear");
			String currencySymbol = request.getParameter("priceSymbol");
			//TODO
			setGlobalObject.setAttribute("recipientEmailSession", currencySymbol);
			String subtotal= request.getParameter("totalPriceValue");
			//TODO
			setGlobalObject.setAttribute("subtotalSession", subtotal);
			int year = Integer.parseInt(pubyear);
			
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
				journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
			}
			request.setAttribute("journal", journalDetails);

			ResourceBean resourceBean = new ResourceBean();
			resourceBean.setJournalId(journalDetails.getJournalId());
			resourceBean.setJournalCode(jCode);
			resourceBean.setJournalTitle(journalDetails.getJournalTitle());

			Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
			request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

			Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService.getJournalPriceDetails(resourceBean);
			request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);

			SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
			subscriptionPriceDTO.setArtifactType(artifactType);
			subscriptionPriceDTO.setArtifactId(Long.valueOf(artifactId));
			subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
			subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
			subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(journalFormatId));
			subscriptionPriceDTO.setYear(year);
			sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			shoppingCartDTO = shoppingCartService.addArtifactToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO,"Remove");

			count = sto.getShoppingCartCount();

			updateSTO();
			setShowCart(getShowCart());
			fetchCommonDetails(request, journalDetails);
			 placeOrder=journalService.getPlaceOrderDetails(request.getSession().getId());
				placeOrder.setCurrencySymbol(currencySymbol);
				placeOrder.setSubTotal(subtotal);
			if (subscriptionPriceDTO != null && count != shoppingCartDTO.getSubscriptionPriceDTO().size()) {
				count = shoppingCartService.getCartCount(count, true);
			} else {
				count = shoppingCartService.getCartCount(count, true);
				return NONE;
			}
			setAjaxResponse("successfull");			

			} catch (Exception e) {
				setAjaxResponse("unsuccessfull");
			}
			return SUCCESS;
	}
		
	@Action(value = "paymentSuccess", results = { @Result(name = "input", type = "redirect", location = "${redirectionUrl}" ),@Result(name = "success", type = "freemarker", location = "ftl/subscription/paymentSuccess.ftl") })
	public String paymentSuccessOrder() {
		//For view data on ftl SCHOLARSTOR-1265
		HttpServletRequest request = getRequest();
		Properties properties = getMailProperties();
		HttpSession session = request.getSession();
		session.setAttribute("paySuccess","0");
		
		
		int updateResult = 0;
		int paymentCheckId = 0;
		int result = 0;
		String paymentId = request.getParameter("orderId");
		request.setAttribute("paymentId", paymentId);
		String jCodes = request.getParameter("jCode");
		
		Map<String, Object> model = new HashMap<>();
		PlaceOrder placeOrder= new PlaceOrder();
		
		placeOrder = journalService.getPlaceOrderDetails(request.getSession().getId());
		if(placeOrder == null) {
		   setRedirectionUrl("/subscribeJournal"+"/"+jCodes);
		   return	INPUT;
		}
		
		Random rand = new Random();
		String order_id = String.format("%04d", rand.nextInt(10000));
		String orderId = placeOrder.getRegistrationId()+order_id;
		request.setAttribute("uOrderId", orderId);
		
		long userId = 0;
		float sumOfPrice = 0.0f;
		String currency = "";
		SessionTrackingObject mailBodyObj = new SessionTrackingObject();
		List<SubscriptionPriceDTO> dtoList = iShoppingCartDAO.getShoppingCartItems(userId , request.getSession().getId());
		if(dtoList != null && dtoList.size() >0) {
		for(SubscriptionPriceDTO sum : dtoList) {
			if(sum.getPrice() > 0) {
			   sumOfPrice = sumOfPrice + sum.getPrice();
			}
			currency = sum.getCurSymbol();
		  }
		
		   ShoppingCartDTO shoppingCart = new ShoppingCartDTO();
		   shoppingCart.setSubscriptionPriceDTO(dtoList);
		   mailBodyObj.setShoppingCart(shoppingCart);
		}
		
		 //redirect journal home page
		 //<!--- SCHOLARSTOR-1265 -->
		paymentCheckId = iShoppingCartDAO.isAlreadyPayment(request.getSession().getId(),paymentId);
		if(paymentCheckId != 0) {
			 setRedirectionUrl("/subscribeJournal"+"/"+jCodes);
			 return	INPUT;
		 }
		
		//TODO need to update
		placeOrder.setCurrencySymbol(currency);
		placeOrder.setSubTotal(String.valueOf(sumOfPrice));
		Journal journalDetails = journalService.getJournalDetailByCode(jCodes);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		
		SimpleDateFormat simpleDateFormat =new SimpleDateFormat("dd-M-yyyy HH:mm:ss");
		String date = simpleDateFormat.format(new Date());
		
		request.setAttribute("journal", journalDetails);
		request.setAttribute("STO", mailBodyObj);
		request.setAttribute("placeOrder", placeOrder);
		request.setAttribute("jCode", jCodes);
		request.setAttribute("orderDate", date);
		request.setAttribute("baseUrlJournal", "journalDetails"+"/"+jCodes);  // email in need base url 
		
		model.put("STO", mailBodyObj);
		model.put("placeOrder", placeOrder);
		model.put("senderName", placeOrder.getFirstName());
		model.put("senderEmail", placeOrder.getEmail());
		model.put("recipientName",  placeOrder.getFirstName());
		model.put("recipientEmail", placeOrder.getDelvEmail());
		model.put("message", "Order received");
		model.put("subject", "Place Order & Payment Successfully");
		model.put("paymentID", paymentId);
		model.put("orderDate", date);
		model.put("uOrderId", orderId);
		
		getLogger().error("Order Payment Mailing---- :"+paymentId != null ? paymentId:"");
		try {
		  updateResult = journalService.updateShoppingCartNew(request.getSession().getId(),paymentId,orderId,"success");
		}catch (Exception e) {
			log.debug("Exception Occur: "+e.getMessage());
			setRedirectionUrl("/subscribeJournal"+"/"+jCodes);
			
		}
		try {
		  if(updateResult != 0) {
			//Properties properties = getMailProperties();
			request.setAttribute("paymentId", paymentId);
			session.setAttribute("paySuccess","1");
			result = getMailEngine().sendPlaceOrderEmail(properties, getAppFromEmail(),placeOrder.getFirstName() + "<" + placeOrder.getEmail() + ">" , "Order Details", mailBody(mailBodyObj, placeOrder,journalDetails),model, getAppCCEmail());
			getMailEngine().sendPlaceOrderEmail(properties, getAppFromEmail(), appSubscriptionEmail, "Order Details", mailBody(mailBodyObj, placeOrder,journalDetails),model, getAppCCEmail());
		  }
		}catch (Exception e) {
			log.debug("Exception Occur: "+e.getMessage());
		}
		
		setRedirectionUrl("/successPaymentPage");
		 if(result != 0) {
		//clear session 
		HttpSession sessions = request.getSession(false);
			if (sessions != null) {
				sessions.invalidate();
			}
			
		 }
		
			
		return	SUCCESS;
	}
	
	
	public String retriveValueList(PlaceOrder placeOrder,String decision) {
		HttpServletRequest request = getRequest();
		HttpSession session = request.getSession();
		session.setAttribute("paySuccess","0");
		request.setAttribute("clientMode", getApiClientMode());
		request.setAttribute("clientId", getApiClientId());
		request.setAttribute("clientSecret", getApiClientSecretKey());
		String requestURL = request.getRequestURL().toString();
		String servletPath = request.getServletPath();
		request.setAttribute("url", requestURL.substring(0, requestURL.indexOf(servletPath)));
		
		String artifactPriceId = request.getParameter("artifactPriceId");
		String artifactType = request.getParameter("artifactType");
		String artifactId = request.getParameter("formArtifactId");
		String regionId = request.getParameter("formRgionId");
		String subTypeId = request.getParameter("formSubTypeId");
		String journalFormatId = request.getParameter("artifactFormatId");
		String jCode = request.getParameter("frmjCode");
		String pubyear = request.getParameter("subPeriodYear");
		int year = Integer.parseInt(pubyear);

		request.setAttribute("jCode", jCode);
		request.setAttribute("artifactPriceId", artifactPriceId);
		request.setAttribute("artifactType", artifactType);
		request.setAttribute("artifactId", artifactId);
		request.setAttribute("regionId", regionId);
		request.setAttribute("subTypeId", subTypeId);
		request.setAttribute("journalFormatId", journalFormatId);
		request.setAttribute("pubyear", year);
		
		
		//PlaceOrder placeOrder = new PlaceOrder();
		placeOrder.setTitle(request.getParameter("formTitle"));
		placeOrder.setFirstName(request.getParameter("formFname"));
		placeOrder.setLastName(request.getParameter("formLName"));
		placeOrder.setAddress(request.getParameter("formAddress"));
		placeOrder.setCity(request.getParameter("formCity"));
		placeOrder.setZip(request.getParameter("formZip"));
		placeOrder.setState(request.getParameter("formState"));
		placeOrder.setCountry(request.getParameter("formCountry"));
		if(request.getParameter("formCountry").equals("India")) {
			request.setAttribute("country", "IN");
		}else {
			request.setAttribute("country", "US");
		}
		placeOrder.setEmail(request.getParameter("formEmail"));
		placeOrder.setContactNumber(request.getParameter("formContactNo"));
		/*DeliveryAddress*/
		placeOrder.setDelvAddress(request.getParameter("formDAddress"));
		placeOrder.setDelvCity(request.getParameter("formDCity"));
		placeOrder.setDelvZip(request.getParameter("formDZip"));
		placeOrder.setDelvState(request.getParameter("formDState"));
		placeOrder.setDelvCountry(request.getParameter("formDCountry"));
		placeOrder.setDelvEmail(request.getParameter("formDEmail"));
		placeOrder.setDelvContactNumber(request.getParameter("formDContactNo"));
		placeOrder.setDelvMobile(request.getParameter("formDMobileNo"));
		placeOrder.setDeliveryPersonname(request.getParameter("dPersonName"));
		placeOrder.setOrderId(request.getSession().getId());
		String currencySymbol= request.getParameter("priceSymbol");
		String subtotal= request.getParameter("totalPriceValue");
		placeOrder.setCurrencySymbol(currencySymbol);
		placeOrder.setSubTotal(subtotal);
		request.setAttribute("placeOrder", placeOrder);
		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setJournalId(journalDetails.getJournalId());
		resourceBean.setJournalCode(jCode);
		resourceBean.setJournalTitle(journalDetails.getJournalTitle());

		Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
		request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

		Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService.getJournalPriceDetails(resourceBean);
		request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);

		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setArtifactType(artifactType);
		subscriptionPriceDTO.setArtifactId(Long.valueOf(artifactId));
		subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
		subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
		subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(journalFormatId));
		subscriptionPriceDTO.setYear(year);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		shoppingCartDTO = shoppingCartService.addArtifactToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO,"Remove");
		//add new attribute
		request.setAttribute("payableAmount", String.valueOf(sto.getShoppingCart().getSubTotal()).replaceAll(", $", ""));
		
		count = sto.getShoppingCartCount();
		if(decision.equals("Y")) {
			journalService.savePlaceOrderRegistration(placeOrder);	
		}
		
		updateSTO();
		setShowCart(getShowCart());
		fetchCommonDetails(request, journalDetails);
		if (subscriptionPriceDTO != null && count != shoppingCartDTO.getSubscriptionPriceDTO().size()) {
			count = shoppingCartService.getCartCount(count, true);
			return SUCCESS;
		} else {
			count = shoppingCartService.getCartCount(count, true);
			return SUCCESS;
		}
	}
	private  String mailBody(SessionTrackingObject sto,PlaceOrder placeOrder, Journal journalDetails){
		HttpServletRequest request = getRequest();
		String body = null;
		int year = Year.now().getValue();
		//Random rand = new Random();
		//String order_id = String.format("%04d", rand.nextInt(10000));
		
		if(null !=sto){
			StringBuilder mailBody = new StringBuilder();
			
			mailBody.append("<style type=\"text/css\">");
			mailBody.append(".TFtable{border-collapse:collapse; }");
			//mailBody.append(".TFtable td{ padding:7px; border:#4e95f4 0px solid;}");
			mailBody.append(".TFtable2 td{ padding:7px; border:#4e95f4 1px solid;}");
			//mailBody.append(".TFtable3 td{ padding:7px; border:#4e95f4 0px solid;}");
			mailBody.append(".TFtable th{ background:#BDC3C7;padding:7px; border:#4e95f4 1px solid;}");
			mailBody.append(".TFtable tr{background: #FFFFFF;}");
			mailBody.append(".divCss {background: #bdc3c7;width: 84%;}"); 
			
			mailBody.append("</style>");
			if(sto.getShoppingCart() != null && sto.getShoppingCart().getSubscriptionPriceDTO() .size()>0 && journalDetails != null){
				mailBody.append("<div>");
				if(request.getAttribute("invoceDetails") != null) {
			    	mailBody.append("<div class=\"divCss\"> <label style='font-size: 20px;font-family:monospace;'><strong>INVOICE DETAILS</strong></label></div></br></br>");
					mailBody.append("<label style=''>"+"INVOICE ID : "+request.getAttribute("paymentId")+" </label></br></br>");
					mailBody.append("<label style=''>"+"INVOICE DATE : "+request.getAttribute("orderDate")+" </label></br></br><table style='margin-left: 11px;margin-top: 8px;' class=\"TFtable\">\"");
					}else {
					mailBody.append("<label style=''>"+"Dear "+placeOrder.getFirstName()+", </label></br></br>");
					mailBody.append("<label style=''>"+"You have placed an order on : "+journalDetails.getJournalUrl()+"/"+request.getAttribute("baseUrlJournal")+" </label></br></br>");
					mailBody.append("<label style=''>"+"Order Date : "+request.getAttribute("orderDate")+" </label></br></br>");
					mailBody.append("<label style=''>"+"Your Order Id : "+request.getAttribute("uOrderId")+ " </label></br></br>");
					mailBody.append("<label style=''>"+"Transaction Id : "+request.getAttribute("paymentId")+" </label></br></br><table style='margin-left: 11px;margin-top: 8px;' class=\"TFtable\">");
			    }
			
			mailBody.append("<thead><tr>");
			mailBody.append("<th>S.No. </th>");
			mailBody.append("<th>Region </th>");
			mailBody.append("<th>Type </th>");
			mailBody.append("<th>Journal </th>");
			mailBody.append("<th>Year </th>");
			mailBody.append("<th>Access Type </th>");
			mailBody.append("<th>Subscription Period </th>");
			mailBody.append("<th>Price</th>");
			mailBody.append("</tr></thead><tbody>");
			int i=1;
			for(SubscriptionPriceDTO s : sto.getShoppingCart().getSubscriptionPriceDTO()){
				mailBody.append("<tr class=\"TFtable2\"><td>"+i+"</td>");
				getLogger().info("In mail body for::" );
				mailBody.append("<td>"+s.getCountryCode()+"</td>");
				mailBody.append("<td>"+s.getSubscriptionCategory()+"</td>");
				mailBody.append("<td>"+s.getArtifactTitle()+"</td>");
				mailBody.append("<td>"+s.getYear()+"</td>");// year
				mailBody.append("<td>"+s.getArtifactFormat()+"</td>");
				mailBody.append("<td>"+s.getPriceType()+"</td>");
				mailBody.append("<td>"+s.getPrice()+"("+s.getCurSymbol()+")</td>");
				i++;
				}
			mailBody.append("</tr>");
			mailBody.append("<tr>");
			mailBody.append("<td class=\"highrow\" colspan=\"6\"></td>");
			mailBody.append("<td class=\"highrow text-center\"><strong>Total</strong></td>");
			mailBody.append(" <td class=\"highrow text-right\">"+placeOrder.getCurrencySymbol()+" "+placeOrder.getSubTotal()+"</td>");
			mailBody.append("</tr>");
			}
			mailBody.append("<tr><td colspan=\"8\"></td></tr>");
			mailBody.append("<tr background:rgb(17,106,158);padding:7px; border:#4e95f4 1px solid;>");
			mailBody.append("<td bgcolor=\"#BDC3C7\" class=\"highrow\" colspan=\"4\"><Strong>Registration Details</Strong></td>");
			mailBody.append("<td bgcolor=\"#BDC3C7\" class=\"highrow\" colspan=\"4\"><Strong>Delivery Details</Strong></td>");
			mailBody.append("</tr>");
			//mailBody.append("<tr><td colspan=\"8\"></td></tr>");
			if(placeOrder!= null){
				
			mailBody.append("<tr class=\"TFtable3\">");
			mailBody.append("<td colspan=\"4\">");
			mailBody.append("<table style='margin-left: 11px;margin-top: 8px;' border=\"0\">");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>Full Name</Strong> : "+placeOrder.getTitle()+" "+placeOrder.getFirstName()+" "+placeOrder.getLastName()+"</td> </tr>");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>Address</Strong> : "+placeOrder.getAddress()+"</td></tr>");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>City</Strong> : "+placeOrder.getCity()+" </td></tr>");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>State</Strong> : "+placeOrder.getState()+" </td></tr>");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>Zip</Strong> : "+placeOrder.getZip()+"</td></tr> ");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>Country</Strong> : "+placeOrder.getCountry()+" </td></tr>");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>Email</Strong> :<a href='' style='color:black;'> "+placeOrder.getEmail()+"</a></td></tr>");
			mailBody.append("<tr><td  colspan=\"4\"><Strong>Contact Number</Strong> : "+placeOrder.getContactNumber()+" </td></tr>");
			mailBody.append("</table>");
			mailBody.append("</td>");
			mailBody.append("<td colspan=\"4\">");
			mailBody.append("<table style='margin-left: 11px;margin-top: 8px;' border=\"0\">");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>Name</Strong> : "+placeOrder.getDeliveryPersonname()+" </td></tr>");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>Address</Strong> : "+placeOrder.getDelvAddress()+" </td></tr>");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>City</Strong> : "+placeOrder.getDelvCity()+" </td></tr>");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>State</Strong> : "+placeOrder.getDelvState()+" </td></tr>");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>Zip</Strong> : "+placeOrder.getDelvZip()+" </td></tr>");
			//SCHOLARSTOR-1265
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>Country</Strong> : "+placeOrder.getDelvCountry()+" </td></tr>");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>Email</Strong> :<a href='' style='color:black;'> "+placeOrder.getDelvEmail()+"</a></td></tr>");
			//mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\">Email : "+placeOrder.getDelvEmail()+" </td></tr>");
			mailBody.append("<tr><td border:#4e95f4 0px solid; colspan=\"4\"><Strong>Contact Number</Strong> : "+placeOrder.getDelvContactNumber()+" </td></tr>");
			mailBody.append("</table>");
			mailBody.append("</td>");
			
			mailBody.append("</tr>");
			}
			
			
			mailBody.append("</tbody></table></br></br>");
			mailBody.append("<label style='color:#1a73e8;border-bottom: 1px solid;'>"+"NOTE : Terms 15 days refund policy if any query please contact on helpdesk. </br></label>");
			mailBody.append("<label style='font-weight: bold;'>"+" &#169; "+year+" - Jaypee Brothers Medical Publishers (P) Ltd."+"</br></label>");
			mailBody.append("</div>");
			body = mailBody.toString();
		}
		return body;
	}
	/*Delete button on Order Place*/
	public String deleteOrderButton() {
		HttpServletRequest request = getRequest();
		String shoppingCartId=request.getParameter("shoppingCartId");
		int result = journalService.deleteOrderButton(shoppingCartId);

		return SUCCESS;
	}
	
	
	@Action(value = "removeArtifactToCart", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/showCart.ftl") })
	public String removeArtifactToCart() {
		HttpServletRequest request = getRequest();

		String artifactPriceId = request.getParameter("artifactPriceId");
		String artifactType = request.getParameter("artifactType");
		String artifactId = request.getParameter("formArtifactId");
		String regionId = request.getParameter("formRgionId");
		String subTypeId = request.getParameter("formSubTypeId");
		String journalFormatId = request.getParameter("artifactFormatId");
		String jCode = request.getParameter("frmjCode");
		String pubyear = request.getParameter("subPeriodYear");
		int year = Integer.parseInt(pubyear);

		request.setAttribute("jCode", jCode);
	
		request.setAttribute("artifactPriceId", artifactPriceId);
		request.setAttribute("artifactType", artifactType);
		request.setAttribute("artifactId", artifactId);
		request.setAttribute("regionId", regionId);
		request.setAttribute("subTypeId", subTypeId);
		request.setAttribute("journalFormatId", journalFormatId);
		request.setAttribute("pubyear", year);

		Journal journalDetails = journalService.getJournalDetailByCode(jCode);
		if (StringUtils.isNotEmpty(journalDetails.getJournalLogo())) {
			journalDetails.setJournalLogo(ScholarStorResourceAccessUtil.getJournalLogoUrl(journalDetails, getUseAWSS3(), getCloudfrontURL()));
		}
		request.setAttribute("journal", journalDetails);

		ResourceBean resourceBean = new ResourceBean();
		resourceBean.setJournalId(journalDetails.getJournalId());
		resourceBean.setJournalCode(jCode);
		resourceBean.setJournalTitle(journalDetails.getJournalTitle());

		Map<String, String> issueSubscriptionDTOMap = subscriptionPriceService.getIssuePriceDetails(resourceBean);
		request.setAttribute("issueSubscriptionDTOMap", issueSubscriptionDTOMap);

		Map<String, String> journalSubscriptionPriceDTOMap = subscriptionPriceService.getJournalPriceDetails(resourceBean);
		request.setAttribute("journalSubscriptionPriceDTOMap", journalSubscriptionPriceDTOMap);

		SubscriptionPriceDTO subscriptionPriceDTO = new SubscriptionPriceDTO();
		subscriptionPriceDTO.setArtifactType(artifactType);
		subscriptionPriceDTO.setArtifactId(Long.valueOf(artifactId));
		subscriptionPriceDTO.setRegionId(Long.valueOf(regionId));
		subscriptionPriceDTO.setSubscriptionCategoryId(Integer.valueOf(subTypeId));
		subscriptionPriceDTO.setArtifactFormatId(Integer.valueOf(journalFormatId));
		subscriptionPriceDTO.setYear(year);
		sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		shoppingCartDTO = shoppingCartService.addArtifactToCart(sto.getUser() != null ? sto.getUser().getUserId() : 0L, request.getSession().getId(), artifactPriceId, request, subscriptionPriceDTO,"Remove");

		count = sto.getShoppingCartCount();

		updateSTO();
		setShowCart(getShowCart());
		fetchCommonDetails(request, journalDetails);
		
		//when remove data re call 
		 
		PlaceOrder placeOrder= new PlaceOrder();
		if(placeOrder != null && shoppingCartDTO.getSubTotal() > 0) {
		 placeOrder = journalService.getPlaceOrderDetails(request.getSession().getId());
		 request.setAttribute("placeOrder", placeOrder);
		 request.setAttribute("preData", "draftData");
		 
		}
		if (subscriptionPriceDTO != null && count != shoppingCartDTO.getSubscriptionPriceDTO().size()) {
			count = shoppingCartService.getCartCount(count, true);
			return SUCCESS;
		} else {
			count = shoppingCartService.getCartCount(count, true);
			return SUCCESS;
		}
	}

	public String getRedirectionUrl() {
		return redirectionUrl;
	}

	public void setRedirectionUrl(String redirectionUrl) {
		this.redirectionUrl = redirectionUrl;
	}
}
