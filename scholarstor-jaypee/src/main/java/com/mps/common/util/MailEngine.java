package com.mps.common.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Map;
import java.util.Properties;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.mps.common.model.SessionTrackingObject;
import com.mps.journal.model.PlaceOrder;
import com.mps.journal.model.SubscriptionPriceDTO;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;

/**
 * Class for sending e-mail messages based on Freemarker templates or with
 * attachments.
 * 
 * @author Deepak Garg
 */

@Component
public class MailEngine {
	private static final Logger log = LogManager.getLogger(MailEngine.class);

	private Configuration freeMarkerConfiguration;
	private MailSender mailSender;
	private String defaultFrom;

	@Value("${smtp.enable}")
	private String smtpEnable;

	public Configuration getFreeMarkerConfiguration() {
		return freeMarkerConfiguration;
	}

	@Autowired
	public void setFreeMarkerConfiguration(Configuration freeMarkerConfiguration) {
		this.freeMarkerConfiguration = freeMarkerConfiguration;
	}

	@Autowired
	public void setMailSender(MailSender mailSender) {
		this.mailSender = mailSender;
	}

	public MailSender getMailSender() {
		return mailSender;
	}

	public void setFrom(String from) {
		this.defaultFrom = from;
	}

	/**
	 * Send a simple message based on a Freemarker template.
	 * 
	 * @param msg
	 *            the message to populate
	 * @param templateName
	 *            the Freemarker template to use (relative to classpath)
	 * @param model
	 *            a map containing key/value pairs
	 */
	public void sendMessage(SimpleMailMessage msg, String templateName, Map<?, ?> model) throws Exception {
		try {
			if (StringUtils.equals(smtpEnable, "true")) {
				log.debug("In Send Message");
				String result = parseTemplateIntoString(templateName, model);
				msg.setText(result);
				mailSender.send(msg);				
				log.debug("In Send Message: after send");
			}
		} catch (Exception e) {
			log.debug(e);
			throw e;
		}
	}

	private String parseTemplateIntoString(String templateName, Map<?, ?> model) throws IOException, TemplateException {
		//		Configuration config = new Configuration(); 
		//		config.setClassForTemplateLoading(this.getClass(), "/");
		//		Template template = config.getTemplate(templateName);

		Template template = getFreeMarkerConfiguration().getTemplate(templateName);
		Writer writer = new StringWriter();
		template.process(model, writer);
		return writer.toString();
	}

	public int sendEmail(Properties properties, String fromEmail, String toEmail, String subject, String templateName, Map<?, ?> model) {
		log.debug("Start...sendEmail...");
		int flag = 1;
		toEmail="ragni.kumari@highwirepress.com";
		if (StringUtils.equals(smtpEnable, "true")) {
			try {
				if (StringUtils.equals(properties.getProperty("mail.smtp.auth"), "true")) {
					Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
						@Override
						protected PasswordAuthentication getPasswordAuthentication() {
							return new PasswordAuthentication(properties.getProperty("mail.smtp.user"), properties.getProperty("mail.smtp.pwd"));
						}
					});

					MimeMessage message = new MimeMessage(session);
					message.setFrom(new InternetAddress(fromEmail));
					message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
					message.setRecipients( Message.RecipientType.BCC, InternetAddress.parse("saurabh.singh@highwirepress.com" ));
					message.setSubject(subject, "UTF-8");

					Multipart multipart = new MimeMultipart();
					MimeBodyPart textBodyPart = new MimeBodyPart();
					String result = parseTemplateIntoString(templateName, model);
					result = cleanTextContent(result);
					textBodyPart.setContent(result, "text/html");
					multipart.addBodyPart(textBodyPart);
					message.setContent(multipart, "UTF-8");
					Transport.send(message);

				} else {
					log.debug("In sendMessage using JavaMailSenderImpl......");
					MimeMessage message = ((JavaMailSenderImpl) mailSender).createMimeMessage();
					// use the true flag to indicate you need a multi-part message
					MimeMessageHelper helper = new MimeMessageHelper(message, true);
					helper.setTo(InternetAddress.parse(toEmail));
					helper.setFrom(fromEmail);

					log.debug("In sendMessage using JavaMailSenderImpl before template parsing....");
					String result = parseTemplateIntoString(templateName, model);
					helper.setText(result, true);
					helper.setSubject(subject);
					((JavaMailSenderImpl) mailSender).send(message);
				}

			} catch (MessagingException e) {
				log.debug("MessagingException in Class: Mail Engine : sendEmail() " + e.getMessage());
				flag = 0;
			} catch (IOException e) {
				log.debug("IOException in Class: Mail Engine : sendEmail() " + e.getMessage());
				flag = 0;
			} catch (TemplateException e) {
				log.debug("TemplateException in Class: Mail Engine : sendEmail() " + e.getMessage());
				flag = 0;
			}
		}

		log.debug("End...sendEmail...flag.." + flag);
		return flag;
	}
	
	public int sendEmailForgetPassword(Properties properties, String fromEmail, String toEmail, String subject, String templateName, Map<?, ?> model) {
		log.debug("Start...sendEmailForgetPassword...");
		int flag = 1;

		if (StringUtils.equals(smtpEnable, "true")) {
			try {
				if (StringUtils.equals(properties.getProperty("mail.smtp.auth"), "true")) {
					Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
						@Override
						protected PasswordAuthentication getPasswordAuthentication() {
							return new PasswordAuthentication(properties.getProperty("mail.smtp.user"), properties.getProperty("mail.smtp.pwd"));
						}
					});

					MimeMessage message = new MimeMessage(session);
					message.setFrom(new InternetAddress(fromEmail));
					message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
					
					//added BCC on the Client Request  (JAYPEE-1502)					
					message.setRecipients( Message.RecipientType.BCC, InternetAddress.parse("ashish.bhaskar@japeebrothers.com" ));
					message.setSubject(subject, "UTF-8");

					Multipart multipart = new MimeMultipart();
					MimeBodyPart textBodyPart = new MimeBodyPart();
					String result = parseTemplateIntoString(templateName, model);
					result = cleanTextContent(result);
					textBodyPart.setContent(result, "text/html");
					multipart.addBodyPart(textBodyPart);
					message.setContent(multipart, "UTF-8");
					Transport.send(message);

				} else {
					log.debug("In sendMessage using JavaMailSenderImpl......");
					MimeMessage message = ((JavaMailSenderImpl) mailSender).createMimeMessage();
					// use the true flag to indicate you need a multi-part message
					MimeMessageHelper helper = new MimeMessageHelper(message, true);
					helper.setTo(InternetAddress.parse(toEmail));
					helper.setFrom(fromEmail);

					log.debug("In sendMessage using JavaMailSenderImpl before template parsing....");
					String result = parseTemplateIntoString(templateName, model);
					helper.setText(result, true);
					helper.setSubject(subject);
					((JavaMailSenderImpl) mailSender).send(message);
				}

			} catch (MessagingException e) {
				log.debug("MessagingException in Class: Mail Engine : sendEmailForgetPassword() " + e.getMessage());
				flag = 0;
			} catch (IOException e) {
				log.debug("IOException in Class: Mail Engine : sendEmailForgetPassword() " + e.getMessage());
				flag = 0;
			} catch (TemplateException e) {
				log.debug("TemplateException in Class: Mail Engine : sendEmailForgetPassword() " + e.getMessage());
				flag = 0;
			}
		}

		log.debug("End...sendEmailForgetPassword...flag.." + flag);
		return flag;
	}
	
	
	public int sendEmailWithAttachment(Properties properties, String fromEmail, String toEmail, String subject, String templateName, Map<?, ?> model, File attachementPath, String fileName) {
		log.debug("Start...sendEmailWithAttachment...");
		int flag = 1;

		if (StringUtils.equals(smtpEnable, "true")) {
			try {
				if (StringUtils.equals(properties.getProperty("mail.smtp.auth"), "true")) {
					Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
						@Override
						protected PasswordAuthentication getPasswordAuthentication() {
							return new PasswordAuthentication(properties.getProperty("mail.smtp.user"), properties.getProperty("mail.smtp.pwd"));
						}
					});

					Message message = new MimeMessage(session);
					message.setFrom(new InternetAddress(fromEmail));
					message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
					message.setSubject(subject);

					Multipart multipart = new MimeMultipart();
					MimeBodyPart textBodyPart = new MimeBodyPart();
					String result = parseTemplateIntoString(templateName, model);
					textBodyPart.setContent(result, "text/html");

					MimeBodyPart attachmentBodyPart = new MimeBodyPart();
					DataSource source = new FileDataSource(attachementPath);
					attachmentBodyPart.setDataHandler(new DataHandler(source));
					attachmentBodyPart.setFileName(fileName);

					multipart.addBodyPart(textBodyPart);  // add the text part
					multipart.addBodyPart(attachmentBodyPart); // add the attachment part
					message.setContent(multipart);
					Transport.send(message);
				} else {
					MimeMessage message = ((JavaMailSenderImpl) mailSender).createMimeMessage();

					// use the true flag to indicate you need a multi-part message
					MimeMessageHelper helper = new MimeMessageHelper(message, true);
					helper.setTo(InternetAddress.parse(toEmail));
					helper.setFrom(fromEmail);

					log.debug("In sendMessage using JavaMailSenderImpl before template parsing....");
					String result = parseTemplateIntoString(templateName, model);
					helper.setText(result, true);
					helper.setSubject(subject);

					if (StringUtils.isNotBlank(fileName)) {
						helper.addAttachment(fileName, attachementPath);
					}

					((JavaMailSenderImpl) mailSender).send(message);
				}
			} catch (MessagingException e) {
				log.debug("MessagingException in Class: Mail Engine : sendEmailWithAttachment() " + e.getMessage());
				flag = 0;
			} catch (IOException e) {
				log.debug("IOException in Class: Mail Engine : sendEmailWithAttachment() " + e.getMessage());
				flag = 0;
			} catch (TemplateException e) {
				log.debug("TemplateException in Class: Mail Engine : sendEmailWithAttachment() " + e.getMessage());
				flag = 0;
			}
		}

		log.debug("End...sendEmailWithAttachment...flag.." + flag);
		return flag;
	}

	private static String cleanTextContent(String text) {
		// strips off all non-ASCII characters
		text = text.replaceAll("[^\\x00-\\x7F]", "");

		// erases all the ASCII control characters
		text = text.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");

		// removes non-printable characters from Unicode
		text = text.replaceAll("\\p{C}", "");

		return text.trim();
	}
	public int sendPlaceOrderEmail(Properties properties, String fromEmail, String toEmail, String subject, String templateName, Map<?, ?> model,String ccMail) {
			log.debug("Start...sendEmail... And To mail :************************"+toEmail);
			log.debug("Start...sendEmail... And fromEmail :************************"+fromEmail);
			int flag = 1;
			BodyPart  messageBodyPart = null;
			ByteArrayOutputStream outputStream = null;
			if (StringUtils.equals(smtpEnable, "true")) {
				try {
					Multipart  multipart = null;
					if (StringUtils.equals(properties.getProperty("mail.smtp.auth"), "true")) {
						Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
							@Override
							protected PasswordAuthentication getPasswordAuthentication() {
								return new PasswordAuthentication(properties.getProperty("mail.smtp.user"), properties.getProperty("mail.smtp.pwd"));
							}
						});
						log.debug("Connect session:************************");
						MimeMessage message = new MimeMessage(session);
						message.setFrom(new InternetAddress(fromEmail));
						message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));//message.addRecipients(Message.RecipientType.CC,
						log.debug("***********1*************");
						//message.addRecipients(Message.RecipientType.CC,InternetAddress.parse(ccMail));
						log.debug("***********2*************");
						message.setSubject(subject,"UTF-8");
						log.debug("***********3*************");
						//message.setContent(templateName, "text/html; charset=UTF-8");
						log.debug("***********4*************");
						
						multipart = new MimeMultipart("related");
						messageBodyPart = new MimeBodyPart();
						messageBodyPart.setContent(templateName, "text/html; charset=utf-8");
						messageBodyPart.setHeader("Content-Transfer-Encoding", "8bit");
						multipart.addBodyPart(messageBodyPart);
						
						//PDF attachment start
						//now write the PDF content to the output stream
						outputStream = new ByteArrayOutputStream();
						String paymentId = (String) model.get("paymentID");
						if(paymentId != null) {
						   String orderDate = (String) model.get("orderDate");
						try {
						   writePdf(outputStream,model);
						} catch (Exception e) {
						   e.printStackTrace();
						}

							byte[] bytes = outputStream.toByteArray();
							//construct the pdf body part
							DataSource dataSource = new ByteArrayDataSource(bytes, "application/pdf");
							messageBodyPart = new MimeBodyPart();
							messageBodyPart.addHeader("Content-Type", "application/pdf");
							messageBodyPart.setDataHandler(new DataHandler(dataSource));
							messageBodyPart.setFileName("Invoice_"+orderDate+".pdf");
							//construct the mime multi part
							multipart.addBodyPart(messageBodyPart);
							//END attachment
						}
						
						message.setContent(multipart);
						Transport.send(message);
						log.debug("***********Mail Done*************");
			
					} else {
						log.debug("In sendMessage using JavaMailSenderImpl......");
						MimeMessage message = ((JavaMailSenderImpl) mailSender).createMimeMessage();
						// use the true flag to indicate you need a multi-part message
						MimeMessageHelper helper = new MimeMessageHelper(message, true);
						helper.setTo(InternetAddress.parse(toEmail));
						helper.setFrom(fromEmail);

						log.debug("In sendMessage using JavaMailSenderImpl before template parsing....");
						String result = parseTemplateIntoString(templateName, model);
						helper.setText(result, true);
						helper.setSubject(subject);
						((JavaMailSenderImpl) mailSender).send(message);
					}

				} catch (MessagingException e) {
					log.debug("MessagingException in Class: Mail Engine : sendEmail() " + e.getMessage());
					flag = 0;
				} catch (IOException e) {
					log.debug("IOException in Class: Mail Engine : sendEmail() " + e.getMessage());
					flag = 0;
				} catch (TemplateException e) {
					log.debug("TemplateException in Class: Mail Engine : sendEmail() " + e.getMessage());
					flag = 0;
				}
			}

			log.debug("End...sendEmail...flag.." + flag);
			return flag;
		}
	    
		public void writePdf(OutputStream outputStream, Map<?, ?> model) throws Exception { 
	        Document document = new Document();
	        PdfWriter.getInstance(document, outputStream);
	        document.open();
	        try {
	        	
        	  SessionTrackingObject sto =  (SessionTrackingObject) model.get("STO");
        	  if(sto.getShoppingCart() != null && sto.getShoppingCart().getSubscriptionPriceDTO() .size()>0) {
	  	      PlaceOrder placeOrder =  (PlaceOrder) model.get("placeOrder");
	  	      String orderDate = (String) model.get("orderDate");
	  	      String paymentId = (String) model.get("paymentID");
	  	      String uOrderId = (String) model.get("uOrderId");
	  	      //Title
	  	      PdfPTable tableTitle = new PdfPTable(3); // 3 columns.
	  	      tableTitle.setWidthPercentage(100);
	  	      tableTitle.setSpacingBefore(10f);
	  		  tableTitle.setSpacingAfter(12.5f);
	  		  Font fontH = new Font();
			  fontH.setColor(BaseColor.BLACK);
			  fontH.setSize(10);
			  fontH.setFamily(FontFactory.HELVETICA);
	  		  PdfPCell cell1 = new PdfPCell(new Paragraph("INVOICE DETAILS "));
	  	      cell1.setColspan(3);
	  	      PdfPCell cell3 = new PdfPCell(new Phrase("INVOICE DATE : "+ orderDate, fontH));
	  	      cell3.setColspan(3);
	  	      PdfPCell cell2w = new PdfPCell(new Phrase("ORDER ID : "+ uOrderId, fontH));
	  	      cell2w.setColspan(3);
	  	      PdfPCell cell2 = new PdfPCell(new Phrase("INVOICE ID : "+ paymentId, fontH));
	  	      cell2.setColspan(3);
	  	      tableTitle.addCell(cell1);
	  	     
	  	      tableTitle.addCell(cell3);
	  	      tableTitle.addCell(cell2w);
	  	      tableTitle.addCell(cell2);
	  	      //END title
	  	      
	  	      PdfPTable table = new PdfPTable(8); // 3 columns.
	  	      table.setWidthPercentage(100);
	  	      table.setTotalWidth(new float[]{ 50, 82,82,300,100,100,120,100 });
	  	      table.setSpacingBefore(10f);
	  	      table.setSpacingAfter(12.5f);
	  	      //Header
	  	      Font font = new Font();
	  	      font.setColor(BaseColor.BLACK);
	  	      font.setSize(10);
	  	      font.setFamily(FontFactory.HELVETICA);
	  	      Font f = new Font();
	  	      f.setColor(BaseColor.BLACK);
	  	      f.setSize(8);
	  	      f.setFamily(FontFactory.HELVETICA);
	  	      
	  	      PdfPCell cell4 = new PdfPCell(new Phrase("S.No.",font ));
	  	      cell4.setBackgroundColor(BaseColor.GRAY);
	  	      cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      PdfPCell cell5 = new PdfPCell(new Phrase("Region ", font));
	  	      cell5.setBackgroundColor(BaseColor.GRAY);
	  	      cell5.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      PdfPCell cell6 = new PdfPCell(new Phrase("Type ", font));
	  	      cell6.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      cell6.setBackgroundColor(BaseColor.GRAY);
	  	      PdfPCell cell7 = new PdfPCell(new Phrase("Journal ",font));
	  	      cell7.setBackgroundColor(BaseColor.GRAY);
	  	      cell7.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      PdfPCell cell8 = new PdfPCell(new Phrase("Year ",font));
	  	      cell8.setBackgroundColor(BaseColor.GRAY);
	  	      cell8.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      PdfPCell cell9 = new PdfPCell(new Phrase("Access Type ", font));
	  	      cell9.setBackgroundColor(BaseColor.GRAY);
	  	      cell9.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      PdfPCell cell10 = new PdfPCell(new Phrase("Subscription Period", font));
	  	      cell10.setBackgroundColor(BaseColor.GRAY);
	  	      cell10.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      PdfPCell cell11 = new PdfPCell(new Phrase("Price ", font));
	  	      cell11.setBackgroundColor(BaseColor.GRAY);
	  	      cell11.setHorizontalAlignment(Element.ALIGN_CENTER);
	  	      
	  	      table.addCell(cell4);
	  	      table.addCell(cell5);
	  	      table.addCell(cell6);
	  	      table.addCell(cell7);
	  	      table.addCell(cell8);
	  	      table.addCell(cell9);
	  	      table.addCell(cell10);
	  	      table.addCell(cell11);
	  	      //END header
	  	        int i=1;
	  			for(SubscriptionPriceDTO s : sto.getShoppingCart().getSubscriptionPriceDTO())
	  			{
	  				table.addCell(i+"");
	  				table.addCell(new Phrase(s.getCountryCode()+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				table.addCell(new Phrase(s.getSubscriptionCategory()+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				table.addCell(new Phrase(s.getArtifactTitle()+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				table.addCell(new Phrase(s.getYear()+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				table.addCell(new Phrase(s.getArtifactFormat()+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				table.addCell(new Phrase(s.getPriceType()+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				table.addCell(new Phrase(s.getPrice()+"("+s.getCurSymbol()+")"+"", FontFactory.getFont(FontFactory.HELVETICA, 8)));
	  				i++;
	  		    }
	  			  PdfPCell amountCell = new PdfPCell(new Phrase("Total Amount",font ));
	  			  amountCell.setColspan(7);
	  			  amountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
	  			  PdfPCell amountCellINR = new PdfPCell(new Phrase(placeOrder.getCurrencySymbol()+" "+placeOrder.getSubTotal(),f ));
	  			  amountCellINR.setColspan(1);
	  			  amountCellINR.setHorizontalAlignment(Element.ALIGN_RIGHT);
	  			  table.addCell(amountCell);
	  			  table.addCell(amountCellINR);
	  	    	// details 
	  			  Font detailsFont = new Font();
	  			  detailsFont.setColor(BaseColor.BLACK);
	  			  detailsFont.setSize(10);
	  			  detailsFont.setFamily(FontFactory.HELVETICA);
	  			  
	  			  PdfPTable detailsTable = new PdfPTable(4); // 2 columns.
	  			  detailsTable.setWidthPercentage(100);
	  			  detailsTable.setSpacingBefore(10f);
	  			  detailsTable.setSpacingAfter(12.5f);
	  			  
	  			  PdfPCell detailsReg = new PdfPCell(new Phrase(" "+"\n Registration Details \n"+" ",detailsFont ));
	  			  detailsReg.setBackgroundColor(BaseColor.GRAY);
	  			  detailsReg.setHorizontalAlignment(Element.ALIGN_CENTER);
	  			  detailsReg.setColspan(2);
	  			  detailsTable.addCell(detailsReg);
	  			  
	  			  PdfPCell detailsDelivery = new PdfPCell(new Phrase(" "+"\n Delivery Details \n"+" ",detailsFont ));
	  			  detailsDelivery.setBackgroundColor(BaseColor.GRAY);
	  			  detailsDelivery.setHorizontalAlignment(Element.ALIGN_CENTER);
	  			  detailsDelivery.setColspan(2);
	  			  detailsTable.addCell(detailsDelivery);
	  			  
	  			  //registration address
	  			  detailsTable.addCell(new Phrase("Full Name",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getTitle()+" "+placeOrder.getFirstName()+" "+placeOrder.getLastName(),f ));
	  			 
	  			  //Delivery address
	  			  detailsTable.addCell(new Phrase("Name",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDeliveryPersonname(),f ));
	  			  
	  			  detailsTable.addCell(new Phrase("Address",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getAddress(),f ));
	  			  
	  			 //Delivery address
	  			  detailsTable.addCell(new Phrase("Address",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvAddress(),f ));
	  			  
	  			  
	  			  detailsTable.addCell(new Phrase("City",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getCity(),f ));
	  			  
	  			 //Delivery address
	  			  detailsTable.addCell(new Phrase("City",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvCity(),f ));
	  			  
	  			  detailsTable.addCell(new Phrase("State",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getState(),f ));
	  			  
	  			//Delivery address
	  			  detailsTable.addCell(new Phrase("State",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvState(),f ));
	  			  
	  			  detailsTable.addCell(new Phrase("Zip",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getZip(),f ));
	  			  
	  			 //Delivery address
	  			  detailsTable.addCell(new Phrase("Zip",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvZip(),f ));
	  			 
	  			  detailsTable.addCell(new Phrase("Country",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getCountry(),f ));
	  			  
	  			 //Delivery address
	  			  detailsTable.addCell(new Phrase("Country",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvCountry(),f ));
	  			 
	  			  
	  			  detailsTable.addCell(new Phrase("Email",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getEmail(),f ));
	  			  
	  			 //Delivery address
	  			  detailsTable.addCell(new Phrase("Email",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvEmail(),f ));
	  			  
	  			  detailsTable.addCell(new Phrase("Contact Number",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getContactNumber(),f ));
	  			
	  			  //Delivery address
	  			  detailsTable.addCell(new Phrase("Contact Number",detailsFont ));
	  			  detailsTable.addCell(new Phrase(placeOrder.getDelvContactNumber(),f ));
	  			
	  			  // fixCol.setColspan(1);
	  			 // detailsTable.addCell(fixCol);
	  			  
	  			 // PdfPCell fixColContactNumber = new PdfPCell(new Phrase(placeOrder.getDelvContactNumber(),f ));
	  			 // fixColContactNumber.setColspan(3);
	  			  //detailsTable.addCell(fixColContactNumber);
	  			  //END registration address
	  			  PdfPTable notetable = new PdfPTable(1); // 3 columns.
				  notetable.setWidthPercentage(100);
				  notetable.setSpacingBefore(30f);
				  notetable.setSpacingAfter(30.5f);
	  			  PdfPCell noteCell = new PdfPCell(new Phrase("NOTE : Terms 15 days refund policy if any query please contact on helpdesk.",f ));
				  noteCell.setBorder(Rectangle.NO_BORDER);
				  notetable.addCell(noteCell);
	  			 
	  			  
	  	      document.add(tableTitle);
	  	      document.add(table);
	  	      document.add(detailsTable);
	  	      document.add(notetable);
        	  }
	  	      document.close();

	  	    } catch(Exception e){
	  	      e.printStackTrace();
	  	    }
	         
	        document.close();
	    }

		public int sendAccountCreatedMessageGuiderm(Properties properties, String fromEmail, String toEmail,
				String subject, String templateName, Map<String, Object> model) {
			log.debug("Start...sendAccountCreatedMessageforGuiderm...");
			int flag = 1;

			if (StringUtils.equals(smtpEnable, "true")) {
				try {
					if (StringUtils.equals(properties.getProperty("mail.smtp.auth"), "true")) {
						Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
							@Override
							protected PasswordAuthentication getPasswordAuthentication() {
								return new PasswordAuthentication(properties.getProperty("mail.smtp.user"), properties.getProperty("mail.smtp.pwd"));
							}
						});

						MimeMessage message = new MimeMessage(session);
						message.setFrom(new InternetAddress(fromEmail));
						message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
						
						//added BCC on the Client Request  (JAYPEE-1502)					
						//message.setRecipients( Message.RecipientType.BCC, InternetAddress.parse("ashish.bhaskar@japeebrothers.com" ));
						message.setSubject(subject, "UTF-8");

						Multipart multipart = new MimeMultipart();
						MimeBodyPart textBodyPart = new MimeBodyPart();
						String result = parseTemplateIntoString(templateName, model);
						result = cleanTextContent(result);
						textBodyPart.setContent(result, "text/html");
						multipart.addBodyPart(textBodyPart);
						message.setContent(multipart, "UTF-8");
						Transport.send(message);

					} else {
						log.debug("In sendMessage using JavaMailSenderImpl......");
						MimeMessage message = ((JavaMailSenderImpl) mailSender).createMimeMessage();
						// use the true flag to indicate you need a multi-part message
						MimeMessageHelper helper = new MimeMessageHelper(message, true);
						helper.setTo(InternetAddress.parse(toEmail));
						helper.setFrom(fromEmail);

						log.debug("In sendMessage using JavaMailSenderImpl before template parsing....");
						String result = parseTemplateIntoString(templateName, model);
						helper.setText(result, true);
						helper.setSubject(subject);
						((JavaMailSenderImpl) mailSender).send(message);
					}

				} catch (MessagingException e) {
					log.debug("MessagingException in Class: Mail Engine : sendAccountCreatedMessageforGuiderm() " + e.getMessage());
					flag = 0;
				} catch (IOException e) {
					log.debug("IOException in Class: Mail Engine : sendAccountCreatedMessageforGuiderm() " + e.getMessage());
					flag = 0;
				} catch (TemplateException e) {
					log.debug("TemplateException in Class: Mail Engine : sendAccountCreatedMessageforGuiderm() " + e.getMessage());
					
				}
			}

			log.debug("End...sendAccountCreatedMessageforGuiderm...flag.." + flag);
			//return flag;
			return flag;
			
		}

		

}
