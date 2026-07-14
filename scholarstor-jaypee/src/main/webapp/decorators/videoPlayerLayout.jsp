<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>

<!-- <link href="https://fonts.googleapis.com/css?family=Roboto:400,500,300,700,900" rel="stylesheet" type="text/css"> -->
<link rel="stylesheet" href="<c:url value='/assets/css/lib/font-stylesheet.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/bootstrap/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/style.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/fontawesome/font-awesome.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/extlib/flexslider/flexslider.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/lib/responsive.css'/>">
<link href="https://vjs.zencdn.net/7.3.0/video-js.css" rel="stylesheet">

<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/jquery/jquery-migrate-3.0.1.min.js'/>"></script>

<c:set var="authorName" value=""/>
<c:set var="keywords" value=""/>
<c:forEach varStatus="counter" items="${authorList}" var="author">
<c:set var="authorName" value="${authorName}${author}," />
</c:forEach>
<c:forEach varStatus="counter" items="${keywordList}" var="keyword">
<c:set var="keywords" value="${keywords}${keyword}," />
</c:forEach>
<c:set var="keywords" value="${fn:substring(keywords,0,fn:length(keywords)-1) }"/>
<c:set var="authorName" value="${fn:substring(authorName,0,fn:length(authorName)-1) }"/>
<meta name="dcterms.title" content="${video.title}" />
<meta name="dcterms.publisher" content="${video.publisherCode}"/>
<meta name="dcterms.creator" content="${authorName}" />
<meta name="dcterms.identifier" content="${identifier}"/>
<meta name="description" content="${video.description}" /> 
<meta name="dcterms.description" content="${video.description}" />
<meta name="abstract" content="${video.description}" />

<!--[if lt IE 9]>
	<script src="<c:url value='/assets/js/lib/modernizr-custom.js'/>"></script>
    <script src="https://oss.maxcdn.com/libs/html5shiv/3.7.0/html5shiv.js"></script>
    <script src="https://oss.maxcdn.com/libs/respond.js/1.4.2/respond.min.js"></script>
    <div id="warning_fOR_ie8">
	<p><strong>Your Browser Is Not Supported!</strong> For best experience, We recommend that you upgrade to the latest version of <a href="https://www.google.co.in/chrome/browser/desktop/">Chrome</a>, <a href='http://getfirefox.com'>FireFox</a> or <a href="http://windows.microsoft.com/en-in/internet-explorer/download-ie">Internet Explorer</a>. Thank You! &nbsp;&nbsp;&nbsp;<span style="float:right"><a href="#" onClick="document.getElementById('warning_fOR_ie8').style.display = 'none';"><b>X</b></a></span></p>
	</div>
	<style>#warning_fOR_ie8{text-align:center; float:left;width:100%; background-color:#fff; margin-top:0px; padding:4px; border-bottom:solid 1px #000066}
	</style>
<![endif]-->

<c:choose>
  <c:when test="${environmentType eq 'LIVE' && environmentTypeStaging eq 'no'}">
		<!-- Matomo -->
		<script type="text/javascript">
		  var _paq = window._paq || [];
		  /* tracker methods like "setCustomDimension" should be called before "trackPageView" */
		  _paq.push(["setDomains", ["*.jaypeedigital.com","*.aijcr.com","*.aijoc.com","*.apibpj.com","*.cdejournal.com","*.codsjod.com","*.ctdt.co.in","*.dsjuog.com","*.dukeorthopaedicjournal.com","*.ejohg.com","*.ijaims.com","*.ijccm.org","*.ijcid.com","*.ijcpd.com","*.ijdermoscopy.com","*.ijeds.com","*.ijgo.in","*.ijhns.com","*.ijiapp.com","*.ijifm.com","*.ijkecd.com","*.ijmb.in","*.ijoge.com","*.ijoicr.com","*.ijold.com","*.ijopl.com","*.ijopmr.com","*.ijoprd.com","*.ijsm.in","*.jaypeejournals.com","*.jcontempdent.com","*.jdrasccras.com","*.jfasap.com","*.jgi-gisi.com","*.jmaacms.com","*.jmedsciences.com","*.jmgumst.com","*.jocgp.com","*.jodend.com","*.johcd.org","*.johsr.com","*.jorapain.com","*.jossworld.com","*.jpecardio.com","*.jpmer.com","*.jrasccras.com","*.jrfhha.com","*.jsaapd.com","*.jsafog.com","*.jsafoms.com","*.mgmjms.com","*.pajtcces.com","*.riajournal.com","*.thejcdp.com","*.wjoanemia.com","*.wjoes.com","*.wjols.com","*.wjoud.com"]]);
		  _paq.push(["enableCrossDomainLinking"]);
		  _paq.push(['trackPageView']);
		  _paq.push(['enableLinkTracking']);
		  (function() {
		    var u="//analytics.mpstechnologies.com/";
		    _paq.push(['setTrackerUrl', u+'matomo.php']);
		    _paq.push(['setSiteId', '4']);
		    var d=document, g=d.createElement('script'), s=d.getElementsByTagName('script')[0];
		    g.type='text/javascript'; g.async=true; g.defer=true; g.src=u+'matomo.js'; s.parentNode.insertBefore(g,s);
		  })();
		</script>
		<!-- End Matomo Code -->  	
  </c:when>
  <c:when test="${environmentType eq 'UAT' && environmentTypeStaging eq 'no'}">
     <!-- Matomo -->
		<script type="text/javascript">
		  var _paq = _paq || [];
		  /* tracker methods like "setCustomDimension" should be called before "trackPageView" */
		  _paq.push(['trackPageView']);
		  _paq.push(['enableLinkTracking']);
		  (function() {
		    var u="//piwik.mpstechnologies.com/";
		    _paq.push(['setTrackerUrl', u+'piwik.php']);
		    _paq.push(['setSiteId', '5']);
		    var d=document, g=d.createElement('script'), s=d.getElementsByTagName('script')[0];
		    g.type='text/javascript'; g.async=true; g.defer=true; g.src=u+'piwik.js'; s.parentNode.insertBefore(g,s);
		  })();
		</script>
		<noscript><p><img src="//piwik.mpstechnologies.com/piwik.php?idsite=5&amp;rec=1" style="border:0;" alt="" /></p></noscript>
		<!-- End Matomo Code -->
  </c:when>
  <c:otherwise>
  	<c:if test="${environmentTypeStaging eq 'no'}">
  		<!-- Matomo -->
		<script type="text/javascript">
		  var _paq = _paq || [];
		  /* tracker methods like "setCustomDimension" should be called before "trackPageView" */
		  _paq.push(['trackPageView']);
		  _paq.push(['enableLinkTracking']);
		  (function() {
		    var u="//piwik.mpstechnologies.com/";
		    _paq.push(['setTrackerUrl', u+'piwik.php']);
		    _paq.push(['setSiteId', '4']);
		    var d=document, g=d.createElement('script'), s=d.getElementsByTagName('script')[0];
		    g.type='text/javascript'; g.async=true; g.defer=true; g.src=u+'piwik.js'; s.parentNode.insertBefore(g,s);
		  })();
		</script>
		<noscript><p><img src="//piwik.mpstechnologies.com/piwik.php?idsite=4&amp;rec=1" style="border:0;" alt="" /></p></noscript>
		<!-- End Matomo Code -->
  	</c:if>
  </c:otherwise>
</c:choose>

<title>
<decorator:title/>
</title>
<decorator:head/>
</head>
<body 
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>
<%
String serverheaderName= request.getServerName();
%>
<c:choose>
<c:when test="${not empty isCipla && 'Y'==isCipla}">
<%@ include file="/common/ciplaNoCategoryPageHeader.jsp"%>
<decorator:body />
<%@ include file="/common/ciplaMedFooter.jsp"%>
</c:when>
<c:otherwise>
<%@ include file="/common/header.jsp"%>
<decorator:body />
<%if(serverheaderName.contains("ciplamed")){ %>
<%@ include file="/common/ciplaMedFooter.jsp"%>
<%}else if(serverHname.contains("jaypeedigital-staging.mpstechnologies")||serverHname.contains("guiderm")){ %>
<%@ include file="/common/guidermFooter.jsp"%>
<%}else{ %>
<%@ include file="/common/footer.jsp"%>
<%} %>
</c:otherwise>
</c:choose>

<!--Scripts below for faster page loading-->

<script src="<c:url value='/assets/js/extlib/bootstrap/popper.min.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/bootstrap/bootstrap.min_4.3.1.js'/>"></script>
<script src="<c:url value='/assets/js/extlib/flexslider/jquery.flexslider.min.js'/>"></script>
<script src="<c:url value='/assets/js/lib/flex-plugin.js'/>"></script>
<script src="<c:url value='/assets/js/lib/custom-function.js'/>"></script>
<script src="<c:url value='/assets/js/lib/application.js'/>"></script>
<script src="https://vjs.zencdn.net/7.3.0/video.min.js"></script>
<script src="<c:url value='/assets/js/lib/player.js'/>"></script>
<script>
	showRating();
</script>
</body>
</html>
