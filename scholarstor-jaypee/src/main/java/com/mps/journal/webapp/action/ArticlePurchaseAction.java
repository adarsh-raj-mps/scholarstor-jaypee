package com.mps.journal.webapp.action;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.InterceptorRefs;
import org.apache.struts2.convention.annotation.Result;

import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.action.BaseAction;
import com.mps.journal.model.SubscriptionDTO;
import com.mps.journal.model.SubscriptionDetailDTO;

@InterceptorRefs(value = { @InterceptorRef(value = "cacheControl"), @InterceptorRef("defaultStack") })
public class ArticlePurchaseAction extends BaseAction {
	private static final long serialVersionUID = 4577118693199402961L;

	private int inputArticlePurchaseDuration;
	private String inputArticlePurchaseType;
	private String countryCode;

	private final HttpServletRequest request = ServletActionContext.getRequest();
	private SubscriptionDetailDTO subscriptionDetailDTO;

	@Action(value = "userArticlePurchase", results = { @Result(name = "success", type = "freemarker", location = "ftl/journal/articleBrowse.ftl"), @Result(name = ERROR, type = "redirectAction", location = "publications") })
	public String userArticlePurchase() {

		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		subscriptionDetailDTO = sto.getSubscriptionDetailDTO();

		inputArticlePurchaseType = getArticlePurchaseType(subscriptionDetailDTO.getArticlePurchaseTypeDTO());
		inputArticlePurchaseDuration = getArticlePurchaseDuration(subscriptionDetailDTO.getArticlePurchaseTypeDTO());

		/*SubscriptionDTO articlePurchaseDTO = articlePurchaseService.getArticleDetails(inputArticlePurchaseType, inputArticlePurchaseDuration, subscriptionDetailDTO.getArticlePurchaseDTO(), sto.getResourceBean());
		subscriptionDetailDTO.setArticlePurchaseDTO(articlePurchaseDTO);*/

		return SUCCESS;

	}

	private int getArticlePurchaseDuration(Map<String, List<SubscriptionDTO>> articlePurchaseDurationDTO) {
		int duration = inputArticlePurchaseDuration;
		if (duration == 0) {

			duration = subscriptionDetailDTO.getArticlePurchaseDTO() != null ? subscriptionDetailDTO.getArticlePurchaseDTO().getDuration() : 0;
			if (duration == 0) {
				Iterator<String> subsDur = articlePurchaseDurationDTO.keySet().iterator();
				while (subsDur.hasNext()) {
					duration = articlePurchaseDurationDTO.get(subsDur.next().toString()).get(0).getDuration();
					break;
				}
			}
		}
		return duration;
	}

	private String getArticlePurchaseType(Map<String, List<SubscriptionDTO>> articlePurchaseTypeDTO) {
		String type = inputArticlePurchaseType;
		if (StringUtils.isEmpty(type)) {
			type = subscriptionDetailDTO.getArticlePurchaseDTO() != null ? subscriptionDetailDTO.getArticlePurchaseDTO().getPriceType() : null;
			if (StringUtils.isEmpty(type)) {
				Iterator<String> subsDur = articlePurchaseTypeDTO.keySet().iterator();
				while (subsDur.hasNext()) {
					type = articlePurchaseTypeDTO.get(subsDur.next().toString()).get(0).getPriceType();
					break;
				}
			}
		}
		return type;
	}

	public int getInputArticlePurchaseDuration() {
		return inputArticlePurchaseDuration;
	}

	public void setInputArticlePurchaseDuration(int inputArticlePurchaseDuration) {
		this.inputArticlePurchaseDuration = inputArticlePurchaseDuration;
	}

	public String getInputArticlePurchaseType() {
		return inputArticlePurchaseType;
	}

	public void setInputArticlePurchaseType(String inputArticlePurchaseType) {
		this.inputArticlePurchaseType = inputArticlePurchaseType;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

}
