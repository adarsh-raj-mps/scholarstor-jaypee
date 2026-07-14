
<!-- HTTP 1.1 -->
<meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate"/>
<!-- HTTP 1.0 -->
<meta http-equiv="Pragma" content="no-cache"/>
<!-- Prevents caching at the Proxy Server -->
<meta http-equiv="Expires" content="0"/>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8"/>
<meta charset="utf-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1, user-scalable=no">
<meta name="description" content="">
<link rel="schema.dcterms" href="http://purl.org/dc/terms/" />
<meta name="theme-color" content="#ffffff">
<meta name="dcterms.type" content="Text" />
<meta name="dcterms.format" content="text/html" />
<meta name="dcterms.language" content="en" />
<script src="<c:url value='/assets/js/extlib/jquery/jquery-3.3.1.min.js'/>"></script>
<c:choose>
  	<c:when test = "${(journal.journalCode eq 'JDRAS') || (journal.journalCode eq 'JRAS')}">
  	</c:when>
  	<c:otherwise>
		<link rel="icon" type="image/png" href="<c:url value='/assets/img/smallLogoJP.ico'/>"/>
	</c:otherwise>
</c:choose>
<script>
$(document).ready(function() {
    document.cookie = "ALEPH_SESSION_ID = $SESS; path = /; secure";
});
</script>