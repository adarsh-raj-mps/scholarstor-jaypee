package com.mps.guiderm.service.Impl;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.book.dao.BookDao;
import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.dao.ReaderAnnotationDAO;
import com.mps.common.dao.ReaderNotesDAO;
import com.mps.common.model.ImageBank;
import com.mps.guiderm.service.GuidermBrowseService;

@Service("guidermBrowseService")
public class GuidermBrowseServiceImpl implements GuidermBrowseService {

	private static final Logger log = LogManager.getLogger( GuidermBrowseServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Autowired
	private BookDao bookDao;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	ReaderNotesDAO readerNotesDAO;

	@Autowired
	ReaderAnnotationDAO readerAnnotationDAO;

	// Image Bank Changes 
	@Override
	public List<ImageBank> getImageList(String publisherCode, String category, String contentType, String useAWSS3, String cloudFrontUrl, int startCount, int itemPerPage, String sortByColumn, String childCategory) {
		List<ImageBank> imageList = bookDao.getAllCiplaImages(publisherCode, category, contentType, startCount, itemPerPage, sortByColumn, childCategory);
		if(CollectionUtils.isNotEmpty(imageList)) {
		imageList.stream().forEach(imagebank -> {
			if(imagebank.getCaption().indexOf("<inlinemediaobject>") > -1) {
				imagebank.setCaption(imagebank.getCaption().substring(0, imagebank.getCaption().indexOf("<inlinemediaobject>")));
			}
			imagebank.setImageLogo(ScholarStorBookResourceAccessUtil.getImageLogoUrl(imagebank, useAWSS3, cloudFrontUrl));
			});
		}
		log.debug("Guiderm getImageList------------------------------->");
		return imageList;
	}

	@Override
	public Integer getCiplaImagesCount(String publisherCode, String category, String contentType, String childCategory) {
		return bookDao.getAllCiplaImagesCount(publisherCode, category, contentType, childCategory);
	}
	
	@Override
	public List<String> getAllGuidermKewords(String category) {
		try {
			return iSubjectCategoryDAO.getAllCiplaKeywords(category);
		} catch (Exception e) {
			log.error("BookService.getAllBookSubjects() : " + e);
		}
		return null;
	}

	/*
	 * @Override public List<String> getAllSpecialitiesList() { try { return
	 * iSubjectCategoryDAO.getAllSpecialitiesList(); } catch (Exception e) {
	 * log.error("BookService.getAllBookSubjects() : " + e); } return null; }
	 */
	
}