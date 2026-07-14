Recommend<br/>
<#if jaypeedigitalportal?has_content>
<a href="${jaypeedigitalportal}" rel="link"><img src="https://www.jaypeedigital.com/assets/img/smallLogoJP.png" alt="" style="display:block;" /></a>
</#if>
<br/>
Dear ${pName}<br/>
My Detail<br/>
Company/Organization    <#if pOrg?has_content>${pOrg}</#if><br/>
Department      <#if pDept?has_content>${pDept}</#if><br/>
Country <#if pCountry?has_content>${pCountry}</#if><br/>
<br/>
Librarian Details<br/>
Email ID        ${libEmail}<br/>
Name    		${libName}<br/>
<br/>
My Recommendation Details<br/>
Title   ${bookTitle}<br/>

ISBN/ISSN  
<#if cType?has_content>
	<#if cType ="caseDetail">
	>  ${jaypeedigitalportal}/${cType}/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="SUNPHARMA">
	>  ${sunpharmaportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="ENTPHARMA">
	>  ${entpharmaportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="ORGANSPHARMA">
	>  ${organspharmaportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="ORTHOPHARMA">
	>  ${orthopharmaportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="IMEDICINE">
	>  ${imedicineportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="OBGYNPHARMA">
	>  ${obgynpharmaportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}
	
	<#else>
	>  ${jaypeedigitalportal}/${cType}/${isbn} > ${isbn} -> ${bookTitle}

	</#if>
<#else>
	<#if isCiplaUser?has_content>
		> ${ciplaDetailsPage}/ciplaVideo/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="SUNPHARMA">
	> ${sunpharmaportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	<#elseif customerType?has_content && customerType=="ENTPHARMA">
	<#if caseBook?has_content>
		> ${entpharmaportal}/caseDetail/${isbn}/${rid}/${caseBook} > ${isbn} -> ${bookTitle}
	<#else>
		> ${entpharmaportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	</#if>	
	<#elseif customerType?has_content && customerType=="ORGANSPHARMA">
	<#if caseBook?has_content>
		> ${organspharmaportal}/caseDetail/${isbn}/${rid}/${caseBook} > ${isbn} -> ${bookTitle}
	<#else>
		> ${organspharmaportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	</#if>
   <#elseif customerType?has_content && customerType=="ORTHOPHARMA">
	<#if caseBook?has_content>
		> ${orthopharmaportal}/caseDetail/${isbn}/${rid}/${caseBook} > ${isbn} -> ${bookTitle}
	<#else>
		> ${orthopharmaportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	</#if>	
	<#elseif customerType?has_content && customerType=="IMEDICINE">
	<#if caseBook?has_content>
		> ${imedicineportal}/caseDetail/${isbn}/${rid}/${caseBook} > ${isbn} -> ${bookTitle}
	<#else>
		> ${imedicineportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	</#if>
	<#elseif customerType?has_content && customerType=="OBGYNPHARMA">
	<#if caseBook?has_content>
		> ${obgynpharmaportal}/caseDetail/${isbn}/${rid}/${caseBook} > ${isbn} -> ${bookTitle}
	<#else>
		> ${obgynpharmaportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	</#if>
	<#else>
	> ${jaypeedigitalportal}/video/${isbn}/${rid} > ${isbn} -> ${bookTitle}
	</#if>
</#if> <br/>
Reason to recommend:    ${recReason}<br/><br/>
Your's Sincerely,<br/>
Jaypeedigital Team<br/><br/>
It is an auto-generated email for your records only, please do not reply to this.<br/>
To ensure delivery to your inbox (not bulk or junk folders), please add Support@jaypeedigital.com to your address book.<br/>
<br/>
C ${.now?string('yyyy')} - Jaypee Brothers Medical Publishers (P) Ltd.<br/>