package com.mps.journal.webapp.action;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.apache.struts2.convention.annotation.InterceptorRef;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.Constants;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.AdvertisementImages;
import com.mps.common.model.LabelValue;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.Society;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.ISubscriptionPriceService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.InvoiceDTO;
import com.mps.journal.model.Journal;
import com.mps.journal.model.JournalOrder;
import com.mps.journal.service.JournalService;
import com.opensymphony.xwork2.ActionContext;

public class BrowseAction extends BaseAction {
	private static final long serialVersionUID = 1L;

	@Autowired
	private JournalService journalService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Value("${page.no.of.items}")
	private int journalListCount;

	@Value("${app.rights.email}")
	private String appRightEmail;

	@Value("${app.subscription.email}")
	private String appSubscriptionEmail;

	private String messageString;
	private String pageType;

	private static Map<Character, List<String>> map;
	private static Map<String, Journal> nameidMap;
	private List<LabelValue> volumeList;

	@Autowired
	private IBrowseService iBrowseService;

	@Autowired
	private ISubscriptionPriceService subscriptionPriceService;

	public String getMessageString() {
		return messageString;
	}

	public void setMessageString(String messageString) {
		this.messageString = messageString;
	}

	public String getPageType() {
		return pageType;
	}

	public void setPageType(String pageType) {
		this.pageType = pageType;
	}

	private InvoiceDTO ajaxResponse;

	public InvoiceDTO getAjaxResponse() {
		return ajaxResponse;
	}

	public void setAjaxResponse(InvoiceDTO ajaxResponse) {
		this.ajaxResponse = ajaxResponse;
	}

	public List<LabelValue> getVolumeList() {
		return volumeList;
	}

	public void setVolumeList(List<LabelValue> volumeList) {
		this.volumeList = volumeList;
	}

	@Override
	public String execute() {
		return SUCCESS;
	}

	@Action(value = "searchByBrowse", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/searchByBrowse.ftl") })
	public String searchByBrowse() {
		HttpServletRequest request = getRequest();

		List<SubjectCategoryData> subjectCategoriesList = subjectCategoryService.getJournalspecialities();
		request.setAttribute("subjectCategoriesList", subjectCategoriesList);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		return SUCCESS;
	}

	@Action(value = "publications", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/publications.ftl") })
	public String fetchPublications() {
		if (ActionContext.getContext().getSession().get("ActionError") != null) {
			addActionError((String) ActionContext.getContext().getSession().get("ActionError"));
			ActionContext.getContext().getSession().clear();
		}

		HttpServletRequest request = getRequest();
		String category = request.getParameter("category");
		request.setAttribute("category", category);
		String getPageNo = StringUtils.isNotBlank(request.getParameter("pageNo")) ? request.getParameter("pageNo") : "1";
		int paginateValue = Integer.parseInt(getPageNo);
		int startCount = Constants.LOOP_INT_0;

		if (paginateValue > Constants.LOOP_INT_1) {
			startCount = (paginateValue - Constants.LOOP_INT_1) * journalListCount;
		}

		List<Journal> journalListByCategory = journalService.getJournalListBySpeciality(category, getUseAWSS3(), getCloudfrontURL(), startCount, journalListCount);
		request.setAttribute("journalListByCategory", journalListByCategory);

		int totalSize = journalService.getJournalListBySpecialityCount(category);
		int nextValue = paginateValue + Constants.LOOP_INT_1;
		int previousValue = paginateValue - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (totalSize > journalListCount) {
			if (paginateValue > 1) {
				paginationMap.put("PREVIOUS", String.valueOf(previousValue));
			} else {
				paginationMap.put("PREVIOUS", "#");
			}
			int count = (int) Math.ceil((float) totalSize / journalListCount);
			int pageNo = Constants.LOOP_INT_0;
			if (paginateValue >= Constants.LOOP_INT_5) {
				pageNo = paginateValue - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			for (int i = Constants.LOOP_INT_1 + pageNo; i <= count; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}

			if (paginateValue < count) {
				paginationMap.put("NEXT", String.valueOf(nextValue));
			} else {
				paginationMap.put("NEXT", "#");
			}
			request.setAttribute("paginationMap", paginationMap);
		} else {
			paginationMap.put("PREVIOUS", "#");
			paginationMap.put("1", "1");
			paginationMap.put("NEXT", "#");
			request.setAttribute("paginationMap", paginationMap);
		}
		request.setAttribute("paginationCount", paginateValue);
		request.setAttribute("currentPage", getPageNo);
		request.setAttribute("startCount", totalSize == 0 ? 0 : (paginateValue * journalListCount - journalListCount + 1));
		request.setAttribute("total", totalSize < (paginateValue * journalListCount) ? totalSize : (paginateValue * journalListCount));
		request.setAttribute("totalSize", totalSize);

		/*		To Get Featured Journals List
				List<Journal> featuredJournals = journalService.getRecentJournalByPubCode(getPublisherCode(), true, 3, getUseAWSS3(), getCloudfrontURL());
				request.setAttribute("featuredJournals", featuredJournals);*/

		savePropertiesInSession(request);

		return SUCCESS;
	}

	@Action(value = "publicationsBrowse", results = { @Result(name = SUCCESS, location = "ftl/journal/publicationsBrowse.ftl") })
	public String publicationsBrowse() {
		HttpServletRequest request = getRequest();
		String key = null;
		key = request.getParameter("id");
		if (request.getParameter("id") != null) {
			char browseKey = key.charAt(0);
			List<String> journalList = map.get(browseKey);
			request.setAttribute("nameidMap", nameidMap);
			request.setAttribute("journalList", journalList);
			return SUCCESS;
		} else {
			String subName = request.getParameter("subjectName");
			Map<String, Journal> nameidMap1 = nameidMap;
			List<String> subBrowseList = null;
			for (Journal value : nameidMap1.values()) {
				if (subName.equals(value.getJournalSubject())) {
					if (subBrowseList == null) {
						subBrowseList = new ArrayList<>();
					}
					subBrowseList.add(value.getJournalTitle());
				}
			}
			request.setAttribute("nameidMap", nameidMap1);
			request.setAttribute("journalList", subBrowseList);
			return SUCCESS;
		}
	}

	@Action(value = "journals", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/journal/journals.ftl") })
	public String journals() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing		
		HttpServletResponse response = getResponse();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if(GoogleIndexingNonDoiAndJCodeValidation.allJournalsUrlCheck(request, response, getLogger())==null) {
		 return null;
		 }
		if(sto !=  null && sto.getUser()!= null) {
			 request.setAttribute("customerType",sto.getUser().getCustomerType());
		 }
		String category = request.getParameter("category");
		request.setAttribute("selectedCategory", category);

		List<String> journalSpecialities = journalService.getAllJournalSubjects(category, sto);
		request.setAttribute("journalSpecialities", journalSpecialities);

		String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
		request.setAttribute("childCategory", childCategory);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "Editor";
		
//	 	SCHOLARSTOR-1350 
		String sortType = request.getParameter("sortType"); 
		request.setAttribute("sortType", sortType);
		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
//	 	SCHOLARSTOR-1350
		List<Journal> journalListByCategory = journalService.getJournalListByCategory(category, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType, sto);
			if (CollectionUtils.isNotEmpty(journalListByCategory)) {
				request.setAttribute("journals", journalListByCategory);
		
		int total = journalService.getJournalListByCategoryCount(category, childCategory,sto);
		request.setAttribute("total", total);

		int nextValue = pageNumber + Constants.LOOP_INT_1;
		int previousValue = pageNumber - Constants.LOOP_INT_1;
		Map<String, String> paginationMap = new LinkedHashMap<>();
		if (total > itemPerPage) {
			if (pageNumber > 1) {
				paginationMap.put(Constants.PAGINATION_FIRST, "1");
				paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
			}
			int count = (int) Math.ceil((float) total / itemPerPage);
			int pageNo = Constants.LOOP_INT_0;
			if (pageNumber >= Constants.LOOP_INT_5) {
				pageNo = pageNumber - Constants.LOOP_INT_3;
			}
			int loopArticle = Constants.LOOP_INT_9 + pageNo;
			if ((loopArticle) > count) {
				loopArticle = count;
			}
			for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
				paginationMap.put(String.valueOf(i), String.valueOf(i));
			}

			if (pageNumber < count) {
				paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
				paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
			}
			request.setAttribute("sizeResult", paginationMap);
		}

		request.setAttribute("pageNumber", pageNumber);

		startCount = (pageNumber * itemPerPage - itemPerPage + 1);
		request.setAttribute("startCount", startCount);

		int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
		request.setAttribute("endCount", endCount);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/
		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}
		return SUCCESS;
	}

	@Action(value = "journalsBrowse", results = { @Result(name = SUCCESS, location = "ftl/journal/journalsBrowse.ftl") })
	public String journalsBrowse() {
		HttpServletRequest request = getRequest();
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		 if(sto !=  null && sto.getUser()!= null) {
			 request.setAttribute("customerType",sto.getUser().getCustomerType());
		 }
		String category = StringUtils.isNotBlank(request.getParameter("category")) ? request.getParameter("category") : "all";
		request.setAttribute("selectedCategory", category);

		String childCategory = StringUtils.isNotBlank(request.getParameter("childCategory")) ? request.getParameter("childCategory") : "all";
		request.setAttribute("childCategory", childCategory);

		String sortBy = request.getParameter("sortBy");
		request.setAttribute("sortBy", sortBy);
		String sortByColumn = StringUtils.isNotBlank(sortBy) && "Title".equals(sortBy) ? sortBy : "editors";	
//	 	SCHOLARSTOR-1350
		String sortType = request.getParameter("sortType"); 
		request.setAttribute("sortType", sortType);
		String items = request.getParameter("items");
		int itemPerPage = StringUtils.isNotBlank(items) ? Integer.parseInt(items) : getDefaultNoOfItems();
		request.setAttribute("itemPerPage", itemPerPage);

		int pageNumber = StringUtils.isNotBlank(request.getParameter("page")) ? Integer.parseInt(request.getParameter("page")) : Constants.LOOP_INT_1;

		int startCount = Constants.LOOP_INT_0;
		if (pageNumber > Constants.LOOP_INT_1) {
			startCount = (pageNumber - Constants.LOOP_INT_1) * itemPerPage;
		}
//	 	SCHOLARSTOR-1350
		List<Journal> journals = journalService.getJournalListByCategory(category, getUseAWSS3(), getCloudfrontURL(), startCount, itemPerPage, sortByColumn, childCategory, sortType, sto);
		request.setAttribute("journals", journals);

		if (CollectionUtils.isNotEmpty(journals)) {
			int total = journalService.getJournalListByCategoryCount(category, childCategory,sto);
			request.setAttribute("total", total);

			int nextValue = pageNumber + Constants.LOOP_INT_1;
			int previousValue = pageNumber - Constants.LOOP_INT_1;
			Map<String, String> paginationMap = new LinkedHashMap<>();
			if (total > itemPerPage) {
				if (pageNumber > 1) {
					paginationMap.put(Constants.PAGINATION_FIRST, "1");
					paginationMap.put(Constants.PAGINATION_PREVIOUS, String.valueOf(previousValue));
				}
				int count = (int) Math.ceil((float) total / itemPerPage);
				int pageNo = Constants.LOOP_INT_0;
				if (pageNumber >= Constants.LOOP_INT_5) {
					pageNo = pageNumber - Constants.LOOP_INT_3;
				}
				int loopArticle = Constants.LOOP_INT_9 + pageNo;
				if ((loopArticle) > count) {
					loopArticle = count;
				}
				for (int i = Constants.LOOP_INT_1 + pageNo; i <= loopArticle; i++) {
					paginationMap.put(String.valueOf(i), String.valueOf(i));
				}

				if (pageNumber < count) {
					paginationMap.put(Constants.PAGINATION_NEXT, String.valueOf(nextValue));
					paginationMap.put(Constants.PAGINATION_LAST, String.valueOf(count));
				}
				request.setAttribute("sizeResult", paginationMap);
			}

			request.setAttribute("pageNumber", pageNumber);

			startCount = (pageNumber * itemPerPage - itemPerPage + 1);
			request.setAttribute("startCount", startCount);

			int endCount = total < (pageNumber * itemPerPage) ? total : (pageNumber * itemPerPage);
			request.setAttribute("endCount", endCount);
		} else {
			request.setAttribute("pageNumber", 0);
			request.setAttribute("startCount", 0);
			request.setAttribute("endCount", 0);
			request.setAttribute("total", 0);
		}

		return SUCCESS;
	}

	@Action(value = "invoice", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/invoice.ftl") })
	public String invoice() {
		HttpServletRequest request = getRequest();

		String jCode = request.getParameter("jCode");

		if (!jCode.equals("all")) {
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			request.setAttribute("journal", journalDetails);
			request.setAttribute("jCode", jCode);

			List<String> volumeYears = journalService.getVolumeYears(jCode);
			request.setAttribute("volumeYears", volumeYears);
			
			Long journalId = journalDetails.getJournalId(); 
			String disclimerValue= journalService.getDisclimerValue(journalId);
			request.setAttribute("disclimer", disclimerValue);
			
			//JAYPEE-1674 
			List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
					journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
			String mUser = "mUser";
			String desktopUser = "desktopUser";
			if (request.getHeader("User-Agent").contains("Mobi")) {
				request.setAttribute("mUser", mUser);
			} else {
				request.setAttribute("desktopUser", desktopUser);
			}
			request.setAttribute("listAdvertisementImages", listAdvertisementImages);
			
			fetchSocietyLogo(journalDetails.getJournalId());
			fetchCommonDetails(request, journalDetails);
		} else {
			List<Journal> journals = journalService.getJournalSideList();
			request.setAttribute("journals", journals);
		}

		List<LabelValue> countryList = iBrowseService.getAllCountryList();
		getRequest().setAttribute("countryList", countryList);
		return SUCCESS;

	}

	public String generateProforma() {

		HttpServletRequest request = getRequest();

		String invoiceNo = request.getParameter("invoiceNo");
		String name = request.getParameter("name");
		String address = request.getParameter("address");
		String country = request.getParameter("region");
		String issue = request.getParameter("issueList");
		int quantity = Integer.parseInt(request.getParameter("quantity"));
		Long journalId = Long.valueOf(request.getParameter("journalId"));
		String year = request.getParameter("year");
		int subTypeId = Integer.parseInt(request.getParameter("subTypeId"));
		int regionId = "India".equals(request.getParameter("region")) ? 5 : 1;

		try {
			LabelValue issuePrice = subscriptionPriceService.fetchIssuePrice(journalId, regionId, subTypeId, 0, year);
			if (issuePrice != null) {
				String[] issuePriceArray = issuePrice.getValue().split(" ");
				Journal journal = journalService.getJournalDetailById(journalId);
				journal = journalService.getJournalDetailByCode(journal.getJournalCode());
				InvoiceDTO invoice = new InvoiceDTO();
				invoice.setName(name);
				invoice.setAddress(address);
				invoice.setCountry(country);
				invoice.setQuantity(quantity);
				invoice.setJournalId(journalId);
				invoice.setYear(year);
				invoice.setIssue(issue);
				invoice.setIssn(journal.getIssn());
				invoice.setJournalTitle(journal.getJournalTitle());
				invoice.setCurrencySymbol(issuePriceArray[0].trim());
				invoice.setEditorInChief(journal.getEditorInChiefList());
				invoice.setPrice(Float.valueOf(issuePriceArray[1].trim()));
				invoice.setCategoryId(subTypeId);
				invoice.setInvoiceDate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
				if (StringUtils.isEmpty(invoiceNo) || "undefined".equals(invoiceNo)) {
					invoiceNo = journalService.generateProfomaInvoiceNo(invoice);
				} else {
					invoice.setInvoiceNo(invoiceNo);
					journalService.saveProfomaInvoice(invoice);
				}

				setAjaxResponse(invoice);
			}
		} catch (Exception e) {
			getLogger().error("Class: PublicationAction   Method: generateProforma() " + e);
		}
		return SUCCESS;

	}

	@Action(value = "reprints", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/reprints.ftl") })
	public String reprints() {

		HttpServletRequest request = getRequest();

		String page = request.getParameter("page");
		request.setAttribute("page", page);

		String jCode = request.getParameter("jCode");
		if (!jCode.equals("all")) {
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			request.setAttribute("journal", journalDetails);
			request.setAttribute("jCode", jCode);

			List<String> volumeYears = journalService.getVolumeYears(jCode);
			request.setAttribute("volumeYears", volumeYears);
			
			Long journalId = journalDetails.getJournalId(); 
			String disclimerValue= journalService.getDisclimerValue(journalId);
			request.setAttribute("disclimer", disclimerValue);
			
		    //JAYPEE-1674 
			List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
					journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
			String mUser = "mUser";
			String desktopUser = "desktopUser";
			if (request.getHeader("User-Agent").contains("Mobi")) {
				request.setAttribute("mUser", mUser);
			} else {
				request.setAttribute("desktopUser", desktopUser);
			}
			request.setAttribute("listAdvertisementImages", listAdvertisementImages);

			fetchSocietyLogo(journalDetails.getJournalId());
			fetchCommonDetails(request, journalDetails);
		} else {
			List<Journal> journals = journalService.getJournalSideList();
			request.setAttribute("journals", journals);
		}

		return SUCCESS;
	}

	public String orderReprints() {

		HttpServletRequest request = getRequest();

		JournalOrder journalOrder = new JournalOrder();
		journalOrder.setName(request.getParameter("name"));
		journalOrder.setEmail(request.getParameter("email"));
		journalOrder.setVolume(request.getParameter("volume"));

		journalOrder.setIssue(StringUtils.join(request.getParameterValues("issueList"), ", "));
		if (request.getParameter("journalList") != null) {
			journalOrder.setJournalOrderId(Long.parseLong(request.getParameter("journalList")));
		}
		if (request.getParameter("journalId") != null) {
			journalOrder.setJournalOrderId(Long.parseLong(request.getParameter("journalId")));
		} else {
			journalOrder.setJournalOrderId(0L);
		}
		if (request.getParameter("ipaddress") != null) {
			journalOrder.setIpaddress(request.getParameter("ipaddress"));
		} else {
			journalOrder.setIpaddress("0.0.0.0");
		}
		journalOrder.setNoOfCopies(request.getParameter("quantity"));
		journalOrder.setPhoneNumber(request.getParameter("phone"));
		journalOrder.setAddress1(request.getParameter("address1"));
		journalOrder.setAddress2(request.getParameter("address2"));
		journalOrder.setRemarks(request.getParameter("remarks"));
		journalOrder.setTrackType("reprint".equals(request.getParameter("pageType")) ? "REPRINTS" : "HARDCOPY");
		String pType = request.getParameter("pageType");
		try {
			Properties properties = getMailProperties();

			long a = iBrowseService.saveTrackOrder(journalOrder, journalOrder.getTrackType());
			if (a != 0) {
				String subject = "reprint".equals(request.getParameter("pageType")) ? "Order Reprints" : "Hard Copy";
				journalOrder.setOrderNumber(a);
				// Customer Service

				if ("reprint".equals(request.getParameter("pageType"))) {
					String customerServiceTemplateName = "customerServiceTemplate.ftl";
					Map<String, Object> model = new HashMap<>();
					model.put("orderName", journalOrder.getName());
					model.put("orderEmail", journalOrder.getEmail());
					model.put("orderPhone", journalOrder.getPhoneNumber());
					model.put("journalName", request.getParameter("journalName"));
					model.put("domainLink", getHomePageUrl());

					getMailEngine().sendEmail(properties, getAppFromEmail(), appSubscriptionEmail, subject, customerServiceTemplateName, model);

					// Customer
					String customerTemplateName = "customerTemplate.ftl";
					Map<String, Object> model1 = new HashMap<>();
					model1.put("orderName", journalOrder.getName());
					getMailEngine().sendEmail(properties, getAppFromEmail(), journalOrder.getName() + "<" + journalOrder.getEmail() + ">", subject, customerTemplateName, model1);
				} else {
					SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
					String customerServiceTemplateName = "hardCopyCustomerServiceTemplate.ftl";
					Map<String, Object> model = new HashMap<>();
					model.put("journalOrder", journalOrder);
					model.put("clientIp", (sto != null && StringUtils.isNotBlank(sto.getIpAddr())) ? sto.getIpAddr() : journalOrder.getIpaddress());
					model.put("journalName", request.getParameter("journalName"));
					model.put("orderDate", LocalDate.now());
					model.put("domainLink", getHomePageUrl());

					getMailEngine().sendEmail(properties, getAppFromEmail(), appSubscriptionEmail, subject, customerServiceTemplateName, model);

					// Customer
					String customerTemplateName = "hardCopyCustomerTemplate.ftl";
					Map<String, Object> model1 = new HashMap<>();
					model1.put("journalOrder", journalOrder);
					model1.put("journalName", request.getParameter("journalName"));
					model1.put("orderDate", LocalDate.now());
					model1.put("domainLink", getHomePageUrl());
					getMailEngine().sendEmail(properties, getAppFromEmail(), journalOrder.getName() + "<" + journalOrder.getEmail() + ">", subject, customerTemplateName, model1);
				}
				setMessageString(journalOrder.getTrackType());
				setPageType(pType);
			} else {
				setMessageString("unsuccessfull");
				setPageType(pType);
			}

		} catch (Exception e) {
			getLogger().error("Class: PublicationAction   Method: orderReprints() " + e);
			setMessageString("unsuccessfull");
			setPageType(pType);

		}
		return SUCCESS;

	}

	@Action(value = "rights", interceptorRefs = { @InterceptorRef("journalDomainCheck") }, results = { @Result(name = "success", type = "freemarker", location = "ftl/rights.ftl") })
	public String rights() {
		HttpServletRequest request = getRequest();

		String jCode = request.getParameter("jCode");
		if (!jCode.equals("all")) {
			Journal journalDetails = journalService.getJournalDetailByCode(jCode);
			request.setAttribute("journal", journalDetails);
			request.setAttribute("jCode", jCode);

			List<String> volumeYears = journalService.getVolumeYears(jCode);
			request.setAttribute("volumeYears", volumeYears);
			
			Long journalId = journalDetails.getJournalId(); 
			String disclimerValue= journalService.getDisclimerValue(journalId);
			request.setAttribute("disclimer", disclimerValue);
			
			//JAYPEE-1674
			List<AdvertisementImages> listAdvertisementImages = iBrowseService.getAllAdvertisementImages(getPublisherCode(),
					journalDetails.getJournalCode(), getUseAWSS3(), getCloudfrontURL());
			String mUser = "mUser";
			String desktopUser = "desktopUser";
			if (request.getHeader("User-Agent").contains("Mobi")) {
				request.setAttribute("mUser", mUser);
			} else {
				request.setAttribute("desktopUser", desktopUser);
			}
			request.setAttribute("listAdvertisementImages", listAdvertisementImages);

			fetchSocietyLogo(journalDetails.getJournalId());
			fetchCommonDetails(request, journalDetails);
		} else {
			List<Journal> journals = journalService.getJournalSideList();
			request.setAttribute("journals", journals);

		}

		return SUCCESS;

	}

	public String rightsPer() {

		HttpServletRequest request = getRequest();

		JournalOrder journalOrder = new JournalOrder();
		journalOrder.setName(request.getParameter("name"));
		journalOrder.setEmail(request.getParameter("email"));
		journalOrder.setVolume(request.getParameter("volume"));
		journalOrder.setIssue(StringUtils.join(request.getParameterValues("issueList"), ", "));
		if (request.getParameter("journalList") != null) {
			journalOrder.setJournalOrderId(Long.parseLong(request.getParameter("journalList")));
		} else {
			if (request.getParameter("journalId") != null) {
				journalOrder.setJournalOrderId(Long.parseLong(request.getParameter("journalId")));
			} else {
				journalOrder.setJournalOrderId(0L);
			}

		}
		journalOrder.setArticleTitle(request.getParameter("atitle"));
		journalOrder.setAuthorName(request.getParameter("aname"));
		journalOrder.setPurpose(request.getParameter("purpose"));
		journalOrder.setPhoneNumber(request.getParameter("phone"));
		journalOrder.setAddress1(request.getParameter("address1"));
		journalOrder.setAddress2(request.getParameter("address2"));
		journalOrder.setRemarks(request.getParameter("remarks"));
		journalOrder.setTrackType("RIGHTS");
		try {

			long a = iBrowseService.saveTrackOrder(journalOrder, "RIGHTS");

			if (a != 0) {

				Properties properties = getMailProperties();

				// Customer Service
				String customerServiceTemplateName = "customerServiceTemplate.ftl";
				Map<String, Object> model = new HashMap<>();
				model.put("orderName", journalOrder.getName());
				model.put("orderEmail", journalOrder.getEmail());
				model.put("orderPhone", journalOrder.getPhoneNumber());
				model.put("journalName", request.getParameter("journalName"));
				model.put("domainLink", getHomePageUrl());
				getMailEngine().sendEmail(properties, getAppFromEmail(), appRightEmail, "Rights and Permission", customerServiceTemplateName, model);

				// Customer
				String customerTemplateName = "customerTemplate.ftl";
				Map<String, Object> model1 = new HashMap<>();
				model1.put("orderName", journalOrder.getName());
				getMailEngine().sendEmail(properties, getAppFromEmail(), journalOrder.getName() + "<" + journalOrder.getEmail() + ">", "Rights and Permission", customerTemplateName, model1);

				setMessageString("successfull");
			} else {
				setMessageString("unsuccessfull");
			}

		} catch (

		Exception e) {
			getLogger().error("Class: BrowseAction   Method: rightsPer() " + e);
			setMessageString("unsuccessfull");
		}

		return SUCCESS;
	}

	private void fetchSocietyLogo(Long journalId) {
		Society societyData = journalService.getPrimarySocietyDetails(journalId);
		if (societyData != null) {
			if (StringUtils.isNotEmpty(societyData.getSocietyLogo())) {
				getRequest().setAttribute("societyLogo", ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.SOCIETY.getFolderName(), getUseAWSS3(), getCloudfrontURL()) + societyData.getSocietyLogo());
			}
		}
	}

	public String fetchVolumeList() {
		HttpServletRequest request = getRequest();
		Long journalId = StringUtils.isNotBlank(request.getParameter("journalId")) ? Long.valueOf(request.getParameter("journalId")) : 0L;
		setVolumeList(journalService.fetchVolumeList(journalId));
		return SUCCESS;
	}

	private void fetchCommonDetails(HttpServletRequest request, Journal journalDetails) {
		Long journalId = journalDetails.getJournalId();

		Map<String, String> journalSettingMap = journalService.getJournalSettings(journalId);
		request.setAttribute("journalSettingMap", journalSettingMap);

		if (StringUtils.isNotBlank(journalSettingMap.get("overview"))) {
			request.setAttribute("shortOverview", ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(journalSettingMap.get("overview")), 100, ' ', ' ', " "));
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

}