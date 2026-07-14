package com.mps.common.webapp.util;

import java.io.Serializable;

public class S3Detail implements Serializable {

	private static final long serialVersionUID = 1344420202438324166L;

	private String bucketName;
	private String accessKey;
	private String secretKey;
	private String region;
	private String cloudfrontURL;

	public S3Detail(String bucketName, String accessKey, String secretKey, String region, String cloudfrontURL) {
		this.bucketName = bucketName;
		this.accessKey = accessKey;
		this.secretKey = secretKey;
		this.region = region;
		this.cloudfrontURL = cloudfrontURL;
	}

	public String getBucketName() {
		return bucketName;
	}

	public void setBucketName(String bucketName) {
		this.bucketName = bucketName;
	}

	public String getAccessKey() {
		return accessKey;
	}

	public void setAccessKey(String accessKey) {
		this.accessKey = accessKey;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getCloudfrontURL() {
		return cloudfrontURL;
	}

	public void setCloudfrontURL(String cloudfrontURL) {
		this.cloudfrontURL = cloudfrontURL;
	}

}
