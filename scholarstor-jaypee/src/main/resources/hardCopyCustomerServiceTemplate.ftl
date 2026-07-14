<style>
body{font-family:arial;}
</style> 
<p style="margin:0;padding:0;">Dear <strong>Subscriptions Team</strong>,</p><br>

<p style="margin:0;padding:0;">We have  received an order on <a style="color:#e85f04;"href=${domainLink} target="_blank">${domainLink}</a> </p><br>

<p style="margin:0;padding:0;">For your convenience, we have included a copy of the order below: </p><br>
<table border="0" cellspacing="0" cellpadding="10" width="100%" style="border:1px solid #e4e6eb;">
	<tr style="padding:5px;">
		<td width="15%" bgcolor="#f7f7f7" style="border-right:1px solid #e4e6eb;"><p><strong>Order #</strong></p></td>
		<td width="45%" bgcolor="#f7f7f7" style="border-right:1px solid #e4e6eb;"><p><strong>Journal Name</strong></p></td>
		<td width="20%" bgcolor="#f7f7f7" style="border-right:1px solid #e4e6eb;"><p><strong>Order Date</strong></p></td>
		
		<td width="20%" bgcolor="#f7f7f7" ><p><strong>Order Amount</strong></p></td>
	</tr>
	<tr>
		<td width="15%" style="border-right:1px solid #e4e6eb;"><p>${journalOrder.orderNumber}</p></td>
		<td width="45%" style="border-right:1px solid #e4e6eb;"><p>${journalName}</p></td>
		<td width="20%" style="border-right:1px solid #e4e6eb;"><p>${orderDate}</p></td>
		<td width="20%"><p>0000.00</p></td>
	</tr>
</table><br><br>

<p style="color:#0072c6;margin:0;padding:0;border-bottom:1px solid #e4e6eb">Subscriber Details</p> <br>

<table border="0" cellspacing="10" cellpadding="0" width="100%">
	<tr>
		<td width="23%"><p align="right"><strong>Customer:</strong></p></td>
		<td width="77%"><p>${journalOrder.name}</p></td>
	</tr>
	<tr>
		<td valign="top"><p align="right"><strong>Address:</strong></p></td>
		<td><p>${journalOrder.address1} ${journalOrder.address2}</p></td>
	</tr>
	<tr>
		<td><p align="right"><strong>Customer IP:</strong></p></td>
		<td><p>${clientIp}</p></td>
	</tr>
	<tr>
		<td><p align="right"><strong>Journals Volume/Issue:</strong></p></td>
		<td><p>${journalOrder.volume}/${journalOrder.issue}</p></td>
	</tr>
</table> <br><br>
<p style="color:#0072c6;margin:0;padding:0;border-bottom:1px solid #e4e6eb">Shipping Details</p> <br>

<table border="0" cellspacing="10" cellpadding="0" width="100%">
	<tr>
		<td width="23%"><p align="right"><strong>Contact Person:</strong></p></td>
		<td width="77%"><p>${journalOrder.name} | ${journalOrder.email} | ${journalOrder.phoneNumber}</p></td>
	</tr>
	<tr>
		<td valign="top"><p align="right"><strong>Address:</strong></p></td>
		<td><p>${journalOrder.address1} ${journalOrder.address2}</p></td>
	</tr>
</table>