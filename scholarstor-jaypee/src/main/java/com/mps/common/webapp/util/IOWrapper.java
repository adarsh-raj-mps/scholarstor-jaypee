package com.mps.common.webapp.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class IOWrapper {

	private IOWrapper() {

	}

	/** Method Name : readStaticFileData Description : method performs read/write operations on the static file.
	 * 
	 * @author : p.saini
	 * @param sFilePath
	 * @return
	 * @throws Exception */
	public static String readStaticFileData(String sFilePath) throws IOException {
		StringBuilder staticContent = new StringBuilder("");

		try (FileInputStream fileInput = new FileInputStream(new File(sFilePath));
			BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileInput, "utf-8"))) {

			String readLine = bufferedReader.readLine();
			while (readLine != null) {
				staticContent.append(readLine);
				readLine = bufferedReader.readLine();
			}// End of While Loop
		}
		return staticContent.toString();
	}

	public static String readWriteFileData(String uploadDir, File file, String fileFileName) throws IOException {
		final int arraySize = 8192;

		try (OutputStream bos = new FileOutputStream(uploadDir + fileFileName);
			InputStream stream = new FileInputStream(file)) {
			// write the file to the file specified
			int bytesRead;
			byte[] buffer = new byte[arraySize];

			while ((bytesRead = stream.read(buffer, 0, arraySize)) != -1) {
				bos.write(buffer, 0, bytesRead);
			}

		}

		return fileFileName;

	}
}
