package com.mps.common.webapp.util;

import java.sql.Date;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.i18n.LocaleContextHolder;

import com.mps.common.Constants;

/**
 * DateTime Utility Class used to convert Strings to DateTime and vice-versa
 *
 */
public final class LocalDateUtil {
	private static Logger log = LogManager.getLogger(LocalDateUtil.class);
	private static final String TIME_PATTERN = "HH:mm";

	/**
	 * Checkstyle rule: utility classes should not have public constructor
	 */
	private LocalDateUtil() {
	}

	/**
	 * Return default datePattern (MM/dd/yyyy)
	 *
	 * @return a string representing the date pattern on the UI
	 */
	public static String getDatePattern() {
		Locale locale = LocaleContextHolder.getLocale();
		String defaultDatePattern;
		try {
			defaultDatePattern = ResourceBundle.getBundle(Constants.BUNDLE_KEY, locale).getString("date.format");
		} catch (MissingResourceException mse) {
			defaultDatePattern = "MM/dd/yyyy";
		}

		return defaultDatePattern;
	}

	public static String getDateTimePattern() {
		return getDatePattern() + " HH:mm:ss.S";
	}

	/**
	 * This method attempts to convert an Oracle-formatted date in the form
	 * dd-MMM-yyyy to mm/dd/yyyy.
	 *
	 * @param aDate
	 *            date from database as a string
	 * @return formatted string for the ui
	 */
	public static String getDate(LocalDate aDate) {
		DateTimeFormatter df = DateTimeFormatter.ofPattern(getDatePattern());
		String returnValue = "";

		if (aDate != null) {
			returnValue = aDate.format(df);
		}

		return returnValue;
	}

	/**
	 * This method generates a string representation of a date/time in the
	 * format you specify on input
	 *
	 * @param aMask
	 *            the date pattern the string is in
	 * @param strDate
	 *            a string representation of a date
	 * @return a converted Date object
	 * @throws ParseException
	 *             when String doesn't match the expected format
	 * @see java.text.DateTimeFormatter
	 */
	public static LocalDate convertStringToDate(String aMask, String strDate) {
		// Handle invalid dates from database
		if (strDate == null || strDate.trim().isEmpty() || "0000-00-00".equals(strDate)) {
			log.warn("Invalid date value: " + strDate + " - returning null");
			return null;
		}
		
		DateTimeFormatter df = DateTimeFormatter.ofPattern(aMask);
		LocalDate date = null;

		try {
			date = LocalDate.parse(strDate, df);
		} catch (DateTimeParseException pe) {
			log.error("Failed to parse date: " + strDate + " with pattern: " + aMask + " - " + pe.getMessage());
		}

		return date;
	}

	/**
	 * This method returns the current date time in the format: MM/dd/yyyy HH:MM
	 * a
	 *
	 * @param theTime
	 *            the current time
	 * @return the current date/time
	 */
	public static String getTimeNow(LocalDate theTime) {
		return getDateTime(TIME_PATTERN, theTime);
	}

	/**
	 * This method generates a string representation of a date's date/time in
	 * the format you specify on input
	 *
	 * @param aMask
	 *            the date pattern the string is in
	 * @param aDate
	 *            a date object
	 * @return a formatted string representation of the date
	 * @see java.text.DateTimeFormatter
	 */
	public static String getDateTime(String aMask, LocalDate aDate) {
		DateTimeFormatter df = DateTimeFormatter.ofPattern(aMask);
		String returnValue = "";

		if (aDate == null) {
			log.warn("aDate is null!");
		} else {
			returnValue = aDate.format(df);
		}

		return returnValue;
	}

	/**
	 * This method generates a string representation of a date based on the
	 * System Property 'dateFormat' in the format you specify on input
	 *
	 * @param aDate
	 *            A date to convert
	 * @return a string representation of the date
	 */
	public static String convertDateToString(LocalDate aDate) {
		return getDateTime(getDatePattern(), aDate);
	}

	/**
	 * This method converts a String to a date using the datePattern
	 *
	 * @param strDate
	 *            the date to convert (in format MM/dd/yyyy)
	 * @return a date object
	 * @throws ParseException
	 *             when String doesn't match the expected format
	 */
	public static LocalDate convertStringToDate(final String strDate) throws ParseException {
		return convertStringToDate(getDatePattern(), strDate);
	}

	/**
	 * Format date according to given pattern and return the string
	 *
	 * @param date
	 * @param dateFormat
	 * @return String
	 */
	public static String formatDate(LocalDate date, DateTimeFormatter dateFormat) {
		if (date != null) {
			return date.format(dateFormat);
		}
		return "";
	}

	/**
	 * Format datetime according to given pattern and return the string
	 *
	 * @param date
	 * @param dateFormat
	 * @return String
	 */
	public static String formatDateTime(LocalDateTime date, DateTimeFormatter dateFormat) {
		if (date != null) {
			return date.format(dateFormat);
		}
		return "";
	}

	/**
	 * Converts Local date to sql date
	 *
	 * @param Util
	 *            Date
	 * @return SQL Date
	 */
	public static Date getSQLDate(LocalDate inputDate) {
		Date sqlDate = null;
		if (inputDate != null) {
			sqlDate = Date.valueOf(inputDate);
		}

		return sqlDate;
	}

	/**
	 * String formatDateString()
	 *
	 * @param dateString
	 * @param sourceFormat
	 * @param targetFormat
	 * @return String
	 *
	 *         Utility method to change formatting of a String date value
	 */
	public static String formatDateString(String dateString, DateTimeFormatter sourceFormat, DateTimeFormatter targetFormat) {
		String formattedDate = "";
		try {
			LocalDate date = LocalDate.parse(dateString, sourceFormat);
			formattedDate = formatDate(date, targetFormat);
		} catch (DateTimeParseException e) {
			formattedDate = "";
		}

		return formattedDate;
	}

	/**
	 * boolean isValidDate()
	 *
	 * @param inDate
	 * @param dateFormat
	 * @return boolean
	 *
	 *         Utility method to check if a date is valid or not
	 */
	public static boolean isValidDate(String inDate, DateTimeFormatter dateFormat) {
		if (StringUtils.isNotBlank(inDate)) {
			try {
				dateFormat.parse(inDate.trim());
			} catch (DateTimeParseException pe) {
				return false;
			}
		}

		return true;
	}

	public static String formatPartialDate(String dateValue) {
		String formattedDate = "";

		if (StringUtils.isNotBlank(dateValue)) {
			String[] dateParts = dateValue.split("-");
			String year = !dateParts[0].equals("0000") ? dateParts[0] : "";
			if (StringUtils.isEmpty(year)) {
				year = "";
			} else {
				year = " " + year;
			}

			String month = dateParts[1];
			String day = dateParts[2];
			if (!month.equals("00") && !day.equals("00")) {
				formattedDate = day + " " + getMonth(month) + year;
			} else if (!month.equals("00")) {
				formattedDate = getMonth(month) + year;
			} else if (!day.equals("00")) {
				formattedDate = day + year;
			} else {
				formattedDate = year.replace("-", "");
			}
		}

		return formattedDate;
	}

	public static String getMonth(String month) {
		String monthName = "";

		switch (month) {
			case "01":
				monthName = "January";
				break;
			case "02":
				monthName = "February";
				break;
			case "03":
				monthName = "March";
				break;
			case "04":
				monthName = "April";
				break;
			case "05":
				monthName = "May";
				break;
			case "06":
				monthName = "June";
				break;
			case "07":
				monthName = "July";
				break;
			case "08":
				monthName = "August";
				break;
			case "09":
				monthName = "September";
				break;
			case "10":
				monthName = "October";
				break;
			case "11":
				monthName = "November";
				break;
			case "12":
				monthName = "December";
				break;
			default:
				monthName = "Invalid Month";

		}
		return monthName;
	}

	public static String newsUrlFormatForUrl(String publishedDate) {
		String formattedDate = "";
		String[] dateString = publishedDate.split("-");
		formattedDate = dateString[1] + dateString[2] + dateString[0];
		return formattedDate;
	}

	public static String newsFormatForArchive(String publishedDate) {
		String formattedDate = "";
		String[] dateString = publishedDate.split("-");
		formattedDate = dateString[1] + dateString[0];
		return formattedDate;
	}

	public static String getNewsArchiveListValue(String newsArchiveListValue) {
		String formattedDate = "";
		String newsMonth = newsArchiveListValue.substring(0, 2);
		formattedDate = getMonth(newsMonth) + ", " + newsArchiveListValue.substring(2, newsArchiveListValue.length());
		return formattedDate;
	}

	//  Check String Date for between two dates
	public static boolean isStringDateBetween(String dateFormat, String date, LocalDate fromDate, LocalDate toDate) {
		boolean isBetween = false;
		if (!StringUtils.isNotBlank(date)) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
			LocalDate localDate = LocalDate.parse(date, formatter);
			if (localDate.isAfter(fromDate) && localDate.isBefore(toDate)) {
				isBetween = true;
			}
		}

		return isBetween;
	}

	//  Check LocalDate for between two dates
	public static boolean isDateBetween(LocalDate localDate, LocalDate fromDate, LocalDate toDate) {
		boolean isBetween = false;
		if ((localDate.isAfter(fromDate) || localDate.isEqual(fromDate)) && (localDate.isBefore(toDate) || localDate.equals(toDate))) {
			isBetween = true;
		}
		return isBetween;
	}

	//  Check String Date for between two dates
	public static boolean isPartialStringDateBetween(String actualDate, LocalDate startDate, LocalDate endDate) {
		String[] actualDateString = actualDate.split("-");
		int year = !"0000".equals(actualDateString[0]) ? Integer.parseInt(actualDateString[0]) : 0;
		int month = !"00".equals(actualDateString[0]) ? Integer.parseInt(actualDateString[1]) : 0;
		int day = !"00".equals(actualDateString[0]) ? Integer.parseInt(actualDateString[2]) : 0;

		if (month == 0) {
			if (endDate != null) {
				if (((year - startDate.getYear()) >= 0) && ((year - endDate.getYear()) <= 0)) {
					return true;
				}
				return false;
			} else if (startDate.getYear() == year || (year - startDate.getYear()) > 0) {
					return true;
				}
		} else if (day == 0) {
			if (endDate != null) {
				if (((year - startDate.getYear()) >= 0) && ((year - endDate.getYear()) <= 0) && ((month - startDate.getMonthValue()) >= 0) && ((month - endDate.getMonthValue()) <= 0)) {
					return true;
				}
				return false;
			} else if (((year - startDate.getYear()) >= 0) && ((month - startDate.getMonthValue() >= 0))) {
					return true;
			}
		}

		return false;
	}

	public static String getEndDateInString(int duration) {
		Calendar now = Calendar.getInstance();
		now.add(Calendar.YEAR, -duration);
		StringBuilder sb = new StringBuilder();
		int year = now.get(Calendar.YEAR);
		sb.append(year);
		int month = now.get(Calendar.MONTH) + 1;
		if (month < 10) {
			sb.append("-0" + month);
		} else {
			sb.append("-" + month);
		}
		int day = now.get(Calendar.DATE);
		if (day < 10) {
			sb.append("-0" + day);
		} else {
			sb.append("-" + day);
		}

		return sb.toString();
	}

}
