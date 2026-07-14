package com.mps.common.webapp.util;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.mps.common.Constants;

public class BrowseCurrentIssueDetail {

	static final Charset ENCODING = StandardCharsets.UTF_8;

	public static List<String> getCurrentIssue(String path) throws IOException {
		BrowseCurrentIssueDetail text = new BrowseCurrentIssueDetail();

		return text.readSmallTextFile(path);

	}

	// For smaller files

	List<String> readSmallTextFile(String aFileName) throws IOException {
		Path path = Paths.get(aFileName);
		return Files.readAllLines(path, Charset.forName(Constants.DEFAULT_CHARSET));
	}

	void writeSmallTextFile(List<String> aLines, String aFileName) throws IOException {
		Path path = Paths.get(aFileName);
		Files.write(path, aLines, ENCODING);
	}

}