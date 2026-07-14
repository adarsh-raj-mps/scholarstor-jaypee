package com.mps.cases.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.cases.dao.CaseDao;
import com.mps.cases.dao.OSCEsDao;
import com.mps.cases.model.BookCase;
import com.mps.cases.model.BookOSCEs;
import com.mps.cases.service.OSCEsService;
import com.mps.common.Constants;
import com.mps.common.dao.ISubjectCategoryDAO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.ScholarStorUtilities;

@Service("oscesService")
class OSCEsServiceImpl implements OSCEsService{
	private static final Logger log = LogManager.getLogger(OSCEsServiceImpl.class);

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${cache.enabled}")
	private boolean cacheEnabled;

	@Value("${home.page.url}")
	private String staticUrl;

	@Autowired
	private ISubjectCategoryDAO iSubjectCategoryDAO;

	@Autowired
	private OSCEsDao oscesDAO;

	@Override
	public List<BookOSCEs> getOscessList(String publisherCode, String useAWSS3, String cloudfrontURL, int startCount,int itemPerPage, String sortByColumn, Long taxonomyId, SessionTrackingObject sto) {	
		List<BookOSCEs> oscesList = oscesDAO.getAllOSCEs(publisherCode, startCount, itemPerPage, sortByColumn, taxonomyId,sto);

		oscesList.stream().forEach(osces -> {
				osces.setDescription(ScholarStorUtilities.abbreviateStringByCharacters(ScholarStorUtilities.html2text(osces.getDescription()), 350, ' ', ' ', Constants.ELLIPSIS));
			});

			return oscesList;
		}

	@Override
	public int getOscesCount(String publisherCode, Long taxonomyId, SessionTrackingObject sto) {
		return oscesDAO.getOSCEsCount(publisherCode, taxonomyId,sto);
	}

	@Override
	public BookOSCEs getOSCEsDetails(Long bookOSCEsId, String publisherCode, String useAWSS3, String cloudfrontURL,
			String isbn) {
		BookOSCEs osces = null;
		try {
			osces = oscesDAO.getOscesDetails(bookOSCEsId, publisherCode, isbn);

		} catch (Exception e) {
			log.error("Error BookOSCEsServiceImpl : getOSCEsDetails " + e.getMessage());
		}

		return osces;
	}

	@Override
	public BookOSCEs getOSCEsKeys(Long bookOSCEsId) {
		BookOSCEs osces = null;
		try {
			osces = oscesDAO.getOscesKeys(bookOSCEsId);

		} catch (Exception e) {
			log.error("Error BookOscesServiceImpl : getOSCEsKeys " + e.getMessage());
		}

		return osces;
	}

	@Override
	public int getOsceCount() {
	    return oscesDAO.getOsceCount();
	}
	
}
