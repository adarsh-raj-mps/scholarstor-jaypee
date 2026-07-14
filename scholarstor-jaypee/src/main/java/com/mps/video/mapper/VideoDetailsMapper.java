package com.mps.video.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

import com.mps.video.model.Video;

public class VideoDetailsMapper implements RowMapper<Video> {

	@Override
	public Video mapRow(ResultSet rs, int arg1) throws SQLException {
		Video video = new Video();
		video.setVideoId(rs.getLong("video_id"));
		video.setTitle(rs.getString("title"));
		video.setFileName(rs.getString("file_name"));
		video.setFileSize(rs.getLong("file_size"));
		video.setThumbnailName(rs.getString("thumbnail_name"));
		video.setIsbn(rs.getString("isbn"));
		video.setBookTitle(rs.getString("book_title"));
		video.setAccessType(rs.getString("access_type"));
		video.setAuthors(rs.getString("author_name"));
		video.setDescription(rs.getString("description"));
		video.setContentType(rs.getString("content_type"));
		if (StringUtils.isNotBlank(rs.getString("authors"))) {
			video.setBookContributors(rs.getString("authors"));
		} else {
			video.setBookContributors(rs.getString("editors"));
		}
		video.setPublisherCode(rs.getString("publisher_code"));
		video.setMainTitleUrl(rs.getString("url"));
		return video;
	}

}
