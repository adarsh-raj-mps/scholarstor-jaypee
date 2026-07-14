package com.mps.common.webapp.servlet;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

public class RecaptchaVerificationServlet extends HttpServlet {  

   
	private static final long serialVersionUID = 1L;
	private static final String RECAPTCHA_URL = "https://www.google.com/recaptcha/api/siteverify";
	private static final String SECRET_KEY = "6LcEEQgqAAAAAFcfYVnkPwxjmLbTIqduHFNuAZmh";
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String recaptchaResponse = request.getParameter("g-recaptcha-response");

        if (recaptchaResponse == null || recaptchaResponse.isEmpty()) {
            response.getWriter().write("reCAPTCHA response is missing or empty.");
            return;
        }

        boolean isValid = verifyRecaptcha(recaptchaResponse);
       
        if (isValid) {
                  response.getWriter().write("reCAPTCHA verification successful!");
        } else {
                  response.getWriter().write("reCAPTCHA verification failed!");
        }
    }

    public static boolean verifyRecaptcha(String recaptchaResponse) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        try {
            HttpPost httpPost = new HttpPost(RECAPTCHA_URL);
            String jsonPayload = String.format("secret=%s&response=%s", SECRET_KEY, recaptchaResponse);
            StringEntity entity = new StringEntity(jsonPayload);
            httpPost.setEntity(entity);
            httpPost.setHeader("Content-type", "application/x-www-form-urlencoded");

            CloseableHttpResponse httpResponse = httpClient.execute(httpPost);
            HttpEntity responseEntity = httpResponse.getEntity();

            if (responseEntity != null) {
                String responseBody = EntityUtils.toString(responseEntity);
                JsonObject jsonObject = JsonParser.parseString(responseBody).getAsJsonObject();
                return jsonObject.get("success").getAsBoolean();
            }
        } finally {
            httpClient.close();
        }
        return false;
    }
}
