package com.mps.common.service;

import java.util.List;
import java.util.Map;

import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.GenericArtifact;

public interface CollectionService {

	Map<String, ArtifactCollection> getCollectionMap(String publisherCode, String useAWSS3, String cloudFrontUrl);

	ArtifactCollection getCollectionDetails(Long collectionId, String useAWSS3, String cloudFrontUrl);

	ArtifactCollection getCollectionDetailsById(Long collectionId, String useAWSS3, String cloudfrontURL);

	ArtifactCollection getCollectionDetailsByCode(String publisherCode, String collectionCode, String useAWSS3, String cloudfrontURL);

	List<GenericArtifact> getCollectionContent(Long collectionId, String type, String useAWSS3, String cloudFrontUrl);

	ArtifactCollection getCollectionDetailsByArtifactId(String contentType, Long bookId, String useAWSS3, String cloudfrontURL);

}
