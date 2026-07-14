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

$(document).ready(function() {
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
	
	
	if($('.authors').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorLink pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>authors:&nbsp;</strong>" + $('.authors').val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorLink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>authors:&nbsp;</strong>" + $('.authors').val() + "</p></i></div>");
		closeLink='&times';
			 
		 }
			
		
	}
	if($('.isbn').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='isbnLink pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Isbn:&nbsp;</strong>" + $('.isbn').val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='isbnLink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Isbn:&nbsp;</strong>" + $('.isbn').val() + "</p></i></div>");
		closeLink='&times';
			 
		 }
		
	}
/*
	if($('.type').val() != null){
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='typeLink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.type').val() + "</p></i></div>");
		closeLink='&times';
	}
	
	if($('.documentType').val() != null){
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='typeLink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.documentType').val() + "</p></i></div>");
		closeLink='&times';
	}
	*/
	if($(typeof(".articletitle")!= 'undefined')){
	if($('.articletitle').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='titleLink pull-right' href='/ciplaSearchFilterSearch?articletitle='>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>title:&nbsp;</strong>" + $('.articletitle').val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='titleLink pull-right' href='/filterSearch?articletitle='>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>title:&nbsp;</strong>" + $('.articletitle').val() + "</p></i></div>");
				closeLink='&times';
			 
		 }
		
	
	}
	}
/*	if($(".journalname").val() != null){
		var journalArray=$(".journalname").val().split(",");
		for (var i = 0; i < journalArray.length; i++) {
		var journal=($(".journalname").val()).replace(journalArray[i],"");
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalname pull-right' href='/filterSearch?journals=" + journal.replace(/,\s*$/, "") + "'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" +journalArray[i] + "</p></i></div>");
		closeLink='&times';
		}
	}
	*/
/*	if($(".dateOption").val() != null){
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'>" + $(".dateOption").val() + "</i><a onclick='pageLoderFunction();' class='date-Option pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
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
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i><strong>From Year:&nbsp;</strong>" + $(".frmPubYear").val() + "</i> " +
						" <br><i><strong>To Year:&nbsp;</strong>" + $(".toPubYear").val() + "</i><a  onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a></div>");
				closeLink='&times';
			}
		 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><i><strong>From Year:&nbsp;</strong>" + $(".frmPubYear").val() + "</i> " +
				" <br><i><strong>To Year:&nbsp;</strong>" + $(".toPubYear").val() + "</i><a  onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
		closeLink='&times';
			 
		 }
		
	}
	}
	if($(".checkJournalCode").val() != null) {
		 var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalCodeLink pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" + $(".checkJournalCode").val() + "</p></i></div>");
				closeLink='&times';
			}
		 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journalCodeLink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><strong><p class='truncate'></strong>" + $(".checkJournalCode").val() + "</p></i></div>");
		closeLink='&times';	
	}
			
	}
	if($(".volume").val() != null) {
		var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Volume:&nbsp;</strong>" + encodeURIComponent($(".volume").val()) + "</i><a onclick='pageLoderFunction();' class='volume-link pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a></div>");
				closeLink='&times';	
			}
		 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Volume:&nbsp;</strong>" + encodeURIComponent($(".volume").val()) + "</i><a onclick='pageLoderFunction();' class='volume-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
		
	}
	
	if($(".keyword").val() != null) {
		var isCiplaUser=$("#isCiplaUser").val();
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Keyword:&nbsp;</strong>" + $(".keyword").val() + "</i><a onclick='pageLoderFunction();' class='keyword-link pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a></div>");
				closeLink='&times';	
			}
		 else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Keyword:&nbsp;</strong>" + $(".keyword").val() + "</i><a onclick='pageLoderFunction();' class='keyword-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
				closeLink='&times';	
		 }
		
	}
	
	
	
	
	
	if($('.bookType').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='bookTypeLink pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.bookType').val() + "</p></i></div>");
			closeLink='&times';
		}
	 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='bookTypeLink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>type:&nbsp;</strong>" + $('.bookType').val() + "</p></i></div>");
		closeLink='&times';
	}
	
	}
	
	if($('.docType').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='docTypelink pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Content Type:&nbsp;</strong>" + $('.docType').val() + "</p></i></div>");
			closeLink='&times';
		}
	 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='docTypelink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Content Type:&nbsp;</strong>" + $('.docType').val() + "</p></i></div>");
		closeLink='&times';
	}
		
	}
	if($('.subject').val() != null){
		 var isCiplaUser=$("#isCiplaUser").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='subjectlink pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Speciality:&nbsp;</strong>" + $('.subject').val() + "</p></i></div>");
			closeLink='&times';
		}
	 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='subjectlink pull-right' href='/filterSearch?'>"+closeLink +"</a><i class='journaldivclass'><p class='truncate'><strong>Speciality:&nbsp;</strong>" + $('.subject').val() + "</p></i></div>");
		closeLink='&times';
	}
		
	}
	if($(".doi").val() != null) {
		 var isCiplaUser=$("#isCiplaUser").val();
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/ciplaSearchFilterSearch?'>"+closeLink +"</a></div>");
		}
	 else{
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
	}
		
	}
	if ($(".documentType").val() != null) {
		documentTypeLink = encodeURIComponent($('.documentType').val());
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
	if ($(".filterAuthor").val() != null) {
		authorLink =$('.filterAuthor').val();
	}
	/*
	
	if($(".toPubYear").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>To Pub Year:&nbsp;</strong>" + encodeURIComponent($(".toPubYear").val()) + "</i><a onclick='pageLoderFunction();' class='toPubYear-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
	if($(".issue").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>Issue:&nbsp;</strong>" + encodeURIComponent($(".issue").val()) + "</i><a onclick='pageLoderFunction();' class='issue-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
	if($(".firstPage").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>First Page:&nbsp;</strong>" + encodeURIComponent($(".firstPage").val()) + "</i><a onclick='pageLoderFunction();' class='firstpage-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
		closeLink='&times';	
	}
	
	
	if($(".doi").val() != null) {
		$(".tagSection .filterresult").append("<div class='tags truncate'><i class='journaldivclass'><strong>DOI:&nbsp;</strong>" + $('.doi').val() + "</i><a onclick='pageLoderFunction();' class='doi-link pull-right' href='/filterSearch?'>"+closeLink +"</a></div>");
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
		// $(".tagSection .filterresult").append("<div class='tags'> <a onclick='pageLoderFunction();' class='journallink pull-right' href='/filterSearch?'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + journalLink + "</span></p></div>");
		var journalArray=$(".journalSearch").val().split(",");
		for (var i = 0; i < journalArray.length; i++) {
			var journal=($(".journalSearch").val()).replace(journalArray[i],"");
		$(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='journallink pull-right' href='/filterSearch?journals=" + encodeURIComponent(journal.replace(/,\s*$/, "")) + "'>"+closeLink +"</a><p class='truncate'>" +journalArray[i] + "</p></div>");
		closeLink='&times';

		}
	}*/
	if(sectionLink){
	var sectionArray=sectionLink.split(",");
	var arrayLength = sectionArray.length;
	var firstArray='';
	var tempArray='';
	 var isCiplaUser=$("#isCiplaUser").val();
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
    	   $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='sectionlink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
       	   
		}
	 else{
       $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='sectionlink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
   	   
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
    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='specialitylink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='specialitydivclass'>" + firstArray + "</span></p></div>");
    	 	  
		}
	 else{
       $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='specialitylink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='specialitydivclass'>" + firstArray + "</span></p></div>");
 	  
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
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='typeLink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='typedivclass'>" + firstArray + "</span></p></div>");
	 	 	  
			}
		 else{
	       $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='typeLink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='typedivclass'>" + firstArray + "</span></p></div>");
	 	  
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
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='pubYearlink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='pubYeardivclass'>" + firstArray + "</span></p></div>");
			}
		 else{
	       $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='pubYearlink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='pubYeardivclass'>" + firstArray + "</span></p></div>");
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
	    	    $(".tagSection .searchresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='searchwithinLink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='searchwithindivclass'>" + decodeURI(firstArray) + "</span></p></div>");
			}
		 else{
	       $(".tagSection .searchresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='searchwithinLink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='searchwithindivclass'>" + decodeURI(firstArray) + "</span></p></div>");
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
	    	   $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='documentTypelink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='documentTypedivclass'>" + firstArray + "</span></p></div>");
	 	 	  
			}
		 else{
			 $(".tagSection .filterresult").append("<div class='tags truncate'> <a onclick='pageLoderFunction();' class='documentTypelink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='documentTypedivclass'>" + firstArray + "</span></p></div>");
		 	  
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
    	   tempArray="authorList="+secondArray.replace(/,\s*$/, "");	
		}
       if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
    	   $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorlink searchCross' href='/ciplaSearchFilterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
  		 closeLink='&times'; 
		}
	 else{
		 $(".tagSection .filterresult").append("<div class='tags truncate'><a onclick='pageLoderFunction();' class='authorlink searchCross' href='/filterSearch?" + tempArray + "'>&times;</a><p class='truncate'><span class='sectiondivclass'>" + firstArray + "</span> </p></div>");
		 closeLink='&times';  
	}
		  
	}
		//var uri=encodeURIComponent(searchJournal[i]);
		
		}  
/*	if ($(".filterDateOption").val() != null) {
	var date=$(".filterDateOption").val();
	if(date=="SD"){
	date=$(".filterFrmDate").val()+" to " +$(".filterToDate").val();
	}
		//var uri=encodeURIComponent(searchJournal[i]);
		 $(".tagSection .filterresult").append("<div class='tags truncate' id='specific-date'><span class='sectiondivclass'>" + date + "</span> <a onclick='pageLoderFunction();' class='datelink pull-right' href='/filterSearch?searchDate=" + date + "'>&times;</a></div>");
		}  

	if(document.getElementById("specific-date") !== null){
	$(".hide-date").hide();
	}*/
	var searchValue='';
	if ($('.searchValue').val() != null) {
		htmlLink += "&searchValue=" + encodeURIComponent($('.searchValue').val());
		searchValue="&searchValue=" + encodeURIComponent($('.searchValue').val());
	}
	var author='';
	if ($('.authors').val() != null) {
		htmlLink += "&authors=" + encodeURIComponent($('.authors').val());
		author="&authors=" + encodeURIComponent($('.authors').val());
	}
	/*var documentType='';
	if ($('.documentType').val() != null) {
		htmlLink += "&documentType=" + encodeURIComponent($('.documentType').val());
		documentType="&documentType=" + encodeURIComponent($('.documentType').val());
	}
	var pubYear='';
	if ($('.pubYear').val() != null) {
		htmlLink += "&pubYear=" + encodeURIComponent($('.pubYear').val());
		pubYear="&pubYear=" + encodeURIComponent($('.pubYear').val());
	}
	var type='';
	if ($('.type').val() != null) {
		htmlLink += "&type=" + encodeURIComponent($('.type').val());
		type="&type=" + encodeURIComponent($('.type').val());
	}*/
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
	
	/*var Sort='';
	if ($(".sortType").val() != null && $(".sortType").val() !="relevance") {
	htmlLink += "&sortType=" + $('.sortType').val();
	Sort="&sortType=" + $('.sortType').val();
	}*/
	var Priority='';
	if ($(".priorityType").val() != null) {
	htmlLink += "&priorityType=" + $('.priorityType').val();
	Priority="&priorityType=" + $('.priorityType').val();

	}
	var docType="";
	if ($(".docType").val() != null) {
		htmlLink += "&docType=" + encodeURIComponent($('.docType').val());
		docType= "&docType=" + encodeURIComponent($('.docType').val());
		}
// bolean search searchSpecific options 
	var searchType="";
	if ($(".searchType").val() != null) {
		htmlLink += "&searchType=" + encodeURIComponent($('.searchType').val());
		searchType= "&searchType=" + encodeURIComponent($('.searchType').val());
		}
	var documentTypeOption="";
	if ($(".documentTypeOption").val() != null) {
		htmlLink += "&documentTypeOption=" + encodeURIComponent($('.documentTypeOption').val());
		documentTypeOption= "&documentTypeOption=" + encodeURIComponent($('.documentTypeOption').val());
		}
	var specialityOption="";
	if ($(".specialityOption").val() != null) {
		htmlLink += "&specialityOption=" + encodeURIComponent($('.specialityOption').val());
		specialityOption= "&specialityOption=" + encodeURIComponent($('.specialityOption').val());
		}
	var isbnOption="";
	if ($(".isbnOption").val() != null) {
		htmlLink += "&isbnOption=" + encodeURIComponent($('.isbnOption').val());
		isbnOption= "&isbnOption=" + encodeURIComponent($('.isbnOption').val());
		}
	var keywordOption="";
	if ($(".keywordOption").val() != null) {
		htmlLink += "&keywordOption=" + encodeURIComponent($('.keywordOption').val());
		keywordOption= "&keywordOption=" + encodeURIComponent($('.keywordOption').val());
		}
	var articleTitleOption="";
	if ($(".articleTitleOption").val() != null) {
		htmlLink += "&articleTitleOption=" + encodeURIComponent($('.articleTitleOption').val());
		articleTitleOption= "&articleTitleOption=" + encodeURIComponent($('.articleTitleOption').val());
		}
	var authorsOption="";
	if ($(".authorsOption").val() != null) {
		htmlLink += "&authorsOption=" + encodeURIComponent($('.authorsOption').val());
		authorsOption= "&authorsOption=" + encodeURIComponent($('.authorsOption').val());
		}
	var doiOption="";
	if ($(".doiOption").val() != null) {
		htmlLink += "&doiOption=" + encodeURIComponent($('.doiOption').val());
		doiOption= "&doiOption=" + encodeURIComponent($('.doiOption').val());
		}
	var volumeOption="";
	if ($(".volumeOption").val() != null) {
		htmlLink += "&volumeOption=" + encodeURIComponent($('.volumeOption').val());
		volumeOption= "&volumeOption=" + encodeURIComponent($('.volumeOption').val());
		}
	var pubYearOption="";
	if ($(".pubYearOption").val() != null) {
		htmlLink += "&pubYearOption=" + encodeURIComponent($('.pubYearOption').val());
		pubYearOption= "&pubYearOption=" + encodeURIComponent($('.pubYearOption').val());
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

	   authorLink = "&authorList=" + authorLink;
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
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			var eim = "&sortType=" + $('.sortType').val();
			return value + eim +  htmlLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
			}else{
				return value + htmlLink+sectionLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;	
			}
		//return value +  htmlLink+sectionLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	$('.sectionlink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return value + soryBy + htmlLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
		  }else{
			  return value + htmlLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;	  
		  }
		//return value + soryBy + htmlLink+specialityLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	var pubYear="";
	$('.specialitylink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return value + soryBy + htmlLink+sectionLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
		  }else{
			  return value  + htmlLink+sectionLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;  
		  }
		//return value + soryBy + htmlLink+sectionLink+authorLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	
	$('.pubYearlink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return  value + soryBy + htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+typeLink+searchwithinLink;
		  }else{
			  return  value + htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+typeLink+searchwithinLink;
		  }
		//return  value + soryBy + htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+typeLink+searchwithinLink;
	});
	$('.documentTypelink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return value + soryBy + htmlLink+specialityLink+sectionLink+authorLink+filterDate+typeLink+pubYearLink+searchwithinLink;
		  }else{
			  return value  + htmlLink+specialityLink+sectionLink+authorLink+filterDate+typeLink+pubYearLink+searchwithinLink;  
		  }
		//return value + soryBy + htmlLink+specialityLink+sectionLink+authorLink+filterDate+typeLink+pubYearLink+searchwithinLink;
	});
	
	$('.typeLink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return value + soryBy +  htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+pubYearLink+searchwithinLink;
		  }else{
			  return value  +  htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+pubYearLink+searchwithinLink;  
		  }
		 //return value + soryBy +  htmlLink+specialityLink+sectionLink+authorLink+filterDate+documentTypeLink+pubYearLink+searchwithinLink;
	});
	
	$('.authorlink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return value + soryBy +  htmlLink+sectionLink+specialityLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
		  }else{
			  return value +  htmlLink+sectionLink+specialityLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
		  }
		//return value + soryBy +  htmlLink+sectionLink+specialityLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	});
	/*$('.journallink').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+specialityLink+filterDate+authorLink+pubYearLink+documentTypeLink+typeLink;
	});*/
	$('.datelink').attr('href', function(index, value) {
		return value +  htmlLink+sectionLink+specialityLink+authorLink+journalLink+pubYearLink+documentTypeLink+typeLink+artTitle+searchwithinLink;
	});
	$('.authorLink').attr('href', function(index, value) {
		var soryBy='';
		if ($(".sortType").val() != null && $(".sortType").val() !="relevance" && $(".sortType").val() != 'undefined') {
			  soryBy = "&sortType=" + $('.sortType').val();
			  return value + soryBy + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+bCode+doi+docType+bookType
				+firstpage+issue+toDate+frmDate+dateOption+journalName+artTitle+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
		  }else{
			  return value + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+bCode+doi+docType+bookType
				+firstpage+issue+toDate+frmDate+dateOption+journalName+artTitle+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;	  
		  }
	//	return value + soryBy + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+bCode+doi+docType+bookType
		//+firstpage+issue+toDate+frmDate+dateOption+journalName+artTitle+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	
	$('.titleLink').attr('href', function(index, value) {
		return value + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+bCode+doi+docType+bookType
		+firstpage+issue+toDate+frmDate+dateOption+journalName+author+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	$('.docTypelink').attr('href', function(index, value) {
		return value + sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+bCode+doi
		+firstpage+issue+bCode+toDate+frmDate+dateOption+journalName+author+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+artTitle+searchwithinLink+keyword;
	});
	
	$('.journalname').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+bCode+doi+docType+bookType
		+firstpage+issue+toDate+frmDate+dateOption+artTitle+author+searchValue+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
			});
	$('.date-Option').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+volume+toPubYear+subject+isbn+alljournal+typeLink+searchwithinLink+keyword;
	});
	$('.to-date').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+journalName+author+searchValue+artTitle+dateOption+volume+toPubYear+subject+isbn+alljournal+typeLink+artTitle+searchwithinLink+keyword;
	});
	$('.journalCodeLink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+doi+docType+bookType
		+firstpage+issue+jCode+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+artTitle+searchwithinLink+keyword;
	});
	$('.volume-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	
	$('.keyword-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink;
	});
	
	$('.toPubYear-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+pubYearLink+documentTypeLink+typeLink+volume+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	$('.frmPubYear-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+issue+bCode+journalName+author+searchValue+artTitle+dateOption+documentTypeLink+typeLink+volume+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	$('.issue-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+firstpage+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	$('.firstpage-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+pageNo+jCode+doi+docType+bookType
		+issue+bCode+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
	});
	$('.doi-link').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+docType+bookType+
		pageNo+jCode+bCode+firstpage+issue+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+subject+isbn+alljournal+searchwithinLink+keyword;
		
	});
	$('.subjectlink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+docType+bookType+doi+searchwithinLink+
		pageNo+jCode+bCode+firstpage+issue+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+isbn+alljournal+searchwithinLink+keyword;
		
	});
	
	$('.searchwithinLink').attr('href', function(index, value) {
		return value +  sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYear+Priority+docType+bookType+doi+
		pageNo+jCode+bCode+firstpage+issue+toDate+frmDate+journalName+author+searchValue+artTitle+dateOption+volume+pubYearLink+frmPubYear+toPubYear+documentTypeLink+typeLink+isbn+alljournal+subject+keyword;
		
	});
	
	
	
  $("#basic-addon1").on("click", function() {
	  var isCiplaUser=$("#isCiplaUser").val();
	  var value = $("#searchwithin").val().toLowerCase();		    
	$("#pageLoder").show();
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplaSearchFilterSearch?searchWithinResult=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
	}
 else{
	window.location = '/filterSearch?searchWithinResult=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;	
 }
		
	
});
});

function functionName() {
	$("#pageLoder").show();
	var radios = document.getElementsByName('dateOption'), value = '';
	 var isCiplaUser=$("#isCiplaUser").val();
	for (var i = radios.length; i--;) {
		if (radios[i].checked) {
			value = radios[i].value;
			break;
		}
	}
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location.href = '/ciplaSearchFilterSearch?filterDateOption=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
	}
 else{
	window.location.href = '/filterSearch?filterDateOption=' + value + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
}

}

function handleSorting(elm) {
	$("#pageLoder").show();
	 var isCiplaUser=$("#isCiplaUser").val();
	/*if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplaSearchFilterSearch?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	}
 else{
	 window.location = '/filterSearch?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
 }*/
	 
	 if(htmlLink && htmlLink.indexOf("priorityType") > -1){
		 var sortByPriority = htmlLink.split('priorityType=')[1] //+', '+elm;
		 var sortBy = sortByPriority.split(',')[0]+', '+elm;
		 htmlLink = htmlLink.split('&')[0];
		 console.log(htmlLink);
		 if(isCiplaUser!=null && "Y"==isCiplaUser )
			{
				window.location = '/ciplaSearchFilterSearch?priorityType=' + sortBy + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
			}
		 else{
			 console.log(htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink);
			 window.location = '/filterSearch?priorityType=' + sortBy + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
		 }
	 }else{
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplaSearchFilterSearch?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	}
 else{
			 console.log(htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink);
	window.location = '/filterSearch?sortType=' + elm + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
}
	 }

}

function exportExcelContent() {
	 var isCiplaUser=$("#isCiplaUser").val();
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplaSearchExportSearchResults?'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	}
 else{
	 window.location = '/exportSearchResults?'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
 }
	
	
}



$( ".saveSearchBtn" ).click(function() {
	 var isCiplaUser=$("#isCiplaUser").val();
	var url =window.location.search.substring(1); 
	var searchValue=$(".searchValue").val();
	if(searchValue!=null && searchValue != 'undefined')
	{
		if(sectionLink !="" || specialityLink !="" || authorLink !="" || journalLink !=""|| filterDate !=""|| pubYearLink !=""|| documentTypeLink !=""|| typeLink !="" ||searchwithinLink!=""  )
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
	  var soryBy='';
	  if ($(".sortType").val() != null && $(".sortType").val() !="relevance") {
		  soryBy = "&sortType=" + $('.sortType').val();
	  }
	$("#pageLoder").show();
	if(isCiplaUser!=null && "Y"==isCiplaUser )
	{
		window.location = '/ciplaSearchFilterSearch?numberResult=' + elm + soryBy + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink;
	}
 else{
	 window.location = '/filterSearch?numberResult=' + elm + soryBy + htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink+searchwithinLink; 
 }
	
}
$( ".searchButton" ).click(function() {
	 var isCiplaUser=$("#isCiplaUser").val();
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
				window.location = '/ciplaSearchFilterSearch?filterFromDate=' +$('#datetimepicker1').val() +'&filterToDate='+ $('#datetimepicker2').val()+'&filterDateOption='+'SD'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
			    return false;
			}
		 else{
			window.location = '/filterSearch?filterFromDate=' +$('#datetimepicker1').val() +'&filterToDate='+ $('#datetimepicker2').val()+'&filterDateOption='+'SD'+htmlLink+sectionLink+specialityLink+authorLink+journalLink+filterDate+pubYearLink+documentTypeLink+typeLink;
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

//adv search validation
function validateAdvancedForm() {
	var formlink="";
	
	 var isCiplaUser=$("#isCiplaUser").val();
	var authors=document.forms["advSearchForm"]["authors"].value;
	if(authors){
		formlink+="&authors="+encodeURIComponent(authors);
	}
	var articletitle=document.forms["advSearchForm"]["articletitle"].value;
	if(articletitle){
		formlink+="&articletitle="+encodeURIComponent(articletitle);
	}
	var fromPubYear=document.forms["advSearchForm"]["frmPubYear"].value;
	if(fromPubYear){
		formlink+="&frmPubYear="+fromPubYear;
	}
	var toPubYear=document.forms["advSearchForm"]["toPubYear"].value;
	if(toPubYear){
		formlink+="&toPubYear="+toPubYear;
	}
	var journalCode="";
	if (typeof document.forms["advSearchForm"]["jCode"]!= 'undefined') {
		 journalCode=document.forms["advSearchForm"]["jCode"].value;
			formlink+="&jCode="+journalCode;
		}	
	
	var allJournals="";
	if (typeof document.forms["advSearchForm"]["journalFlag"]!= 'undefined') {
		allJournals=document.forms["advSearchForm"]["journalFlag"].value;
			formlink+="&journalFlag="+allJournals;
		}
	
	var volume=document.forms["advSearchForm"]["volume"].value;
	if(volume){
		formlink+="&volume="+volume;
	}
	/**var issue=document.forms["advSearchForm"]["issue"].value;
	if(issue){
		formlink+="&issue="+issue;
	}*/
	
	var doi=document.forms["advSearchForm"]["doi"].value;
	if(doi){
		formlink+="&id="+doi;
	}
	var documentType=document.forms["advSearchForm"]["docType"].value;
	if(documentType){
		formlink+="&documentType="+documentType;
	}
	
	var keyword=document.forms["advSearchForm"]["keyword"].value;
	if(keyword){
		formlink+="&keyword="+keyword;
	}
	if (typeof document.forms["advSearchForm"]["bookTypeSearch"]!= 'undefined') {
	var bookType=document.forms["advSearchForm"]["bookTypeSearch"].value;
	if(bookType){
		formlink+="&bookType="+bookType;
	}
	}
	var speciality=document.forms["advSearchForm"]["subCategory"].value;
	if(speciality){
		formlink+="&subject="+speciality;
	}
	
	var isbn=document.forms["advSearchForm"]["isbn"].value;
	if(isbn){
		formlink+="&isbn="+isbn;
	}
	
	/*var dateOption=document.forms["advSearchForm"]["dateOptions"].value;
	if(dateOption){
		formlink+="&dateOptions="+dateOption;
	}*/
	/*var searchJournal=$('.jCodeCheckbox:checked').val();
	var journalArray = [];
	if(searchJournal){
		$("input:checkbox[name=searchJournal]:checked").each(function(){
			if($(this).val()=='all'){
				journalArray.push($(this).val());
				 return false; 
			}
			else{
				journalArray.push($(this).val());	
			}
		});
		formlink+="&searchJournal="+journalArray;
	}*/
	//Verify Date Range
	/*frmDate = frmDate.split('/');
	toDate = toDate.split('/');
	var new_start_date = new Date(frmDate[2],frmDate[1]-1,frmDate[0]);
	var new_end_date = new Date(toDate[2],toDate[1]-1,toDate[0]);
	if(new_end_date < new_start_date) {
	   $('#wrong_date').show();
		return false;
	}*/
	// changes for Journal Url Home Page By Maheshwar Prasad
if((journalCode != "") && ( authors=="") && (articletitle=="") && (keyword=="") && (articletitle=="") && (fromPubYear=="") && (toPubYear=="")  && (volume=="") && (documentType=="") && (doi=="") && (speciality=="") && (isbn=="") ){
	document.getElementById("d").style.display="block";
	return false;
}else if (( authors=="") && (articletitle=="") && (keyword=="") && (articletitle=="") && (fromPubYear=="") && (toPubYear=="")  && (volume=="") && (documentType=="") && (doi=="") && (bookType=="" || bookType=='undefined')  && (speciality=="") && (isbn=="") ) {
		document.getElementById("d").style.display="block";
		return false;
    }
	else{
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			window.location="/ciplaSearchAdvanceResult?"+formlink;
			return false;
		}
	 else{
		window.location="/advanceSearchResult?"+formlink;
		return false;
	}
	
	}
	
	
}


function validateBooleanForm() {
	var formlink="";
// to proper redirect on boolean search result from myAccount saveSearch
	var searchTYpe ="BOOLEAN";
	formlink+="&searchType="+searchTYpe;
	 var isCiplaUser=$("#isCiplaUser").val();
	var authors=document.forms["booleanSearchForm"]["authors"].value;
	if(authors){
		var authorsOption=document.forms["booleanSearchForm"]["authorsOption"].value;
		formlink+="&authors="+encodeURIComponent(authors)+"&authorsOption="+authorsOption;
	}
	var articletitle=document.forms["booleanSearchForm"]["articletitle"].value;
	if(articletitle){
		var articleTitleOption=document.forms["booleanSearchForm"]["articleTitleOption"].value;
		formlink+="&articletitle="+encodeURIComponent(articletitle)+" &articleTitleOption="+articleTitleOption;
	}
	var frmPubYear=document.forms["booleanSearchForm"]["frmPubYear"].value;
	var toPubYear=document.forms["booleanSearchForm"]["toPubYear"].value;
	var pubYearOption=document.forms["booleanSearchForm"]["pubYearOption"].value;
	
	if(frmPubYear && !toPubYear){
		formlink+="&frmPubYear="+frmPubYear;
		formlink+="&toPubYear="+toPubYear+"&pubYearOption="+pubYearOption;
	}
	if(frmPubYear && toPubYear){
		formlink+="&frmPubYear="+frmPubYear;
	}
	
	if(toPubYear){
	   formlink+="&toPubYear="+toPubYear+"&pubYearOption="+pubYearOption;
	}
	/*var journalCode=document.forms["booleanSearchForm"]["jCode"].value;
	if(journalCode){
		formlink+="&journalCode="+journalCode;
	}*/
	var volume=document.forms["booleanSearchForm"]["volume"].value;
	if(volume){
		var volumeOption=document.forms["booleanSearchForm"]["volumeOption"].value;
		formlink+="&volume="+volume+"&volumeOption="+volumeOption;
	}
	/*var issue=document.forms["advSearchForm"]["issue"].value;
	if(issue){
		formlink+="&issue="+issue;
	}*/
	
	var doi=document.forms["booleanSearchForm"]["doi"].value;
	if(doi){
		var doiOption=document.forms["booleanSearchForm"]["doiOption"].value;
		formlink+="&id="+doi+"&doiOption="+doiOption; 
	}

	var journalCode="";
	if (typeof document.forms["booleanSearchForm"]["jCode"]!= 'undefined') {
		 journalCode=document.forms["booleanSearchForm"]["jCode"].value;
			formlink+="&jCode="+journalCode;
		}	

	var allJournals="";
	if (typeof document.forms["booleanSearchForm"]["journalFlag"]!= 'undefined') {
		allJournals=document.forms["booleanSearchForm"]["journalFlag"].value;
			formlink+="&journalFlag="+allJournals;
		}
	
	var speciality=document.forms["booleanSearchForm"]["subCategory"].value;
	if(speciality){
		var specialityOption=document.forms["booleanSearchForm"]["specialityOption"].value;
		formlink+="&subject="+speciality+ " &specialityOption="+specialityOption;
	}
	var docType=document.forms["booleanSearchForm"]["docType"].value;
	if(docType){
		var docTypedocumentTypeOption=document.forms["booleanSearchForm"]["documentTypeOption"].value
		formlink+="&documentType="+docType+"&documentTypeOption="+docTypedocumentTypeOption;
	}
	
	var keyword=document.forms["booleanSearchForm"]["keyword"].value;
	if(keyword){
		var keywordOption=document.forms["booleanSearchForm"]["keywordOption"].value
		formlink+="&keyword="+keyword+"&keywordOption="+keywordOption;
	}
	
	var isbn=document.forms["booleanSearchForm"]["isbn"].value;
	if(isbn){
		var isbnOption=document.forms["booleanSearchForm"]["isbnOption"].value;
		formlink+="&isbn="+isbn+"&isbnOption="+isbnOption;
	}
/*SCHOLARSTOR-1150 start*/
if (typeof document.forms["booleanSearchForm"]["bookTypeSearch"]!= 'undefined') {
	var bookType=document.forms["booleanSearchForm"]["bookTypeSearch"].value;
	if(bookType){
		formlink+="&bookType="+bookType;
	}	
}	
/*SCHOLARSTOR-1150 end*/
	/*var dateOption=document.forms["advSearchForm"]["dateOptions"].value;
	if(dateOption){
		formlink+="&dateOptions="+dateOption;
	}*/
	/*var searchJournal=$('.jCodeCheckbox:checked').val();
	var journalArray = [];
	if(searchJournal){
		$("input:checkbox[name=searchJournal]:checked").each(function(){
			if($(this).val()=='all'){
				journalArray.push($(this).val());
				 return false; 
			}
			else{
				journalArray.push($(this).val());	
			}
		});
		formlink+="&searchJournal="+journalArray;
	}*/
	//Verify Date Range
	/*frmDate = frmDate.split('/');
	toDate = toDate.split('/');
	var new_start_date = new Date(frmDate[2],frmDate[1]-1,frmDate[0]);
	var new_end_date = new Date(toDate[2],toDate[1]-1,toDate[0]);
	if(new_end_date < new_start_date) {
	   $('#wrong_date').show();
		return false;
	}*/
// changes for Journal Url Home Page By Maheshwar Prasad
if((journalCode != "" ) && ( authors=="") && (articletitle=="") && (frmPubYear=="") && (toPubYear=="")  && (volume=="") && (docType=="") && (doi=="")  && (speciality=="") && (isbn=="") && (keyword=="") ){
	document.getElementById("boolSearch").style.display="block";
	return false;
}else if (( authors=="") && (articletitle=="") && (frmPubYear=="") && (toPubYear=="")  && (volume=="") && (docType=="") && (doi=="") && (bookType=="")  && (speciality=="") && (isbn=="") && (keyword=="") ) {
		document.getElementById("boolSearch").style.display="block";
		return false;
    }
	else{
		if(isCiplaUser!=null && "Y"==isCiplaUser )
		{
			window.location="/ciplaSearchBooleanSearchResult?"+formlink;
			return false;
		}
	 else{
		window.location="/booleanSearchResult?"+formlink;
		return false;
	 }
		
	}
	
	
}
$(".link").click(function(){
    $("#pageLoder").show();
});
function pageLoderFunction() {
	 $("#pageLoder").show();
}


