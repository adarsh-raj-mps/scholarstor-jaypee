package com.mps.common.model;

import java.io.Serializable;

/**
 * @author k.ravresh
 *
 * Generic class for loading featured Journal, Book, Articles, Chapter etc.
 * artifactType is used to distinguish different type of artifacts
 */
public class GenericArtifact implements Serializable {
	private static final long serialVersionUID = 7020105311016921921L;

	private String artifactType;
	private Long artifactId;
	private String artifactCode;
	private String artifactTitle;
	private String artifactSubTitle;
	private String artifactLogo;
	private String artifactAccessType;
	private String volumeEdition;
	private String featured;
	private String contributers;
	private String description;
	private String artifactUrl;
	private String rating;

	public String getArtifactType() {
		return artifactType;
	}

	public void setArtifactType(String artfactType) {
		this.artifactType = artfactType;
	}

	public Long getArtifactId() {
		return artifactId;
	}

	public void setArtifactId(Long artifactId) {
		this.artifactId = artifactId;
	}

	public String getArtifactCode() {
		return artifactCode;
	}

	public void setArtifactCode(String artifactCode) {
		this.artifactCode = artifactCode;
	}

	public String getArtifactTitle() {
		return artifactTitle;
	}

	public void setArtifactTitle(String artifactTitle) {
		this.artifactTitle = artifactTitle;
	}

	public String getArtifactSubTitle() {
		return artifactSubTitle;
	}

	public void setArtifactSubTitle(String artifactSubTitle) {
		this.artifactSubTitle = artifactSubTitle;
	}

	public String getArtifactLogo() {
		return artifactLogo;
	}

	public void setArtifactLogo(String artifactLogo) {
		this.artifactLogo = artifactLogo;
	}

	public String getArtifactAccessType() {
		return artifactAccessType;
	}

	public void setArtifactAccessType(String artifactAccessType) {
		this.artifactAccessType = artifactAccessType;
	}

	public String getVolumeEdition() {
		return volumeEdition;
	}

	public void setVolumeEdition(String volumeEdition) {
		this.volumeEdition = volumeEdition;
	}

	public String getFeatured() {
		return featured;
	}

	public void setFeatured(String featured) {
		this.featured = featured;
	}

	public String getContributers() {
		return contributers;
	}

	public void setContributers(String contributers) {
		this.contributers = contributers;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getArtifactUrl() {
		return artifactUrl;
	}

	public void setArtifactUrl(String artifactUrl) {
		this.artifactUrl = artifactUrl;
	}

	public String getRating() {
		return rating;
	}

	public void setRating(String rating) {
		this.rating = rating;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((artifactCode == null) ? 0 : artifactCode.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		GenericArtifact other = (GenericArtifact) obj;
		if (artifactCode == null) {
			if (other.artifactCode != null) {
				return false;
			}
		} else if (!artifactCode.equals(other.artifactCode)) {
			return false;
		}
		return true;
	}

	@Override
	public String toString() {
		return "GenericArtifact [artifactType=" + artifactType + ", artifactId=" + artifactId + ", artifactCode=" + artifactCode + ", artifactTitle=" + artifactTitle + ", artifactUrl=" + artifactUrl + "]";
	}

}
