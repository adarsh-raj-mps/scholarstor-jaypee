package com.mps.book.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.mps.book.model.Book;
import com.mps.common.Constants;
import com.mps.common.model.ImageBank;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.webapp.util.ResourceAccessCommonUtil;
import com.mps.common.webapp.util.S3Detail;

public class ScholarStorBookResourceAccessUtil extends ResourceAccessCommonUtil {
	private static final Logger log = LogManager.getLogger(ScholarStorBookResourceAccessUtil.class);

	public static final String FILE_SEP = "/";

	private ScholarStorBookResourceAccessUtil() {
	}

	public static InputStream getBookEpubFileContent(String templatePath, String secureEPubPath, String useAWSS3, S3Detail s3Detail) {
		StringBuilder pathUrl = new StringBuilder();
		pathUrl.append(secureEPubPath);

		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getAccessKey());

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
			log.debug("Error while reading ePub file content: " + e);
		}

		return inputStream;
	}

	public static InputStream getChapterPDFFileContent(String templatePath, String securePDFPath, String useAWSS3, S3Detail s3Detail) {
		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), securePDFPath.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), securePDFPath.substring(1)));
					inputStream = object.getObjectContent();
				}
			} else {
				String filePath = templatePath + securePDFPath;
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

	public static InputStream getsupplementaryFile(String templatePath, String supplementarySecureCommonPaths, String useAWSS3, S3Detail s3Detail) {
		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), supplementarySecureCommonPaths.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), supplementarySecureCommonPaths.substring(1)));
					inputStream = object.getObjectContent();
				}
			} else {
				String filePath = templatePath + supplementarySecureCommonPaths;
				File file = new File(filePath);
				if (file.exists()) {
					inputStream = new FileInputStream(file);
				}
			}
		} catch (IOException e) {
			log.debug("Error while reading supplementaryFile file content: " + e);
		}

		return inputStream;
	}
	
	public static String getChapterHTMLContent(String templatePath, String secureHTMLPath, String useAWSS3, S3Detail s3Detail) {
		StringBuilder pageContent = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());

				if (s3Client.doesObjectExist(s3Detail.getBucketName(), secureHTMLPath.substring(1))) {
					S3Object object = s3Client.getObject(new GetObjectRequest(s3Detail.getBucketName(), secureHTMLPath.substring(1)));

				try (BufferedReader in = new BufferedReader(new InputStreamReader(object.getObjectContent(), Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading chapter html page content from S3" + e);
				}

				}
			} else {
				String filePath = templatePath + secureHTMLPath;
				File file = new File(filePath);
				if (file.exists()) {
				try (FileInputStream fileStream = new FileInputStream(file);
					BufferedReader in = new BufferedReader(new InputStreamReader(fileStream, Charset.forName(Constants.DEFAULT_CHARSET)));) {
					pageContent.append(in.lines().collect(Collectors.joining(System.lineSeparator())));
				} catch (IOException e) {
					log.debug("Error while reading chapter html page content from file system" + e);
				}
			}
		}

		return pageContent.toString();
	}

	public static String getBookLogoUrl(Book bookDetails, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(FILE_SEP).append(bookDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("books");
		imgUrl.append(FILE_SEP).append(bookDetails.getIsbn());
		imgUrl.append(FILE_SEP).append(bookDetails.getBookLogo());

		return imgUrl.toString();
	}
	public static String getImageLogoUrl(ImageBank bookDetails, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		//jaypee/static/books/9781907816383/Chapters/bigimages/85-1.jpg
		imgUrl.append(FILE_SEP);
		imgUrl.append(bookDetails.getImagePath());
		/*imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("books");
		imgUrl.append(FILE_SEP).append(bookDetails.getIsbn());
		imgUrl.append(FILE_SEP).append(bookDetails.getBookLogo());*/

		return imgUrl.toString();
	}

	public static boolean  checkPDFFileExist(String securePDFPath, String useAWSS3,S3Detail s3Detail) {
		boolean result=false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				if(s3Client.doesObjectExist(s3Detail.getBucketName(), securePDFPath.substring(0))) {
					result =true;
				}else {
					result= false;
				}
			}
		} catch (Exception e) {
			log.debug("Error while reading pdf file content: " + e);
			result= false;
		}

		return result;
	}
	
	public static String getSubscriptionContentLogoUrl(SubscriptionContent subscriptionContentDetails, String useAWSS3, String cloudfrontUrl,String publisherCode) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("books");
		imgUrl.append(FILE_SEP).append(subscriptionContentDetails.getIsbn());
		imgUrl.append(FILE_SEP).append(subscriptionContentDetails.getLogo());

		return imgUrl.toString();
	}
	/**
	 * Check Abstract Full Text Html is available on S3 or not 
	 */
	public static boolean checkHtmlTextFileExist(String securePDFPath, String useAWSS3, S3Detail s3Detail) {
		boolean result = false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), securePDFPath.substring(0))) {
					result = true;
				} else {
					result = false;
				}
			}
		} catch (Exception e) {
			log.debug("Error while reading pdf file content: " + e);
			result = false;
		}

		return result;
	}
	
	public static boolean checkSupplementaryFilesExit(String securePDFPath, String useAWSS3, S3Detail s3Detail) {
		boolean result = false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), securePDFPath.substring(0))) {
					result = true;
				} else {
					result = false;
				}
			}
		} catch (Exception e) {
			log.debug("Error while reading pdf file content: " + e);
			result = false;
		}

		return result;
	}
	
	public static boolean checkVisualAbstractFileExist(String visualPath, String useAWSS3, S3Detail s3Detail) {
	    boolean result = false;
	    try {
	        if ("true".equalsIgnoreCase(useAWSS3)) {
	            AmazonS3 s3Client = createS3Client(
	                s3Detail.getRegion(), 
	                s3Detail.getAccessKey(), 
	                s3Detail.getSecretKey()
	            );
                
	            log.info("Checking Visual Abstract file in S3. Bucket: " 
	                     + s3Detail.getBucketName() 
	                     + ", key: " + visualPath);
	            // Directly check S3 bucket for visual abstract file
	            if (s3Client.doesObjectExist(s3Detail.getBucketName(), visualPath.substring(0))) {
	                result = true;
	            }
	            else {
					result = false;
				}
	        }
	    } catch (Exception e) {
	        log.error("Error while checking Visual Abstract file: " + e.getMessage(), e);
	        result = false;
	    }
	    return result;
	}

}
