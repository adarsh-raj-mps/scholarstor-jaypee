package com.mps.common.service.impl;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mps.common.Constants;
import com.mps.common.dao.AbuseMonitoringDao;
import com.mps.common.model.AbuseMonitoring;
import com.mps.common.model.AbuseMonitoringRule;
import com.mps.common.model.SessionData;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.service.AbuseMonitoringService;
import com.mps.common.webapp.util.CacheUtil;
import com.mps.common.webapp.util.ScholarStorResourceAccessUtil;

import net.sf.uadetector.ReadableUserAgent;
import net.sf.uadetector.UserAgentStringParser;
import net.sf.uadetector.service.UADetectorServiceFactory;

@Service("AbuseMonitoringService")
public class AbuseMonitoringServiceImpl implements AbuseMonitoringService {
	private static final Logger log = LogManager.getLogger(AbuseMonitoringServiceImpl.class);

	// Single background thread for async session inserts — keeps DB pressure off the request thread
	private static final ExecutorService asyncInsertExecutor = Executors.newSingleThreadExecutor();

	@Value("${cache.enabled}")
	private boolean cachedEnabled;
	@Autowired
	private AbuseMonitoringDao abusemonitoringeDao;

	@Autowired
	private MemcacheClientImpl memcacheClient;

	@SuppressWarnings("unchecked")
	@Override
	public void abuseMonitoring(HttpServletRequest request, HttpSession session) {
		List<AbuseMonitoringRule> getRuleDeatil = null;
		if (cachedEnabled) {
			try {

				String cacheKey = CacheUtil.createCacheKey("AbuseRules", String.valueOf(Constants.DISPLAY_STATUS_ACTIVE.hashCode()));
				getRuleDeatil = (List<AbuseMonitoringRule>) memcacheClient.get(cacheKey);

				if (getRuleDeatil == null) {
					getRuleDeatil = abuseMonitoringRuleList();
					memcacheClient.setData(cacheKey, Constants.CACHEEXPIRY_INHOURS_24, getRuleDeatil);
				}
			} catch (Exception e) {
				log.error("error in abuseMonitoringserviceImpl method is abuseMonitoring" + e.getMessage());
			}
		} else {
			getRuleDeatil = abuseMonitoringRuleList();

		}

		SessionTrackingObject sto = ScholarStorResourceAccessUtil.getSessionTrackingObject(request);
		SessionData sessionData = new SessionData();
		sessionData.setSessionID(session.getId());
		if (sto.getUser() != null) {
			sessionData.setUserId(sto.getUser().getUserId());
		} else if (CollectionUtils.isNotEmpty(sto.getInstitutes())) {
			sessionData.setInstitutionCode(sto.getInstitutes().get(0).getInstituteId());
		}
		sessionData.setIpAddress((String) request.getAttribute("ipAddress"));

		UserAgentStringParser parser = UADetectorServiceFactory.getResourceModuleParser();
		ReadableUserAgent agent = parser.parse(request.getHeader("User-Agent"));

		sessionData.setDevicetype(agent.getDeviceCategory().getName());
		sessionData.setCreatedDateTime(LocalDateTime.now());

		insertSessionDetail(sessionData);
		if (!CollectionUtils.isEmpty(getRuleDeatil)) {
			for (AbuseMonitoringRule abuseRules : getRuleDeatil) {

				Integer sessionLength = (int) (session.getCreationTime() - session.getLastAccessedTime());

				AbuseMonitoring abuseMonitoring = new AbuseMonitoring();
				int maxDownload = sto.getFullTextDownloadCounter();
				boolean findAbuse = false;

				if (abuseRules.getRuleCode().equalsIgnoreCase(Constants.NUMBER_SESSION_CREATED_IN_MINUTES)) {

					Integer sessionCount = hitCount(abuseRules.getTimeUnit());
					if (abuseRules.getHitsAllowed() <= sessionCount) {
						abuseMonitoring.setHitCount(sessionCount);
						MessageFormat fmt = new MessageFormat(abuseRules.getRuleDetail());
						abuseMonitoring.setAbuseType(fmt.format(new Object[] { abuseRules.getHitsAllowed(), abuseRules.getTimeUnit() }));
						findAbuse = true;
					}
				}

				if (abuseRules.getRuleCode().equalsIgnoreCase(Constants.NUMBER_ACTION_FROM_IP)) {
					Integer actionCount = hitCountInfo(abuseRules.getTimeUnit(), (String) request.getAttribute("ipAddress"), Constants.SESSION);
					if (abuseRules.getHitsAllowed() <= actionCount) {
						abuseMonitoring.setHitCount(actionCount);
						MessageFormat fmt = new MessageFormat(abuseRules.getRuleDetail());
						abuseMonitoring.setAbuseType(fmt.format(new Object[] { abuseRules.getHitsAllowed(), abuseRules.getTimeUnit() }));
						findAbuse = true;
					}
				}

				if (abuseRules.getRuleCode().equalsIgnoreCase(Constants.NUMBER_DEVICE_FROM_IP)) {
					Integer deviceCount = hitCountInfo(abuseRules.getTimeUnit(), (String) request.getAttribute("ipAddress"), Constants.DEVICE);
					if (abuseRules.getHitsAllowed() > deviceCount) {
						abuseMonitoring.setHitCount(deviceCount);
						MessageFormat fmt = new MessageFormat(abuseRules.getRuleDetail());
						abuseMonitoring.setAbuseType(fmt.format(new Object[] { abuseRules.getHitsAllowed(), abuseRules.getTimeUnit() }));
						findAbuse = true;
					}
				}
				if (abuseRules.getRuleCode().equalsIgnoreCase(Constants.NUMBER_PDF_DOWNLOADED_IN_SESSION) && abuseRules.getHitsAllowed() <= maxDownload) {
					abuseMonitoring.setHitCount(maxDownload);
					MessageFormat fmt = new MessageFormat(abuseRules.getRuleDetail());
					abuseMonitoring.setAbuseType(fmt.format(new Object[] { abuseRules.getHitsAllowed(), abuseRules.getTimeUnit() }));
					findAbuse = true;
				}
				if (abuseRules.getRuleCode().equalsIgnoreCase(Constants.SESSION_DURATION_IN_MINUTES) && abuseRules.getTimeUnit() <= sessionLength) {
					abuseMonitoring.setHitCount(sessionLength);
					MessageFormat fmt = new MessageFormat(abuseRules.getRuleDetail());
					abuseMonitoring.setAbuseType(fmt.format(new Object[] { abuseRules.getTimeUnit() }));
					findAbuse = true;
				}
				if (findAbuse) {

					abuseMonitoring.setIpAddress((String) request.getAttribute("ipAddress"));
					if (sto.getUser() != null) {
						abuseMonitoring.setUserId(sto.getUser().getUserId());
					} else if (CollectionUtils.isNotEmpty(sto.getInstitutes())) {
						abuseMonitoring.setInstitutionCode(sto.getInstitutes().get(0).getInstituteId());
					}

					abuseMonitoring.setSessionId(session.getId());
					abuseMonitoring.setCreated(LocalDateTime.now());

					insertAbuseData(abuseMonitoring);
				}

			}
		}

	}

	private boolean insertSessionDetail(SessionData sessionData) {
		// Run DB insert on background thread — frees the request thread immediately
		asyncInsertExecutor.submit(() -> {
			try {
				abusemonitoringeDao.insertSessionDetail(sessionData);
			} catch (Exception e) {
				log.error("AbuseMonitoringServiceImpl async insertSessionDetail failed: " + e.getMessage());
			}
		});
		return true;
	}

	private boolean insertAbuseData(AbuseMonitoring abusemonitoring) {

		int insert = abusemonitoringeDao.insertAbuseData(abusemonitoring);

		if (insert > 0) {
			return true;
		}
		return false;

	}

	private Integer hitCount(int minutes) {

		return abusemonitoringeDao.hitCount(minutes);
	}

	private Integer hitCountInfo(int seconds, String ipAddress, String type) {

		return abusemonitoringeDao.hitCountInfo(seconds, ipAddress, type);
	}

	@Override
	public List<AbuseMonitoringRule> abuseMonitoringRuleList() {

		return abusemonitoringeDao.abuseMonitoringRuleList();
	}

}
