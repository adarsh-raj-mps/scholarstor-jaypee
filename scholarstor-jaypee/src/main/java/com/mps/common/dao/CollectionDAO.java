package com.mps.common.dao;

import java.util.List;

import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.SessionTrackingObject;

public interface CollectionDAO {

	List<ArtifactCollection> getArtifactCollectionList(String publisherCode);

	ArtifactCollection getCollectionDetailsById(Long collectionId);

	ArtifactCollection getCollectionDetailsByCode(String collectionCode, String publisherCode);

	ArtifactCollection getCollectionDetails(Long collectionId);

	List<ArtifactCollection> getBookSeriesList(SessionTrackingObject sto);

	ArtifactCollection getCollectionDetailsByArtifactId(String artifactType, Long artifactId);

	List<ArtifactCollection> getCiplaBookSeriesList(String category);

	ArtifactCollection getCiplaCollectionDetailsById(Long collectionId, String category);

}
