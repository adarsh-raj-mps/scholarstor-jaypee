<div style="width:100%;float:left;">
<a href="#"><img src="http://www.jaypeedigital.com/images/logoNew.png" alt="Jaypee"></a>
<p style="font-weight:bold;margin:0;padding:0;padding-left:10px;">Institutional Free Trials</p>
</div>
<div style="width:100%;float:left;font-size: 12px; font-family: Arial,Helvetica,sans-serif;padding:10px;">

<table cellspacing="0" cellpadding="5" style="background:#f3f2f7;width:100%;">
<thead>
<tr>
<td colspan="3">
<p style="border-bottom:1px solid #ccc;">Directors, Librarians or coordinators, can use this form to apply for an institutional trial for jaypeedigital, and to request price quotationas. </p>

</td>
</tr>
	<tr>
		<th width="10%">&nbsp;</th><th colspan="2" align="left"><h3 style="margin:0 0 20px 0;padding:0;text-align:left;">Your Contact Details</h3></th>
	</tr>
</thead>
<tbody>
<tr>
<td width="10%">&nbsp;</td>
<td width="30%">Name</td>
<td width="60%"><#if freeTrialDTO.name?has_content>${freeTrialDTO.name}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Job title</td>
<td><#if freeTrialDTO.jobTitle?has_content>${freeTrialDTO.jobTitle}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Institution</td>
<td><#if freeTrialDTO.institution?has_content>${freeTrialDTO.institution}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Street Number</td>
<td><#if freeTrialDTO.streetNumber?has_content>${freeTrialDTO.streetNumber}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Street Name</td>
<td><#if freeTrialDTO.streetName?has_content>${freeTrialDTO.streetName}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Town/City</td>
<td><#if freeTrialDTO.town?has_content>${freeTrialDTO.town}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Country/state/Province</td>
<td><#if freeTrialDTO.state?has_content>${freeTrialDTO.state}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Postal Code</td>
<td><#if freeTrialDTO.postalCode?has_content>${freeTrialDTO.postalCode}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Country</td>
<td><#if freeTrialDTO.country?has_content>${freeTrialDTO.country}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Telephone</td>
<td><#if freeTrialDTO.telephone?has_content>${freeTrialDTO.telephone}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>Fax</td>
<td><#if freeTrialDTO.fax?has_content>${freeTrialDTO.fax}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td>E-mail	</td>
<td><#if freeTrialDTO.emailId?has_content>${freeTrialDTO.emailId}</#if></td>
</tr>

		 <tr>
		 <td width="10%">&nbsp;</td>
<td>Institution Website	</td>
<td><#if freeTrialDTO.institutionWebsite?has_content>${freeTrialDTO.institutionWebsite}</#if></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td colspan="2"><h3 style="margin:20px 0 0px 0;padding:0;">Type of institution/organization</h3></td>
</tr>
<tr>
<td width="10%">&nbsp;</td>
<td colspan="2"><p style="margin-top:10px;margin-bottom:20px;"><#if freeTrialDTO.instituteTotalStudent?has_content>${freeTrialDTO.instituteTotalStudent}</#if></p></td>
</tr>		 
<tr>
<td width="10%">&nbsp;</td>
<td colspan="2"><strong>Your IP Address(es)</strong><br><small>(You only need to fill this section in if you would like a free trial)</small></td>
 
</tr>
<#if freeTrialDTO.ipAddress?has_content>
<#list freeTrialDTO.ipAddress?split(",") as ip>
<tr>
<td width="10%">&nbsp;</td>
<td>IP range</td>
<td>${ip}</td>
</tr>	 
</#list>
</#if>
 <tr>
 <td width="10%">&nbsp;</td>
 <td colspan="2" style="margin-top:20px;margin-bottom:10px;"><strong>Contact details of your network administrator/liaison officer</strong></td>
 </tr>
 <tr>
 <td width="10%">&nbsp;</td>
 <td>Name</td>
 <td> <#if freeTrialDTO.adminName?has_content>${freeTrialDTO.adminName}</#if></td>
 </tr>
  <tr>
  <td width="10%">&nbsp;</td>
 <td>Telephone</td>
 <td><#if freeTrialDTO.adminTelephone?has_content>${freeTrialDTO.adminTelephone}</#if></td>
 </tr>
  <tr>
  <td width="10%">&nbsp;</td>
 <td>E-mail	</td>
 <td><#if freeTrialDTO.adminEmail?has_content>${freeTrialDTO.adminEmail}</#if></td>
 </tr>
  <tr>
  <td width="10%">&nbsp;</td>
 <td>Comments</td>
 <td><#if freeTrialDTO.comments?has_content>${freeTrialDTO.comments}</#if></td>
 </tr>
 <tr>
	<td colspan="3" style="padding-bottom: 20px; padding-top: 20px; padding-left: 20px; padding-right: 20px; background-color: #000"> It is an auto-generated email for your records only, please do not reply to this.<br>This email has been sent to support@jaypeedigital.com<br>To ensure delivery to your inbox (not bulk or junk folders), please add support@jaypeedigital.com to your address book. <br><br>&copy; ${.now?string('yyyy')} - Jaypee Brothers Medical Publishers (P) Ltd.</td> 
 </tr>
 </tbody>
</table>
     
</div>