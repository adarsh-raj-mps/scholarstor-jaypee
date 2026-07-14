package com.mps.video.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.mps.common.Constants;
import com.mps.common.model.SubscriptionContent;
import com.mps.common.webapp.util.ResourceAccessCommonUtil;
import com.mps.common.webapp.util.S3Detail;
import com.mps.journal.model.Journal;
import com.mps.video.model.Range;
import com.mps.video.model.Video;

public class VideoResourceUtil extends ResourceAccessCommonUtil {
	private static final Logger log = LogManager.getLogger(VideoResourceUtil.class);

	public static final String FILE_SEP = "/";

	private VideoResourceUtil() {
	}

	public static InputStream getVideoFileContent(String templatePath, String videoPath, Range range, String useAWSS3, S3Detail s3Detail) {
		InputStream inputStream = null;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				log.debug("Video Path :t: " + videoPath);
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), videoPath.substring(1))) {
					GetObjectRequest rangeObjectRequest = new GetObjectRequest(s3Detail.getBucketName(), videoPath.substring(1));
					rangeObjectRequest.setRange(range.getStart(), range.getEnd());
					S3Object object = s3Client.getObject(rangeObjectRequest);
					inputStream = object.getObjectContent();
				}
			} else {
				String filePath = templatePath + videoPath.substring(1);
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

	public static String getVideoThumbnailUrl(Video videoDetails, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(FILE_SEP).append(videoDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("books");
		imgUrl.append(FILE_SEP).append(videoDetails.getIsbn());
		imgUrl.append(FILE_SEP).append("video");
		imgUrl.append(FILE_SEP).append(videoDetails.getThumbnailName());

		return imgUrl.toString();
	}
	public static boolean  checkVideoExist(String videoPath, String useAWSS3, S3Detail s3Detail) {
		boolean result=false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				log.debug("Video Path :t: " + videoPath);
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), videoPath.substring(1))) {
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

	/*PDF Available*/

	public static boolean checkPdfExist(String pdfPath, String useAWSS3, S3Detail s3Detail) {
		boolean result = false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				log.debug("Pdf Path :t: " + pdfPath);
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), pdfPath.substring(1))) {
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

	/*PriceList XCL*/
	
	public static boolean checkPriceListXclExist(String xclPath, String useAWSS3, S3Detail s3Detail) {
		boolean result = false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				log.debug("XLS Path :t: " + xclPath);
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), xclPath.substring(1))) {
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
	
	
	public static String getSubscriptionContentVideoThumbnailUrl(SubscriptionContent subscriptionContents, String useAWSS3, String cloudfrontUrl, String publisherCode) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("books");
		imgUrl.append(FILE_SEP).append(subscriptionContents.getIsbn());
		imgUrl.append(FILE_SEP).append("video");
		imgUrl.append(FILE_SEP).append(subscriptionContents.getLogo());

		return imgUrl.toString();
	}

	public static String getJournalVideoThumbnailUrl(Video videoDetails, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(FILE_SEP).append(videoDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(videoDetails.getIsbn());
		imgUrl.append(FILE_SEP).append("video");
		imgUrl.append(FILE_SEP).append(videoDetails.getThumbnailName());
		//imgUrl.append(FILE_SEP).append(videoDetails.getThumbnailName());

		return imgUrl.toString();
	}
/*Scholarstor-1109*/
	public static String getJournalImageThumbnailUrl(Journal journalDetails, String useAWSS3, String cloudfrontUrl) {

		StringBuilder JImgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			JImgUrl.append(cloudfrontUrl);
		}
		JImgUrl.append(FILE_SEP).append(journalDetails.getPublisherCode());
		JImgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		JImgUrl.append(FILE_SEP).append("journals");
		JImgUrl.append(FILE_SEP).append(journalDetails.getJournalCode());
		JImgUrl.append(FILE_SEP).append("supp");
		JImgUrl.append(FILE_SEP).append(journalDetails.getJournalLogo());
		
		return JImgUrl.toString();
	}
	public static String getS3JournalImageThumbnailUrl(Journal journalDetails, String useAWSS3, String cloudfrontUrl) {

		StringBuilder JImgUrl = new StringBuilder();
		JImgUrl.append(FILE_SEP).append(journalDetails.getPublisherCode());
		JImgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		JImgUrl.append(FILE_SEP).append("journals");
		JImgUrl.append(FILE_SEP).append(journalDetails.getJournalCode());
		JImgUrl.append(FILE_SEP).append("supp");
		JImgUrl.append(FILE_SEP).append(journalDetails.getJournalLogo());
		//imgUrl.append(FILE_SEP).append(videoDetails.getThumbnailName());

		return JImgUrl.toString();
	}
	/*End*/
	public static String getS3JournalVideoThumbnailUrl(Video videoDetails, String useAWSS3, String cloudfrontUrl) {

		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(videoDetails.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(videoDetails.getIsbn());
		imgUrl.append(FILE_SEP).append("video");
		imgUrl.append(FILE_SEP).append(videoDetails.getThumbnailName());
		//imgUrl.append(FILE_SEP).append(videoDetails.getThumbnailName());

		return imgUrl.toString();
	}
	/**
	 * 
	 * @param imgPath
	 * @param useAWSS3
	 * @param s3Detail
	 * @author Maheshwar.Prasad
	 */
	public static boolean checkImageExist(String imgPath, String useAWSS3, S3Detail s3Detail) {
		boolean result = false;
		try {
			if ("true".equals(useAWSS3)) {
				AmazonS3 s3Client = createS3Client(s3Detail.getRegion(), s3Detail.getAccessKey(), s3Detail.getSecretKey());
				log.debug("Video Path :t: " + imgPath);
				if (s3Client.doesObjectExist(s3Detail.getBucketName(), imgPath.substring(1))) {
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
}
