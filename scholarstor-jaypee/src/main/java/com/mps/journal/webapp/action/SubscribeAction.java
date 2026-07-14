package com.mps.journal.webapp.action;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.InterceptorRefs;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.model.CountryDTO;
import com.mps.common.model.User;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.IJournalSubscriptionService;
import com.mps.common.webapp.action.BaseAction;
import com.mps.common.webapp.util.ScholarStorUtilities;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionDetailDTO;

@InterceptorRefs(value = { @InterceptorRef(value = "cacheControl"), @InterceptorRef("defaultStack") })
public class SubscribeAction extends BaseAction {

	private static final long serialVersionUID = 513310259554617381L;

	private int inputSubsDuration;
	private String inputSubscriptionType;
	private String countryCode;

	@Autowired
	private IJournalSubscriptionService subscriptionService;

	@Autowired
	private IBrowseService iBrowseService;

	private final HttpServletRequest request = ServletActionContext.getRequest();
	private HttpSession session;
	// Fetch Country Drop down data
	private List<CountryDTO> countryDTOList;
	private SubscriptionDetailDTO subscriptionDetailDTO;
	private SubscriptionDTO journalSubsciptionDTO;

	@Action(value = "userSubscribe", results = { @Result(name = "success", type = "freemarker", location = "ftl/subscription/subscription.ftl"), @Result(name = ERROR, type = "redirectAction", location = "publications") })
	public String getSubscription() {
		session = request.getSession(false);
		String journalCode = getJournalCode(request.getParameter("jcode"));
		String countryCode = getCountry(journalCode);
		// fetch Type Drop down
		Map<String, List<SubscriptionDTO>> subscriptionTypeDTO = subscriptionService.getSubscriptionTypeDTO(journalCode, countryCode);
		subscriptionDetailDTO = (SubscriptionDetailDTO) session.getAttribute("subscriptionDetailDTO");

		if (subscriptionDetailDTO == null || subscriptionDetailDTO.getCountryDTOList() == null) {
			subscriptionDetailDTO = new SubscriptionDetailDTO();

			countryDTOList = subscriptionService.setCountryDetail();

			subscriptionDetailDTO.setCountryDTOList(countryDTOList);

		}

		inputSubsDuration = getSubscriptionDuration(subscriptionTypeDTO);
		inputSubscriptionType = getSubscriptionType(subscriptionTypeDTO);
		journalSubsciptionDTO = subscriptionService.getSubscriptionDetails(journalCode, countryCode, inputSubscriptionType, inputSubsDuration);

		subscriptionDetailDTO.setSubscriptionTypeDTO(subscriptionTypeDTO);
		/*
		 * journalList = subscriptionService.getJournalDetails(String
		 * .valueOf(journalSubsciptionDTO.getPublisherId()));
		 * 
		 * subscriptionDetailDTO.setJournalList(journalList);
		 */
		subscriptionDetailDTO.setJournalSubsciptionDTO(journalSubsciptionDTO);
		session.setAttribute("subscriptionDetailDTO", subscriptionDetailDTO);

		StringBuilder journalLogo = new StringBuilder(FILE_SEP);
		if (journalSubsciptionDTO != null) {
			journalLogo.append(journalSubsciptionDTO.getPublisher().getPublisherCode());
			journalLogo.append(FILE_SEP).append("journals").append(FILE_SEP);
			journalLogo.append(journalSubsciptionDTO.getJournalCode());
			journalLogo.append(FILE_SEP);
			journalLogo.append(journalSubsciptionDTO.getPublisher().getPublisherCode());
			journalLogo.append("-");
			journalLogo.append(journalSubsciptionDTO.getJournalCode());
			journalLogo.append(".jpg");
		}
		request.setAttribute("journalLogo", journalLogo.toString());

		User user = ScholarStorUtilities.getUser(getRequest());
		getRequest().setAttribute("User", user);

		Map<String, String> staticPageMap = iBrowseService.getStaticPagesMap();
		request.setAttribute("staticPageMap", staticPageMap);

		return SUCCESS;
	}

	private String getJournalCode(String jcode) {
		String journalCode = jcode;
		if (StringUtils.isEmpty(journalCode)) {
			subscriptionDetailDTO = (SubscriptionDetailDTO) session.getAttribute("subscriptionDetailDTO");

			journalSubsciptionDTO = subscriptionDetailDTO.getJournalSubsciptionDTO();
			if (journalSubsciptionDTO == null) {
				return ERROR;
			}
			journalCode = journalSubsciptionDTO.getJournalCode();
		}
		return journalCode;
	}

	private String getCountry(String journalCode) {
		String countryCode = getRequest().getParameter("countryCode");
		if (countryCode != null) {
			journalSubsciptionDTO.setCountryCode(countryCode);
		}
		if (StringUtils.isEmpty(countryCode) && subscriptionDetailDTO != null) {
			journalSubsciptionDTO = subscriptionDetailDTO.getJournalSubsciptionDTO();
			countryCode = journalSubsciptionDTO.getCountryCode();
		}
		return countryCode;
	}

	private int getSubscriptionDuration(Map<String, List<SubscriptionDTO>> subscriptionDurationDTO) {
		int duration = inputSubsDuration;
		if (duration == 0) {

			duration = subscriptionDetailDTO.getJournalSubsciptionDTO() != null ? subscriptionDetailDTO.getJournalSubsciptionDTO().getDuration() : 0;
			if (duration == 0) {
				Iterator<String> subsDur = subscriptionDurationDTO.keySet().iterator();
				while (subsDur.hasNext()) {
					duration = subscriptionDurationDTO.get(subsDur.next().toString()).get(0).getDuration();
					break;
				}
			}
		}
		return duration;
	}

	private String getSubscriptionType(Map<String, List<SubscriptionDTO>> subscriptionTypeDTO) {
		String type = inputSubscriptionType;
		if (StringUtils.isEmpty(type)) {
			type = subscriptionDetailDTO.getJournalSubsciptionDTO() != null ? subscriptionDetailDTO.getJournalSubsciptionDTO().getSubscriptionCategory() : null;
			if (StringUtils.isEmpty(type)) {
				Iterator<String> subsDur = subscriptionTypeDTO.keySet().iterator();
				while (subsDur.hasNext()) {
					type = subscriptionTypeDTO.get(subsDur.next().toString()).get(0).getSubscriptionCategory();
					break;
				}
			}
		}
		return type;
	}

	public int getInputSubsDuration() {
		return inputSubsDuration;
	}

	public void setInputSubsDuration(int inputSubsDuration) {
		this.inputSubsDuration = inputSubsDuration;
	}

	public String getInputSubscriptionType() {
		return inputSubscriptionType;
	}

	public void setInputSubscriptionType(String inputSubscriptionType) {
		this.inputSubscriptionType = inputSubscriptionType;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

}
