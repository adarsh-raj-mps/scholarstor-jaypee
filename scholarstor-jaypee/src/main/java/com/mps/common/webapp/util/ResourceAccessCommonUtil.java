package com.mps.common.webapp.util;

import java.time.LocalDate;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.mps.common.Constants;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.Institute;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.ShoppingCartDTO;

public class ResourceAccessCommonUtil {
	public static final String FILE_SEP = "/";

	protected ResourceAccessCommonUtil() {

	}

	public static boolean isValidInstitution(SessionTrackingObject sto) {
		List<Institute> institutes = sto.getInstitutes();
		if (CollectionUtils.isEmpty(institutes)) {
			return false;
		} else {
			return true;
		}
	}

	public static SessionTrackingObject getSessionTrackingObject(HttpServletRequest request) {
		HttpSession session = request.getSession();
		return (SessionTrackingObject) session.getAttribute("STO");
	}

	public static void setSessionTrackingObject(HttpServletRequest request, SessionTrackingObject sto) {
		HttpSession session = request.getSession();
		session.setAttribute("STO", sto);
	}

	public static boolean getResourceValidity(LocalDate startDate, LocalDate endDate, LocalDate actualDate) {

		if (actualDate.equals(startDate)) {
			return true;
		} else if (endDate != null) {
			if (actualDate.isAfter(startDate) && actualDate.isBefore(endDate)) {
				return true;
			} else {
				return false;
			}
		} else {
			if (actualDate.isAfter(startDate)) {
				return true;
			} else {
				return false;
			}
		}
	}

	public static ShoppingCartDTO getShoppingCartFromSession(HttpServletRequest request) {
		return getSessionTrackingObject(request).getShoppingCart();
	}

	/*protected static AmazonS3 createS3Client(String environmentType, String accessKey, String secretKey) {
		AmazonS3 s3Client;
		if (Constants.ENVIRONMENT_TYPE_LIVE.equalsIgnoreCase(environmentType)) {
			s3Client = AmazonS3ClientBuilder.standard().withRegion(Regions.EU_WEST_1).withCredentials(InstanceProfileCredentialsProvider.getInstance()).build();
		} else if (Constants.ENVIRONMENT_TYPE_UAT.equalsIgnoreCase(environmentType)) {
			s3Client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_1).withCredentials(InstanceProfileCredentialsProvider.getInstance()).build();
		} else {
			BasicAWSCredentials creds = new BasicAWSCredentials(accessKey, secretKey);
			s3Client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_1).withCredentials(new AWSStaticCredentialsProvider(creds)).build();
		}
		return s3Client;
	}*/

	protected static AmazonS3 createS3Client(String region, String accessKey, String secretKey) {
		BasicAWSCredentials creds = new BasicAWSCredentials(accessKey, secretKey);
		return AmazonS3ClientBuilder.standard().withRegion(region).withCredentials(new AWSStaticCredentialsProvider(creds)).build();
	}

	public static String getBannerImageUrl(String publisherCode, String bannerType, String bannerFileName, String useAWSS3, String cloudfrontUrl) {
		StringBuilder bannerImageUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			bannerImageUrl.append(cloudfrontUrl);
		}

		bannerImageUrl.append(FILE_SEP).append(publisherCode);
		bannerImageUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);

		if (Constants.INFO_TYPE_JOURNAL.equals(bannerType)) {
			bannerImageUrl.append(FILE_SEP).append("journals");
			bannerImageUrl.append(FILE_SEP).append("banner");
		} else if (Constants.INFO_TYPE_BOOK.equals(bannerType)) {
			bannerImageUrl.append(FILE_SEP).append("books");
			bannerImageUrl.append(FILE_SEP).append("banner");
		} else if (Constants.INFO_TYPE_HOME.equals(bannerType)) {
			bannerImageUrl.append(FILE_SEP).append("img");
			bannerImageUrl.append(FILE_SEP).append("banner");
		} else {
			bannerImageUrl.append(FILE_SEP).append("img");
			bannerImageUrl.append(FILE_SEP).append("banner");
			bannerImageUrl.append(FILE_SEP).append(bannerType);
		}

		bannerImageUrl.append(FILE_SEP).append(bannerFileName);

		return bannerImageUrl.toString();
	}

	public static String getImagePrefixUrl(String publisherCode, String imageFor, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}

		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);

		imgUrl.append(FILE_SEP).append("img");
		if (StringUtils.isNotBlank(imageFor)) {
			imgUrl.append(FILE_SEP).append(imageFor);
		}

		imgUrl.append(FILE_SEP);

		return imgUrl.toString();
	}

	//Cataloug
	public static String getSaticPDFFile(String publisherCode, String secureCatalougePath, String useAWSS3, String cloudfrontUrl) {
		StringBuilder pdfUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			pdfUrl.append(cloudfrontUrl);
		}
		pdfUrl.append(FILE_SEP).append(publisherCode);
		pdfUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		pdfUrl.append(FILE_SEP).append("journals");
		pdfUrl.append(FILE_SEP).append("journalHome");
		pdfUrl.append(FILE_SEP).append("Catalogue");
		pdfUrl.append(".pdf");

		return pdfUrl.toString();
	}
//PriceList
	
	public static String getSaticXCLFile(String publisherCode, String securePriceListPath, String useAWSS3, String cloudfrontUrl) {
		StringBuilder xclUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			xclUrl.append(cloudfrontUrl);
		}
		xclUrl.append(FILE_SEP).append(publisherCode);
		xclUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		xclUrl.append(FILE_SEP).append("journals");
		xclUrl.append(FILE_SEP).append("journalHome");
		xclUrl.append(FILE_SEP).append("PriceList");
		xclUrl.append(".xls");

		return xclUrl.toString();
	}
	//end
	public static String getImagePrefixUrlNew(String publisherCode, String journalCode, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}

		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);

		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(journalCode);
		imgUrl.append(FILE_SEP);

		return imgUrl.toString();
	}

	public static String getImagePrefixAdvert(String publisherCode, String journalCode, String filenamePrefix, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		if ("true".equals(useAWSS3)) {
			imgUrl.append(cloudfrontUrl);
		}
		imgUrl.append(FILE_SEP).append(publisherCode);
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append("journals");
		imgUrl.append(FILE_SEP).append(journalCode);
		imgUrl.append(FILE_SEP).append("advertisements");
		imgUrl.append(FILE_SEP).append(filenamePrefix);
		return imgUrl.toString();
	}

	public static String getCollectionLogoUrl(ArtifactCollection artifactCollection, String useAWSS3, String cloudfrontUrl) {
		StringBuilder imgUrl = new StringBuilder();
		imgUrl.append(FILE_SEP).append(artifactCollection.getPublisherCode());
		imgUrl.append(FILE_SEP).append(Constants.STATIC_CONTENT_FOLDER);
		imgUrl.append(FILE_SEP).append(Constants.COLLECTIONS_FOLDER);
		if(StringUtils.isNotBlank(artifactCollection.getCollectionCode())) {
		imgUrl.append(FILE_SEP).append(artifactCollection.getCollectionCode());
		}
		imgUrl.append(FILE_SEP).append(artifactCollection.getCollectionLogo());

		String logoPath;
		if ("true".equals(useAWSS3)) {
			logoPath = cloudfrontUrl + imgUrl.toString();
		} else {
			logoPath = imgUrl.toString();
		}

		return logoPath;
	}

	public static boolean getResourceValidity(LocalDate startDate, LocalDate endDate, String actualDate) {

		if (actualDate.contains("00")) {
			return LocalDateUtil.isPartialStringDateBetween(actualDate, startDate, endDate);
		} else {
			return LocalDateUtil.isStringDateBetween("YYYY-MM-DD", actualDate, startDate, endDate);
		}

		/*
		if (LocalDateUtil.isValidDate(actualDate, DateTimeFormatter.ofPattern("YYYY-MM-DD"))) {
			return LocalDateUtil.isStringDateBetween("YYYY-MM-DD", actualDate, startDate, endDate);
		} else {
			return LocalDateUtil.isPartialStringDateBetween(actualDate, startDate, endDate);
		}*/
	}

}
