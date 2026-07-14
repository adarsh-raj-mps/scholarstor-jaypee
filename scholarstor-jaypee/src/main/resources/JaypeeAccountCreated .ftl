Hi ${firstName},
<br><br>
<#if (confirmPassword?has_content)>
${message}
<#else>
You have successfully registered for access. Your username information is given below-
</#if>
<br><br>
Username: ${username}
<br><br>
<#if (confirmPassword?has_content)>
Password: ${confirmPassword}
<br><br>
</#if>

You have been associated with ${instName} institute
<br><br>
<#if (confirmPassword?has_content)>
please click this link <a target="_self" href=${activationLink} >Activation </a>to validate your email   
</#if>

<br><br>
Login at: ${applicationURL}
<br><br>
Upon successful validation, your request will be shared with your Admin for approval.
<br><br><br><br>
Regards,
<br>
Team JPD