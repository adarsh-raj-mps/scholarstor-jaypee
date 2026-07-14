package com.mps.common.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.book.model.Book;
import com.mps.book.service.BookService;
import com.mps.common.Constants;
import com.mps.common.dao.CollectionDAO;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.GenericArtifact;
import com.mps.common.service.CollectionService;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.journal.model.Journal;
import com.mps.journal.service.JournalService;

@Service("collectionService")
public class CollectionServiceImpl implements CollectionService {

	private static final Logger log = LogManager.getLogger(CollectionServiceImpl.class);

	@Autowired
	private CollectionDAO collectionDAO;

	@Resource
	JournalService journalService;

	@Autowired
	private BookService bookService;

	@Override
	public Map<String, ArtifactCollection> getCollectionMap(String publisherCode, String useAWSS3, String cloudFrontUrl) {
		Map<String, ArtifactCollection> artifactCollectionMap = null;
		List<ArtifactCollection> artifactCollectionList = null;

		try {
			artifactCollectionList = collectionDAO.getArtifactCollectionList(publisherCode);
			if (CollectionUtils.isNotEmpty(artifactCollectionList)) {
				artifactCollectionMap = new HashMap<>();
				for (ArtifactCollection artifactCollection : artifactCollectionList) {
					if (StringUtils.isNotBlank(artifactCollection.getCollectionLogo())) {
						artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudFrontUrl));
					}
					artifactCollectionMap.put(artifactCollection.getCollectionTitle(), artifactCollection);
				}
			}
		} catch (Exception e) {
			log.error("Class CollectionServiceImpl: getCollectionMap " + e.getMessage());
		}

		return artifactCollectionMap;
	}

	@Override
	public ArtifactCollection getCollectionDetails(Long collectionId, String useAWSS3, String cloudFrontUrl) {
		ArtifactCollection artifactCollection = null;
		try {
			artifactCollection = collectionDAO.getCollectionDetails(collectionId);
			if (artifactCollection != null && StringUtils.isNotEmpty(artifactCollection.getCollectionLogo())) {
				artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudFrontUrl));
			}
		} catch (Exception e) {
			log.error("Class CollectionServiceImpl: getCollectionDetailsByCode() " + e.getMessage());
		}
		return artifactCollection;
	}

	@Override
	public List<GenericArtifact> getCollectionContent(Long collectionId, String type, String useAWSS3, String cloudFrontUrl) {
		List<GenericArtifact> artifactList = new ArrayList<>();
		try {

			if (Constants.INFO_TYPE_JOURNAL.equals(type) || Constants.INFO_TYPE_MIXED.equals(type)) {
				List<Journal> journals = journalService.getJournalByCollection(collectionId, useAWSS3, cloudFrontUrl);
				if (CollectionUtils.isNotEmpty(journals)) {
					journals.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> artifactList));
				}
			}

			if (Constants.INFO_TYPE_PROCEEDING.equals(type) || Constants.INFO_TYPE_MIXED.equals(type)) {
				List<Journal> proceedings = journalService.getJournalByCollection(collectionId, useAWSS3, cloudFrontUrl, Constants.PUB_TYPE_PROCEEDING);
				if (CollectionUtils.isNotEmpty(proceedings)) {
					proceedings.stream().map(Journal::journalToArtifact).collect(Collectors.toCollection(() -> artifactList));
				}
			}

			if (Constants.INFO_TYPE_BOOK.equals(type) || Constants.INFO_TYPE_MIXED.equals(type)) {
				List<Book> books = bookService.getBookByCollection(collectionId, 0, useAWSS3, cloudFrontUrl);
				if (CollectionUtils.isNotEmpty(books)) {
					books.stream().map(Book::bookToArtifact).collect(Collectors.toCollection(() -> artifactList));
				}
			}
		} catch (Exception e) {
			log.error("CollectionServiceImpl.getCollectionContent() : " + e);
		}
		return artifactList;
	}

	@Override
	public ArtifactCollection getCollectionDetailsById(Long collectionId, String useAWSS3, String cloudfrontURL) {
		ArtifactCollection artifactCollection = null;
		try {
			artifactCollection = collectionDAO.getCollectionDetailsById(collectionId);
			if (artifactCollection != null && StringUtils.isNotEmpty(artifactCollection.getCollectionLogo())) {
				artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudfrontURL));
			}
		} catch (Exception e) {
			log.error("Class CollectionServiceImpl: getCollectionDetailsById() " + e.getMessage());
		}
		return artifactCollection;
	}

	@Override
	public ArtifactCollection getCollectionDetailsByCode(String publisherCode, String collectionCode, String useAWSS3, String cloudfrontURL) {
		ArtifactCollection artifactCollection = null;
		try {
			artifactCollection = collectionDAO.getCollectionDetailsByCode(collectionCode, publisherCode);
			if (artifactCollection != null && StringUtils.isNotEmpty(artifactCollection.getCollectionLogo())) {
				artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudfrontURL));
			}
		} catch (Exception e) {
			log.error("Class CollectionServiceImpl: getCollectionDetailsByCode() " + e.getMessage());
		}
		return artifactCollection;
	}

	@Override
	public ArtifactCollection getCollectionDetailsByArtifactId(String artifactType, Long artifactId, String useAWSS3, String cloudfrontURL) {

		ArtifactCollection artifactCollection = collectionDAO.getCollectionDetailsByArtifactId(artifactType, artifactId);
		if (artifactCollection != null && StringUtils.isNotEmpty(artifactCollection.getCollectionLogo())) {
			artifactCollection.setCollectionLogo(ScholarStorResourceAccessUtil.getCollectionLogoUrl(artifactCollection, useAWSS3, cloudfrontURL));
		}

		return artifactCollection;
	}

}
