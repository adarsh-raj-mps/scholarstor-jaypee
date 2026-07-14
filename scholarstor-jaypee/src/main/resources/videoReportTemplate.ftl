<p style="margin:0;padding:0;font-family:arial;">Dear <strong>Subscriptions Team,</strong></p><br/> 

<p style="margin:0;padding:0;font-family:arial;">We have received a new Video-Report on <a style="color:#ff0000" href=${domainLink}>${domainLink}</a></p><br/> 

<p style="margin:0;padding:0;font-size:22px;border-bottom:1px solid #ccc; color:#8b438e;font-family:arial;">Video Report Details</p><br/> 

<table style="border:0;border-collapse:collapse;margin:0;padding:0; font-family:arial;" border="0" >
	<tr>
		<td style="width:30%;text-align:right;font-weight:bold">Video-Name:</td>		
		<td>&nbsp;</td>
		<#if customerType?has_content && (customerType=="ENTPHARMA" || customerType=="ORGANSPHARMA" || customerType=="ORTHOPHARMA" || customerType=="IMEDICINE" || customerType="OBGYNPHARMA")>
	    <#if journalCode?has_content>
		<td style="width:65%;text-align:left"><a href=${domainLink}/lockedJournalVideo/${journalCode}/${videoId}>${videoTitle} (&nbsp;${videoName} )</a></td>
		<#else>
		<td style="width:65%;text-align:left"><a href=${domainLink}/video/${videoIsbn}/${videoId}>${videoTitle} (&nbsp;${videoName} )</a>  </td>
		</#if>
		<#else>
		<td style="width:65%;text-align:left"><a href=${domainLink}/video/${videoIsbn}/${videoId}>${videoTitle} (&nbsp;${videoName} )</a>  </td>
		</#if>
	</tr>
	<tr>
		<td style="width:30%;text-align:right;font-weight:bold">Video-Report:</td><td>&nbsp;</td>
		<td style="width:65%;text-align:left">${videoReport}</td>
	</tr>
</table>
	 