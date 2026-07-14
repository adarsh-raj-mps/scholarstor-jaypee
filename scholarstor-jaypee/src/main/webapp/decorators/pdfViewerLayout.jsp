<!DOCTYPE html>
<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<%@ include file="/common/meta.jsp"%>
<script src="https://code.jquery.com/jquery-3.3.1.js"></script>
<script src="https://code.jquery.com/jquery-migrate-3.0.1.js"></script>

<style>
body, html, .iframeWrapper{height:100%;margin:0;padding:0;overflow:hidden}
</style>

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

<!-- Fav and touch icons -->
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
<body class="loadingInProgress" tabindex="1"
<decorator:getProperty property="body.id" writeEntireProperty="true"/>
<decorator:getProperty property="body.class" writeEntireProperty="true"/>
>
<decorator:body />

<!--Scripts below for faster page loading-->

</body>
</html>
