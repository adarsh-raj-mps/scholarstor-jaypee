package com.mps.common.webapp.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.jsoup.Jsoup;

import com.mps.common.Constants;
import com.mps.common.enums.SocialProvider;
import com.mps.common.enums.SocialServiceCode;
import com.mps.common.model.Author;
import com.mps.common.model.SearchDTO;
import com.mps.common.model.SearchResultDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.User;
import com.mps.journal.model.Article;
import com.mps.journal.model.TopArtifactSearchResult;

public class ScholarStorUtilities {

	private ScholarStorUtilities() {

	}

	private static final String HEX_STRING = "0123456789ABCDEF";
	private static final byte[] HEXBYTES = { (byte) '0', (byte) '1', (byte) '2', (byte) '3', (byte) '4', (byte) '5', (byte) '6', (byte) '7', (byte) '8', (byte) '9', (byte) 'a', (byte) 'b', (byte) 'c', (byte) 'd', (byte) 'e', (byte) 'f' };

	private static final byte HEXCONSTANT = 0xf;

	public static String[] getTokensList(String inputString, String delimeter) {
		StringTokenizer stringTokenizer = new StringTokenizer(inputString, delimeter);
		int i = 0;
		String listOfTokens[] = new String[stringTokenizer.countTokens()];
		while (stringTokenizer.hasMoreTokens()) {

			listOfTokens[i] = stringTokenizer.nextToken();
			i++;
		}
		return listOfTokens;

	}

	public static String abbreviateStringByCharacters(String inputString, int characterCount, char sourceDelimeter, char targetDelimeter, String appendLast) {
		String shortAbbreviated = "";

		if (inputString.length() <= characterCount) {
			shortAbbreviated = inputString;
		} else {
			shortAbbreviated = inputString.substring(0, characterCount);
			if (inputString.charAt(characterCount) != sourceDelimeter) {
				shortAbbreviated = shortAbbreviated.substring(0, shortAbbreviated.lastIndexOf(sourceDelimeter));
			}
			shortAbbreviated = shortAbbreviated + appendLast;
		}

		if (sourceDelimeter != targetDelimeter) {
			String[] wordsArray = StringUtils.splitByWholeSeparator(inputString, String.valueOf(sourceDelimeter));
			shortAbbreviated = StringUtils.join(wordsArray, targetDelimeter, 0, wordsArray.length).trim();
		}

		return shortAbbreviated;
	}

	public static String escape(String string) {
		if (string == null) {
			return "";
		}
		StringBuilder outputValue = new StringBuilder();

		for (int i = Constants.LOOP_INT_0; i < string.length(); i++) {
			char myChar = string.charAt(i);
			outputValue.append(myChar);

			if (myChar == '\'') {
				outputValue.append('\'');
			}
		}

		return outputValue.toString();
	}

	public static BigInteger packIP(String ip) {
		if (ip.contains(":")) {

			return inet_pToN(ip);
		} else {
			String[] octets = ip.split("\\.");

			if (octets.length > Constants.LOOP_INT_4) {
				try {
					throw new Exception("Too many octets");
				} catch (Exception e) {

				}
			}

			long num = Constants.LOOP_INT_0;
			int octet = Constants.LOOP_INT_0;

			for (int i = Constants.LOOP_INT_0; i < Constants.LOOP_INT_4; i++) {
				octet = Integer.valueOf(octets[i]);

				if ((octet < Constants.LOOP_INT_0) || (octet > Constants.IP_MASK_255)) {
					try {
						throw new Exception("Octet out of range");
					} catch (Exception e) {

					}
				}

				num += (octet * Math.pow(Constants.IP_MASK_256, Constants.LOOP_INT_3 - i));
			}
			return new BigInteger("" + num);
		}

	}

	public static String unpackIp(String ipaddress) {

		long ip = Long.parseLong(ipaddress);
		long tempIp = ip;

		int octet1;
		int octet2;
		int octet3;
		int octet4;

		StringBuilder unpackedIp = new StringBuilder(Constants.LOOP_INT_15);
		octet1 = (int) (ip / (Math.pow(Constants.IP_MASK_256, Constants.LOOP_INT_3)));

		tempIp = (long) (tempIp - (octet1 * (Math.pow(Constants.IP_MASK_256, Constants.LOOP_INT_3))));
		octet2 = (int) (tempIp / (Math.pow(Constants.IP_MASK_256, Constants.LOOP_INT_2)));

		tempIp = (long) (tempIp - (octet2 * (Math.pow(Constants.IP_MASK_256, Constants.LOOP_INT_2))));
		octet3 = (int) (tempIp / (Constants.IP_MASK_256));

		octet4 = (int) (tempIp - (octet3 * Constants.IP_MASK_256));

		unpackedIp.append(String.valueOf(octet1));
		unpackedIp.append('.');
		unpackedIp.append(String.valueOf(octet2));
		unpackedIp.append('.');
		unpackedIp.append(String.valueOf(octet3));
		unpackedIp.append('.');
		unpackedIp.append(String.valueOf(octet4));
		return unpackedIp.toString();

	};

	public static String paddingString(String s, int n, char c, boolean paddingLeft) {
		if (s == null) {
			return s;
		}
		int add = n - s.length(); // may overflow int size... should not be a
		// problem in real life
		if (add <= Constants.LOOP_INT_0) {
			return s;
		}
		StringBuilder str = new StringBuilder(s);
		char[] ch = new char[add];
		Arrays.fill(ch, c);
		if (paddingLeft) {
			str.insert(Constants.LOOP_INT_0, ch);
		} else {
			str.append(ch);
		}
		return str.toString();
	}

	private static BigInteger inet_pToN(String ip) {
		String[] str = null;
		BigInteger big = null;
		if (ip.contains(":")) {
			str = ip.split(":");
			StringBuilder res = new StringBuilder();// paddingString(ip,
			// (4*(8-ip.length())), '0',
			// true);
			for (int i = Constants.LOOP_INT_0; i < str.length; i++) {
				res.append(paddingString(str[i], Constants.LOOP_INT_8, '0', true));
			}
			byte[] byteArr = res.toString().getBytes();
			big = new BigInteger((byteArrayToHexString(convertHexadecimal2Binary(byteArr))), Constants.LOOP_INT_16);
			inet_nToP(res.toString());
		}
		return big;
	}

	private static String inet_nToP(String hex) {

		// String hex = big.toString(Constants.LOOP_INT_16);
		String[] res = new String[Constants.LOOP_INT_8];
		StringBuilder str1 = new StringBuilder();
		res[Constants.LOOP_INT_0] = hex.substring(Constants.LOOP_INT_0, Constants.LOOP_INT_4) + ":";
		res[Constants.LOOP_INT_1] = hex.substring(Constants.LOOP_INT_4, Constants.LOOP_INT_8) + ":";
		res[Constants.LOOP_INT_2] = hex.substring(Constants.LOOP_INT_8, Constants.LOOP_INT_12) + ":";
		res[Constants.LOOP_INT_3] = hex.substring(Constants.LOOP_INT_12, Constants.LOOP_INT_16) + ":";
		res[Constants.LOOP_INT_4] = hex.substring(Constants.LOOP_INT_16, Constants.LOOP_INT_20) + ":";
		res[Constants.LOOP_INT_5] = hex.substring(Constants.LOOP_INT_20, Constants.LOOP_INT_24) + ":";
		res[Constants.LOOP_INT_6] = hex.substring(Constants.LOOP_INT_24, Constants.LOOP_INT_28) + ":";
		res[Constants.LOOP_INT_7] = hex.substring(Constants.LOOP_INT_28);
		for (int i = Constants.LOOP_INT_0; i < res.length; i++) {
			str1.append(res[i]);
		}
		return str1.toString();
	}

	public static String byteArrayToHexString(byte[] b) {

		int len = b.length;
		char[] s = new char[len * Constants.LOOP_INT_2];

		for (int i = Constants.LOOP_INT_0, j = Constants.LOOP_INT_0; i < len; i++) {
			int c = (b[i]) & HEXCONSTANT;

			s[j++] = (char) HEXBYTES[c >> Constants.LOOP_INT_4 & HEXCONSTANT];
			s[j++] = (char) HEXBYTES[c & HEXCONSTANT];
		}

		return new String(s);
	}

	public static byte[] convertHexadecimal2Binary(byte[] hex) {
		int block = Constants.LOOP_INT_0;
		byte[] data = new byte[hex.length / Constants.LOOP_INT_2];
		int index = Constants.LOOP_INT_0;
		boolean next = false;

		for (int i = Constants.LOOP_INT_0; i < hex.length; i++) {
			block <<= Constants.LOOP_INT_8;
			int pos = HEX_STRING.indexOf(Character.toUpperCase((char) hex[i]));
			if (pos > Constants.LOOP_INT_1_1) {
				block += pos;
			}

			if (next) {
				data[index] = (byte) (block & HEXCONSTANT);
				index++;
				next = false;
			} else {
				next = true;
			}
		}

		return data;
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @param ip
	 *            DOCUMENT ME!
	 * @return DOCUMENT ME!
	 * @throws Exception
	 *             DOCUMENT ME!
	 */

	public static String makeString(String value) {
		String str = "null";
		if (value != null) {
			str = "'" + ScholarStorUtilities.escape(value) + "'";
		}
		return str;
	}

	public static String convert(List<Article> articleList) {
		StringBuilder artIds = new StringBuilder();
		if (articleList != null && !articleList.isEmpty()) {
			for (Iterator<Article> iterator = articleList.iterator(); iterator.hasNext();) {
				artIds.append(iterator.next().getArticleId()).append(iterator.hasNext() ? "," : "");
			}
		}
		return artIds.toString();
	}

	public static String convertToArticleId(List<Article> articleList) {
		StringBuilder artIds = new StringBuilder();
		if (articleList != null && !articleList.isEmpty()) {
			for (Iterator<Article> iterator = articleList.iterator(); iterator.hasNext();) {
				artIds.append(iterator.next().getArticleDoi()).append(iterator.hasNext() ? "," : "");
			}
		}
		return artIds.toString();
	}

	public static String convertToArticleDOIs(List<SearchResultDTO> articleList) {
		StringBuilder artDOIs = new StringBuilder();
		SearchResultDTO searchResultDTO;
		if (CollectionUtils.isNotEmpty(articleList)) {
			for (Iterator<SearchResultDTO> iterator = articleList.iterator(); iterator.hasNext();) {
				searchResultDTO = iterator.next();
				artDOIs.append(searchResultDTO.getId());
				artDOIs.append("type:" + searchResultDTO.getDocumentType());
				artDOIs.append(iterator.hasNext() ? "," : "");
			}
		}
		return artDOIs.toString();
	}

	public static String convertToArticleDOIList(List<TopArtifactSearchResult> topArticleSearchResults) {
		StringBuilder sb = new StringBuilder();
		TopArtifactSearchResult topArticleSearchResult;

		if (CollectionUtils.isNotEmpty(topArticleSearchResults)) {
			for (Iterator<TopArtifactSearchResult> iterator = topArticleSearchResults.iterator(); iterator.hasNext();) {
				topArticleSearchResult = iterator.next();
				// Getting DOI
				String label = topArticleSearchResult.getLabel();
				if (label != null && !label.equalsIgnoreCase("stat")) {
					String labelPrefix = label.split("/")[1];

					if (!StringUtils.isBlank(topArticleSearchResult.getUrl())) {
						if ("doi".equals(labelPrefix)) {
							String doi = label.replace("/doi/pdfreader/", "").replace("doi/abs/", "");

							sb.append(doi);
						} else {
							String[] doi = label.split("-");
							if (!"aop".equals(doi[doi.length - 2])) {
								sb.append(Constants.DOI_PREFIX + doi[doi.length - 1]);
							}
						}

						sb.append(",");

					}
				} else if ("stat".equalsIgnoreCase(label)) {
					sb.append(topArticleSearchResult.getDoi());
				}
				sb.append(",");
			}
		}
		return sb.toString();
	}

	public static List<Article> setAuthorToArticles(List<Article> artList, List<Author> authortList) {
		List<Author> authortListArt = null;
		List<String> list = null;
		List<Article> articleAuth = new ArrayList<>();
		Set<Long> authorIdsSet = getAuthorSet(authortList);

		if (authortList != null && !authortList.isEmpty()) {
			Author authorDetail = null;
			authortListArt = new ArrayList<>();
			for (Long auth : authorIdsSet) {
				authorDetail = new Author();
				list = new ArrayList<>();
				for (Author auth1 : authortList) {
					if ((auth).equals(auth1.getAuthorId())) {
						list.add(auth1.getAff());
						authorDetail.setAuthorId(auth1.getAuthorId());
						authorDetail.setCountry(auth1.getCountry());
						authorDetail.setFname(auth1.getFname());
						authorDetail.setLname(auth1.getLname());
						authorDetail.setMname(auth1.getMname());
						authorDetail.setCountry(auth1.getCountry());
						authorDetail.setEmail(auth1.getEmail() != null ? auth1.getEmail() : "");
						authorDetail.setArticleId(auth1.getArticleId());
					}
				}

				authorDetail.setAffiliations(list);
				authortListArt.add(authorDetail);
			}

			List<Author> listOfAuthor = null;
			for (Article art : artList) {
				listOfAuthor = new ArrayList<>();
				for (Author au : authortListArt) {
					if (art.getArticleId().equals(au.getArticleId())) {
						listOfAuthor.add(au);
					}
				}

				art.setAuthors((String[]) listOfAuthor.toArray());
				articleAuth.add(art);
			}
		}

		return articleAuth;
	}

	private static Set<Long> getAuthorSet(List<Author> authortList) {

		Set<Long> authorIdsSet = new TreeSet<>();
		for (Author authorIds : authortList) {
			authorIdsSet.add(authorIds.getAuthorId());
		}
		return authorIdsSet;
	}

	public static long getUserId(HttpServletRequest request) {
		User user = getUser(request);
		if (user != null) {
			return user.getUserId();
		}
		return 0;
	}

	public static User getUser(HttpServletRequest request) {
		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		if (sto != null) {
			return sto.getUser();
		}
		return null;
	}

	public static SessionTrackingObject getSTO(HttpServletRequest request) {
		SessionTrackingObject sto = (SessionTrackingObject) request.getSession().getAttribute("STO");
		if (sto != null) {
			return sto;
		}
		return null;
	}

	public static String urlToAction(String targetUrl) {
		String actionName = "home";
		if (targetUrl != null && targetUrl.startsWith("/")) {
			actionName = targetUrl.substring(1);
		} else {
			actionName = targetUrl;
		}
		return actionName;
	}

	public static String readImageData(String imagePath) {
		String imageDataAsString = "";
		try {
			File img = new File(imagePath);
			byte[] imgBytesAsBase64 = Base64.getEncoder().encode(IOUtils.toByteArray(new FileInputStream(img)));
			imageDataAsString = "data:image/jpg;base64," + new String(imgBytesAsBase64);
		} catch (Exception e) {
			imageDataAsString = "";
		}

		return imageDataAsString;
	}

	public static String readImageDataByInputStream(InputStream is) {
		String imageDataAsString = "";
		try {
			byte[] imgBytesAsBase64 = Base64.getEncoder().encode(IOUtils.toByteArray(is));
			imageDataAsString = "data:image/svg+xml;base64," + new String(imgBytesAsBase64);
		} catch (Exception e) {
			imageDataAsString = "";
		}

		return imageDataAsString;
	}

	public static String removeCharacterFromString(String value, String[] charToRemove) {
		String outputValue = "";
		for (String charS : charToRemove) {
			outputValue = value.replace(charS, "").trim();
		}
		return outputValue;
	}

	public static List<String> removeCharacterFromAllStrings(List<String> values, String[] charToRemove) {
		List<String> val = new ArrayList<>();
		for (String value : values) {
			val.add(removeCharacterFromString(value, charToRemove));
		}
		return val;
	}

	public static String html2text(String html) {
		String text = "";

		if (StringUtils.isNotEmpty(html)) {
			text = Jsoup.parse(html).text();
		}
		return text;
	}

	public static String getTypeOfFile(Path path) throws IOException {
		String fileType = "";
		String fileMimeType = Files.probeContentType(path);
		String testForZip = String.valueOf(path);
		if (testForZip.endsWith(".zip")) {
			fileType = "ZIP";
			return fileType;
		}
		if (fileMimeType.contains("pdf")) {
			fileType = "PDF";
		}
		String[] matchImage = new String[] { "jpeg", "jpg", "png" };
		for (String s : matchImage) {
			if (fileMimeType.contains(s)) {
				fileType = "IMAGE";
				break;
			}
		}
		String[] matchAudio = new String[] { "mpeg", "wav" };
		for (String s : matchAudio) {
			if (fileMimeType.contains(s)) {
				fileType = "AUDIO";
				break;
			}
		}
		String[] matchVideo = new String[] { "mp4", "3gp" };
		for (String s : matchVideo) {
			if (fileMimeType.contains(s)) {
				fileType = "VIDEO";
				break;
			}
		}
		String[] matchExcel = new String[] { "ms-excel", "sheet" };
		for (String s : matchExcel) {
			if (fileMimeType.contains(s)) {
				fileType = "EXCEL";
				break;
			}
		}
		String[] matchWord = new String[] { "msword", "wordprocessingml" };
		for (String s : matchWord) {
			if (fileMimeType.contains(s)) {
				fileType = "DOC";
				break;
			}
		}
		String[] matchPpt = new String[] { "powerpoint", "presentationml" };
		for (String s : matchPpt) {
			if (fileMimeType.contains(s)) {
				fileType = "PPT";
				break;
			}
		}
		if (fileMimeType.contains("plain")) {
			fileType = "TEXT";
		}
		return fileType;
	}

	public static String getImageName(String imageCompleteName, String type) {
		String[] imgNameArray;
		String[] imgNameExtensionArray = new String[2];
		imgNameArray = imageCompleteName.split(".jpg");
		if (!imgNameArray[0].equals(imageCompleteName)) {
			imgNameExtensionArray[0] = imgNameArray[0];
			imgNameExtensionArray[1] = ".jpg";
		} else {
			imgNameArray = imageCompleteName.split(".jpeg");
			if (!imgNameArray[0].equals(imageCompleteName)) {
				imgNameExtensionArray[0] = imgNameArray[0];
				imgNameExtensionArray[1] = ".jpeg";
			} else {
				imgNameArray = imageCompleteName.split(".png");
				if (!imgNameArray[0].equals(imageCompleteName)) {
					imgNameExtensionArray[0] = imgNameArray[0];
					imgNameExtensionArray[1] = ".png";
				}
			}
		}

		return imgNameExtensionArray[0] + type + imgNameExtensionArray[1];
	}

	public static SocialProvider toSocialProvider(String providerId) {
		for (SocialProvider socialProvider : SocialProvider.values()) {
			if (socialProvider.getProviderType().equals(providerId)) {
				return socialProvider;
			}
		}
		return null;
	}

	// Check if string is empty or contains the value "Null"
	public static boolean isNullString(String value) {
		if (StringUtils.isBlank(value) || value.equalsIgnoreCase("NULL")) {
			return true;
		}
		return false;
	}

	public static String getSocialMediaServiceLabel(String addThisServiceCode) {
		String mapServiceLabel = Constants.ADD_THIS_OTHER_SHARES;

		for (SocialServiceCode socialServiceCode : SocialServiceCode.values()) {
			if (addThisServiceCode.startsWith(socialServiceCode.getServiceCode())) {
				mapServiceLabel = socialServiceCode.getServiceLabel();
				break;
			}
		}

		return mapServiceLabel;

	}

	public static JSONArray prepareSocialShareJsonArray(Map<String, Integer> serviceCountMap) {
		JSONArray socialMediaShareCount = new JSONArray();
		JSONArray socialMediaServiceShareCount = new JSONArray();

		//Adding header labels
		socialMediaServiceShareCount.put(Constants.ADD_THIS_SHARE_SERVICE);
		socialMediaServiceShareCount.put(Constants.ADD_THIS_SHARE_COUNT);
		socialMediaShareCount.put(socialMediaServiceShareCount);

		//Adding Service data
		for (Entry<String, Integer> socialShareCount : serviceCountMap.entrySet()) {
			socialMediaServiceShareCount = new JSONArray();
			socialMediaServiceShareCount.put(socialShareCount.getKey());
			socialMediaServiceShareCount.put(socialShareCount.getValue());
			socialMediaShareCount.put(socialMediaServiceShareCount);
		}

		return socialMediaShareCount;
	}

	public static Map<String, Integer> socialShareCustomSorting(Map<String, Integer> serviceCountMap) {
		List<Map.Entry<String, Integer>> socialShareList = new LinkedList<>(serviceCountMap.entrySet());
		Collections.sort(socialShareList, (Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) -> {
			if (Constants.ADD_THIS_OTHER_SHARES.equals(o1.getKey())) {
				return 1;
			} else if (Constants.ADD_THIS_OTHER_SHARES.equals(o2.getKey())) {
				return -1;
			} else {
				return (o2.getValue()).compareTo(o1.getValue());
			}
		});

		Map<String, Integer> sortedMap = new LinkedHashMap<>();
		for (Map.Entry<String, Integer> entry : socialShareList) {
			sortedMap.put(entry.getKey(), entry.getValue());
		}
		return sortedMap;
	}

	public static String getIPAddress(HttpServletRequest request) {
		String ipAddress = "";

		final Enumeration<String> headers = request.getHeaders("X-FORWARDED-FOR");
		while (headers.hasMoreElements()) {
			final String[] ips = headers.nextElement().split(",");
			for (int i = 0; i < ips.length; i++) {
				final String proxy = ips[i].trim();
				if (!"unknown".equals(proxy) && !proxy.isEmpty()) {
					return ipAddress;
				}
			}
		}

		if (StringUtils.isBlank(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("Proxy-Client-IP");
		}
		if (StringUtils.isBlank(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("WL-Proxy-Client-IP");
		}
		if (StringUtils.isBlank(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getRemoteAddr();
		}
		return ipAddress;
	}

	public static String convertSetToString(Set<Long> idList) {
		StringBuilder artIds = new StringBuilder();
		for (Iterator<Long> iterator = idList.iterator(); iterator.hasNext();) {
			artIds.append(iterator.next().longValue()).append((iterator.hasNext() ? "," : ""));
		}
		return artIds.toString();
	}

	public static String ignoreSpecialCharacter(String input) {
		return input.replaceAll("[^a-zA-Z_\\s+]", " ");
	}

	public static String ignoreBracketsCharacter(String input) {
		return input.replaceAll("(\\[(.*?)\\].*)", "$2");
	}

	public static List<Object> nullSafeList(List<Object> other) {
		return other == null ? Collections.emptyList() : other;
	}

	public static boolean isNumeric(String s) {
		return s.matches("[-+]?\\d*\\.?\\d+");
	}

	public static String getArticleAccessUrl(Article article, LocalDate articleCheckDate) {

		String accessUrl = Constants.FILE_SEP + article.getjCodeAlias() + Constants.FILE_SEP + article.getArticleUrl();

		if (article.getOnlinePubDate() != null) {
			LocalDate articleOnlinePublishDate = LocalDateUtil.convertStringToDate("yyyy-MM-dd", article.getOnlinePubDate());
			if (articleOnlinePublishDate != null && articleOnlinePublishDate.isBefore(articleCheckDate)) {
				accessUrl = Constants.FILE_SEP + "doi" + Constants.FILE_SEP + "abs" + Constants.FILE_SEP + article.getArticleDoi();
			}
		} else if (article.getPubDate() != null) {
			LocalDate articleOnlinePublishDate = LocalDateUtil.convertStringToDate("yyyy-MM-dd", article.getPubDate());
			if (articleOnlinePublishDate != null && articleOnlinePublishDate.isBefore(articleCheckDate)) {
				accessUrl = Constants.FILE_SEP + "doi" + Constants.FILE_SEP + "abs" + Constants.FILE_SEP + article.getArticleDoi();
			}
		}

		return accessUrl;

	}

	public static String convertToShoppingCartId(Set<String> articleList) {
		StringBuilder artDOIs = new StringBuilder();
		if (CollectionUtils.isNotEmpty(articleList)) {
			for (Iterator<String> iterator = articleList.iterator(); iterator.hasNext();) {
				artDOIs.append(iterator.next());
				artDOIs.append(iterator.hasNext() ? "," : "");
			}
		}
		return artDOIs.toString();
	}

	public static String getRequestParameterValues(HttpServletRequest request, String s1, String s2) {
		if (StringUtils.isNotBlank(request.getParameter(s1))) {
			return request.getParameter(s1);
		} else {
			return request.getParameter(s2);
		}
	}

	public static String clearSolrQuery(StringBuilder completeQuery) {
		String solrQuery = completeQuery.toString();
		if (solrQuery.endsWith(Constants.AND)) {
			solrQuery = solrQuery.substring(0, solrQuery.length() - 4);
		}

		return solrQuery + " AND title:[ * TO * ]";
	}

	public static boolean isValidForOpenURL(SearchDTO searchDTO) {
		if ((!StringUtils.isEmpty(searchDTO.getType()) && (!"info:ofi/fmt:kev:mtx:journal".equals(searchDTO.getType())))) {
			return false;
		}

		// If genre is set, then only "article" is acceptable
		if ((!StringUtils.isBlank(searchDTO.getArticleType()) && (!"article".equals(searchDTO.getArticleType())))) {
			return false;
		}

		// DOI is stand-alone. No other properties required.
		if (!StringUtils.isBlank(searchDTO.getId())) {
			return true;
		}

		// we need at least one of these to know what title to lookup
		if (StringUtils.isBlank(searchDTO.getMainTitle()) && StringUtils.isBlank(searchDTO.getIssn()) && StringUtils.isBlank(searchDTO.getEissn())) {
			return false; // don't know which title they're looking for
		}

		return true;
	}

	public static String getInstituteId(HttpServletRequest request) {
		SessionTrackingObject sto = getSTO(request);
		if (sto != null) {
			return CollectionUtils.isNotEmpty(sto.getInstitutes()) ? sto.getInstitutes().get(0).getInstituteId() : "0";
		}
		return "0";
	}

	//  code for payment gateway authentication
	public static String getBasicAuthorizationHeader(String username, String password) {
		return Constants.BASIC + " " + encodeCredentials(username, password);
	}

	public static String encodeCredentials(String username, String password) {
		String cred = username + ":" + password;
		String encodedValue = null;
		byte[] encodedBytes = org.apache.commons.codec.binary.Base64.encodeBase64(cred.getBytes());
		encodedValue = new String(encodedBytes);

		return encodedValue;

	}

	public static String getAuthorizationHeaderForAccessToken(String accessToken) {
		return Constants.BEARER + " " + accessToken;
	}

	/**
	 * Extract long value from the given string value from the given begin index to the given end index as a long. If the string is empty, then -1 will be returned
	 * @param value The string value to return a substring as long for.
	 * @param beginIndex The begin index of the substring to be returned as long.
	 * @param endIndex The end index of the substring to be returned as long.
	 * @return A substring of the given string value as long or -1 if substring is empty.
	 */
	public static long extractLongFromString(String value, int beginIndex, int endIndex) {
		String substring = value.substring(beginIndex, endIndex);
		return (substring.length() > 0) ? Long.parseLong(substring) : -1;
	}

	public static String convertToBookList(List<TopArtifactSearchResult> topArticleSearchResults) {
		StringBuilder sb = new StringBuilder();
		TopArtifactSearchResult topArticleSearchResult;
		int count = 0;
		if (CollectionUtils.isNotEmpty(topArticleSearchResults)) {
			for (Iterator<TopArtifactSearchResult> iterator = topArticleSearchResults.iterator(); iterator.hasNext();) {
				topArticleSearchResult = iterator.next();
				// Getting DOI
				String label = topArticleSearchResult.getLabel();
				String labelPrefix = label.split("/")[1];
				if (count < 10) {
					if (!StringUtils.isBlank(topArticleSearchResult.getUrl())) {
						if ("eReader".equals(labelPrefix)) {
							String chapterURI = label.replace("/eReader/chapter", "");
							String isbn = chapterURI.split("/")[1];

							sb.append(isbn);
							count++;
							sb.append(",");
						}

					}
				} else {
					break;
				}
			}
		}
		return sb.toString();
	}

	public static String convertToVideoList(List<TopArtifactSearchResult> topArticleSearchResults) {
		StringBuilder sb = new StringBuilder();
		TopArtifactSearchResult topArticleSearchResult;
		if (CollectionUtils.isNotEmpty(topArticleSearchResults)) {
			for (Iterator<TopArtifactSearchResult> iterator = topArticleSearchResults.iterator(); iterator.hasNext();) {
				topArticleSearchResult = iterator.next();
				// Getting DOI
				String label = topArticleSearchResult.getLabel();
				String labelPrefix = label.split("/")[1];

				if (!StringUtils.isBlank(topArticleSearchResult.getUrl())) {
					if ("video".equals(labelPrefix)) {
						String videoUri = label.replace("/video", "");
						String isbn = videoUri.substring(videoUri.lastIndexOf('/') + 1);

						sb.append(isbn);
						sb.append(",");
					}
				}
			}
		}
		return sb.toString();
	}

	public static String convertToArtifactsList(List<TopArtifactSearchResult> topArticleSearchResults) {
		StringBuilder sb = new StringBuilder();
		TopArtifactSearchResult topArticleSearchResult;
		if (CollectionUtils.isNotEmpty(topArticleSearchResults)) {
			for (Iterator<TopArtifactSearchResult> iterator = topArticleSearchResults.iterator(); iterator.hasNext();) {
				topArticleSearchResult = iterator.next();
				// Getting DOI
				String label = topArticleSearchResult.getLabel();

				if (label != null && !label.equalsIgnoreCase("stat")) {

					String labelPrefix = label.split("/")[1];
					if (!StringUtils.isBlank(topArticleSearchResult.getUrl())) {
						if ("Video".equalsIgnoreCase(labelPrefix)) {
							String videoUri = label.replace("/Video", "");
							String isbn = videoUri.substring(videoUri.lastIndexOf('/') + 1);

							sb.append(isbn);
							sb.append(",");
						} else if ("eReader".equalsIgnoreCase(labelPrefix)) {
							String chapterURI = label.replace("/eReader/chapter", "");
							String isbn = chapterURI.split("/")[0];

							sb.append(isbn);
							sb.append(",");
						} else if ("doi".equalsIgnoreCase(labelPrefix)) {
							String doi = label.replace("/doi/pdfreader/", "").replace("doi/abs/", "");

							sb.append(doi);
							sb.append(",");
						}

					}
				} else if ("stat".equalsIgnoreCase(label)) {
					sb.append(topArticleSearchResult.getDoi());
				}
				sb.append(",");
			}
		}
		return sb.toString();
	}

	public static <T> Predicate<T> distinctByKey(Function<? super T, Object> keyExtractor) {
		Map<Object, Boolean> map = new ConcurrentHashMap<>();
		return t -> map.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
	}
	
	public static String convertToArticleIDs(List<Article> articleList) {
		StringBuilder artIDs = new StringBuilder();
		Article articleIds;
		if (CollectionUtils.isNotEmpty(articleList)) {
			for (Iterator<Article> iterator = articleList.iterator(); iterator.hasNext();) {
				articleIds = iterator.next();
				artIDs.append(articleIds.getArticleId());
				artIDs.append(iterator.hasNext() ? "," : "");
			}
		}
		return artIDs.toString();
	}
}