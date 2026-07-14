package com.mps.common.webapp.action;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;

import com.mps.common.Constants;
import com.mps.common.enums.ImagePathFolderName;
import com.mps.common.model.EventSeminar;
import com.mps.common.util.GoogleIndexingNonDoiAndJCodeValidation;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

public class EventSeminarAction extends BaseAction {
	private static final long serialVersionUID = -8724229406222117170L;

	@Action(value = "events", results = { @Result(name = "success", type = "freemarker", location = "ftl/events/events.ftl") })
	public String showEvents() {
		HttpServletRequest request = getRequest();
		//SCHOLARSTOR-1224 JAYPEE-396 > SBV Journals Google Indexing
		HttpServletResponse response = getResponse();
	   if(GoogleIndexingNonDoiAndJCodeValidation.urlValidateAllExceptMainJournal(request, response, getLogger(),"events","EventSeminarAction.java","showEvents()")==null) {
	   return null;
	   }
	   String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.EVENTS.getFolderName(), getUseAWSS3(), getCloudfrontURL());
		List<EventSeminar> eventsList = iBrowseService.getEventSeminer(getPublisherCode(), Constants.EVENT_TYPE_EVENT, Constants.EVENT_FOR_JAYPEE, 0);
		List<EventSeminar> upcomingEvents = new ArrayList<>();
		List<EventSeminar> pastEvents = new ArrayList<>();

		if (eventsList != null) {
			eventsList.stream().forEach(event -> {
				event.setStart(LocalDateUtil.formatDateTime(event.getStartDate(), dateFormat));
				event.setEnd(LocalDateUtil.formatDateTime(event.getEndDate(), dateFormat));
				if (!StringUtils.isEmpty(event.getImageName())) {
					event.setImageName(baseStaticPath + event.getImageName());
				}
			});

			upcomingEvents = eventsList.stream().filter(event -> LocalDateTime.now().compareTo(event.getStartDate()) < 0).collect(Collectors.toList());
			pastEvents = eventsList.stream().filter(event -> LocalDateTime.now().compareTo(event.getStartDate()) >= 0).collect(Collectors.toList());
		}

		request.setAttribute("upcomingEvents", upcomingEvents);
		request.setAttribute("eventsList", pastEvents);

		/*savePropertiesInSession(request);
		fetchCommonData(request);*/

		return SUCCESS;

	}

	@Action(value = "upcomingConference", results = { @Result(name = "success", type = "freemarker", location = "ftl/events/upcomingConference.ftl") })
	public String upcomingConference() {
		String baseStaticPath = ScholarStorResourceAccessUtil.getImagePrefixUrl(getPublisherCode(), ImagePathFolderName.EVENTS.getFolderName(), getUseAWSS3(), getCloudfrontURL());
		List<EventSeminar> conferenceList = iBrowseService.getEventSeminer(getPublisherCode(), Constants.EVENT_TYPE_CONFERENCE, Constants.JOURNALS_FOLDER, 0);
		conferenceList.stream().forEach(conference -> {
			conference.setStart(LocalDateUtil.formatDateTime(conference.getStartDate(), dateFormat));
			conference.setEnd(LocalDateUtil.formatDateTime(conference.getEndDate(), dateFormat));
			if (!StringUtils.isEmpty(conference.getImageName())) {
				conference.setImageName(baseStaticPath + conference.getImageName());
			}
		});

		getRequest().setAttribute("conferenceList", conferenceList);

		return SUCCESS;

	}

}
