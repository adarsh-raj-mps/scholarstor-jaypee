package com.mps.book.model;

import java.io.Serializable;
import java.util.List;

import com.mps.common.Constants;
import com.mps.common.enums.ArtifactType;
import com.mps.common.model.GenericArtifact;

public class Book implements Serializable {
	private static final long serialVersionUID = -7373705729540377226L;

	private Long bookId;
	private String publisherCode;
	private String publisherName;
	private String bookTitle;
	private String bookSubtitle;
	private String isbn;
	private String doi;
	private String bookLogo;
	private String bookType;
	private String contentType;
	private String volume;
	private String edition;
	private String volumeCount;
	private String bookPublisher;
	private String bookPublisherLocation;
	private String bookDescription;
	private String bookCoverPage;
	private String license;
	private String year;
	private String pages;
	private String accessType;
	private String featured;
	private String bookSubjects;
	private boolean editedBook;
	private String contributors;
	private String isFavourite;
	private String category;
	private String rating;
	private int count;
    private String reviewType;
    private Boolean isPdfExist;

	@Override
	public String toString() {
		return "Book [bookId=" + bookId + ", rating=" + rating + "]";
	}

	private List<Chapter> chapterList;
	private int chapterCount;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public String getBookTitle() {
		return bookTitle;
	}

	public void setBookTitle(String bookTitle) {
		this.bookTitle = bookTitle;
	}

	public String getBookSubtitle() {
		return bookSubtitle;
	}

	public void setBookSubtitle(String bookSubtitle) {
		this.bookSubtitle = bookSubtitle;
	}

	public String getBookLogo() {
		return bookLogo;
	}

	public void setBookLogo(String bookLogo) {
		this.bookLogo = bookLogo;
	}

	public String getBookType() {
		return bookType;
	}

	public void setBookType(String bookType) {
		this.bookType = bookType;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public String getEdition() {
		return edition;
	}

	public void setEdition(String edition) {
		this.edition = edition;
	}

	public String getVolumeCount() {
		return volumeCount;
	}

	public void setVolumeCount(String volumeCount) {
		this.volumeCount = volumeCount;
	}

	public List<Chapter> getChapterList() {
		return chapterList;
	}

	public void setChapterList(List<Chapter> chapterList) {
		this.chapterList = chapterList;
	}

	public int getChapterCount() {
		return chapterCount;
	}

	public void setChapterCount(int chapterCount) {
		this.chapterCount = chapterCount;
	}

	public String getBookPublisher() {
		return bookPublisher;
	}

	public void setBookPublisher(String bookPublisher) {
		this.bookPublisher = bookPublisher;
	}

	public String getBookPublisherLocation() {
		return bookPublisherLocation;
	}

	public void setBookPublisherLocation(String bookPublisherLocation) {
		this.bookPublisherLocation = bookPublisherLocation;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getPages() {
		return pages;
	}

	public void setPages(String pages) {
		this.pages = pages;
	}

	public String getPublisherCode() {
		return publisherCode;
	}

	public void setPublisherCode(String publisherCode) {
		this.publisherCode = publisherCode;
	}

	public String getPublisherName() {
		return publisherName;
	}

	public void setPublisherName(String publisherName) {
		this.publisherName = publisherName;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getBookDescription() {
		return bookDescription;
	}

	public void setBookDescription(String bookDescription) {
		this.bookDescription = bookDescription;
	}

	public String getBookCoverPage() {
		return bookCoverPage;
	}

	public void setBookCoverPage(String bookCoverPage) {
		this.bookCoverPage = bookCoverPage;
	}

	public String getLicense() {
		return license;
	}

	public void setLicense(String license) {
		this.license = license;
	}

	public String getAccessType() {
		return accessType;
	}

	public void setAccessType(String accessType) {
		this.accessType = accessType;
	}

	public String getFeatured() {
		return featured;
	}

	public void setFeatured(String featured) {
		this.featured = featured;
	}

	public String getBookSubjects() {
		return bookSubjects;
	}

	public void setBookSubjects(String bookSubjects) {
		this.bookSubjects = bookSubjects;
	}

	public boolean isEditedBook() {
		return editedBook;
	}

	public void setEditedBook(boolean editedBook) {
		this.editedBook = editedBook;
	}

	public String getContributors() {
		return contributors;
	}

	public void setContributors(String contributors) {
		this.contributors = contributors;
	}

	public String getIsFavourite() {
		return isFavourite;
	}

	public void setIsFavourite(String isFavourite) {
		this.isFavourite = isFavourite;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getRating() {
		return rating;
	}

	public void setRating(String rating) {
		this.rating = rating;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}
	public String getReviewType() {
		return reviewType;
	}

	public void setReviewType(String reviewType) {
		this.reviewType = reviewType;
	}
	public Boolean getIsPdfExist() {
		return isPdfExist;
	}

	public void setIsPdfExist(Boolean isPdfExist) {
		this.isPdfExist = isPdfExist;
	}

	public static GenericArtifact bookToArtifact(Book book) {
		GenericArtifact genericArtifact = new GenericArtifact();
		if (book.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_BOOK)) {
			genericArtifact.setArtifactType(ArtifactType.BOOK.toString());
		} else if (book.getContentType().equalsIgnoreCase(Constants.INFO_TYPE_VIDEOATLAS)) {
			genericArtifact.setArtifactType(ArtifactType.VIDEOATLAS.toString());
		}
		genericArtifact.setArtifactId(book.getBookId());
		genericArtifact.setArtifactCode(book.getIsbn());
		genericArtifact.setArtifactTitle(book.getBookTitle());
		genericArtifact.setArtifactSubTitle(book.getBookSubtitle());
		genericArtifact.setArtifactLogo(book.getBookLogo());
		genericArtifact.setArtifactAccessType(Constants.ARTICLE_STRATEGY_TYPE_PAID);
		genericArtifact.setVolumeEdition(book.getEdition());
		genericArtifact.setFeatured(book.getFeatured());
		genericArtifact.setContributers(book.getContributors());
		genericArtifact.setDescription(book.getBookDescription());
		genericArtifact.setRating(book.getRating());

		return genericArtifact;
	}



}
