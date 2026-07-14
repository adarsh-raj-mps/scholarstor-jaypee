package com.mps.common.webapp.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.mps.common.Constants;
import com.mps.common.model.SubscriptionContent;
import com.mps.journal.model.Issue;
import com.mps.journal.model.Journal;

public class ScholarStorResourceAccessUtil extends ResourceAccessCommonUtil {
	private static final Logger log = LogManager.getLogger(ScholarStorResourceAccessUtil.class);

	public static final String FILE_SEP = "/";

	private ScholarStorResourceAccessUtil() {

	}

	public static String getArticleTextFileContent(String templatePath, String commonSuffixPath, String fileType, String fileNamePrefix, String fileNameSuffix, String useAWSS3, S3Detail s3Detail) {
		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(commonSuffixPath);
		if ("fulltext".equals(fileType) || "toc".equals(fileType) || "abs".equals(fileType)) {
			pathUrl.append(fileType).append(FILE_SEP).append(fileNamePrefix).append(fileNameSuffix);
		} else {
			pathUrl.append(fileNamePrefix).append(fileNameSuffix);
		}

		StringBuilder pageContent = new StringBuilder();
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pathUrl.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), pathUrl.substring(1)));

				try (BufferedReader in = new BufferedReader(new InputStreamReader(object.getObjectContent(), Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading html page content" + e);
				}

				}
			} else {
				String filePath = templatePath + pathUrl.toString();
				File file = new File(filePath);
				if (file.exists()) {
				try (FileInputStream fileStream = new FileInputStream(file);
					BufferedReader in = new BufferedReader(new InputStreamReader(fileStream, Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading html page content" + e);
				}
			}
		}

		return pageContent.toString();
	}

	public static boolean getArticlePDFFileExist(String templatePath, String commonSuffixPath, String fileType, String fileNamePrefix, String fileNameSuffix, String useAWSS3, S3Detail s3Detail) {

		boolean flag = false;

		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(commonSuffixPath).append(fileNamePrefix).append(fileNameSuffix);

		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pathUrl.substring(1))) {
					flag = true;
				}
			} else {
				String filePath = templatePath + pathUrl.substring(1);
				File file = new File(filePath);
				if (file.exists()) {
					flag = true;
				}
			}
		} catch (Exception e) {
			log.debug("Error while reading pdf file content: " + e);
		}

		return flag;
	}

	public static InputStream getArticlePDFFileContent(String templatePath, String commonSuffixPath, String fileType, String fileNamePrefix, String fileNameSuffix, String useAWSS3, S3Detail s3Detail) {
		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(commonSuffixPath).append(fileNamePrefix).append(fileNameSuffix);

		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pathUrl.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), pathUrl.substring(1)));
					inputStream = object.getObjectContent();
				}
			} else {
				String filePath = templatePath + pathUrl.substring(1);
				File file = new File(filePath);
				if (file.exists()) {
					inputStream = new FileInputStream(file);
				}
			}
		} catch (IOException e) {
			log.debug("Error while reading pdf file content: " + e);
		}

		return inputStream;
	}

	public static InputStream getArticleSuppFileContent(String templatePath, String commonSuffixPath, String fileNamePrefix, String fileName, String useAWSS3, S3Detail s3Detail) {
		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(commonSuffixPath).append(fileNamePrefix).append(FILE_SEP);
		pathUrl.append(Constants.SUPPLEMENTARY_FOLDER).append(FILE_SEP).append(fileName);

		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pathUrl.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), pathUrl.substring(1)));
					inputStream = object.getObjectContent();
				}
			} else {
				String filePath = templatePath + pathUrl.toString();
				File file = new File(filePath);
				if (file.exists()) {
					inputStream = new FileInputStream(file);
				}
			}
		} catch (IOException e) {
			log.debug("Error while reading pdf file content: " + e);
		}

		return inputStream;
	}

	public static InputStream getArticleSVGFile(String templatePath, String pathUrl, String useAWSS3, S3Detail s3Detail) {
		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pathUrl)) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), pathUrl));
					inputStream = object.getObjectContent();
				}
			} else {
				String filePath = templatePath + pathUrl;
				File file = new File(filePath);
				if (file.exists()) {
					inputStream = new FileInputStream(file);
				}
			}
		} catch (IOException e) {
			log.debug("Error while reading pdf file content: " + e);
		}

		return inputStream;
	}

	public static String getHighlightedFileUrlSuffix(String templatePath, String commonSuffixPath, String fileName, String useAWSS3, String cloudfrontUrl) {
		String returnUrl = null;

		StringBuilder filePath = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			filePath.append(cloudfrontUrl);
		} else {
			filePath.append(templatePath);
		}

		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(commonSuffixPath).append(FILE_SEP).append(fileName);

		filePath.append(pathUrl);
		File file = new File(filePath.toString());
		if (file.exists()) {
			returnUrl = "true".equals(useAWSS3) ? filePath.toString() : pathUrl.toString();
		}

		return returnUrl;
	}

	public static String getStaticPageContent(String templatePath, String publisherCode, String journalCode, String pageCode, String localeCode, String useAWSS3, String cloudfrontUrl) {
		StringBuilder filePath = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			filePath.append(cloudfrontUrl);
		} else {
			filePath.append(templatePath);
		}

		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(FILE_SEP).append(publisherCode);
		pathUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		if (StringUtils.isNotBlank(journalCode)) {
			pathUrl.append(FILE_SEP).append("journals");
			pathUrl.append(FILE_SEP).append(journalCode);
		} else {
			pathUrl.append(FILE_SEP).append("page");
		}
		if (StringUtils.isNotBlank(localeCode)) {
			pathUrl.append(FILE_SEP).append(localeCode);
		} else {
			pathUrl.append(FILE_SEP).append(Constants.DEFAULT_LOCALE);
		}
		pathUrl.append(FILE_SEP).append(pageCode).append(".html");

		filePath.append(pathUrl);

		log.info("About Us Path : " + filePath.toString());

		StringBuilder pageContent = new StringBuilder();
		if ("true".equals(useAWSS3)) {
		try {
				URL cfURL = new URL(filePath.toString());
				BufferedReader in = new BufferedReader(new InputStreamReader(cfURL.openStream(), Charset.forName(Constants.DEFAULT_CHARSET)));
				pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
			} catch (IOException e) {
				log.debug("Error while reading static page content" + e);
			}

			} else {
				File file = new File(filePath.toString());
				if (file.exists()) {
				try (FileInputStream fileStream = new FileInputStream(file);
					BufferedReader in = new BufferedReader(new InputStreamReader(fileStream, Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading static page content" + e);
				}

			}
		}
		log.info("About Us Content : " + pageContent.toString());
		return pageContent.toString();
	}

	public static String getStaticPageFileContent(String templatePath, String commonSuffixPath, String localeCode, String fileNamePrefix, String fileNameSuffix, String useAWSS3, S3Detail s3Detail, String contentType, String jCode) {
		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(FILE_SEP).append(commonSuffixPath).append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		if ("journals".equals(contentType)) {
			pathUrl.append(FILE_SEP).append(contentType).append(FILE_SEP).append(StringUtils.isNotEmpty(jCode) ? jCode : Constants.PAGE_CONTENT_FOLDER);
			if (StringUtils.isNotBlank(localeCode)) {
				pathUrl.append(FILE_SEP).append(localeCode);
			} else {
				pathUrl.append(FILE_SEP).append(Constants.DEFAULT_LOCALE);
			}
			pathUrl.append(FILE_SEP).append(fileNamePrefix).append(fileNameSuffix);
		} else {
			pathUrl.append(FILE_SEP).append(contentType);
			if (StringUtils.isNotBlank(localeCode)) {
				pathUrl.append(FILE_SEP).append(localeCode);
			} else {
				pathUrl.append(FILE_SEP).append(Constants.DEFAULT_LOCALE);
			}
			pathUrl.append(FILE_SEP).append(fileNamePrefix).append(fileNameSuffix);
		}
		StringBuilder pageContent = new StringBuilder();
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pathUrl.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), pathUrl.substring(1)));

				try (BufferedReader in = new BufferedReader(new InputStreamReader(object.getObjectContent(), Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading html page content" + e);
				}
				}
			} else {
				String filePath = templatePath + pathUrl.toString();
				File file = new File(filePath);
				if (file.exists()) {

				try (FileInputStream fileStream = new FileInputStream(file);
					BufferedReader in = new BufferedReader(new InputStreamReader(fileStream, Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading html page content" + e);
				}
			}
		}
		log.info("About Us Content : " + pageContent.toString());
		return pageContent.toString();
	}

	public static String getJournalLogoUrl(Journal journalDetails, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(journalDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(journalDetails.getJournalCode());
		imgUrl.append(FILE_SEP).append(journalDetails.getJournalLogo());

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}
	
	//JAYP-293 	
	public static String getJournalLogoUrl(Journal journalDetails, String useAWSS3, String cloudfrontUrl,Issue issueDetails) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(journalDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(journalDetails.getJournalCode());
		if (issueDetails!=null) {
		imgUrl.append(FILE_SEP).append(issueDetails.getVolumeNumber());
		imgUrl.append(FILE_SEP).append(issueDetails.getNumber());
		imgUrl.append(FILE_SEP).append(journalDetails.getJournalCode()).append("_Cover.jpg");
		} else {
			imgUrl.append(FILE_SEP).append(journalDetails.getJournalLogo());
		}
		/*
		 * try { imgUrl.append(FILE_SEP).append(issueDetails.getVolumeNumber());
		 * imgUrl.append(FILE_SEP).append(issueDetails.getNumber());
		 * imgUrl.append(FILE_SEP).append(journalDetails.getJournalCode()).append(
		 * "_Cover.jpg"); } catch (Exception e) { // throw new
		 * ("Access denied - You must be at least 18 years old.");
		 * System.out.println("VOlume NOT FOUND FOR "+journalDetails.getJournalCode());
		 * }
		 */		
		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}
		
		return logoPath;
	}

	
	public static String getpubMetLogoUrl( String publicationLogo, String publicationType, String publisherCode, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("citations");
		imgUrl.append(FILE_SEP).append(publicationType);
		imgUrl.append(FILE_SEP).append("logo");
		imgUrl.append(FILE_SEP).append(publicationLogo);

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}
	
	
	public static String getIssueCoverImageUrl(Journal journalDetails, String jCode, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(journalDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(jCode);
		imgUrl.append(FILE_SEP).append(journalDetails.getVolume());
		imgUrl.append(FILE_SEP).append(journalDetails.getNumber());
		imgUrl.append(FILE_SEP).append(journalDetails.getIssueCoverPage());

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}

	public static String getMCQLImageUrl(String imagePath, String publisherCode, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("mcqs");
		imgUrl.append(FILE_SEP).append(imagePath);

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}

	public static String getArticleAbsImage(String imagePath, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(imagePath);
		return imgUrl.toString();
	}
	public static String getSubscriptionContentJournalLogoUrl(SubscriptionContent journalDetails, String useAWSS3, String cloudfrontUrl, String publisherCode) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(journalDetails.getDocumentCode());
		imgUrl.append(FILE_SEP).append(journalDetails.getLogo());

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}
	// subscribeContent Journal Logo
	public static String getSubscriptionContentJournalLogoUrlNew(SubscriptionContent journalDetails, String useAWSS3, String cloudfrontUrl, String publisherCode) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(journalDetails.getIsbn());
		imgUrl.append(FILE_SEP).append(journalDetails.getLogo());

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}
	
	/**
	 * @param Journal Banner 
	 * @param journalDetails
	 * @param useAWSS3
	 * @param cloudfrontUrl
	 * @author Maheshwar.Prasad
	 */
	public static String getS3JournalBannerImage(Journal journalDetails, String useAWSS3, String cloudfrontUrl) {

		StringBuilder jbannerUrl = new StringBuilder();
		jbannerUrl.append(FILE_SEP).append(journalDetails.getPublisherCode());
		jbannerUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		jbannerUrl.append(FILE_SEP).append("journals");
		jbannerUrl.append(FILE_SEP).append(journalDetails.getJournalCode());
		jbannerUrl.append(FILE_SEP).append("banner");
		jbannerUrl.append(FILE_SEP).append(journalDetails.getJournal_banner());
		
		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + jbannerUrl.toString();
		} else {
			logoPath = jbannerUrl.toString();
		}
		
		return logoPath;
	}
}
