// JavaScript Document
var $ = jQuery.noConflict();

// function for more and less in search result END 1more pard in document .ready
var htmlLink = "";
var sectionLink="";
var specialityLink="";
var authorLink="";
var journalLink="";
var filterDate="";
var pubYearLink="";
var documentTypeLink="";
var typeLink="";
var searchwithinLink="";
var totalPageValue="";
$(document).ready(function() {
	if($('#numberResult').val() != null){
		totalPageValue += "&numberResult=" + $('#numberResult').val();
	}
	
	//hide specific date byDefault
	$('#show-me').hide();
	$(function() {
		$('.input-group.date').datetimepicker({
			format : 'DD/MM/YYYY'
		});
	});
	
	$(function() {
		$('#datetimepicker1').datetimepicker({
			format : 'DD/MM/YYYY'
		});
	});

	$(function() {
		$('#datetimepicker2').datetimepicker({
			format : 'DD/MM/YYYY'
		});
	});
	jQuery.fn.outerHTML = function(s) {
		  return (s) ? this.before(s).remove() : jQuery("<p>").append(this.eq(0).clone()).html();
		 }
	//function for more less in search page START
	$('.leftWrapper').find('.moreLessSection').each(function() {
		$(this).children('.jplist-group').children('.filterUL').each(function() {
			var count = 1;
			$(this).find('li').each(function() {
				if(count > 5) {
					$(this).hide();
				} 
				count = count +1;
			});
			if(count <= 6) {
				$(this).siblings('.moreLessDiv').find('.showMoreUL').hide();
			}
		});
	});
	
	$('.showLessUL').hide();
	
	//function for more less in search page END
	

	$(".checkbox, .radio, input").click(function() {
			$('#d').hide();
	});
	
	$(".leftDateBox").click(function() {
		$('#wrong_date').hide();
	});
	
	$("#journalCode").mouseover(function() {
		$('#d').hide();
	});
	
	$('.jCodeCheckbox').change(function(){
		var outerCount = 0;
		var innerCount = 0;
		$('.jCodeCheckbox').each(function() {
			 if($(this).prop("checked") == true){
		    	 innerCount = innerCount + 1;
		     }
			 else{
				 innerCount = innerCount - 1;
			 }
			 outerCount = outerCount + 1;
		});
		if(innerCount == outerCount) {
			$('.jCodeCheckboxAll').prop('checked', true);
		}
		else {
			$('.jCodeCheckboxAll').prop('checked', false);
		}
	});
	
	$('.jCodeCheckboxAll').change(function(){
	     if($('.jCodeCheckboxAll').prop("checked") == true){
	    	 $('.jCodeCheckbox').prop('checked', true);
	     }
	     else {
	    	 $('.jCodeCheckbox').prop('checked', false);
	     }
	});
	var closeLink='';
	if($('.searchValue').val() != null){
		closeLink='&times';
	}
	
	
	/*if($('.authors').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorLink pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong></strong>" + $('.authors').val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorLink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong></strong>" + $('.authors').val() + "</p></i></div>");
				closeLink='&times';
			 
		 }
			
		
	}*/
	if($('.isbn').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='isbnLink pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Isbn:&nbsp;</strong>" + $('.isbn').val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='isbnLink pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Isbn:&nbsp;</strong>" + $('.isbn').val() + "</p></i></div>");
					closeLink='&times'; 
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='isbnLink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Isbn:&nbsp;</strong>" + $('.isbn').val() + "</p></i></div>");
				closeLink='&times';
			 }
			 
			 
		 }
		
	}
/*
	if($('.type').val() != null){
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='typeLink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.type').val() + "</p></i></div>");
		closeLink='&times';
	}
	
	if($('.documentType').val() != null){
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='typeLink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.documentType').val() + "</p></i></div>");
		closeLink='&times';
	}
	*/
	if($(typeof(".articletitle")!= 'undefined')){
	if($('.articletitle').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='titleLink pull-right' href='/ciplasubscribedContentBrowse?articletitle='>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>title:&nbsp;</strong>" + $('.articletitle').val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType ) ){
				 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='titleLink pull-right' href='/mySubscribedContentBrowse?articletitle='>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>title:&nbsp;</strong>" + $('.articletitle').val() + "</p></i></div>");
					closeLink='&times'; 
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='titleLink pull-right' href='/subscribedContentBrowse?articletitle='>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>title:&nbsp;</strong>" + $('.articletitle').val() + "</p></i></div>");
				closeLink='&times';
			 }
			 
			 
		 }
	
		
	}
	}
/*	if($(".journalname").val() != null){
		var journalArray=$(".journalname").val().split(",");
		for (var i = 0; i < journalArray.length; i++) {
		var journal=($(".journalname").val()).replace(journalArray[i],"");
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalname pull-right' href='/subscribedContentBrowse?journals=" + journal.replace(/,\s*$/, "") + "'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" +journalArray[i] + "</p></i></div>");
		closeLink='&times';
		}
	}
	*/
/*	if($(".dateOption").val() != null){
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'>" + $(".dateOption").val() + "</i><a onclick='pageLoderFunction();' class='date-Option pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
		closeLink='&times';
	}*/
	if($(".frmPubYear").val() != null &&  (typeof(".toPubYear")!= 'undefined')) {
		if($(".toPubYear").val() != null)
			{
		var fromDate = '';
		var toDate = '';
		if($(".frmPubYear").val() != null){
			var frmPubYear =$(".frmPubYear").val();
			
		}
		if($(".toPubYear").val() != null){
			var toPubYear = $(".toPubYear").val();
		
		}
		
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i><strong>From Year:&nbsp;</strong>" + $(".frmPubYear").val() + "</i> " +
						" <br><i><strong>To Year:&nbsp;</strong>" + $(".toPubYear").val() + "</i><a  onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a></div>");
				closeLink='&times';
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				 $(".tagSection .filterresult").append("<div class='tags truncate'><i><strong>From Year:&nbsp;</strong>" + $(".frmPubYear").val() + "</i> " +
							" <br><i><strong>To Year:&nbsp;</strong>" + $(".toPubYear").val() + "</i><a  onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a></div>");
					closeLink='&times';	 
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i><strong>From Year:&nbsp;</strong>" + $(".frmPubYear").val() + "</i> " +
						" <br><i><strong>To Year:&nbsp;</strong>" + $(".toPubYear").val() + "</i><a  onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
				closeLink='&times';
			 }
			 
			 
		 }
		
	}
	}
	if($(".checkJournalCode").val() != null) {
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalCodeLink pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" + $(".checkJournalCode").val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalCodeLink pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" + $(".checkJournalCode").val() + "</p></i></div>");
					closeLink='&times'; 
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalCodeLink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" + $(".checkJournalCode").val() + "</p></i></div>");
				closeLink='&times';
		 }
			
	}
			
	}
	if($(".volume").val() != null) {
		var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Volume:&nbsp;</strong>" + encodeURIComponent($(".volume").val()) + "</i><a onclick='pageLoderFunction();' class='volume-link pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a></div>");
				closeLink='&times';	
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Volume:&nbsp;</strong>" + encodeURIComponent($(".volume").val()) + "</i><a onclick='pageLoderFunction();' class='volume-link pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a></div>");
					closeLink='&times';		 
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Volume:&nbsp;</strong>" + encodeURIComponent($(".volume").val()) + "</i><a onclick='pageLoderFunction();' class='volume-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
				closeLink='&times';	
		 }
		
	}
		
	}
	if($('.bookType').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='bookTypeLink pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.bookType').val() + "</p></i></div>");
			closeLink='&times';
		}
	 else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='bookTypeLink pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.bookType').val() + "</p></i></div>");
				closeLink='&times'; 
		 }else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='bookTypeLink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.bookType').val() + "</p></i></div>");
			closeLink='&times';
	 }
		
	}
	
	}
	
	if($('.docType').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='docTypelink pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Content Type:&nbsp;</strong>" + $('.docType').val() + "</p></i></div>");
			closeLink='&times';
		}
	 else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='docTypelink pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Content Type:&nbsp;</strong>" + $('.docType').val() + "</p></i></div>");
				closeLink='&times'; 
		 }else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='docTypelink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Content Type:&nbsp;</strong>" + $('.docType').val() + "</p></i></div>");
			closeLink='&times';
	 }
		
	}
		
	}
	if($('.subject').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='subjectlink pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Speciality:&nbsp;</strong>" + $('.subject').val() + "</p></i></div>");
			closeLink='&times';
		}
	 else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='subjectlink pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Speciality:&nbsp;</strong>" + $('.subject').val() + "</p></i></div>");
				closeLink='&times';  
		 }else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='subjectlink pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Speciality:&nbsp;</strong>" + $('.subject').val() + "</p></i></div>");
			closeLink='&times'; 
	 }
		
	}
		
	}
	if($(".doi").val() != null) {
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/ciplasubscribedContentBrowse?'>"+closeLink +"</a></div>");
		}
	 else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType   || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/mySubscribedContentBrowse?'>"+closeLink +"</a></div>");
		 }else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
	 }
	 }
		
	}
	if ($(".documentType").val() != null) {
		documentTypeLink = encodeURIComponent($('.documentType').val());
		documentTypeLink=decodeURIComponent(documentTypeLink);
	}
	
	if ($(".searchwithin").val() != null) {
		searchwithinLink = encodeURIComponent($('.searchwithin').val());
	}
	if ($(".type").val() != null) {
		typeLink = encodeURIComponent($('.type').val());
	}
	if ($(".speciality").val() != null) {
}
	if ($(".pubYear").val() != null) {
		pubYearLink =$('.pubYear').val();
	}
	if ($(".sections").val() != null) {
		sectionLink =$('.sections').val();
		if($('.sections').val() == 'Cpd' || $('.sections').val() == 'cpd'){
			sectionLink = 'CPD';
		}
	}
	if ($(".speciality").val() != null) {
		specialityLink =$('.speciality').val();
	}
	if ($(".authors").val() != null) {
		authorLink =$('.authors').val();
	}
	/*
	
	if($(".toPubYear").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>To Pub Year:&nbsp;</strong>" + encodeURIComponent($(".toPubYear").val()) + "</i><a onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
	if($(".issue").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Issue:&nbsp;</strong>" + encodeURIComponent($(".issue").val()) + "</i><a onclick='pageLoderFunction();' class='issue-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
	if($(".firstPage").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>First Page:&nbsp;</strong>" + encodeURIComponent($(".firstPage").val()) + "</i><a onclick='pageLoderFunction();' class='firstpage-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
	
	
	if($(".doi").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/subscribedContentBrowse?'>"+closeLink +"</a></div>");
	}
	
	
	//radio button selection
	var $radioGrp1 = $('input[name="searchDTO.dateOptions"]').click(function(){
	    if(this.checked){
	    	$radioGrp2.prop('checked', false)
	        $('#show-me').hide();
	        $('.date').children('input').val('');
	    }
	})
	
	var $radioGrp2 = $('input[name="dateOptions"]').click(function(){
	    if(this.checked){
	    	$radioGrp1.prop('checked', false)
	    	 $('#show-me').hide();
	    	 $('.date').children('input').val('');
	    }
	})
	$(".specificDate").click(function(){
		 $('#show-me').show();
	});

	if ($(".sections").val() != null) {
		sectionLink =$('.sections').val();
		if($('.sections').val() == 'Cpd' || $('.sections').val() == 'cpd'){
			sectionLink = 'CPD';
		}
	}
	if ($(".speciality").val() != null) {
		specialityLink =$('.speciality').val();
	}
	if ($(".filterAuthor").val() != null) {
		authorLink =$('.filterAuthor').val();
	}
	if ($(".journalSearch").val() != null) {
		journalLink = encodeURIComponent($('.journalSearch').val());
	}
	
	

	
	if ($(".documentType").val() != null) {
		documentTypeLink = encodeURIComponent($('.documentType').val());
	}
	if ($(".type").val() != null) {
		typeLink = encodeURIComponent($('.type').val());
	}
	
	// create specific filter div.
/*	if(journalLink){
		//var uri=encodeURIComponent(searchJournal[i]);
		// $(".tagSection .filterresult").append("<div class='tags'> <a onclick='pageLoderFunction();' class='journallink pull-right' href='/subscribedContentBrowse?'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + journalLink + "</span></p></div>");
		var journalArray=$(".journalSearch").val().split(",");
		for (var i = 0; i < journalArray.length; i++) {
			var journal=($(".journalSearch").val()).replace(journalArray[i],"");
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journallink pull-right' href='/subscribedContentBrowse?journals=" + encodeURIComponent(journal.replace(/,\s*$/, "")) + "'>"+closeLink +"</a><p class='truncate'>" +journalArray[i] + "</p></div>");
		closeLink='&times';

		}
	}*/
	if(sectionLink){
	var sectionArray=sectionLink.split(",");
	var arrayLength = sectionArray.length;
	var firstArray='';
	var tempArray='';
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	for (var i = 0; i < arrayLength; i++) {
		var secondArray='';
	    firstArray=sectionArray[i];
		for(var j = 0; j < arrayLength; j++){
		if(i==j){
		continue;
		}
		  secondArray+=sectionArray[j]+",";
	   }
       if(secondArray){
	   tempArray="sections="+secondArray.replace(/,\s*$/, "");	
	    }
       if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
    	   $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='sectionlink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
       	   
		}
	 else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType) ){
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='sectionlink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>"); 
		 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='sectionlink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");	 
		 }	   
	 }
       
	  }
		//var uri=encodeURIComponent(searchJournal[i]);
		}

	if(specialityLink){
	var specialityArray=specialityLink.split(",");
	var arrayLength =specialityArray.length;
	var firstArray='';
	var tempArray='';
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	for (var i = 0; i < arrayLength; i++) {
		var secondArray='';
	    firstArray=specialityArray[i];
		for(var j = 0; j < arrayLength; j++){
		if(i==j){
		continue;
		}
         secondArray+=specialityArray[j]+",";
		
		}
       if(secondArray){
    	   tempArray="speciality="+secondArray.replace(/,\s*$/, "");	
		}
       if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='specialitylink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='specialitydivclass'>" + firstArray + "</span></p></div>");
    	 	  
		}
	 else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
			 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='specialitylink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='specialitydivclass'>" + firstArray + "</span></p></div>");
		 	 	 
		 }else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='specialitylink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='specialitydivclass'>" + firstArray + "</span></p></div>");
	 	   
	 }
       
	    }
       
	    }
		//var uri=encodeURIComponent(searchJournal[i]);
		
		}  
	
	if(typeLink){
		var typeArray=typeLink.split(",");
		var arrayLength = typeArray.length;
		var firstArray='';
		var tempArray='';
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		for (var i = 0; i < arrayLength; i++) {
			var secondArray='';
		    firstArray=typeArray[i];
			for(var j = 0; j < arrayLength; j++){
			if(i==j){
			continue;
			}
	         secondArray+=typeArray[j]+",";
			
			}
	       if(secondArray){
	    	   tempArray="type="+secondArray.replace(/,\s*$/, "");	
			}
	       if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='typeLink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='typedivclass'>" + firstArray + "</span></p></div>");
	 	 	  
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType) ){
				 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='typeLink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='typedivclass'>" + firstArray + "</span></p></div>");
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='typeLink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='typedivclass'>" + firstArray + "</span></p></div>");
			 }
			
		 	   
		 }
	       
		    }
			//var uri=encodeURIComponent(searchJournal[i]);
			
			}
	 
	if(pubYearLink){
		var pubYearArray=pubYearLink.split(",");
		var arrayLength = pubYearArray.length;
		var firstArray='';
		var tempArray='';
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		for (var i = 0; i < arrayLength; i++) {
			var secondArray='';
		    firstArray=pubYearArray[i];
			for(var j = 0; j < arrayLength; j++){
			if(i==j){
			continue;
			}
	         secondArray+= pubYearArray[j]+",";
			
			}
	       if(secondArray){
	    	   tempArray="pubYear="+secondArray.replace(/,\s*$/, "");	
			}
	       if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='pubYearlink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='pubYeardivclass'>" + firstArray + "</span></p></div>");
			}
		 else{
			
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='pubYearlink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='pubYeardivclass'>" + firstArray + "</span></p></div>");
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='pubYearlink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='pubYeardivclass'>" + firstArray + "</span></p></div>");
		 }
	       
	   	    }
	       
	   	    }
			//var uri=encodeURIComponent(searchJournal[i]);
			
			}
	if(searchwithinLink){
		var searchwithinArray=searchwithinLink.split(",");
		var arrayLength = searchwithinArray.length;
		var firstArray='';
		var tempArray='';
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		for (var i = 0; i < arrayLength; i++) {
			var secondArray='';
		    firstArray=searchwithinArray[i];
			for(var j = 0; j < arrayLength; j++){
			if(i==j){
			continue;
			}
	         secondArray+= searchwithinArray[j]+",";
			
			}
	       if(secondArray){
	    	   tempArray="searchWithinResult="+secondArray.replace(/,\s*$/, "");	
			}
	       if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
	    	    $(".tagSection .searchresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='searchwithinLink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='searchwithindivclass'>" + decodeURI(firstArray) + "</span></p></div>");
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				   $(".tagSection .searchresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='searchwithinLink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='searchwithindivclass'>" + decodeURI(firstArray) + "</span></p></div>");
			 }else{
			    $(".tagSection .searchresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='searchwithinLink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='searchwithindivclass'>" + decodeURI(firstArray) + "</span></p></div>");
		 }
	   
	   	    }
	   
	   	    }
			//var uri=encodeURIComponent(searchJournal[i]);
			
			}
	
	
	if(documentTypeLink){
		var documentTypeArray=documentTypeLink.split(",");
		var arrayLength = documentTypeArray.length;
		var firstArray='';
		var tempArray='';
		 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
		for (var i = 0; i < arrayLength; i++) {
			var secondArray='';
		    firstArray=documentTypeArray[i];
			for(var j = 0; j < arrayLength; j++){
			if(i==j){
			continue;
			}
	         secondArray+=documentTypeArray[j]+",";
			
			}
	       if(secondArray){
	    	   tempArray="documentType="+secondArray.replace(/,\s*$/, "");	
			}
	       if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='documentTypelink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='documentTypedivclass'>" + firstArray + "</span></p></div>");
	 	 	  
			}
		 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
				 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='documentTypelink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='documentTypedivclass'>" + firstArray + "</span></p></div>");
			 }else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='documentTypelink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='documentTypedivclass'>" + firstArray + "</span></p></div>");
			 }
			
		 	  
		 }
	      
		    }
			//var uri=encodeURIComponent(searchJournal[i]);
			
			}
	if(authorLink){
		
	var sectionArray=authorLink.split(",");
	var arrayLength = sectionArray.length;
	var firstArray='';
	var tempArray='';
	 var isCiplaUser=$("#isCiplaUser").val();
		 var customerType=$("#customerType").val();
	for (var i = 0; i < arrayLength; i++) {
		var secondArray='';
	    firstArray=sectionArray[i];
		for(var j = 0; j < arrayLength; j++){
		if(i==j){
		continue;
		}
		secondArray+=sectionArray[j]+",";
		
		}
       if(secondArray){
	    	   tempArray="authors="+secondArray.replace(/,\s*$/, "");	
		}
       if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorlink searchCross' href='/ciplasubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
	  		 //closeLink='&times'; 
		}
	 else{
			 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType) ){
				 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorlink searchCross' href='/mySubscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
			 }else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorlink searchCross' href='/subscribedContentBrowse?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
			 }
			 
			 //closeLink='&times'; 
	 }
		  
	}
		
		}  

	var searchValue='';
	if ($('.searchValue').val() != null) {
		htmlLink += "&searchValue=" + encodeURIComponent($('.searchValue').val());
		searchValue="&searchValue=" + encodeURIComponent($('.searchValue').val());
	}
	/*var author='';
	if ($('.authors').val() != null) {
		htmlLink += "&authors=" + encodeURIComponent($('.authors').val());
		//author="&authors=" + encodeURIComponent($('.authors').val());
	}
	*/
	var artTitle='';
	if ($('.articletitle').val() != null) {
		htmlLink += "&articletitle=" + encodeURIComponent($('.articletitle').val());
		artTitle="&articletitle=" + encodeURIComponent($('.articletitle').val());
	}
	
	var isbn='';
	if ($('.isbn').val() != null) {
		htmlLink += "&isbn=" + encodeURIComponent($('.isbn').val());
		isbn="&isbn=" + encodeURIComponent($('.isbn').val());
	}
	
	var journalName='';
	if ($(".journalname").val() != null) {
		htmlLink += "&journals=" + encodeURIComponent($(".journalname").val());
		journalName="&journals=" + encodeURIComponent($(".journalname").val());
	}
	var dateOption='';
	if ($(".dateOption").val() != null) {
		htmlLink += "&dateOption=" + $(".dateOption").val();
		dateOption="&dateOption=" + $(".dateOption").val();
	}
	var frmDate='';
	if ($(".frmdate").val() != null) {
		htmlLink += "&frmDate=" + ($(".frmdate").val());
		frmDate="&frmDate=" + ($(".frmdate").val());
	}
	var subject='';
	if ($(".subject").val() != null) {
		htmlLink += "&subject=" + ($(".subject").val());
		subject="&subject=" + ($(".subject").val());
	}
	
	
	var toDate='';
	if ($(".todate").val() != null) {
		htmlLink += "&toDate=" + ($(".todate").val());
		toDate="&toDate=" + ($(".todate").val());
	}
	var jCode='';
	if ($(".checkJournalCode").val() != null) {
		htmlLink += "&journalCode=" + encodeURIComponent($(".checkJournalCode").val());
		jCode="&journalCode=" + encodeURIComponent($(".checkJournalCode").val());
	}
    var volume='';
	if ($(".volume").val() != null) {
		htmlLink += "&volume=" + $(".volume").val();
		volume="&volume=" + $(".volume").val();
	}
	 var toPubYear='';
		if ($(".toPubYear").val() != null) {
			htmlLink += "&toPubYear=" + $(".toPubYear").val();
			toPubYear="&toPubYear=" + $(".toPubYear").val();
		}
	
	 var frmPubYear='';
		if ($(".frmPubYear").val() != null) {
			htmlLink += "&frmPubYear=" + $(".frmPubYear").val();
			frmPubYear="&frmPubYear=" + $(".frmPubYear").val();
		}
	
	
	var issue='';
	if ($(".issue").val() != null) {
		htmlLink += "&issue=" + $(".issue").val();
		issue="&issue=" + $(".issue").val();
	}
	var firstpage='';
	if ($(".firstPage").val() != null) {
		htmlLink += "&firstPage=" + $(".firstPage").val();
		firstpage= "&firstPage=" + $(".firstPage").val();
	}
	var doi='';
	if ($(".doi").val() != null) {
		htmlLink += "&doi=" + $('.doi').val();
		doi="&doi=" + $('.doi').val()
	}
	var jCode='';
	if ($(".jCode").val() != null) {
		htmlLink += "&jCode=" + $('.jCode').val();
		jCode="&jCode=" + $('.jCode').val();
	}
	var bCode='';
	if ($(".bCode").val() != null) {
		htmlLink += "&bCode=" + $('.bCode').val();
		bCode="&bCode=" + $('.bCode').val();
	}  
	
	
	var alljournal='';
	if ($(".journalFlag").val() != null) {
		htmlLink += "&journalFlag=" + $('.journalFlag').val();
		alljournal="&journalFlag=" + $('.journalFlag').val();
	}
	
	
	
	var pageNo='';
	if ($(".pageno").val() != null && $(".pageno").val() !="10") {
	htmlLink += "&numberResult=" + $('.pageno').val();
	pageNo= "&numberResult=" + $('.pageno').val();
	}
	var Sort='';
	if ($(".sortType").val() != null && $(".sortType").val() !="relevance") {
	htmlLink += "&sortType=" + $('.sortType').val();
	Sort="&sortType=" + $('.sortType').val();
	}
	var docType="";
	if ($(".docType").val() != null) {
		htmlLink += "&docType=" + encodeURIComponent($('.docType').val());
		docType= "&docType=" + encodeURIComponent($('.docType').val());
		}
	
	var bookType="";
	if ($(".bookType").val() != null) {
		htmlLink += "&bookType=" + encodeURIComponent($('.bookType').val());
		bookType= "&bookType=" + encodeURIComponent($('.bookType').val());
		}
	
	var keyword='';
	if ($(".keyword").val() != null) {
	htmlLink += "&keyword=" + encodeURIComponent($('.keyword').val());
	keyword= "&keyword=" + encodeURIComponent($('.keyword').val());
	}
	if (journalLink) {
	journalLink = "&journals=" + journalLink;
	}
	if (sectionLink) {
	sectionLink = "&sections=" +encodeURIComponent(sectionLink);
	}
	if (pubYearLink) {
		pubYearLink = "&pubYear=" +encodeURIComponent(pubYearLink);
		}
	if (searchwithinLink) {
		searchwithinLink = "&searchWithinResult=" +encodeURIComponent(searchwithinLink);
		}
	if (typeLink) {
		typeLink = "&type=" +typeLink;
		}
	
	if (documentTypeLink) {
		documentTypeLink = "&documentType=" +documentTypeLink;
		}
	if (specialityLink) {
    	specialityLink = "&speciality=" + encodeURIComponent(specialityLink);
	}
	if (authorLink) {

	   authorLink = "&authors=" + authorLink;
	}
	if ($(".filterDateOption").val() != null) {
		filterDate = "&filterDateOption=" + $(".filterDateOption").val();
	}
	if ($(".filterFrmDate").val() != null) {
		filterDate += "&filterFromDate=" + ($(".filterFrmDate").val());
	}
	if ($(".filterToDate").val() != null) {
		filterDate += "&filterToDate=" + ($(".filterToDate").val());
	}
	$('.link').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	$('.sectionlink').attr('href', function(index, value) {
		return value +  htmlLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	var pubYear="";
	$('.specialitylink').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	
	$('.pubYearlink').attr('href', function(index, value) {
		return  value +  htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+typeLink+searchwithinLink;
	});
	$('.documentTypelink').attr('href', function(index, value) {
		return value +  htmlLink+specialityLink+sectionLink+authorLink+filterDate+typeLink+pubYearLink+searchwithinLink;
	});
	
	$('.typeLink').attr('href', function(index, value) {
		 return value +  htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+pubYearLink+searchwithinLink;
	});
	
	$('.authorlink').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+specialityLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	/*$('.journallink').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+specialityLink+filterDate+authorLink+pubYearLink+documentTypeLink+typeLink;
	});*/
	$('.datelink').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+specialityLink+authorLink+journalLink+pubYearLink+documentTypeLink+typeLink+artTitle+searchwithinLink;
	});
	/*$('.authorLink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+bCode+doi+docType+bookType
		+firstpage+issue+toDate+frmDate+dateOption+journalName+artTitle+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
	});*/
	
	$('.titleLink').attr('href', function(index, value) {
		return value + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+bCode+doi+docType+bookType
		+firstpage+issue+toDate+frmDate+dateOption+journalName+author+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
	});
	$('.docTypelink').attr('href', function(index, value) {
				
		return value + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+bCode+doi
		+firstpage+issue+bCode+toDate+frmDate+dateOption+journalName+author+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+artTitle+searchwithinLink;
	});
	
	$('.journalname').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+bCode+doi+docType+bookType
		+firstpage+issue+toDate+frmDate+dateOption+artTitle+author+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
			});
	$('.date-Option').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+volume+toPubYear+subject+isbn+alljournal+typeLink+searchwithinLink;
	});
	$('.to-date').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+journalName+author+searchValue+artTitle+dateOption+volume+toPubYear+subject+isbn+alljournal+typeLink+artTitle+searchwithinLink;
	});
	$('.journalCodeLink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+doi+docType+bookType
		+firstpage+issue+jCode+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+artTitle+searchwithinLink;
	});
	$('.volume-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
	});
	$('.toPubYear-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+pubYearLink+documentTypeLink+typeLink+volume+subject+isbn+alljournal+searchwithinLink;
	});
	$('.frmPubYear-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+journalName+author+searchValue+artTitle+dateOption+documentTypeLink+typeLink+volume+subject+isbn+alljournal+searchwithinLink;
	});
	$('.issue-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+firstpage+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
	});
	$('.firstpage-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+pageNo+jCode+doi+docType+bookType
		+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
	});
	$('.doi-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+docType+bookType+
		pageNo+jCode+bCode+firstpage+issue+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
		
	});
	$('.subjectlink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+docType+bookType+doi+searchwithinLink+
		pageNo+jCode+bCode+firstpage+issue+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+isbn+alljournal+searchwithinLink;
		
	});
	
	$('.searchwithinLink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Sort+docType+bookType+doi+
		pageNo+jCode+bCode+firstpage+issue+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+isbn+alljournal+subject;
		
	});
  $("#basic-addon1").on("click", function() {
	  var isCiplaUser=$("#isCiplaUser").val();
	  var customerType=$("#customerType").val();
	  var value = $("#searchwithin").val().toLowerCase();		    
	$("#pageLoder").show();
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplasubscribedContentBrowse?searchWithinResult=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
	}
 else{
	 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType)){
		 window.location = '/mySubscribedContentBrowse?searchWithinResult=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;	 
	 }else{
	 window.location = '/subscribedContentBrowse?searchWithinResult=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
 }
		
 }
		
	
  });
});

function functionName() {
	$("#pageLoder").show();
	var radios = document.getElementsByName('dateOption'), value = '';
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	for (var i = radios.length; i--;) {
		if (radios[i].checked) {
			value = radios[i].value;
			break;
		}
	}
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location.href = '/ciplasubscribedContentBrowse?filterDateOption=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
	}
 else{
	 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType) ){
		 window.location.href = '/mySubscribedContentBrowse?filterDateOption=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink; 
	 }else{
		 window.location.href = '/subscribedContentBrowse?filterDateOption=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;	 
	 
 }
	
}
}
function handleSorting(elm) {
	$("#pageLoder").show();
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	 var user= $(".text-dark").text();
	 console.log(user);
	 var institute=$(".test").text();
	 console.log(institute);
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplasubscribedContentBrowse?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink+totalPageValue;
	}
 else{
	 if(user!=null  && institute!=null && institute!==""){
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType) ){
			 window.location = '/mySubscribedContentBrowse?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink+totalPageValue; 
		 }else{
			 window.location = '/mySubscribedContentBrowse?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink+totalPageValue;	 
		 }
	 }else{
		 if(customerType != null && ("SUNPHARMA"==customerType || "ENTPHARMA"==customerType  || "ORGANSPHARMA"==customerType || "ORTHOPHARMA"==customerType || "IMEDICINE"==customerType || "OBGYNPHARMA"==customerType) ){
			 window.location = '/mySubscribedContentBrowse?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink+totalPageValue; 
		 }else{
			 window.location = '/subscribedContentBrowse?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink+totalPageValue;	 
		 }
	 }
	
 }
	
}

function exportExcelSubscribeContent() {
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/exportSubscriptionResults?'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	}
 else{
	 if(customerType != null && (customerType=="SUNPHARMA" || customerType=="ENTPHARMA"  || customerType=="ORGANSPHARMA" || customerType=="ORTHOPHARMA" || customerType=="IMEDICINE" || customerType=="OBGYNPHARMA")){
		 window.location = '/exportSubscriptionResults?'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	 }else{
		 window.location = '/exportSubscriptionResults?'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;	 
	 }
 }
	
	
}



$( ".saveSearchBtn" ).click(function() {
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	var url =window.location.search.substring(1); 
	var searchValue=$(".searchValue").val();
	if(searchValue!=null && searchValue != 'undefined')
	{
		if(sectionLink !="" || specialityLink !="" || authorLink !="" || journalLink !=""|| filterDate !=""|| pubYearLink !=""|| documentTypeLink !="" || typeLink !="" || searchwithinLink!=""  )
		{
			searchValue="";
		}	
	else{
		url="";
	}
	}
	else {
		searchValue="";
	}
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location='/ciplaSaveSearchResult?facet='+encodeURIComponent(url)+'&searchValue='+searchValue;
	}
 else{
	 window.location='/saveSearchResult?facet='+encodeURIComponent(url)+'&searchValue='+searchValue;
 }
		
	/*$.ajax({
		type: "POST",
		url: "/saveSearchResult.action?facet="+encodeURIComponent(url)+'&searchValue='+searchValue,
		cache: false,
		success: function(data){
			if(data.ajaxResponse == "successfull"){
				$("#sucSupportResponse").html("Search saved successfully");
				$(".alert-success-support").css("display","block").css('opacity','1');
				window.setTimeout(function() {
					$(".alert-success-support").fadeTo(500, 0).slideUp(500, function(){
						$(".alert-success-support").css("display","none")
					});
				}, 3000);
			} else {
				$("#errSupportResponse").html("Error!!!");
				$(".alert-danger-support").css("display","block").css('opacity','1');
				window.setTimeout(function() {
					$(".alert-danger-support").fadeTo(500, 0).slideUp(500, function(){
						$(".alert-danger-support").css("display","none")
					});
				}, 3000);
			}
		}
	});*/
});



function handleNumberResult(elm) {
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	 var ciplaSubscribedContent=$("#ciplaSubscribedContent").val();
	 var user= $(".text-dark").text();
	 console.log(user);
	 var institute=$(".test").text();
	 console.log(institute);
	 
	$("#pageLoder").show();
	
	if(ciplaSubscribedContent!=null && "Y"==ciplaSubscribedContent )
		{
		window.location = '/ciplasubscribedContentBrowse?numberResult=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;	
		}
	else{
	
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
				window.location = '/ciplasubscribedContentBrowse?numberResult=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	}
 else{
	 if(user!=null  && institute!=null && institute!==""){
		 if(customerType != null && (customerType=="SUNPHARMA" || customerType=="ENTPHARMA" || customerType=="ORGANSPHARMA" || customerType=="ORTHOPHARMA" || customerType=="IMEDICINE" || customerType=="OBGYNPHARMA")){
				window.location = '/mySubscribedContentBrowse?numberResult=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink; 
		}else{
	       window.location = '/mySubscribedContentBrowse?numberResult=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink; 
	      }
	 }else{		
		   if(customerType != null && (customerType=="SUNPHARMA" || customerType=="ENTPHARMA" || customerType=="ORGANSPHARMA" || customerType=="ORTHOPHARMA" || customerType=="IMEDICINE" || customerType=="OBGYNPHARMA")){
					window.location = '/mySubscribedContentBrowse?numberResult=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink; 
		   }else{
	         window.location = '/subscribedContentBrowse?numberResult=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink; 
             }
	 }
			  
		 }
	}
}
$( ".searchButton" ).click(function() {
	 var isCiplaUser=$("#isCiplaUser").val();
	 var customerType=$("#customerType").val();
	 var start_date = $('#datetimepicker1').val();
	 var end_date =  $('#datetimepicker2').val();
	 
	if( start_date== '' || end_date== ''){
		if(start_date == '') {
			$("#datetimepicker1").parent().attr('style','border: 1px solid red;');
		}
		if(end_date == '') {
			$("#datetimepicker2").parent().attr('style','border: 1px solid red;');
		}
		return false;
	}
	else if(start_date != '' || end_date != ''){
		//Verify Date Range
		 start_date = start_date.split('/');
		 end_date = end_date.split('/');
		 var new_start_date = new Date(start_date[2],start_date[1]-1,start_date[0]);
		 var new_end_date = new Date(end_date[2],end_date[1]-1,end_date[0]);
		 if(new_end_date < new_start_date) {
		    $('#wrong_date').show();
		    return false;
		 }
		 else{
			$("#pageLoder").show();
			if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
				window.location = '/ciplasubscribedContentBrowse?filterFromDate=' +$('#datetimepicker1').val() +'&filterToDate='+ $('#datetimepicker2').val()+'&filterDateOption='+'SD'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
			    return false;
			}
		 else{
			 window.location = '/subscribedContentBrowse?filterFromDate=' +$('#datetimepicker1').val() +'&filterToDate='+ $('#datetimepicker2').val()+'&filterDateOption='+'SD'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
			    return false;
		 }
			
		 }
	}
}); 


$(".specific_date").click(function(){
   $('#show-me').show();
});


$('.input-group.date').click(function() {
	$('.input-group.date').removeAttr('style');
	$('#wrong_date').hide()
});

//function for more and less in search result START
function toggleExpand(id){
	var count = 1;
	$('#'+id).find('li').each(function() {
		if(count > 5) {
			if($(this).is(":visible")) {
				$(this).hide();
			} else {
				$(this).show();
			}
		} 
		count = count +1;
	});
	if(jQuery('#showMore'+id).is(':visible')){
		jQuery('#showMore'+id).hide();
		jQuery('#showLess'+id).show();
	} else{
		jQuery('#showMore'+id).show();
		jQuery('#showLess'+id).hide();
	}
}

$(".link").click(function(){
    $("#pageLoder").show();
});
function pageLoderFunction() {
	 $("#pageLoder").show();
}


