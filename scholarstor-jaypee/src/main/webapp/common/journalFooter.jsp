<div class="contact-w3ls ">
<div class="footerCurve">

<img src="/assets/img/footer-bg.png" class="w-100">
</div>
	<div class="container">
	<span class="d-block mt-3 text-md-left text-center licenseLogo">
	<!-- SCHOLARSTOR-1201 -->
	<c:choose>
  			<c:when test="${empty licenseLogo}">
  			</c:when>
  			<c:otherwise>
		<a rel="license" href="${journal.licenseURL}" target="_blank" ><img alt="Creative Commons License" style="border-width:0" src="${licenseLogo}" /></a>
  			</c:otherwise>
  	</c:choose>
  	<!-- JAYPEE-1446 (open access)-->
  	  		<a href="https://www.jaypeejournals.com/" target="_blank" ><img src="/assets/img/open_access.png" alt='https://www.jaypeejournals.com/' style="width: 105px; margin-right: 10px;"></a>
	</span>
		<div class="clearfix"></div>
		<div class="copy ">	
		<c:choose>
  			<c:when test="${empty journal}">
			<ul class="banner-menu-w3layouts">
				<li><a href="/journalDetails/${jCode}">Home</a></li>
				<li><a href="/journal/${jCode}/page/about">About
						Journal</a></li>
				<li><a href="/journal/${jCode}">Current Issue</a></li>
				<li><a href="/lov/${jCode}"><span>All
							Issues</span></a></li>
				<li><a href="/journal/${jCode}/page/Contact-Us">Contact</a></li>
				<li><a href="https://www.diginerve.com/" target="_blank">DigiNerve</a></li>
				<li><a href="/journal/${jCode}/page/policy">Policy</a></li>
			</ul>	
			</c:when>
			 <c:otherwise>
			 	<ul class="banner-menu-w3layouts">
				<li><a href="/journalDetails/${journal.journalCode}">Home</a></li>
				<li><a href="/journal/${journal.journalCode}/page/about">About
						Journal</a></li>
				<li><a href="/journal/${journal.journalCode}">Current Issue</a></li>
				<li><a href="/lov/${journal.journalCode}"><span>All
							Issues</span></a></li>
				<li><a href="/journal/${journal.journalCode}/page/Contact-Us">Contact</a></li>
				<li><a href="https://www.diginerve.com/" target="_blank">DigiNerve</a></li>
				<li><a href="/journal/${journal.journalCode}/page/policy">Policy</a></li>
			</ul>	
			 </c:otherwise>
			</c:choose>
			<ul class="agileits_social_list">
				<li><a target="_blank" href="https://www.facebook.com/jaypeemedicalpublishers1"
						class="w3_agile_facebook">
						<img src="/assets/img/Twitter-logo/facebook.svg" fill="white" height="12.08px" width="13px"
							aria-hidden="true" style="margin-top: 7px;"></a></li>
				<li><a target="_blank" href="https://www.twitter.com/jaypeejournals" 
						class="agile_twitter">
					<img src="/assets/img/Twitter-logo/x-twitter.svg" fill="white" height="12.08px" width="13px"
							aria-hidden="true" style="margin-top: 7px;"></a></li>
				<li><a target="_blank" href="https://in.linkedin.com/company/jaypeejournals" 
						class="w3_agile_dribble">
						<img src="/assets/img/Twitter-logo/linkedin.svg" fill="white" height="12.08px" width="13px"
							aria-hidden="true" style="margin-top: 7px;"></a></li>
			</ul>
			<c:choose>
  			<c:when test = "${(journal.journalCode eq 'JDRAS') || (journal.journalCode eq 'JRAS')}">
  			</c:when>
  			 <c:otherwise>
			<p>
			<div class="col-12"><p class="m-0 p-0 copywriteTxt">&copy; 2026. <s:text name="company.name" />&nbsp;|&nbsp;All Rights Reserved.</p></div>
			</p>
			 </c:otherwise>
			</c:choose>
			<!-- <p>&copy;<s:text name="company.name" />
			</p> -->
			
		</div>
	</div>
</div>
<div class="scroll-top-wrapper ">
	<span class="scroll-top-inner"> <i
		class="fa fa-2x fa-angle-double-up"></i>
	</span>
</div>
<!-- <div id="pageLoder" class="pageloder-wrapper" style="display: none">
	<span class="pageloder-img"><i
		class="fa fa-spinner fa-pulse fa-5x fa-fw"></i></span>
</div> -->
<div id="pageLoder" class="loading-box" style="display:none">
	<img class="loader-logo" src="/assets/img/jaype.png">
	<div class="loader"></div>
</div>

<c:choose>
<c:when test="${not empty requestScope.disclimer}">
<div id="sliding-popup-dis" class="sliding-popup-dis-bottom" style="height: auto; width: 100%; bottom: 60px; display:block;">
  <div class="popup-content info">
    <div id="popup-text">
    	<p>${requestScope.disclimer}</p>
       </div>
    <div id="popup-buttons" class="text-center">
       <button type="button" id = "agree-button-dis" class="buttonStyle7 btn btn-sm text-capitalize mar-b5">Close</button>
    </div>
  </div>
</div>
</c:when>
</c:choose>
	<!-- Start JAYP-102 -->
	<!-- added below if-else condition for JAYP-102  -->
<%
String urlPath=request.getRequestURL().toString();
System.out.println("urlPath j:"+urlPath);

if(urlPath.contains("publicationDetails")){
%>
<!-- GDPR Compliance code -->
	<div id="sliding-popup" class="sliding-popup-bottom" style="height: auto; width: 100%; bottom: 0px;display:block; ">
	<div class="popup-content info">
		<div id="popup-text">
			<p>We use cookies on this site to enhance your user experience.</p>
			<p>By clicking any link on this page you are giving your consent
				for us to set cookies.</p>
		</div>
		<div id="popup-buttons" class="text-center">
				<button type="button" id="agree-button" class="buttonStyle7 btn btn-sm text-capitalize mar-b5">Ok,
				I Agree</button>
				<button type="button" id="find-more-button" class="buttonStyle7 btn btn-sm text-capitalize mar-b5">More
				Info</button>
		</div>
	</div>
</div>
	<%} else{ }%>
<!-- Google code for Analytics tracking -->
<c:choose>
			<c:when test="${(journal.journalCode eq 'JACM')}">
			<script async src="https://www.googletagmanager.com/gtag/js?id=G-RYTHHWEGCB"></script>
				<script>
				window.dataLayer = window.dataLayer || [];
				function gtag(){dataLayer.push(arguments);}
				gtag('js', new Date());
				gtag('config', 'G-RYTHHWEGCB');
				</script>
			</c:when>
			<c:when test="${(journal.journalCode eq 'AUSC')}">
			<script async src="https://www.googletagmanager.com/gtag/js?id=G-RPLCTJE9G5"></script>
				<script>
				window.dataLayer = window.dataLayer || [];
				function gtag(){dataLayer.push(arguments);}
				gtag('js', new Date());
				gtag('config', 'G-RPLCTJE9G5');
				</script>
			</c:when>
			<c:when test="${(journal.journalCode eq 'JIMLEA')}">
			<script async src="https://www.googletagmanager.com/gtag/js?id=G-9W33NKNT6W"></script>
			<script>
				window.dataLayer = window.dataLayer || [];
				function gtag(){dataLayer.push(arguments);}
				gtag('js', new Date());
				gtag('config', 'G-9W33NKNT6W');
				</script>
			</c:when>
			<c:when test="${(journal.journalCode eq 'IMCR')}">
			<script async src="https://www.googletagmanager.com/gtag/js?id=G-3B4ZNFDE14"></script>
			<script>
				window.dataLayer = window.dataLayer || [];
				function gtag(){dataLayer.push(arguments);}
				gtag('js', new Date());
				gtag('config', 'G-3B4ZNFDE14');
			</script>
			</c:when>	
			<c:when test="${(journal.journalCode eq 'JTIC')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-MQX6V6FVKZ"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-MQX6V6FVKZ');
				</script>
			</c:when>
			<c:when test="${(journal.journalCode eq 'IJRC')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-PM8XNP5BHJ"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-PM8XNP5BHJ');
				</script>
			</c:when>
  			<c:when test = "${(journal.journalCode eq 'DSJUOG')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-8VKW43Y77W"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-8VKW43Y77W');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'AIJCR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-LHQCFLJKMN"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-LHQCFLJKMN');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JOCGP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-MJMJK6486P"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-MJMJK6486P');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'WJOLS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-GZ63W38WQZ"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-GZ63W38WQZ');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJCPD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-T69HJ84BWJ"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-T69HJ84BWJ');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JSAFOG')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-08JS0P1CT6"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-08JS0P1CT6');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'AIJOC')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-Z6T862N8ZG"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-Z6T862N8ZG');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJHNS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-CMB9TNQ50Y"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-CMB9TNQ50Y');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'WJOES')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-WBHJ5LSTYH"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-WBHJ5LSTYH');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJOICR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-R4ES8JEQ6B"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-R4ES8JEQ6B');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'WJOUD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-0BG5JXTJ2D"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-0BG5JXTJ2D');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJIFM')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-TNYC8DF93M"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-TNYC8DF93M');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJOPL')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-95KEL83HZJ"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-95KEL83HZJ');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJOPRD')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-8CGH2051JM"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-8CGH2051JM');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'DUKE')}">
  			<script type="text/javascript">
			var _gaq = _gaq || [];
			_gaq.push(['_setAccount', 'UA-22895859-22']);
			_gaq.push(['_trackPageview']);
			(function() {
			    var ga = document.createElement('script'); ga.type = 'text/javascript'; ga.async = true;
			    ga.src = ('https:' == document.location.protocol ? 'https://ssl' : 'http://www') + '.google-analytics.com/ga.js';
			    var s = document.getElementsByTagName('script')[0]; s.parentNode.insertBefore(ga, s);
			})();
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'EJOHG')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-SQVD25XN10"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-SQVD25XN10');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJOLD')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-H58MSQE98B"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-H58MSQE98B');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JCDP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-V0NF87G396"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-V0NF87G396');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJEDS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-R7MDB1ZG02"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-R7MDB1ZG02');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJKECD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-1WBQ9D37LL"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-1WBQ9D37LL');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'AOS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-49MP2PLH9S"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-49MP2PLH9S');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'BPJ')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-XH496FLETP"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-XH496FLETP');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'CDEJ')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-4HRTMB0SS1"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-4HRTMB0SS1');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'CODS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-DV2WXJG0CG"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-DV2WXJG0CG');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'EJP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-WBJDFQHPR3"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-WBJDFQHPR3');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'HIGHLIGHTS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-M7FZ5Z7N3V"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-M7FZ5Z7N3V');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'HOV')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-7BQ4HDYV1K"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-7BQ4HDYV1K');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJCCM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-62F00RSQRS"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-62F00RSQRS');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJDY')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-P42Y73WY47"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-P42Y73WY47');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJESR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-JFYGPY8XPY"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-JFYGPY8XPY');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJGE')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-Z7VLN8XRSK"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-Z7VLN8XRSK');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'IJPP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-3VLKWPC6TT"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-3VLKWPC6TT');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JBCAHS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-RKKWFHG0K8"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-RKKWFHG0K8');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JCD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-56Z7S3X20H"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-56Z7S3X20H');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JDRAS')}">
  			<script type="text/javascript">
			var _gaq = _gaq || [];
			_gaq.push(['_setAccount', 'UA-59887509-33']);
			_gaq.push(['_trackPageview']);
			(function() {
			    var ga = document.createElement('script'); ga.type = 'text/javascript'; ga.async = true;
			    ga.src = ('https:' == document.location.protocol ? 'https://ssl' : 'http://www') + '.google-analytics.com/ga.js';
			    var s = document.getElementsByTagName('script')[0]; s.parentNode.insertBefore(ga, s);
			})();
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JMEDS')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-KQ3203JQPQ"></script>
				<script>
					window.dataLayer = window.dataLayer || [];
					function gtag() { dataLayer.push(arguments); }
					gtag('js', new Date());
					gtag('config', 'G-KQ3203JQPQ');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JMGUMST')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-3MWX25QBRF"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-3MWX25QBRF');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JNB')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-SN4PG7HLZD"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-SN4PG7HLZD');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JNT')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-VEDB6N3Z60"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-VEDB6N3Z60');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JODE')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-993KCSF3NN"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-993KCSF3NN');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JOGI')}">
  			<script type="text/javascript">
			var _gaq = _gaq || [];
			_gaq.push(['_setAccount', 'UA-22895859-36']);
			_gaq.push(['_trackPageview']);
			(function() {
			    var ga = document.createElement('script'); ga.type = 'text/javascript'; ga.async = true;
			    ga.src = ('https:' == document.location.protocol ? 'https://ssl' : 'http://www') + '.google-analytics.com/ga.js';
			    var s = document.getElementsByTagName('script')[0]; s.parentNode.insertBefore(ga, s);
			})();
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JOJS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-NVBNFQR490"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-NVBNFQR490');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JOMA')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-PMN7B1B504"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-PMN7B1B504');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JOPE')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-N1QWN2PZZJ"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-N1QWN2PZZJ');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JORPAIN')}">
  			<script type="text/javascript">
			var _gaq = _gaq || [];
			_gaq.push(['_setAccount', 'UA-59887509-16']);
			_gaq.push(['_trackPageview']);
			(function() {
			    var ga = document.createElement('script'); ga.type = 'text/javascript'; ga.async = true;
			    ga.src = ('https:' == document.location.protocol ? 'https://ssl' : 'http://www') + '.google-analytics.com/ga.js';
			    var s = document.getElementsByTagName('script')[0]; s.parentNode.insertBefore(ga, s);
			})();
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JPMER')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-04FEGH06E8"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-04FEGH06E8');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JRFHHA')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-HN0RCDRR18"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-HN0RCDRR18');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JRIA')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-5JYT9DFTYY"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-5JYT9DFTYY');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JSAAPD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-18T0FV9JQ1"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-18T0FV9JQ1');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JSD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-VJL04TKVGB"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-VJL04TKVGB');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'JULS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-35Y59V48VC"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-35Y59V48VC');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'PAJT')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-LG9QM145GS"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-LG9QM145GS');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'PID')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-3Z2B4DLSSQ"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-3Z2B4DLSSQ');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'PJN')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-JMNY9E4DKE"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-JMNY9E4DKE');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'STLR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-Y3G9NTZQZ8"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-Y3G9NTZQZ8');
			</script>
  			</c:when>
  			<c:when test = "${(journal.journalCode eq 'WJOA')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-JYEB7QWW4K"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-JYEB7QWW4K');
					</script>
				</c:when>
				
				<c:when test="${(journal.journalCode eq 'JFASAP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-3ER66SQQYY"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-3ER66SQQYY');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JOHSR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-ESF5SYP3HR"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-ESF5SYP3HR');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'NJEM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-RFJVSB864C"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-RFJVSB864C');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'SAR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-SSHQQRGWMZ"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-SSHQQRGWMZ');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'RMO')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-4QS38Y9CD0"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-4QS38Y9CD0');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JSAFOMS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-XKJKPVCF2J"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-XKJKPVCF2J');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JOHCD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-1XW2S7V3QD"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-1XW2S7V3QD');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JOGYP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-C1CPVW8L7H"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-C1CPVW8L7H');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JAC')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-Y49JMZ32S4"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-Y49JMZ32S4');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJSM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-XQ7XRJLBV8"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-XQ7XRJLBV8');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJMB')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-QBE4X0EWL6"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-QBE4X0EWL6');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'APGH')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-BKSJ7WHYSQ"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-BKSJ7WHYSQ');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'CTDT')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-Z0BFNGX65R"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-Z0BFNGX65R');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'DJAS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-NDWN51RYEX"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-NDWN51RYEX');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJAIMS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-HB62JCBLGH"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-HB62JCBLGH');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJCCR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-F65HSG8FD6"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-F65HSG8FD6');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJCDAS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-3FDHXKR28N"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-3FDHXKR28N');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJECMO')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-ZEH4DVKFX9"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-ZEH4DVKFX9');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJGO')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-Q9RC2CCREN"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-Q9RC2CCREN');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJIRS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-0BWXHZ58SF"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-0BWXHZ58SF');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJMB')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-QBE4X0EWL6"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag() { dataLayer.push(arguments); }
						gtag('js', new Date());
						gtag('config', 'G-QBE4X0EWL6');
					</script>
  				</c:when>
  				<c:when test="${(journal.journalCode eq 'IJOA')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-1WKZW7L59S"></script> 
					<script> 
						window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-1WKZW7L59S'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JAMU')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-C9C990GBZY"></script>
					 <script> 
					 	window.dataLayer = window.dataLayer || []; 
					 	function gtag(){dataLayer.push(arguments);}
					 	gtag('js', new Date());
						gtag('config', 'G-C9C990GBZY'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'TT')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-8ZV6WTJ90Y"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-8ZV6WTJ90Y');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JMDI')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-N13FHR5SWQ"></script>
					<script> 
					    window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-N13FHR5SWQ'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJCNRS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-14QVLCBFS8"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date());
						gtag('config', 'G-14QVLCBFS8');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJAMR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-ERNKWPKETK"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date());
						gtag('config', 'G-ERNKWPKETK');
					</script>	
				</c:when>
				<c:when test="${(journal.journalCode eq 'JAOPN')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-DMZQVZV5H5"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date());
						gtag('config', 'G-DMZQVZV5H5');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JGMC')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-236BJW0124"></script>
					<script>
						window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date());
						gtag('config', 'G-236BJW0124');
					</script>
					
				</c:when>
				<c:when test="${(journal.journalCode eq 'ACOFS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-7LFLLPS0VJ"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-7LFLLPS0VJ'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JCIRD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-TTJKCRWCVR"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date()); 
						gtag('config', 'G-TTJKCRWCVR'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJRPL')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-473E5YJ950"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-473E5YJ950'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'TMJ')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-1MCG504H29"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-1MCG504H29'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JABLM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-6Z7BWC9Q1E"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date()); 
						gtag('config', 'G-6Z7BWC9Q1E'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JOA')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-5K06TGV7C7"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-5K06TGV7C7'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'AIJMS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-3XH36NCCDM"></script>
					<script>window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date());
						gtag('config', 'G-3XH36NCCDM');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'CJHR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-M2LYSFLMDE"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date()); 
						gtag('config', 'G-M2LYSFLMDE'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JHBR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-5SD52G3PQP">
					</script> <script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-5SD52G3PQP'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'AVASH')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-E3K6HD7MTN"></script>
					<script>   window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}  
						gtag('js', new Date());  
						gtag('config', 'G-E3K6HD7MTN'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JOHBR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-W3LDMW57CZ"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-W3LDMW57CZ'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'HPPI')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-GSNJJM0LQD"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-GSNJJM0LQD'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'IJCMD')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-6ET5DMMG0K"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-6ET5DMMG0K');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JPACS')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-K2CZP6ZJYT"></script>
					<script>window.dataLayer = window.dataLayer || [];
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date());
						gtag('config', 'G-K2CZP6ZJYT');
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'ANNALSOFIP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-NM54G1W169"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-NM54G1W169'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'GCSRJ')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-XHW03S62RK"></script>
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); gtag('config', 'G-XHW03S62RK'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'JACTEM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-T5Q9L318XG"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-T5Q9L318XG'); 
					</script>				
				</c:when>
				<c:when test="${(journal.journalCode eq 'APIJCR')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-6XVKND2EQ8"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-6XVKND2EQ8'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'VJIM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-99TTL456QJ"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);}
						gtag('js', new Date()); 
						gtag('config', 'G-99TTL456QJ'); 
					</script>
				</c:when>
				<c:when test="${(journal.journalCode eq 'CJNAN')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-FW9L0RDL1B"></script> 
					<script> window.dataLayer = window.dataLayer || []; 
						function gtag(){dataLayer.push(arguments);} 
						gtag('js', new Date()); 
						gtag('config', 'G-FW9L0RDL1B'); 
					</script>
				</c:when>
				
				<c:when test="${(journal.journalCode eq 'MHJ')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-NWH6R9ZDHW"></script>
					 <script> window.dataLayer = window.dataLayer || [];
					 function gtag(){dataLayer.push(arguments);} 
					 gtag('js', new Date()); 
					 gtag('config', 'G-NWH6R9ZDHW'); 
					 </script>
				</c:when>
				
				<c:when test="${(journal.journalCode eq 'IJBAP')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-M008L95ZPF"></script>
					<script> window.dataLayer = window.dataLayer || [];
                     function gtag(){dataLayer.push(arguments);}
                     gtag('js', new Date());
                     gtag('config', 'G-M008L95ZPF');
                     </script>
				 </c:when>
				
				<c:when test="${(journal.journalCode eq 'GJTM')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-B63GJW999E"></script>
					<script> window.dataLayer = window.dataLayer || [];
					function gtag(){dataLayer.push(arguments);}
					gtag('js', new Date());
					gtag('config', 'G-B63GJW999E');
					</script>
				 </c:when>
				 
				 <c:when test="${(journal.journalCode eq 'JOTI')}">
				<script async src="https://www.googletagmanager.com/gtag/js?id=G-057Z25WBTS"></script>
				 <script> window.dataLayer = window.dataLayer || [];
				 function gtag(){dataLayer.push(arguments);}
				 gtag('js', new Date()); gtag('config', 'G-057Z25WBTS');
				 </script>
				 </c:when>
				 
				 <c:when test="${(journal.journalCode eq 'PMJ')}">
					<script async src="https://www.googletagmanager.com/gtag/js?id=G-8YQGG26YBN"></script>
					 <script> window.dataLayer = window.dataLayer || [];
					 function gtag(){dataLayer.push(arguments);}
					 gtag('js', new Date()); gtag('config', 'G-8YQGG26YBN');
					 </script>
				 </c:when>
  			<c:otherwise>
  			 </c:otherwise>
  </c:choose>
