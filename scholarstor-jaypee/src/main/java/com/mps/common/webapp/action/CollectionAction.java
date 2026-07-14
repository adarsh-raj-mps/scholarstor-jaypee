package com.mps.common.webapp.action;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;

import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.GenericArtifact;
import com.mps.common.service.CollectionService;

public class CollectionAction extends BaseAction {
	private static final long serialVersionUID = 2127503960458740802L;

	@Autowired
	private transient CollectionService collectionService;

	@Action(value = "collections", results = { @Result(name = SUCCESS, type = "freemarker", location = "ftl/collection/collections.ftl") })
	public String fetchCollections() {
		HttpServletRequest request = getRequest();

		Map<String, ArtifactCollection> collectionMap = collectionService.getCollectionMap(getPublisherCode(), getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("collectionMap", collectionMap);

		return SUCCESS;
	}

	@Action(value = "collectionBrowse", results = { @Result(name = SUCCESS, location = "ftl/collection/collectionBrowse.ftl") })
	public String collectionsBrowse() {
		return SUCCESS;
	}

	@Action(value = "collectionContent", results = { @Result(name = SUCCESS, location = "ftl/collection/collectionDetails.ftl") })
	public String collectionDetails() {

		HttpServletRequest request = getRequest();

		String collectionCode = request.getParameter("code");
		String collectionType = request.getParameter("type");

		ArtifactCollection artifactCollection = collectionService.getCollectionDetailsByCode(getPublisherCode(), collectionCode, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("artifactCollection", artifactCollection);

		List<GenericArtifact> artifactList = collectionService.getCollectionContent(artifactCollection.getCollectionId(), collectionType, getUseAWSS3(), getCloudfrontURL());
		request.setAttribute("artifactList", artifactList);

		return SUCCESS;
	}
}