package com.mps.common.webapp.filter;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.Properties;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mps.common.webapp.interceptor.CacheClearInterceptor;

public class VersionInfoFilter implements Filter {
	private static final Logger log = LogManager.getLogger(CacheClearInterceptor.class);

	private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss zzz ");

	private static final String propertiesFiles = "versionInfo.properties";

	@Override
	public void init(FilterConfig config) throws ServletException {
		/** Does nothing. */
	}

	@Override
	public void destroy() {
		/** Does nothing. */
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		log.debug("Start VersionInfoFilter doFilter...");
		try (PrintWriter pw = new PrintWriter(response.getWriter());) {
			response.setContentType("text/html");
			pw.write(writeHtmlPage(propertiesFiles));
		} catch (Exception e) {
			log.error("Error populating version info", e);
		}
	}

	/** Calls the methods that write the HTML page with the version info.
	 * 
	 * @param nextBuildNumberFilename
	 * @return HTML page as String */
	String writeHtmlPage(String... propertiesFilenames) {
		StringBuilder htmlBuilder = new StringBuilder();
		buildHtmlHeader(htmlBuilder);
		addVersionInfoFromProperties(htmlBuilder, propertiesFilenames);
		addCurrentSystemTime(htmlBuilder);
		addHostName(htmlBuilder);
		closeHtml(htmlBuilder);
		return htmlBuilder.toString();
	}

	/** Iterates through specified property files and calls method to append data.
	 * 
	 * @param htmlBuilder
	 * @param fileNameArray */
	void addVersionInfoFromProperties(StringBuilder htmlBuilder, String[] fileNameArray) {
		for (String propertiesFileName : fileNameArray) {
			try {
				InputStream input = getInputStreamFromFile(propertiesFileName.trim());
				addContent(htmlBuilder, input);
			} catch (Exception e) {
				log.info("versioninfo filter file invalid: " + propertiesFileName, e);
			}
		}
	}

	/** Generates the HTML and table header for the info page/
	 * 
	 * @param htmlBuilder */
	void buildHtmlHeader(StringBuilder htmlBuilder) {
		htmlBuilder.append("<html>");
		htmlBuilder.append("<body>");
		htmlBuilder.append("<table cellspadding=\"1\" cellspacing=\"1\" border=\"1\" width=\"80%\">");
	}

	/** Closes the table and the HTML tags.
	 * 
	 * @param htmlBuilder */
	void closeHtml(StringBuilder htmlBuilder) {
		htmlBuilder.append("</table>");
		htmlBuilder.append("</body>");
		htmlBuilder.append("</html>");
	}

	/** Calls method to get properties from the source, calls method to build the table rows from the properties and calls method to close the source.
	 * 
	 * @param htmlBuilder
	 * @param source */
	void addContent(StringBuilder htmlBuilder, Object source) {
		try {
			Properties properties = getProperties(source);
			buildTableRowsFromProperties(htmlBuilder, properties);
			closeSource(source);
		} catch (Exception e) {
			log.info("Error inside addContent() version info", e);
		}
	}

	/** Builds an HTML table row with two columns for every property in the provided property set
	 * 
	 * @param htmlBuilder
	 * @param properties */
	void buildTableRowsFromProperties(StringBuilder htmlBuilder, Properties properties) {
		Iterator<Object> it = properties.keySet().iterator();
		while (it.hasNext()) {
			String key = (String) it.next();
			addRow(htmlBuilder, key, properties.getProperty(key));
		}
	}

	/** If property source is an input stream, close it.
	 * 
	 * @param source
	 * @throws IOException */
	void closeSource(Object source) throws IOException {
		if (source instanceof InputStream) {
			((InputStream) source).close();
		}
	}

	/** Returns input stream from a file on the classpath
	 * 
	 * @param fileName
	 * @return */
	InputStream getInputStreamFromFile(String fileName) {
		return getClass().getResourceAsStream("/" + fileName);
	}

	/** Returns properties from the object passed. If object is an input stream, load the properties from that input stream, if it's just a properties object, pass it straight through. Ability to pass in properties eases unit testing.
	 * 
	 * @param propertySource
	 * @return
	 * @throws IOException */
	Properties getProperties(Object propertySource) throws IOException {
		if (propertySource instanceof InputStream) {
			return getPropertiesFromInputStream((InputStream) propertySource);
		} else if (propertySource instanceof Properties) {
			return (Properties) propertySource;
		} else {
			return null;
		}
	}

	/** Loads properties from input stream.
	 * 
	 * @param is
	 * @return
	 * @throws IOException */
	Properties getPropertiesFromInputStream(InputStream is) throws IOException {
		Properties properties = new Properties();
		properties.load(is);
		return properties;
	}

	void addCurrentSystemTime(StringBuilder htmlBuilder) {
		addRow(htmlBuilder, "Current system time", LocalDate.now().format(dateFormat));
	}

	void addHostName(StringBuilder htmlBuilder) {
		try {
			addRow(htmlBuilder, "Host", InetAddress.getLocalHost().getHostName());
		} catch (UnknownHostException e) {
			log.info(e);
		}
	}

	private void addRow(StringBuilder htmlBuilder, String name, String value) {
		htmlBuilder.append("<tr><td>").append(name).append("</td><td>").append(value).append("</td>").append("</tr>");
	}

}
