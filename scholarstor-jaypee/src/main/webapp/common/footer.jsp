<%@ page import="com.mps.common.model.Institute"%>
<%@ page import="com.mps.journal.model.Journal"%>
<%@ page import="com.mps.journal.model.Subscription"%>
<%@ page import="com.mps.journal.model.Article"%>
<%@ page import="com.mps.common.model.SessionTrackingObject"%>
<%@ page import="com.mps.common.model.User"%>
<%@ page import="com.mps.common.model.SubjectCategoryData"%>
<%@ page import="com.mps.common.model.PublisherDTO"%>
<%@ page import="java.util.*"%>
<!--New Header-->
<%
//	String refererUrl = (String) session.getAttribute("RefererUrl");
	SessionTrackingObject dtos1 = (SessionTrackingObject) session.getAttribute("STO");
	
	User user1= null;
	//int cartCount = 0;
	if (dtos1 != null) {
		user1 = dtos1.getUser();
	//	instituteList = dtos.getInstitutes();
	//	cartCount = dtos.getShoppingCartCount();
	}
 	List<Institute> instituteList1 = null;
	if (dtos1 != null) {
		instituteList1 = dtos1.getInstitutes();
	}
	if(instituteList1== null || instituteList1.isEmpty()){
		pageContext.setAttribute("institute", 0);
	}else{
		pageContext.setAttribute("institute", instituteList1);
	} 
	
%>

<% if (user1==null || user1!=null && (!user1.getCustomerType().equalsIgnoreCase("SUNPHARMA") && !user1.getCustomerType().equalsIgnoreCase("ENTPHARMA") && !user1.getCustomerType().equalsIgnoreCase("ORGANSPHARMA") && !user1.getCustomerType().equalsIgnoreCase("ORTHOPHARMA") && !user1.getCustomerType().equalsIgnoreCase("IMEDICINE") && !user1.getCustomerType().equalsIgnoreCase("OBGYNPHARMA"))) { %>
<div class="footer-counter">
	<div class="container">
		<div class="d-flex justify-content-between  flex-wrap">
			<div class=" d-flex fcb">
				<a href="/books/all/1/10" class="d-flex align-items-center text-decoration-none">
				<div class="iconBlock"><img src="/assets/img/ebook.svg" style="height: 50px;"></div>
				<div class="iconText">			
					<span class="d-block">${publishedContentDetail.bookCount}</span>
					eBooks
				</div></a>
			</div>
			<div class=" d-flex fcb">				
				<a href="/videoList" class="d-flex align-items-center text-decoration-none">
				<div class="iconBlock"><img src="/assets/img/videos.svg" style="height: 50px;"></div>
				<div class="iconText">				
						<span class="d-block">${publishedContentDetail.videoCount}</span>				
					Videos
				</div></a>
			</div>
			<div class=" d-flex fcb">
				<a href="/mcqs" class="d-flex align-items-center text-decoration-none">
				<div class="iconBlock"><img src="/assets/img/mcq-icon.svg" style="height: 50px;"></div>
				<div class="iconText">
					<span class="d-block">${publishedContentDetail.questionCount}</span>
					MCQs
				</div></a>
			</div>
			<div class=" d-flex fcb">
				<a href="/caseSpecialities" class="d-flex align-items-center text-decoration-none">
				<div class="iconBlock"><img src="/assets/img/cases.png" style="height: 50px;"></div>
				<div class="iconText">
					<span class="d-block">${publishedContentDetail.clinicalCaseCount}</span>
					Clinical Cases
				</div></a>
			</div>
			
			<!--  New OSCE counter -->
			<div class="d-flex fcb">
				<a href="/oscesSpecialities" class="d-flex align-items-center text-decoration-none">
					<div class="iconBlock"><img src="/assets/img/OSCE.svg" style="height: 50px;"></div>
					<div class="iconText">
						<span class="d-block">${publishedContentDetail.osceCount}</span>
						OSCEs
					</div>
				</a>
			</div>
			<!-- End OSCE counter -->
			
			<div class=" d-flex fcb">
				<a href="/journals/all/1/10"class="d-flex align-items-center text-decoration-none">
				<div class="iconBlock"><img src="/assets/img/ejournal.svg" style="height: 50px;"></div>				
				<div class="iconText">
					<span class="d-block">${publishedContentDetail.journalCount}</span>
					eJournals
				</div></a>
			</div>
		</div>
	</div>
</div>
<footer>
	<div class="container">
		<div class="row pt-5 pb-4">
			<div class="col-12 col-md-8 col-lg-4 col-sm-8 ">
				<figure id="tablet-footer">
					<a href="/"><img src="${publisherDetail.footerLogo}"></a>
					<div class="addressBlock">
						<dl>
						  <dt><i class="fa fa-map-marker" aria-hidden="true"></i></dt>
						  <dd>${publisherDetail.publisherAddress} <br>${publisherDetail.publisherCity} ${publisherDetail.publisherPincode}, ${publisherDetail.publisherCountry}</dd>
						  <dt><i class="fa fa-phone" aria-hidden="true"></i></dt>
						  <dd>${publisherDetail.publisherContact}</dd>
						  <dt><i class="fa fa-fax" aria-hidden="true"></i></dt>
						  <dd>${publisherDetail.publisherFaxno}</dd>
						  <dt><i class="fa fa-envelope" aria-hidden="true"></i></dt>
						  <dd><a href="mailto:${publisherDetail.publisherEmail}">${publisherDetail.publisherEmail}</a></dd>
						</dl>
					</div>
				</figure>
			</div>
			
			<div class="col-12 col-md-4 col-lg-3 col-sm-4   ">
				<h4 id="footer1Links" onclick="showSubMenu('1')">INFORMATION</h4>
				<ul class="footer-row1 showSubmenu1 customHideXs">
					<li><a href="/page/about-us">About us</a></li>
					<li><a href="/page/privacy-policy">Privacy &amp; Policy</a> </li>
					<li><a href="/page/term-conditions">Terms &amp; Condition</a> </li>
					<li><a href="https://www.diginerve.com/" target="_blank">DigiNerve</a> </li>
					<li><a href="/events">Events</a> </li>
					<li><a href="/page/careers">Careers</a> </li>
					<li><a href="/page/faqs">FAQs</a> </li>
				 </ul>
			</div>
			<div class="col-12 col-md-8 col-lg-3 col-sm-8">
				<h4 id="footer2Links" onclick="showSubMenu('2')">SOCIAL</h4>
				<ul class="socialIconFooter footer-row2 showSubmenu2 customHideXs">
					<li><a href="https://www.facebook.com/JaypeeMedicalPublishers"><span class="mr-3 text-white"><i class="fa fa-facebook" aria-hidden="true" style="margin-top: 6px;"></i></span>Facebook</a> </li>
					<li><a href="https://www.instagram.com/jaypeemedicalpublishers"><span class="mr-3 text-white"><i class="fa fa-instagram" aria-hidden="true" style="margin-top: 6px;"></i></span>Instagram</a></li>
					<li><a href="https://twitter.com/JaypeeBrother"><span class="mr-3 text-white"><img class="fa" src="/assets/img/Twitter-logo/x-twitter.svg" fill="white" height="12.08px" width="13px" aria-hidden="true" alt="T"></span>Twitter</a> </li>
					<li><a href="https://youtube.com/@JaypeeBrothersMedicalPublisher"><span class="mr-3 text-white"><i class="fa fa-youtube-play" aria-hidden="true" style="margin-top: 6px;"></i></span>YouTube</a> </li>
				 </ul>
			</div>
			<div class="col-12 col-md-4 col-lg-2 col-sm-4 col-lg-2 ">
				<h4 id="footer3Links" onclick="showSubMenu('3')">CONTACT US</h4>
				<ul class="footer-row3 showSubmenu3 customHideXs">
				<% if ( user1 !=null || (instituteList1 != null && !instituteList1.isEmpty()) ){%>
					<li><a class="feedbackModal" href="javascript:void(0)" data-toggle="modal"><span>Feedback</span></a></li>
					<%} %><li><a href="javascript:void(0)" >Need Help</a></li>
					<%if( pageContext.getAttribute("user") == null && pageContext.getAttribute("institute").equals(0)) {
					%><li><a href="/freeTrial"><span>Ask For A Trial</span></a></li>
					<%} %>
					<li><a href="/contactUs"><span>Contact Us</span></a></li>
					<li><a href="/eAlert"><span>E-Alert</span></a></li>
				 </ul>
			</div>
		</div>
	</div>
</footer>
<%} %>
  <div class="copywrite-block ">
	<div class="container">
		  <!-- <div class="row justify-content-center text-center py-2 py-md-4 footer-sitemap">
			<div class=""><a href="/page/about-us">About us</a></div>
			<div class=""><a href="/page/careers">Career</a></div>
			<div class=""><a href="/contactUs">Contact us</a></div>
		</div>  -->
		<div class="row text-right py-2">
			<div class="col-12"><p class="m-0 p-0 copywriteTxt">&copy; 2026. <s:text name="company.name" />&nbsp;|&nbsp;All Rights Reserved.</p></div>
		<!--<div class="col-12"><p class="poweredTxt">Powered by <span class="mpsTxt">MPS</span> ScholarStor</p></div> -->
		</div> 
	</div>
</div> 
<div class="scroll-top-wrapper ">
	<span class="scroll-top-inner"> <i class="fa fa-2x fa-angle-up"></i>
	</span>
</div>
<!-- <div  class="pageloder-wrapper" style="display:none">
<span class="pageloder-img"><i class="fa fa-spinner fa-pulse fa-5x fa-fw"></i></span> 
</div> -->

<div id="pageLoder" class="loading-box" style="display:none">
	<img class="loader-logo" src="/assets/img/jaype.png">
	<div class="loader"></div>
</div>

<!-- Start JAYP-102 -->
<!-- added below if-else condition for JAYP-102  -->
<%
String urlPath=request.getRequestURL().toString();
System.out.println("urlPath :"+urlPath);

if(urlPath.contains("home")){
%>
<div id="sliding-popup" class="sliding-popup-bottom" style="height: auto; width: 100%; bottom: 0px;display:none;">
  <div class="popup-content info">
    <div id="popup-text">
      <p>We use cookies on this site to enhance your user experience.</p><p>By clicking any link on this page you are giving your consent for us to set cookies.</p>   
       </div>
    <div id="popup-buttons" class="text-center">
       <button type="button" id = "agree-button" class="buttonStyle7 btn btn-sm text-capitalize mar-b5">Ok, I Agree</button>
      <button type="button" id = "find-more-button" class="buttonStyle7 btn btn-sm text-capitalize mar-b5">More Info</button>
    </div>
  </div>
</div>

<%} else{
	
}
%>
<!-- Google code for Analytics tracking for JPD_HomePage -->
			<script async src="https://www.googletagmanager.com/gtag/js?id=G-QPG49DNXT0"></script>
			<script>
				window.dataLayer = window.dataLayer || [];
				function gtag() { dataLayer.push(arguments); }
				gtag('js', new Date());
				gtag('config', 'G-QPG49DNXT0');
			</script>
<!-- End JAYP-102 -->
