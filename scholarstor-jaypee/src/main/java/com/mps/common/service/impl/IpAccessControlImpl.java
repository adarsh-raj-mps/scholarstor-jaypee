package com.mps.common.service.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.w3c.dom.ranges.RangeException;

import com.mps.common.Constants;
import com.mps.common.dao.ISubscriptionDao;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.model.Institute;
import com.mps.common.service.AccessControl;
import com.mps.journal.model.Subscription;

@Service("accessControl")
public class IpAccessControlImpl implements AccessControl {

	private static final Logger log = LogManager.getLogger(IpAccessControlImpl.class);
	@Autowired
	private InstituteDAO insDao;
	@Autowired
	private ISubscriptionDao sDao;

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${use.aws.s3}")
	private String useAWSS3;

	@Value("${cloudfront.url}")
	private String cloudfrontURL;

	public static final String FILE_SEP = "/";

	final int FILESUBSTRLENGTH = 7;

	@Override
	public List<Institute> getInstituteInfo(String ipAddr) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetail(ipAddr);
			if (insDtos != null && !insDtos.isEmpty()) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : insDtos) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteInfo(String ip) Exception: " + dae.getMessage());
			insDtos = new ArrayList<>();
		}

		return insDtos;
	}

	@Override
	public List<Subscription> getSubscriptions(List<Institute> institutes) {

		Institute institute = new Institute();
		List<Subscription> subs = null;
		StringBuilder strCsv = new StringBuilder();
		try {
			if (!CollectionUtils.isEmpty(institutes)) {
				institute.setInstituteId(institutes.get(0).getInstituteId());
				institute.setInstituteName(institutes.get(0).getInstituteName());
				for (Iterator<Institute> iterator = institutes.iterator(); iterator.hasNext();) {
					strCsv.append(iterator.next().getInstituteId()).append((iterator.hasNext() ? "," : ""));
				}
				subs = this.sDao.getSubscription(strCsv.toString());
			}
		} catch (DataAccessException | ArrayIndexOutOfBoundsException dae) {
			subs = new ArrayList<Subscription>();
			log.error("IpAccessControlImpl: getSubscriptions() : " + dae.getMessage());
		}
		return subs;

	}

	@Override
	public List<Institute> getInstituteInfoByHttpRefferer(String httpReferrer) {
		List<Institute> institutes = null;
		try {
			institutes = insDao.getInstituteDetailByHttpReferrer(httpReferrer);
			if (institutes != null && institutes.size() > 0) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : institutes) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | ArrayIndexOutOfBoundsException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteInfo(String ip) Exception: " + dae.getMessage());
			institutes = new ArrayList<>();
		}
		return institutes;
	}

	@Override
	public List<String> getAllContentBundle(String instituteId, String userId, int subsCount) {
		return insDao.getAllContentBundle(instituteId, userId, subsCount);
	}

	@Override
	public List<Institute> getInstituteinfoByShibboleth(String entityId) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetailByShibbolethid(entityId);
			if (insDtos != null && !insDtos.isEmpty()) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : insDtos) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteinfoByShibboleth(String entityId) Exception: " + dae.getMessage());
			insDtos = new ArrayList<>();
		}

		return insDtos;
	}

	@Override
	public List<Institute> getInstituteinfoByOpenAthens(String entityId) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetailByOpenAthens(entityId);
			if (insDtos != null && !insDtos.isEmpty()) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : insDtos) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteinfoByOpenAthens(String entityId) Exception: " + dae.getMessage());
			insDtos = new ArrayList<>();
		}

		return insDtos;
	}

	//Token Based Authentication
	@Override
	public List<Institute> getInstituteinfoByAccessToken(String token) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetailByAccessToken(token);
			if (insDtos != null && !insDtos.isEmpty()) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : insDtos) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteinfoByAccessToken(String token) Exception: " + dae.getMessage());
			insDtos = new ArrayList<>();
		}

		return insDtos;
	}

	@Override
	public List<Institute> getInstituteinfoByInstUser(Long userId) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetailByInstituteUser(userId);
			if (insDtos != null && !insDtos.isEmpty()) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : insDtos) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteinfoByAccessToken(String token) Exception: " + dae.getMessage());
			insDtos = new ArrayList<>();
		}

		return insDtos;
	}
	@Override
	public List<Institute> getInstituteinfoByInstituteId(Long instituteId) {
		List<Institute> insDtos = null;
		try {
			insDtos = insDao.getInstituteDetailByInstituteId(instituteId);
			if (insDtos != null && !insDtos.isEmpty()) {
				StringBuilder logoStaticPath = new StringBuilder(FILE_SEP);
				logoStaticPath.append(publisherCode).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER).append(FILE_SEP).append(Constants.IMG_FOLDER).append(FILE_SEP).append(Constants.INSTITUTION_FOLDER).append(FILE_SEP);

				for (Institute ins : insDtos) {
					if (StringUtils.isNotBlank(ins.getInstituteLogo())) {
						if (Constants.USE_AMAZON_S3_TRUE.equals(useAWSS3)) {
							ins.setInstituteLogo(cloudfrontURL + logoStaticPath.toString() + ins.getInstituteLogo());
							ins.setOpenUrlLogo(cloudfrontURL + logoStaticPath.toString() + ins.getOpenUrlLogo());
						} else {
							File instituteLogoPath = new File(getTemplateBasePath() + logoStaticPath.toString() + ins.getInstituteLogo());
							if (instituteLogoPath.exists()) {
								ins.setInstituteLogo(logoStaticPath.toString() + ins.getInstituteLogo());
							} else {
								ins.setInstituteLogo(null);
							}
						}
					} else {
						ins.setInstituteLogo(null);
					}
				}
			}
		} catch (DataAccessException | RangeException dae) {
			log.error("Class: IpAccessControlImpl Method: getInstituteinfoByAccessToken(String token) Exception: " + dae.getMessage());
			insDtos = new ArrayList<>();
		}

		return insDtos;
	}

	//Get Base URL of Institute Logo
	public String getTemplateBasePath() {
		String tempplatePath = "/";
		if (ServletActionContext.getRequest().getSession().getServletContext().getInitParameter("TemplatePath") != null) {
			tempplatePath = ServletActionContext.getRequest().getSession().getServletContext().getInitParameter("TemplatePath");
		}
		if (tempplatePath.startsWith("file")) {
			tempplatePath = tempplatePath.substring(FILESUBSTRLENGTH);
		}

		return tempplatePath;
	}



}
