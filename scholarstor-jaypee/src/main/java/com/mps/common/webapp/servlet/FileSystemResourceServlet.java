package com.mps.common.webapp.servlet;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mps.common.webapp.StaticResource;

public class FileSystemResourceServlet extends StaticResourceServlet {
	private static final long serialVersionUID = -4853805978545940994L;

	private static final Logger log = LogManager.getLogger(FileSystemResourceServlet.class);

	@Override
	protected StaticResource getStaticResource(HttpServletRequest request) throws IllegalArgumentException {
		String pathInfo = request.getPathInfo();

		if (pathInfo == null || pathInfo.isEmpty() || "/".equals(pathInfo)) {
			throw new IllegalArgumentException();
		}

		try {
			String name = URLDecoder.decode(pathInfo.substring(1), StandardCharsets.UTF_8.name());
			final File file = new File(name);

			return !file.exists() ? null : new StaticResource() {
				@Override
				public long getLastModified() {
					return file.lastModified();
				}

				@Override
				public InputStream getInputStream() throws IOException {
					return new FileInputStream(file);
				}

				@Override
				public String getFileName() {
					return file.getName();
				}

				@Override
				public long getContentLength() {
					return file.length();
				}
			};
		} catch (UnsupportedEncodingException e) {
			log.debug(e.getMessage());
		}

		return null;
	}

}