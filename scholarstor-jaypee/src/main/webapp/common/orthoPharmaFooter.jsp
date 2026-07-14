  

  <div class="entpharma-footer" style="background-color: #272265 !important;border-bottom: 6px solid #27aae0;">
	<div class="container">
		 <!-- <div class="row justify-content-center text-center py-2 py-md-4 footer-sitemap">
			<div class=""><a href="/page/about-us">About us</a></div>
			<div class=""><a href="/page/careers">Career</a></div>
			<div class=""><a href="/contactUs">Contact us</a></div>
		</div>  --> 
		<div class="row py-2">
		<div class="col-3 text-left" >
			<!-- <a href="/entPharmaHome"><img  src="/assets/img/sun-pharma-logo1.png"></a> -->
			</div>
			<div class="col-6" style="text-align: center;margin-top: 8px;"><p class="m-0 p-0 copywriteTxt" style="color: whitesmoke;">&copy; 2019 <s:text name="company.name" /> All Rights Reserved</p></div>
			<!-- <div class="col-6"><p class="poweredTxt">Powered by <span class="mpsTxt">MPS</span> ScholarStor</p></div> -->
			<div class="col-3 text-right" >
			<a href="/orthoPharmaHome"><img  src="/assets/img/jpd_logo.png" style="height: 30px;"></a>
			</div>
		</div> 
	</div>
</div> 
<div class="scroll-top-wrapper ">
	<span class="scroll-top-inner"> <i class="fa fa-2x fa-angle-up"></i>
	</span>
</div>

<!--   <div class="sunpharma-footer ">
	<div class="container">
		 <div class="row justify-content-center text-center py-2 py-md-4 footer-sitemap">
			<div class=""><a href="/page/about-us">About us</a></div>
			<div class=""><a href="/page/careers">Career</a></div>
			<div class=""><a href="/contactUs">Contact us</a></div>
		</div>  
		<div class="row py-2">
		
			<div class="col-6"><p class="m-0 p-0 copywriteTxt">&copy; 2019 <s:text name="company.name" /> All Rights Reserved</p></div>
			<div class="col-6"><p class="poweredTxt">Powered by <span class="mpsTxt">MPS</span> ScholarStor</p></div>
			<div class="col-6 text-right"><a href="/organsPharmaContact" class="text-white">Contact us</a></div>
		</div> 
	</div>
</div> 
<div class="scroll-top-wrapper ">
	<span class="scroll-top-inner"> <i class="fa fa-2x fa-angle-up"></i>
	</span>
</div> -->
<!-- <div  class="pageloder-wrapper" style="display:none">
<span class="pageloder-img"><i class="fa fa-spinner fa-pulse fa-5x fa-fw"></i></span> 
</div> -->

<div id="pageLoder" class="loading-box" style="display:none">
	<img class="loader-logo" src="/assets/img/jaype.png">
	<div class="loader"></div>
</div>

<%
String urlPath=request.getRequestURL().toString();
System.out.println("urlPath :"+urlPath);

if(urlPath.contains("home") || urlPath.contains("/orthoPharmaHome")){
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
	
	}%>
}
