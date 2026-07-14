package com.mps.common.webapp.action;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;

import com.mps.book.util.ScholarStorBookResourceAccessUtil;
import com.mps.ciplamed.service.CiplaBrowseService;
import com.mps.common.Constants;
import com.mps.common.authentication.RoleManager;
import com.mps.common.authentication.UserManager;
import com.mps.common.model.PublishedContentDetailDTO;
import com.mps.common.model.PublisherDTO;
import com.mps.common.model.Recommendation;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.SubjectCategoryData;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.SubjectCategoryService;
import com.mps.common.util.MailEngine;
import com.mps.common.webapp.util.S3Detail;
import com.opensymphony.xwork2.ActionSupport;

/**
 * Implementation of <strong>ActionSupport</strong> that contains convenience
 * methods for subclasses. For example, getting the current user and saving
 * messages/errors. This class is intended to be a base class for all Action
 * classes.
 *
 */
public class BaseAction extends ActionSupport {
	private static final long serialVersionUID = 3525445612504421307L;
	private final transient Logger logger = LogManager.getLogger(getClass());

	protected static DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MMMM-yyyy");
	protected static final String FREEMARKER = "freemarker";
	public static final String CANCEL = "cancel";
	public static final String FILE_SEP = "/";

	@Autowired
	protected IBrowseService iBrowseService;

	@Autowired
	SubjectCategoryService subjectCategoryService;

	@Autowired
	private CiplaBrowseService ciplaBrowseService;

	@Value("${home.page.url}")
	private String homePageUrl;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Value("${environment.type}")
	private String environmentType;

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${use.aws.s3}")
	private String useAWSS3;

	@Value("${s3.bucket.name}")
	private String s3BucketName;

	@Value("${s3.access.key}")
	private String s3AccessKey;

	@Value("${s3.secret.key}")
	private String s3SecretKey;

	@Value("${s3.region}")
	private String s3Region;

	@Value("${cloudfront.url}")
	private String cloudfrontURL;

	@Value("${page.no.of.items}")
	private int defaultNoOfItems;

	@Value("${page.no.of.videos}")
	private int defaultNoOfVideos;

	@Value("${smtp.enable}")
	private String mailEnabled;

	@Value("${mail.debug}")
	private String mailDebug;

	@Value("${mail.transport.protocol}")
	private String appTransportProtocol;

	@Value("${mail.smtp.host}")
	private String appMailHost;

	@Value("${mail.smtp.port}")
	private String appMailPort;

	@Value("${mail.smtp.auth}")
	private String appMailAuthenticate;

	@Value("${mail.smtp.starttls.enable}")
	private String appMailStarttls;

	@Value("${mail.smtp.user}")
	private String appMailUserid;

	@Value("${mail.smtp.pwd}")
	private String appMailPassword;

	@Value("${default.from.email}")
	private String appFromEmail;

	@Value("${cipla.my.page.url}")
	private String ciplaHomePageUrl;

	private UserManager userManager;
	private RoleManager roleManager;

	@Value("${endocrine.refer.page.url}")
	private String sunPharmaHomePageUrl;
	
	@Value("${entcrine.refer.page.url}")
	private String entPharmaHomePageUrl;
	
	@Value("${organscrine.refer.page.url}")
	private String organsPharmaHomePageUrl;
	
	@Value("${orthocrine.refer.page.url}")
	private String orthocrineReferPageUrl;
	
	@Value("${imedicine.refer.page.url}")
	private String imedicineReferPageUrl;
	
	@Value("${dbgyncrine.refer.page.url}")
	private String obgynPharmaHomePageurl;
	
	/**
	 * Subscription Place Order for Journal :(SCHOLARSTOR-1164)
	 */
	@Value("${default.cc.email}")
	private String appCCEmail;
	
	/**
	 * Indicator if the user clicked cancel
	 */
	private String cancel;

	/**
	 * Indicator for the page the user came from.
	 */
	private String from;
	/**
	 * Set to "delete" when a "delete" request parameter is passed in
	 */
	private String delete;
	/**
	 * Set to "save" when a "save" request parameter is passed in
	 */
	private String save;
	/**
	 * MailEngine for sending e-mail
	 */
	private MailEngine mailEngine;
	/**
	 * A message pre-populated with default data
	 */
	private SimpleMailMessage mailMessage;
	/**
	 * Freemarker template to use for e-mailing
	 */
	private String templateName;
	private String targetUrl;

	/**
	 * Constant for cancel result String
	 */
	
	//TODO pay pal credential
	@Value("${pay.pal.authorization}")
    private String apiAuthorizaionKey;
	
	@Value("${pay.pal.client.id}")
    private String apiClientId;
	
	@Value("${pay.pal.client.secret}")
    private String apiClientSecretKey;
	
	@Value("${client.mode}")
    private String apiClientMode;
	
	public String getApiAuthorizaionKey() {
		return apiAuthorizaionKey;
	}
	public void setApiAuthorizaionKey(String apiAuthorizaionKey) {
		this.apiAuthorizaionKey = apiAuthorizaionKey;
	}
	public String getApiClientId() {
		return apiClientId;
	}
	public void setApiClientId(String apiClientId) {
		this.apiClientId = apiClientId;
	}

	public String getApiClientSecretKey() {
		return apiClientSecretKey;
	}

	public void setApiClientSecretKey(String apiClientSecretKey) {
		this.apiClientSecretKey = apiClientSecretKey;
	}
	
	public String getApiClientMode() {
		return apiClientMode;
	}
	public void setApiClientMode(String apiClientMode) {
		this.apiClientMode = apiClientMode;
	}
	public Logger getLogger() {
		return logger;
	}

	public String getAppFromEmail() {
		return appFromEmail;
	}

	public void setAppFromEmail(String appFromEmail) {
		this.appFromEmail = appFromEmail;
	}

	public UserManager getUserManager() {
		return userManager;
	}

	public void setUserManager(UserManager userManager) {
		this.userManager = userManager;
	}

	public RoleManager getRoleManager() {
		return roleManager;
	}

	public void setRoleManager(RoleManager roleManager) {
		this.roleManager = roleManager;
	}

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public String getDelete() {
		return delete;
	}

	public void setDelete(String delete) {
		this.delete = delete;
	}

	public String getSave() {
		return save;
	}

	public void setSave(String save) {
		this.save = save;
	}

	public MailEngine getMailEngine() {
		return mailEngine;
	}

	public void setMailEngine(MailEngine mailEngine) {
		this.mailEngine = mailEngine;
	}

	public SimpleMailMessage getSimpleMailMessage() {
		return mailMessage;
	}

	public void setMailMessage(SimpleMailMessage mailMessage) {
		this.mailMessage = mailMessage;
	}

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public String getTargetUrl() {
		return targetUrl;
	}

	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}

	public String getHomePageUrl() {
		return homePageUrl;
	}

	public void setHomePageUrl(String homePageUrl) {
		this.homePageUrl = homePageUrl;
	}

	public String getEnvironmentTypeStaging() {
		return environmentTypeStaging;
	}

	public void setEnvironmentTypeStaging(String environmentTypeStaging) {
		this.environmentTypeStaging = environmentTypeStaging;
	}

	public String getEnvironmentType() {
		return environmentType;
	}

	public void setEnvironmentType(String environmentType) {
		this.environmentType = environmentType;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getUseAWSS3() {
		return useAWSS3;
	}

	public void setUseAWSS3(String useAWSS3) {
		this.useAWSS3 = useAWSS3;
	}

	/*public String getS3BucketName() {
		return s3BucketName;
	}*/

	public void setS3BucketName(String s3BucketName) {
		this.s3BucketName = s3BucketName;
	}

	public String getS3AccessKey() {
		return s3AccessKey;
	}

	public void setS3AccessKey(String s3AccessKey) {
		this.s3AccessKey = s3AccessKey;
	}

	public String getS3SecretKey() {
		return s3SecretKey;
	}

	public void setS3SecretKey(String s3SecretKey) {
		this.s3SecretKey = s3SecretKey;
	}

	public String getCloudfrontURL() {
		return cloudfrontURL;
	}

	public void setCloudfrontURL(String cludfrontURL) {
		this.cloudfrontURL = cludfrontURL;
	}

	public int getDefaultNoOfItems() {
		return defaultNoOfItems;
	}

	public void setDefaultNoOfItems(int defaultNoOfItems) {
		this.defaultNoOfItems = defaultNoOfItems;
	}

	public int getDefaultNoOfVideos() {
		return defaultNoOfVideos;
	}

	public void setDefaultNoOfVideos(int defaultNoOfVideos) {
		this.defaultNoOfVideos = defaultNoOfVideos;
	}

	public S3Detail getS3Detail() {
		return new S3Detail(s3BucketName, s3AccessKey, s3SecretKey, s3Region, cloudfrontURL);
	}

	public String getCiplaHomePageUrl() {
		return ciplaHomePageUrl;
	}

	public void setCiplaHomePageUrl(String ciplaHomePage) {
		this.ciplaHomePageUrl = ciplaHomePage;
	}

	public String getSunPharmaHomePageUrl() {
		return sunPharmaHomePageUrl;
	}

	public void setSunPharmaHomePageUrl(String sunPharmaHomePageUrl) {
		this.sunPharmaHomePageUrl = sunPharmaHomePageUrl;
	}

	/**
	 * Simple method that returns "cancel" result
	 *
	 * @return "cancel"
	 */
	public String cancel() {
		return cancel;
	}

	/**
	 * Save the message in the session, appending if messages already exist
	 *
	 * @param msg
	 *            the message to put in the session
	 */
	@SuppressWarnings("unchecked")
	protected void saveMessage(String msg) {
		List<String> messages = (List<String>) getRequest().getSession().getAttribute("messages");
		if (messages == null) {
			messages = new ArrayList<>();
		}
		messages.add(msg);
		getRequest().getSession().setAttribute("messages", messages);
	}

	/**
	 * Convenience method to get the Configuration HashMap from the servlet
	 * context.
	 *
	 * @return the user's populated form from the session
	 */
	@SuppressWarnings("unchecked")
	protected Map<Object, Object> getConfiguration() {
		Map<Object, Object> config = (HashMap<Object, Object>) getSession().getServletContext().getAttribute(Constants.CONFIG);
		// so unit tests don't puke when nothing's been set
		if (config == null) {
			return new HashMap<>();
		}
		return config;
	}

	/**
	 * Convenience method to get the request
	 *
	 * @return current request
	 */
	protected HttpServletRequest getRequest() {
		return ServletActionContext.getRequest();
	}

	/**
	 * Convenience method to get the response
	 *
	 * @return current response
	 */
	protected HttpServletResponse getResponse() {
		return ServletActionContext.getResponse();
	}

	/**
	 * Convenience method to get the session. This will create a session if one
	 * doesn't exist.
	 *
	 * @return the session from the request (request.getSession()).
	 */
	protected HttpSession getSession() {
		return getRequest().getSession();
	}

	protected void saveRefererToSession(HttpServletRequest request, String referer) {
		/*
		 * if (referer == null) { referer = "/home"; }
		 */

		HttpSession session = request.getSession();
		session.setAttribute(Constants.REFERER, referer);
	}

	protected void saveRefererToRequest(HttpServletRequest request, String referer) {
		/*
		 * if (referer == null) { referer = "/home"; }
		 */

		request.setAttribute(Constants.REFERER, referer);
	}

	protected void saveRefererToRequest(HttpServletRequest request) {
		String ref = request.getHeader("Referer");
		saveRefererToRequest(request, ref);
	}

	protected void saveRefererToSession(HttpServletRequest request) {
		String ref = request.getHeader("Referer");
		saveRefererToSession(request, ref);
	}

	protected String getTemplatePath() {
		String path = "/";
		if (getSession().getServletContext().getInitParameter("TemplatePath") != null) {
			path = getSession().getServletContext().getInitParameter("TemplatePath");
		}
		if (path.startsWith("file")) {
			path = path.substring(Constants.FILESUBSTRLENGTH);
		}

		return path;
	}

	protected void savePropertiesInSession(HttpServletRequest request) {
		HttpSession session = request.getSession();
		if (session.getAttribute("defaultNoOfItems") == null) {
			session.setAttribute("defaultNoOfItems", getDefaultNoOfItems());
		}

		if (session.getAttribute("defaultNoOfVideos") == null) {
			session.setAttribute("defaultNoOfVideos", getDefaultNoOfVideos());
		}

	}

	public void publisherSocialLinks(String publisherCode) {
		HttpSession session = getRequest().getSession();
		if ((session.getAttribute("publisherSocialFacebook") == null) || (session.getAttribute("publisherSocialLinkedin") == null) || (session.getAttribute("publisherSocialTwitter")) == null) {
			PublisherDTO publisherDTO = iBrowseService.getPublisherDetailByCode(publisherCode, useAWSS3, cloudfrontURL);
			session.setAttribute("publisherSocialFacebook", publisherDTO.getFacebookProfile());
			session.setAttribute("publisherSocialLinkedin", publisherDTO.getLinkedinProfile());
			session.setAttribute("publisherSocialTwitter", publisherDTO.getTwitterProfile());
		}
	}

	public Properties getMailProperties() {
		Properties properties = new Properties();
		properties.put("mail.debug", mailDebug);
		properties.put("mail.transport.protocol", appTransportProtocol);
		properties.put("mail.smtp.host", appMailHost);
		properties.put("mail.smtp.port", appMailPort);
		properties.put("mail.smtp.auth", appMailAuthenticate);
		properties.put("mail.smtp.user", appMailUserid);
		properties.put("mail.smtp.pwd", appMailPassword);
		properties.put("mail.smtp.starttls.enable", appMailStarttls);
		return properties;
	}

	public void fetchCommonData(HttpServletRequest request) {
		PublisherDTO publisherDetail = iBrowseService.getPublisherDetailByCode(getPublisherCode(), useAWSS3, cloudfrontURL);
		request.setAttribute("publisherDetail", publisherDetail);

		List<Recommendation> recommendations = iBrowseService.getRecommendations(true, true, useAWSS3, cloudfrontURL);
		request.setAttribute("recommendations", recommendations);
		SessionTrackingObject sto = ScholarStorBookResourceAccessUtil.getSessionTrackingObject(request);
		if (sto != null && sto.getUser() != null && sto.getUser().getIsCiplaUser().equalsIgnoreCase("Y")) {
			List<SubjectCategoryData> specialityList = ciplaBrowseService.getSecondLevelSubjectCategories(true, sto.getUser().getSpeciality());

			request.setAttribute("specialityList", specialityList);
		} else {
			List<SubjectCategoryData> specialityList = subjectCategoryService.getSecondLevelSubjectCategories(true);
			request.setAttribute("specialityList", specialityList);
		}
		PublishedContentDetailDTO publishedContentDetail = iBrowseService.getPublisherContentDetail(getPublisherCode());
		request.setAttribute("publishedContentDetail", publishedContentDetail);
	}

	public String getAppCCEmail() {
		return appCCEmail;
	}

	public void setAppCCEmail(String appCCEmail) {
		this.appCCEmail = appCCEmail;
	}
	public String getEntPharmaHomePageUrl() {
		return entPharmaHomePageUrl;
	}
	public void setEntPharmaHomePageUrl(String entPharmaHomePageUrl) {
		this.entPharmaHomePageUrl = entPharmaHomePageUrl;
	}
	public String getOrgansPharmaHomePageUrl() {
		return organsPharmaHomePageUrl;
	}
	public void setOrgansPharmaHomePageUrl(String organsPharmaHomePageUrl) {
		this.organsPharmaHomePageUrl = organsPharmaHomePageUrl;
	}
	public String getOrthocrineReferPageUrl() {
		return orthocrineReferPageUrl;
	}
	public void setOrthocrineReferPageUrl(String orthocrineReferPageUrl) {
		this.orthocrineReferPageUrl = orthocrineReferPageUrl;
	}
	public String getImedicineReferPageUrl() {
		return imedicineReferPageUrl;
	}
	public void setImedicineReferPageUrl(String imedicineReferPageUrl) {
		this.imedicineReferPageUrl = imedicineReferPageUrl;
	}
	public String getObgynPharmaHomePageurl() {
		return obgynPharmaHomePageurl;
	}
	public void setObgynPharmaHomePageurl(String obgynPharmaHomePageurl) {
		this.obgynPharmaHomePageurl = obgynPharmaHomePageurl;
	}
}
