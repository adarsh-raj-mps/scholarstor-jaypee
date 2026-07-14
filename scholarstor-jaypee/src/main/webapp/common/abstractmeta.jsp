<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>


<%

String scheme = request.getScheme(); 
StringBuilder url = new StringBuilder();
String serverName= request.getServerName();
if (scheme.contains("s")) {
    url.append(scheme).append("://");
} else {
    url.append(scheme).append("s://");
}
url.append(serverName);
%>
<c:choose>
  <c:when test="${!empty journal}">
  <meta name="citation_journal_title" content="${journal.journalTitle}">
  </c:when>
</c:choose>
<c:choose>
<c:when test="${!empty searchResult}">
<c:forEach items="${searchResult}" var="searchRes" varStatus="result">
<meta name="citation_title" content="${searchRes.documentTitle}">
</c:forEach>
</c:when>
</c:choose>
<c:choose>
<c:when test="${!empty authorList}">
<c:forEach items="${authorList}" var="author" varStatus="authorlist">
<meta name="citation_author" content="${fn:trim(author)}">
</c:forEach>
</c:when>
</c:choose>
<c:choose>
<c:when test="${!empty searchResult}">
<c:forEach items="${searchResult}" var="searchRes" varStatus="result">
<meta name="citation_keywords" content="${searchRes.keywords}">
<meta name="citation_doi" content="${searchRes.doi}">
<meta name="citation_publication_date" content="${pubYear}">
<meta name="citation_volume" content="${artVolume}">
<meta name="citation_issue" content="${artIssue}">
<meta name="citation_firstpage" content="${firstPage}">
<meta name="citation_lastpage" content="${lastPage}">
<meta name="citation_pdf_url" content="<%=url %>/doi/${jCode}/pdf/${searchRes.doi}">


<!-- Added new field for Google Scholar -->
<meta name="citation_publisher" content="${journal.publisherCode}" />
<meta name="citation_public_url" content="<%=url %>/abstractArticleContentBrowse/${jCode}/${journal.journalId}/${artVolume}/${artIssue}/${searchRes.articleId}/abstractArticle/Article" />
<meta name="citation_abstract_html_url" content="<%=url %>/abstractArticleContentBrowse/${jCode}/${journal.journalId}/${artVolume}/${artIssue}/${searchRes.articleId}/abstractArticle/Article" />
<meta name="citation_full_html_url" content="<%=url %>/abstractArticleContentBrowse/${jCode}/${searchRes.articleId}/JPJ/fullText" />                                            
<meta name="citation_issn" content="${journal.issn}" />
<meta name="citation_eissn" content="${journal.eissn}" />


<meta name="DC.Format" content="text/html"/>
<meta name="DC.Language" content="en"/>
<meta name="DC.Title" content="${searchRes.documentTitle}"/>
<meta name="DC.Identifier" content="${searchRes.doi}"/>
<meta name="DC.Date" content="${pubYear}" />
<meta name="DC.Publisher" content="${journal.publisherCode}"/>
<meta name="DC.AccessRights" content="${searchRes.accessType}" />

</c:forEach>
</c:when>
</c:choose>
<c:choose>
<c:when test="${!empty authorList}">
<c:forEach items="${authorList}" var="author" varStatus="authorlist">
<meta name="DC.Contributor" content="${fn:trim(author)}">
</c:forEach>
</c:when>
</c:choose>

<!-- JSON-LD Script -->
<script type="application/ld+json">
{
  "@context": "http://schema.org",
  "@type": "ScholarlyArticle",
  "headline": "${searchResult[0].documentTitle}",
  "author": [
    <c:forEach items="${authorList}" var="author" varStatus="loop">
    {
      "@type": "Person",
      "name": "${fn:trim(author)}"
    }<c:if test="${!loop.last}">,</c:if>
    </c:forEach>
  ],
  "datePublished": "${pubYear}",
  "journal": {
    "@type": "Periodical",
    "name": "${journal.journalTitle}"
  }
}
</script>

