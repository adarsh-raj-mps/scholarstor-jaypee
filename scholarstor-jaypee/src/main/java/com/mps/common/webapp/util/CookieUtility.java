package com.mps.common.webapp.util;

import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.service.IShoppingCartService;

@Service("cookieUtility")
public class CookieUtility {
	private static final Logger log = LogManager.getLogger(CookieUtility.class);

	@Autowired
	IShoppingCartService shoppingCartService;

	public String getEncryptedCartItemIds(String sessionId) {
		String encryptedCartIds = null;
		log.info("in getEncryptedCartItemIds() sessionId:" + sessionId);
		try {
			if (StringUtils.isNotEmpty(sessionId)) {
				//1. Get shoppingCart ids
				List<Long> shoppingCartIds = shoppingCartService.getShoppingCartIds(sessionId);
				if (shoppingCartIds != null && !shoppingCartIds.isEmpty()) {
					encryptedCartIds = StringUtils.join(shoppingCartIds, ",");

					log.info("Before encryption for sessionId " + sessionId + "  encryptedCartIds:" + encryptedCartIds);
					//2. Now encrypt the cartId in base 64
					if (encryptedCartIds != null && encryptedCartIds.length() > 0) {
						byte[] bytesEncoded = Base64.encodeBase64(encryptedCartIds.getBytes());
						encryptedCartIds = new String(bytesEncoded);
					}
					log.info("After encryption for sessionId " + sessionId + " encryptedCartIds:" + encryptedCartIds);
				}
			}

		} catch (Exception e) {
			log.info("Exception caught in getEncryptedCartItemIds() method:" + e);
			return null;
		}

		return encryptedCartIds;

	}

	public String encryprCookies(String cookieValue) {

		if (StringUtils.isNotBlank(cookieValue)) {
			byte[] bytesEncoded = Base64.encodeBase64(cookieValue.getBytes());
			cookieValue = new String(bytesEncoded);
		}
		return cookieValue;

	}

	public String getDecryptedCartItemIds(String encryptedCartIds) {
		String decryptedCartItemIds = null;
		try {
			if (encryptedCartIds != null && encryptedCartIds.length() > 0) {
				byte[] valueDecoded = Base64.decodeBase64(encryptedCartIds);
				decryptedCartItemIds = new String(valueDecoded);
			}
			log.info("After Decryption decryptedCartItemIds:" + decryptedCartItemIds);
		} catch (Exception e) {
			log.info("Exception caught in getDecryptedCartItemIds() method:" + e);
			return null;
		}

		return decryptedCartItemIds;
	}

	public void setCookies(String cookieName, String targetUrl) {

		Cookie cookie = new Cookie(cookieName, targetUrl);
		cookie.setPath("/");

		int maxage = getRequest().getSession().getMaxInactiveInterval();
		log.info("session max interval " + maxage);
		cookie.setMaxAge(maxage);
		//cookie.setMaxAge(60 * 30);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		getResponse().addCookie(cookie);
	}

	protected static HttpServletRequest getRequest() {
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
}
