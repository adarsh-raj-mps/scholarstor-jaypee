$(document).ready(function() {
	
	$('.zoom-icon-div').click(function(event) {
		$("#pageLoder").show();
		
		var title = $(this).parent().siblings(".caption").children('.section-title').html();
		if(title == '' || title == undefined){
			title = $(this).parent().siblings(".caption").children('.subsection-title').html();
			if(title == '' || title == undefined){
				title = $(this).parent().siblings(".caption").children('.title').html();
				if(title == '' || title == undefined){
					title = '';
				}else{
					title = title.trim();
				}
			}else{
				title = title.trim();
			}
		}else{
			title = title.trim();
		}
		
		var imgLoc = $(this).siblings("img.zoom-icon").attr("src");
		var naturalHeight = $(this).siblings("img.zoom-icon").prop('naturalHeight');
		var naturalWidth = $(this).siblings("img.zoom-icon").prop('naturalWidth');
		
		renderImage(naturalHeight, naturalWidth, title, imgLoc);
	}); 
	
	$('.fig-panel > .img-panel > img').click(function(event) {
		$("#pageLoder").show();

		var title = $(this).parent().siblings(".caption").children('.section-title').html();
		if(title == '' || title == undefined){
			title = $(this).parent().siblings(".caption").children('.subsection-title').html();
			if(title == '' || title == undefined){
				title = $(this).parent().siblings(".caption").children('.title').html();
				if(title == '' || title == undefined){
					title = '';
				}else{
					title = title.trim();
				}
			}else{
				title = title.trim();
			}
		}else{
			title = title.trim();
		}
		
		var imgLoc = $(this).attr('src');
		var naturalHeight = $(this).prop('naturalHeight');
		var naturalWidth = $(this).prop('naturalWidth');
		
		renderImage(naturalHeight, naturalWidth, title, imgLoc);
	}); 
	
	$('.img-no-label-panel > .img-panel > img').click(function(event) {
		$("#pageLoder").show();

		var title = $(this).parent().siblings(".caption").children('.section-title').html();
		if(title == '' || title == undefined){
			title = $(this).parent().siblings(".caption").children('.subsection-title').html();
			if(title == '' || title == undefined){
				title = $(this).parent().siblings(".caption").children('.title').html();
				if(title == '' || title == undefined){
					title = '';
				}else{
					title = title.trim();
				}
			}else{
				title = title.trim();
			}
		}else{
			title = title.trim();
		}
		
		var imgLoc = $(this).attr('src');
		var naturalHeight = $(this).prop('naturalHeight');
		var naturalWidth = $(this).prop('naturalWidth');
		
		renderImage(naturalHeight, naturalWidth, title, imgLoc);
	}); 
	
	// Table 
	$('.table-wrap-panel > .img-panel > img').click(function(event) {
		$("#pageLoder").show();
		
		var title = $(this).parent().siblings(".caption").children('.section-title').html();
		if(title == '' || title == undefined){
			title = $(this).parent().siblings(".caption").children('.subsection-title').html();
			if(title == '' || title == undefined){
				title = $(this).parent().siblings(".caption").children('.title').html();
				if(title == '' || title == undefined){
					title = '';
				}else{
					title = title.trim();
				}
			}else{
				title = title.trim();
			}
		}else{
			title = title.trim();
		}
		
		var imgLoc = $(this).attr('src');
		var naturalHeight = $(this).prop('naturalHeight');
		var naturalWidth = $(this).prop('naturalWidth');
		
		renderImage(naturalHeight, naturalWidth, title, imgLoc);
	}); 
	
	
	function renderImage(naturalHeight, naturalWidth, title, imgLoc){
		var iframeHeight = $(window).height() - 50;
		var iframeWidth = $(window).width() - 50;
		
		var scrollX = false;
		var scrollY = false;
		if(iframeHeight > naturalHeight) {
			iframeHeight = naturalHeight + 40;
		} else {
			scrollY = true;
		}
		
		if(iframeWidth > naturalWidth) {
			iframeWidth = naturalWidth + 40;
		} else {
			scrollX = true;
		}
		
		if(scrollX) {
			iframeWidth = iframeWidth - 5;
		}
		
		if(scrollY) {
			iframeHeight = iframeHeight - 5;
		}
		
		var scroll = false;
		if(scrollX || scrollY) {
			scroll = true;
		}
		
		$("#pageLoder").hide();
		$.colorbox({title:title, scrolling:scroll, iframe:true, height:iframeHeight, width:iframeWidth, href:imgLoc});
		
		/*$.get("/getImage?imagePath="+imgLoc, function(response){
			var htmlOrhref = "href";
			var imageHtml = imgLoc;
			
			if(response.contentType == "text/xml"){
				htmlOrhref = "html";
				imageHtml = response.documentElement;
			}
			
			$("#pageLoder").hide();
			if(htmlOrhref == 'href'){
        		$.colorbox({title:title, scrolling:scroll, iframe:true, height:iframeHeight, width:iframeWidth, href:imageHtml});
        	}else{
        		$.colorbox({title:title, scrolling:true, height:$(window).height() - 100, width:$(window).width() - 100, html:imageHtml, className:'svg-img'});
        	}
        });*/
	}
	
	$(document).bind('cbox_open', function() {
	  $('body').addClass("noScrollSimple");
	}).bind('cbox_cleanup', function() {
	  $('body').removeClass("noScrollSimple");
	});
	
	$(document).bind('cbox_complete', function(){
	    var cboxTitleHeight = $('#cboxTitle').height();
//	    var cboxContentHeight = $('#cboxContent').height();
	    var cboxWrapperHeight = $('#cboxWrapper').height();
//	    var colorboxHeight = $('#colorbox').height();
//	    var cboxCloseHeight = $('#cboxClose').height();
	    
	    //console.log("cboxTitleHeight : " + cboxTitleHeight + " - cboxContentHeight : " + cboxContentHeight +  " - cboxWrapperHeight : " + cboxWrapperHeight + " - colorboxHeight : " + colorboxHeight );

//	    $('#colorbox').css('height', (colorboxHeight + cboxTitleHeight) + 'px');
	    $('#cboxWrapper').css('height', (cboxWrapperHeight + cboxTitleHeight) + 'px');
//	    $('#cboxContent').css('height', (cboxContentHeight + cboxTitleHeight) + 'px');
	    $('#cboxContent').css('margin-top', cboxTitleHeight + 'px');
	    $('#cboxTitle').css('top', '-' + cboxTitleHeight + 'px');
//	    $('#cboxClose').css('top', '-' + (cboxTitleHeight+cboxCloseHeight) + 'px');
//	    $('#cboxLoadedContent > img').css('height', (cboxContentHeight-cboxTitleHeight) + 'px');
	    
	});
	
	if(document.getElementsByTagName("math").length > 0){
		$.getScript( "https://cdnjs.cloudflare.com/ajax/libs/mathjax/2.7.1/MathJax.js?config=MML_HTMLorMML-full");
	}
});

$(window).resize(function () {
	 $.fn.colorbox.resize({
	   height: "92%",
       width: "92%"
	 });
});

function formatDate(date) {
	var month = date.getMonth();
	month = month + 1; // javascript date goes from 0 to 11
	if (month < 10) {
		month = "0" + month; // adding the prefix
	}

	var year = date.getFullYear();
	var day = date.getDate();
	if (day < 10)
		day = "0" + day; // adding the prefix
	var hour = date.getHours();
	var timezone = "am";
	if (hour >= 12) {
		timezone = "pm";
		hour = hour - 12;
		if (hour < 10)
			hour = "0" + hour; // adding the prefix
	}
	var minutes = date.getMinutes();
	if (minutes < 10)
		minutes = "0" + minutes;
	return day + "/" + month + "/" + year + " - " + hour + ":" + minutes + timezone;

}

function resetBorder(obj){
	$(obj).attr('style','height:100px; margin-top:20px;resize:none;');
}
 
//Function for saving comment
function br2nl(str) {
    return str.replace(/<br\s*\/?>/mg,"\n");
}