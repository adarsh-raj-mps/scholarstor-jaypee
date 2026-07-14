package com.mps.common.webapp.interceptor;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * @this class act as a intercepter for every request and checks if the request
 *       is coming from a valid IP range if it is coming from a valid IP range
 *       then fetches it subscribed dois and put them in map
 * @doimap: it contains DOI as key and subscription type as value.
 */

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.InstituteDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.Institute;
import com.mps.common.model.ReferrerDetails;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.model.UserAccessAnalytics;
import com.mps.common.service.AccessControl;
import com.mps.common.service.IBrowseService;
import com.mps.common.service.ResourceAccessControl;
import com.mps.common.service.UserAccessAnalyticsService;
import com.mps.common.webapp.util.CookieUtility;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;
import com.mps.common.webapp.util.SubscriptionScope;
import com.mps.common.webapp.util.SubscriptionSource;
import com.mps.journal.model.Subscription;
import com.mps.journal.model.SubscriptionSet;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.Interceptor;

@Service("InstituteService")
public class AuthenticationInterceptor implements Interceptor {
	private static final long serialVersionUID = 2720891595335292157L;

	@Autowired
	private AccessControl accessControl;

	@Autowired
	private CookieUtility cookieUtility;

	@Autowired
	private ResourceAccessControl resourceAccessControl;

	@Autowired
	UserAccessAnalyticsService userAccessAnalyticsService;

	@Autowired
	IBrowseService browseService;
	
	@Autowired
	private InstituteDAO insDao;

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	@Value("${publisher.code}")
	private String publisherCode;

	@Value("${orthocrine.home.page.url}")
	private String orthocrineUrlHome;

	@Value("${orthocrine.home.securepage.url}")
	private String orthocrineUrlSecureHome;
	private String instituteCode="OTH";

	private static final Logger log = LogManager.getLogger(AuthenticationInterceptor.class);

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {
		log.debug("Inside authentication interceptor");
		try {
			HttpServletRequest request = ServletActionContext.getRequest();
			HttpSession session = request.getSession();
			String sessionId = session.getId();
			String userAgent = request.getHeader("User-Agent");
			HttpServletResponse response = ServletActionContext.getResponse();
			SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
			String authenticationtype = "";
			String authenticationvalue = "";
			String url = request.getServerName();
			log.info("The Given URL In Authentication Interceptopr is" + url);
			
			if (environmentTypeStaging.equals(Constants.ENVIRONMENT_TYPE_STAGING_YES)) {
				if (sto == null) {
					sto = new SessionTrackingObject();
				}
			} else {

				if (sto == null) {
					sto = new SessionTrackingObject();
				}
				String clientIp = null;
				clientIp = "";
				if (request.getHeader("X-FORWARDED-FOR") != null) {
					clientIp = request.getHeader("X-FORWARDED-FOR");
					log.debug("AuthenticationInterceptor X-FORWARDED-FOR :" + clientIp);
					String[] ips = clientIp.split(",");
					if (ips.length > 1) {
						clientIp = ips[ips.length - 2].trim();
					} else if (ips.length == 1) {
						clientIp = ips[0].trim();
					}
				}
				log.info("AuthenticationInterceptor clientIp after:" + clientIp);
				if (StringUtils.isBlank(clientIp) || "unknown".equalsIgnoreCase(clientIp)) {
					clientIp = request.getRemoteAddr();
				}
				request.setAttribute("ipAddress", clientIp);
				log.info("AuthenticationInterceptor clientIp :" + clientIp);
				log.debug("AuthenticationInterceptor clientIp :" + clientIp);

				List<Institute> institutes = null;
				List<Subscription> subscriptions = null;
				List<SubscriptionSet> subscriptionSetList = null;
				List<String> contentBundleList = null;

				log.info(" In Authentication interceptor :   Shibboleth Organisation header value 2  is " + request.getHeader("ajp_organisationNum"));

				//If User sign in with Shibboleth
				log.info(" In Authentication interceptor :   Shibboleth header value is " + request.getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER));
				String shibIdentityProvider = null;
				String pairtokenvalue = null;
				String openathensID = null;
				boolean openathenscope = false;
				String reffererUrl = null;
				Cookie[] cookies = request.getCookies();
				log.info("Shibboleth Ajb Header" + request.getHeader("AJP_Shib-Identity-Provider"));
				if (institutes == null) {
					if (CollectionUtils.isEmpty(sto.getInstitutes())) {
						if (StringUtils.isNotBlank(request.getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER))) {
							shibIdentityProvider = request.getHeader(Constants.SHIBBOLETH_IDENTITY_HEADER);
							if (StringUtils.isNotBlank(request.getHeader(Constants.OPENATHENS_ORGANISATION_HEADER))) {
								openathensID = request.getHeader(Constants.OPENATHENS_ORGANISATION_HEADER);
							}
						} else if (cookies != null) {
							for (Cookie cookie : cookies) {
								if (cookie.getName().equalsIgnoreCase(Constants.AUTHENTICATION_TYPE)) {
									authenticationtype = cookie.getValue();

								}

								if (cookie.getName().equalsIgnoreCase(Constants.AUTHENTICATED_VALUE)) {
									authenticationvalue = cookie.getValue();
									authenticationvalue = cookieUtility.getDecryptedCartItemIds(authenticationvalue);

								}

								if (cookie.getName().equalsIgnoreCase(Constants.SHIBBOLETH_ENTITY_ID)) {
									log.info("Authentication interceptor entity ID is " + cookie.getValue());
									shibIdentityProvider = cookie.getValue();
									shibIdentityProvider = cookieUtility.getDecryptedCartItemIds(shibIdentityProvider);
								}

								if (authenticationtype.equalsIgnoreCase(Constants.OPENATHENS)) {
									openathensID = authenticationvalue;
								} else if (authenticationtype.equalsIgnoreCase(Constants.HTTPREFFERER)) {
									reffererUrl = authenticationvalue;
								} else if (authenticationtype.equalsIgnoreCase(Constants.SHIBBOLETH)) {
									shibIdentityProvider = authenticationvalue;
								} else if (authenticationtype.equalsIgnoreCase(Constants.PAIRTOKEN)) {
									pairtokenvalue = authenticationvalue;
								}
								if (cookie.getName().equalsIgnoreCase(Constants.SCOPE)) {
									if (cookie.getValue().equals(Constants.USE_OPENATHENS)) {
										openathenscope = true;
										cookie.setValue(null);
										cookie.setMaxAge(0);
										cookie.setPath("/");
										response.addCookie(cookie);
									}
								}
							}
						}

						if (StringUtils.isNotBlank(shibIdentityProvider)) {
							log.info(" In Shibboleth institutes : " + openathensID + "Scope of openathens " + openathenscope);
							if (StringUtils.isNotBlank(openathensID) || openathenscope) {

								institutes = accessControl.getInstituteinfoByOpenAthens(openathensID);
								authenticationtype = Constants.OPENATHENS;
								if (StringUtils.isNotBlank(openathensID) && CollectionUtils.isNotEmpty(institutes)) {
									authenticationvalue = openathensID;
									String shibdentityId = cookieUtility.encryprCookies(shibIdentityProvider);

									cookieUtility.setCookies(Constants.SHIBBOLETH_ENTITY_ID, shibdentityId);

								} else if (CollectionUtils.isEmpty(institutes) && !openathenscope) {
									institutes = accessControl.getInstituteinfoByShibboleth(shibIdentityProvider);
									if (CollectionUtils.isNotEmpty(institutes)) {
										authenticationtype = Constants.SHIBBOLETH;
										authenticationvalue = shibIdentityProvider;
									}
								}

							} else if (StringUtils.isNotBlank(shibIdentityProvider)) {
								institutes = accessControl.getInstituteinfoByShibboleth(shibIdentityProvider);
								authenticationtype = Constants.SHIBBOLETH;
								authenticationvalue = shibIdentityProvider;
							}
							if (!CollectionUtils.isEmpty(institutes)) {
								log.info(" In Shibboleth institutes : " + institutes.get(0).getInstituteName());
								subscriptions = accessControl.getSubscriptions(institutes);
								sto.setInstitutes(institutes);
								if (!CollectionUtils.isEmpty(subscriptions)) {
									SubscriptionSet subscriptionSet = new SubscriptionSet();
									subscriptionSet.setSubscriptions(SubscriptionSource.Referral, SubscriptionScope.Journal, subscriptions);

									for (Subscription subscription : subscriptions) {
										log.info("Shibboleth Journal Code : " + subscription.getJournalCode());
									}

									if (sto.getSubscriptionSet() != null) {
										sto.getSubscriptionSet().add(subscriptionSet);
									} else {
										subscriptionSetList = new ArrayList<>();
										subscriptionSetList.add(subscriptionSet);
										sto.setSubscriptionSet(subscriptionSetList);
									}

								}
								sto.setSubscriptions(subscriptions);
								sto.setIpAddr(clientIp);
							}
						}

						String pairToken = StringUtils.isNotBlank(pairtokenvalue) ? pairtokenvalue : request.getParameter("pairAccessToken");

						if (!StringUtils.isEmpty(pairToken)) {

							institutes = accessControl.getInstituteinfoByAccessToken(pairToken);
							if (!CollectionUtils.isEmpty(institutes)) {
								subscriptions = accessControl.getSubscriptions(institutes);
								sto.setInstitutes(institutes);
								if (CollectionUtils.isNotEmpty(subscriptions)) {
									SubscriptionSet subscriptionSet = new SubscriptionSet();
									subscriptionSet.setSubscriptions(SubscriptionSource.Referral, SubscriptionScope.Journal, subscriptions);

									if (sto.getSubscriptionSet() != null) {
										sto.getSubscriptionSet().add(subscriptionSet);
									} else {
										subscriptionSetList = new ArrayList<>();
										subscriptionSetList.add(subscriptionSet);
										sto.setSubscriptionSet(subscriptionSetList);
									}
								}
								sto.setSubscriptions(subscriptions);
								sto.setIpAddr(clientIp);
								authenticationtype = Constants.PAIRTOKEN;
								authenticationvalue = pairToken;
							}

						}

						if (sto.getUser() != null && (sto.getUser().getCustomerType().equals(CustomerType.SUNPHARMA.toString())|| sto.getUser().getCustomerType().equals(CustomerType.ENTPHARMA.toString())|| sto.getUser().getCustomerType().equals(CustomerType.ORGANSPHARMA.toString())|| sto.getUser().getCustomerType().equals(CustomerType.ORTHOPHARMA.toString())|| sto.getUser().getCustomerType().equals(CustomerType.IMEDICINE.toString()) || sto.getUser().getCustomerType().equals(CustomerType.OBGYNPHARMA.toString()))) {

							institutes = accessControl.getInstituteinfoByInstUser(sto.getUser().getUserId());
							if (!CollectionUtils.isEmpty(institutes)) {
								subscriptions = accessControl.getSubscriptions(institutes);
								sto.setInstitutes(institutes);
								if (CollectionUtils.isNotEmpty(subscriptions)) {
									SubscriptionSet subscriptionSet = new SubscriptionSet();
									subscriptionSet.setSubscriptions(SubscriptionSource.Referral, SubscriptionScope.Journal, subscriptions);

									if (sto.getSubscriptionSet() != null) {
										sto.getSubscriptionSet().add(subscriptionSet);
									} else {
										subscriptionSetList = new ArrayList<>();
										subscriptionSetList.add(subscriptionSet);
										sto.setSubscriptionSet(subscriptionSetList);
									}
								}
								sto.setSubscriptions(subscriptions);
								sto.setIpAddr(clientIp);
								//	authenticationtype = Constants.PAIRTOKEN;
								//	authenticationvalue = pairToken;
							}

						}

						institutes = accessControl.getInstituteInfo(clientIp);
						if (!CollectionUtils.isEmpty(institutes)) {
							log.debug("AuthenticationInterceptor IP Institute :" + institutes.get(0).getInstituteName());
							subscriptions = accessControl.getSubscriptions(institutes);
							sto.setInstitutes(institutes);
							if (!CollectionUtils.isEmpty(subscriptions)) {
								SubscriptionSet ipSsubscriptionSet = new SubscriptionSet();
								ipSsubscriptionSet.setSubscriptions(SubscriptionSource.IP, SubscriptionScope.Journal, subscriptions);
								if (sto.getSubscriptionSet() != null) {
									sto.getSubscriptionSet().add(ipSsubscriptionSet);
								} else {
									subscriptionSetList = new ArrayList<>();
									subscriptionSetList.add(ipSsubscriptionSet);
									sto.setSubscriptionSet(subscriptionSetList);
								}
							}
							sto.setSubscriptions(subscriptions);
							sto.setIpAddr(clientIp);

						} else if (CollectionUtils.isEmpty(institutes)) {
							String httpReffererUrl = null;
							log.info("The refferer url is  " + httpReffererUrl);
							httpReffererUrl = StringUtils.isNotBlank(reffererUrl) ? reffererUrl : request.getHeader("referer");
							if (!StringUtils.isBlank(httpReffererUrl)) {

								log.info("The refferer url is  " + httpReffererUrl);
								if (orthocrineUrlHome.contains(url) || orthocrineUrlSecureHome.contains(url) && 
										!(httpReffererUrl == null || httpReffererUrl.contains("authenticate"))) {
									session.setAttribute("targetUrl", httpReffererUrl);
								
									log.info("The Target URL In Authentication Interceptor for OrthoLibrary is "+ httpReffererUrl);
								}
								institutes = accessControl.getInstituteInfoByHttpRefferer(httpReffererUrl.toString());
								if (!CollectionUtils.isEmpty(institutes)) {
									subscriptions = accessControl.getSubscriptions(institutes);
									sto.setInstitutes(institutes);
									if (!CollectionUtils.isEmpty(subscriptions)) {
										SubscriptionSet refererSubscriptionSet = new SubscriptionSet();
										refererSubscriptionSet.setSubscriptions(SubscriptionSource.Referral, SubscriptionScope.Journal, subscriptions);
										if (sto.getSubscriptionSet() != null) {
											sto.getSubscriptionSet().add(refererSubscriptionSet);
										} else {
											subscriptionSetList = new ArrayList<>();
											subscriptionSetList.add(refererSubscriptionSet);
											sto.setSubscriptionSet(subscriptionSetList);
										}
									}
									sto.setSubscriptions(subscriptions);
									sto.setIpAddr(clientIp);
									sto.setHttpReffererUrl(httpReffererUrl.toString());
									authenticationtype = Constants.HTTPREFFERER;
									authenticationvalue = httpReffererUrl.toString();
								}
							}
						}
						if (sto.getUser() == null && sto.getInstitutes() != null && !sto.getInstitutes().isEmpty() && sto.getInstitutes().get(0).getInstituteId() != null ) {
							Long userId = Long.parseLong(sto.getInstitutes().get(0).getInstituteId());
							String userType = Constants.INSTITUTION_FOLDER;
							String ipAddress = clientIp;
							instituteCode= sto.getInstitutes().get(0).getInstituteCode();

							long publisherId = browseService.getPublisherIdByCode(publisherCode);
							ExecutorService executorService = Executors.newFixedThreadPool(1);
							Runnable runnable = () -> {
								UserAccessAnalytics userAccessAnalytics = new UserAccessAnalytics();
								userAccessAnalytics.setPublisherId(publisherId);
								userAccessAnalytics.setUserId(userId);
								userAccessAnalytics.setUserType(userType);
								userAccessAnalytics.setSessionId(sessionId);
								userAccessAnalytics.setRemoteIp(ipAddress);
								userAccessAnalytics.setRemoteIpInet(" ");
								userAccessAnalytics.setUserAgent(userAgent);
								userAccessAnalytics.setLoginTime(LocalDateTime.now());
								userAccessAnalytics.setLogoutTime(LocalDateTime.now());
								userAccessAnalytics.setLoginFlag(Constants.DISPLAY_STATUS_ACTIVE);
								userAccessAnalytics.setLoginStatus(Constants.DISPLAY_STATUS_ACTIVE);
								userAccessAnalytics.setCreatedDate(LocalDateTime.now());
								userAccessAnalytics.setInstituteCode(instituteCode);
								userAccessAnalyticsService.insertUserAccessAnalytics(userAccessAnalytics);
							};
							executorService.execute(runnable);

							executorService.shutdown();
						}
					}

				}

				int userSubscriptionCount = 0;
				log.debug("Inside authentication interceptor checking username");
				if(sto != null) {
					long instituteId = 0;
					String mcqStatus = null;
					if(sto.getInstitutes()!= null && !sto.getInstitutes().isEmpty()) {
						instituteId=Long.parseLong(sto.getInstitutes().get(0).getInstituteId());		
						mcqStatus= insDao.getMCQStatusByInstituteId(instituteId).toLowerCase();
					}
				
				
				if (sto.getUser() != null) {
					log.debug("Inside authentication interceptor checking username" + sto.getUser());
					session.setAttribute(Constants.USERNAME, sto.getUser().getUsername());
					subscriptions = resourceAccessControl.getUserSubscription(sto.getUser().getUserId());
					institutes = accessControl.getInstituteinfoByInstUser(sto.getUser().getUserId());
					if (!CollectionUtils.isEmpty(institutes)) {
					sto.setInstitutes(institutes);
					}
					if (!CollectionUtils.isEmpty(institutes)) {
						subscriptions = accessControl.getSubscriptions(institutes);
					}

					if (subscriptions != null && !subscriptions.isEmpty()) {
						SubscriptionSet userSubscriptionSet = new SubscriptionSet();
						userSubscriptionSet.setSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal, subscriptions);
						for (Subscription subscription : subscriptions) {
							log.info("User subscription : " + subscription.getJournalCode());
						}
						sto.setSubscriptions(subscriptions);

						if (sto.getSubscriptionSet() != null) {
							sto.getSubscriptionSet().add(userSubscriptionSet);
						} else {
							subscriptionSetList = new ArrayList<>();
							subscriptionSetList.add(userSubscriptionSet);
							sto.setSubscriptionSet(subscriptionSetList);
						}

						userSubscriptionCount = 1;
					}
				}    
				//Schoalrstor-1363
			    else if(sto.getInstitutes()!= null && !sto.getInstitutes().isEmpty() && mcqStatus.equals(Constants.INSTITUTE_STATUS_FREE)){
					  log.debug("Inside authentication interceptor checking username" + sto.getInstitutes().get(0).getInstituteName()); 
					 
					  
					  subscriptions = resourceAccessControl.getInstituteSubscription(instituteId); 
					  institutes = accessControl.getInstituteinfoByInstituteId(instituteId); 
					  if (!CollectionUtils.isEmpty(institutes)) {
							sto.setInstitutes(institutes);
							}
							if (!CollectionUtils.isEmpty(institutes)) {
								subscriptions = accessControl.getSubscriptions(institutes);
							}

							if (subscriptions != null && !subscriptions.isEmpty()) {
								SubscriptionSet userSubscriptionSet = new SubscriptionSet();
								userSubscriptionSet.setSubscriptions(SubscriptionSource.User, SubscriptionScope.Journal, subscriptions);
								for (Subscription subscription : subscriptions) {
									log.info("User subscription : " + subscription.getJournalCode());
								}
								sto.setSubscriptions(subscriptions);

								if (sto.getSubscriptionSet() != null) {
									sto.getSubscriptionSet().add(userSubscriptionSet);
								} else {
									subscriptionSetList = new ArrayList<>();
									subscriptionSetList.add(userSubscriptionSet);
									sto.setSubscriptionSet(subscriptionSetList);
								}

								userSubscriptionCount = 1;
							}
						} 
				}

				if (sto.getInstitutes() != null && !sto.getInstitutes().isEmpty()) {
					session.setAttribute(Constants.INSTITUTE_CODE, sto.getInstitutes().get(0).getInstituteCode());
					if (sto.getUser() != null) {
						contentBundleList = accessControl.getAllContentBundle(sto.getInstitutes().get(0).getInstituteId(), String.valueOf(sto.getUser().getUserId()), userSubscriptionCount);
					} else {
						contentBundleList = accessControl.getAllContentBundle(sto.getInstitutes().get(0).getInstituteId(), null, 0);
					}
				} else {
					if (sto.getUser() != null) {
						contentBundleList = accessControl.getAllContentBundle(null, String.valueOf(sto.getUser().getUserId()), userSubscriptionCount);
					} else {
						contentBundleList = accessControl.getAllContentBundle(null, null, 0);
					}
				}
				sto.setContentBundleList(contentBundleList);
			}
			ScholarStorResourceAccessUtil.setSessionTrackingObject(request, sto);
			if (!StringUtils.isEmpty(authenticationtype)) {
				cookieUtility.setCookies(Constants.AUTHENTICATION_TYPE, authenticationtype);
				authenticationvalue = cookieUtility.encryprCookies(authenticationvalue);
				cookieUtility.setCookies(Constants.AUTHENTICATED_VALUE, authenticationvalue);
			}
			log.debug("Before return authentication interceptor");
			return invocation.invoke();

		} catch (Exception e) {
			log.info("Error Inside authentication interceptor :", e);
			HttpServletResponse response = ServletActionContext.getResponse();
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return invocation.invoke();
		}
	}

	@Override
	public void destroy() {
		log.debug("AuthenticationInterceptor destroy()");
	}

	@Override
	public void init() {
		log.debug("AuthenticationInterceptor init()");
	}
}