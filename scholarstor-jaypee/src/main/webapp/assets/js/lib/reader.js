(function(factory) {
  if (typeof define === 'function' && define.amd) {
    // AMD. Register as an anonymous module.
    define(['jquery'], factory);
  } else if (typeof exports === 'object') {
    // Node/CommonJS
    factory(require('jquery'));
  } else {
    // Browser globals
    factory(jQuery);
  }
})(function(jQuery) {
  jQuery.extend({
    highlight: function(
      node,
      re,
      nodeName,
      className,
      callback,
      ignoreDiacritics
    ) {
      if (node.nodeType === 3) {
        var subject = ignoreDiacritics
          ? jQuery.removeDiacritcs(node.data)
          : node.data;
        var match = subject.match(re);
        if (match) {
          // The new highlight Element Node
          var highlight = document.createElement(nodeName || 'span');
          highlight.className = className || 'highlight';
          // Note that we use the captured value to find the real index
          // of the match. This is because we do not want to include the matching word boundaries
          var capturePos = node.data.indexOf(match[1], match.index);

          // Split the node and replace the matching wordnode
          // with the highlighted node
          var wordNode = node.splitText(capturePos);
          wordNode.splitText(match[1].length);

          var wordClone = wordNode.cloneNode(true);
          highlight.appendChild(wordClone);
          wordNode.parentNode.replaceChild(highlight, wordNode);
          if (typeof callback == 'function') {
            callback(highlight);
          }
          return 1; //skip added node in parent
        }
      } else if (
        node.nodeType === 1 &&
        node.childNodes && // only element nodes that have children
        !/(script|style)/i.test(node.tagName) && // ignore script and style nodes
        !(
          node.tagName === nodeName.toUpperCase() &&
          node.className === className
        )
      ) {
        // skip if already highlighted
        for (var i = 0; i < node.childNodes.length; i++) {
          i += jQuery.highlight(
            node.childNodes[i],
            re,
            nodeName,
            className,
            callback,
            ignoreDiacritics
          );
        }
      }
      return 0;
    },

    removeDiacritcs: function(word) {
      return word
        .replace(/[\u00c0-\u00c6]/g, 'A')
        .replace(/[\u00e0-\u00e6]/g, 'a')
        .replace(/[\u00c7]/g, 'C')
        .replace(/[\u00e7]/g, 'c')
        .replace(/[\u00c8-\u00cb]/g, 'E')
        .replace(/[\u00e8-\u00eb]/g, 'e')
        .replace(/[\u00cc-\u00cf]/g, 'I')
        .replace(/[\u00ec-\u00ef]/g, 'i')
        .replace(/[\u00d1|\u0147]/g, 'N')
        .replace(/[\u00f1|\u0148]/g, 'n')
        .replace(/[\u00d2-\u00d8|\u0150]/g, 'O')
        .replace(/[\u00f2-\u00f8|\u0151]/g, 'o')
        .replace(/[\u0160]/g, 'S')
        .replace(/[\u0161]/g, 's')
        .replace(/[\u00d9-\u00dc]/g, 'U')
        .replace(/[\u00f9-\u00fc]/g, 'u')
        .replace(/[\u00dd]/g, 'Y')
        .replace(/[\u00fd]/g, 'y');
    }
  });

  jQuery.fn.unhighlight = function(options) {
    var settings = {
      className: 'highlight',
      element: 'span'
    };

    jQuery.extend(settings, options);

    return this.find(settings.element + '.' + settings.className)
      .each(function() {
        var parent = this.parentNode;
        parent.replaceChild(this.firstChild, this);
        parent.normalize();
      })
      .end();
  };

  jQuery.fn.highlight = function(words, options, callback) {
    var settings = {
      className: 'highlight',
      element: 'span',
      caseSensitive: false,
      wordsOnly: false,
      wordsBoundary: '\\b',
      ignoreDiacritics: false
    };

    jQuery.extend(settings, options);

    if (typeof words === 'string') {
      words = [words];
    }
    words = jQuery.grep(words, function(word) {
      return word != '';
    });
    words = jQuery.map(words, function(word) {
      if (settings.ignoreDiacritics) {
        word = jQuery.removeDiacritcs(word);
      }
      return word.replace(/[-[\]{}()*+?.,\\^$|#\s]/g, '\\$&');
    });

    if (words.length === 0) {
      return this;
    }

    var flag = settings.caseSensitive ? '' : 'i';
    // The capture parenthesis will make sure we can match
    // only the matching word
    var pattern = '(' + words.join('|') + ')';
    if (settings.wordsOnly) {
      pattern =
        (settings.wordsBoundaryStart || settings.wordsBoundary) +
        pattern +
        (settings.wordsBoundaryEnd || settings.wordsBoundary);
    }
    var re = new RegExp(pattern, flag);

    return this.each(function() {
      jQuery.highlight(
        this,
        re,
        settings.element,
        settings.className,
        callback,
        settings.ignoreDiacritics
      );
    });
  };
  
  jQuery.fn.annotationHighlight = function(words, options, callback) {
	    var settings = {
	      className: 'annotationHighlight',
	      element: 'span',
	      caseSensitive: false,
	      wordsOnly: false,
	      wordsBoundary: '\\b',
	      ignoreDiacritics: false
	    };

	    jQuery.extend(settings, options);

	    if (typeof words === 'string') {
	      words = [words];
	    }
	    words = jQuery.grep(words, function(word) {
	      return word != '';
	    });
	    words = jQuery.map(words, function(word) {
	      if (settings.ignoreDiacritics) {
	        word = jQuery.removeDiacritcs(word);
	      }
	      return word.replace(/[-[\]{}()*+?.,\\^$|#\s]/g, '\\$&');
	    });

	    if (words.length === 0) {
	      return this;
	    }

	    var flag = settings.caseSensitive ? '' : 'i';
	    // The capture parenthesis will make sure we can match
	    // only the matching word
	    var pattern = '(' + words.join('|') + ')';
	    if (settings.wordsOnly) {
	      pattern =
	        (settings.wordsBoundaryStart || settings.wordsBoundary) +
	        pattern +
	        (settings.wordsBoundaryEnd || settings.wordsBoundary);
	    }
	    var re = new RegExp(pattern, flag);

	    return this.each(function() {
	      jQuery.highlight(
	        this,
	        re,
	        settings.element,
	        settings.className,
	        callback,
	        settings.ignoreDiacritics
	      );
	    });
	  };
});

$(document).ready(function() {
	
	//start for adding a span tag in h1 chapterTitle
	var title = $("h1.chapterTitle").html();
	var html ="<span>"+title+"</span>";
	$("h1.chapterTitle").html(html);
	//end
	
	var item = $('#annotationData').val();
	if (item) {
	  var jsonString = decodeURIComponent(item.replace(/\+/g, '%20'));
	  item = JSON.parse(jsonString);
	  console.log(item);
	  var selectedValue = [];
	  for (var i = 0; i < item.length; i++) {
		  selectedValue.push(item[i].selectedText);
	  }
	}
	if(typeof selectedValue !== "undefined"){
		$("body").annotationHighlight(selectedValue);
	//$("body").highlight(selectedValue);
	}
	
	$(".toggleTopMenu").click(function(){
		if(screen.width < 992){
			$('#hamburger-2').click();
		}
	});
	
	$(".hamburger").click(function(){
	    $(this).toggleClass("is-active");
	  });
	
	/*
	$(window).bind('beforeunload',function(){
		var tocUL = $(".tocMenu");
		TreeMenu.reset(tocUL);
	});
	*/
	
	
	var chaperCode = $("#chapterCode").val();
	//search block js START
	$("#currentChapterBlock").hide();
    $("#currentChapterDD").click(function(){
        $("#currentChapterBlock").show(500);
        $("#searchIcon").hide(500);
        
    });
    $("#closeSearch").click(function(){
        $("#currentChapterBlock").hide(500);
        $("#searchIcon").show(500);
    });
   
    
    $("#allChapter").hide();
    $("#allChapterLink").click(function(){
        $("#allChapter").show(500);
        $("#searchIcon").hide(500);
        
    });
    $(".searchiconClose").click(function(){
        $("#allChapter").hide(500);
        $("#searchIcon").show(500);
    });
    

	$("#closeallSearch").on("click", function() {		
		  $("#searchTerm").val("");		
		  $("#allChapter").hide(500);
		  $("#searchIcon").show(500);		   
	});
    
  //search block js END
	var isbn = $('#isbn').val();
	
	$("#toc").find("li").each(function() {
		var chapterNo;
		var chapterURL;
		var isCiplaUser=$("#isCiplaUser").val();
		
		$(this).find("a[href*='#']").each(function(){
			$(this).click(function(e){
//				e.preventDefault();
				if($(this).parents(".tocPartTitleSpan").length > 0){
			e.preventDefault();
			} else {
					if($(this).parents("ul").prev(".tocTitleSpan").length>0){
						chapterNo=$(this).parents("ul").prev(".tocTitleSpan").find('a').attr("href").replace("#","");
						if(isCiplaUser!=null && "Y"==isCiplaUser )
						{
						chapterURL = '/ciplaEReader/chapter/'+ isbn + '/' + chapterNo + $(this).attr("href");
						}
						else{
						chapterURL = '/eReader/chapter/'+ isbn + '/' + chapterNo + $(this).attr("href");
					}
					} else if($(this).parents(".tocPartTitleSpan").length > 0){
						e.preventDefault();
					} else if($(this).parents("#tocMenu").first("li").first(".tocTitleSpan").length >0){
						chapterNo=$(this).attr("href").replace("#","");
//						var sectionNo = $(this).parents("#tocMenu").first("li").first(".tocTitleSpan").find('a').attr("href").replace("#","");
						if(isCiplaUser!=null && "Y"==isCiplaUser )
						{
							chapterURL = '/ciplaEReader/chapter/'+ isbn + '/' + chapterNo;
						}
						else{
						chapterURL = '/eReader/chapter/'+ isbn + '/' + chapterNo;
			}
					} 
		
					if(chapterNo == chaperCode) {
//						console.log('111111111111111');	
						var secLink = $(this).attr("href").replace("#","");
						var currentSection = document.URL.split("#").pop();
						if(currentSection != secLink) {
							var $targetLink = $("a[name='"+secLink+"']");
							if ($targetLink.length) {
								$('html, body').animate({
								    scrollTop: $targetLink.offset().top - 30
								}, 100);
							}
						}
					} else {
//						console.log('222222222');
						window.location.href=chapterURL;
				} 
				}
			});	
		});
	});
	$("body").on("click",".ulink",function(){
		var secLink = $(this).attr("href").replace("#","");
		var $targetLink = $("a[name='"+secLink+"']");
		if ($targetLink.length) {
			$('html, body').animate({
			    scrollTop: $targetLink.offset().top - ($(".stickyHeader").outerHeight()+35)
			}, 100);
		}
		return false;
	});
	
	
//	if(document.URL.indexOf("#")>0){
//		console.log(document.URL);
//		var secLink = document.URL.split(/\#/).pop();
//		var $targetLink = $("a[name='"+secLink+"']");
//		if ($targetLink.length) {
//			$('html, body').animate({
//			    scrollTop: $targetLink.offset().top - ($(".stickyHeader").outerHeight()+35)
//			}, 100);
//		}
//		//return true;
//	}
	
	/*
	$(".indexdiv").find("a[href*='#']").each(function() {
		$(this).click(function(e){
			e.preventDefault();
			var pageNo=$(this).attr("href").replace("#","");
			var pageNoTag=$(this).attr("href");
			window.location.href = '/eReader/page/'+ isbn + '/' + pageNo +pageNoTag;
		});
	});
	*/
	
	$("#bookIndexId .ulink").click(function(){
		var isbn = $("#isbn").val();
		var pageNo = $(this).attr("href").replace("#page","");
		var pageNoTag = $(this).attr("href");
		$.ajax({
			url : "/fetchChapterFileName?isbn=" + isbn + "&pageNo=" + pageNo,
			// data: html,
			type : "POST",
			success : function(data) {
				var isCiplaUser=$("#isCiplaUser").val();
				if(isCiplaUser!=null && "Y"==isCiplaUser )
				{
				window.location.href = '/ciplaEReader/chapter/'+ isbn + '/' + data.ajaxResponse + pageNoTag;
				}
				else{
				window.location.href = '/eReader/chapter/'+ isbn + '/' + data.ajaxResponse + pageNoTag;
			}
			}
		});
	});
	
	$("body").on('click','.zoomimage',function(event) {
		$("#pageLoder").show();
//	$('.zoomimage').click(function(event) {
		//var title = $(this).parents(".figureImage").siblings(".figureData").children('.figtitle').html();
		var title = "";
		var imgElement = $(this).siblings(".figure").first();
		var imgLoc = imgElement.attr('src');
		var naturalHeight = imgElement.prop('naturalHeight');
		var naturalWidth = imgElement.prop('naturalWidth');

		renderImage(naturalHeight, naturalWidth, title, imgLoc);
	});

	function renderImage(naturalHeight, naturalWidth, title, imgLoc) {
		var iframeHeight = $(window).height() - 50;
		var iframeWidth = $(window).width() - 50;

		var scrollX = false;
		var scrollY = false;
		if (iframeHeight > naturalHeight) {
			iframeHeight = naturalHeight + 60;
		} else {
			scrollY = true;
		}

		if (iframeWidth > naturalWidth) {
			iframeWidth = naturalWidth + 40;
		} else {
			scrollX = true;
		}

		if (scrollX) {
			iframeWidth = iframeWidth - 5;
		}

		if (scrollY) {
			iframeHeight = iframeHeight - 5;
		}

		var scroll = false;
		if (scrollX || scrollY) {
			scroll = true;
		}

		$("#pageLoder").hide();
		$.colorbox({ iframe:true,scrolling:scroll,title : title, height : iframeHeight,overlayClose: false, width : iframeWidth+10, href : imgLoc});
		/*$('body').addClass('removeScroll');
		 $(".removeBodyScroll").click(function() {
			 $('body').removeClass('removeScroll');
			 });*/
		
	/*$('body').addClass('removeScroll');
	 $(".removeBodyScroll").click(function() {
	 $('body').removeClass('removeScroll');
	 });*/
	}

	if (screen.width < 992) {
		$("#openNav").css("display", "inline-block");
		$("#closeNav").css("display", "none");
	} else {
		$("#openNav").css("display", "none");
		$("#closeNav").css("display", "inline-block");
	}
	//left navigation open and close TOC
	$("#openNav").click(function() {
		$("#leftSidenav").css("width", "300px");
		if (screen.width > 992) {
		$("#main").css("margin-left", "300px");
		}
		$("#openNav").css("display", "none");
		$("#closeNav").css("display", "inline-block");
	});

	
	$("#closeNav").click(function() {
		$("#leftSidenav").css("width", "10px");
		$(".lefttabBottom").css("width", "0px");
		$(".lefttabBottom").css("overflow", "hidden");
		$("#main").css("margin-left", "10px");
		//$(".stickyHeader").css("margin-left","0px");
		$("#closeNav").css("display", "none");
		$("#openNav").css("display", "inline-block");

	});
	//END left navigation open and close TOC
	
	//Right navigation open and close
	$("#openRightNav").click(function() {
		$("#rightSidenav").css("width", "300px");
		if (screen.width > 992) {
		$("#main").css("margin-right", "300px");
		}
		
		//$(".stickyHeader").css("margin-right","250px");
		//$("#openRightNav").css("display","none");

		//$("#closeRightNav").css("display","block");
	});
	$("#closeRightNav").click(function() {
		$("#rightSidenav").css("width", "0px");
		$("#main").css("margin-right", "0px");
		//$(".stickyHeader").css("margin-right","0px");
		//	$("#closeRightNav").css("display","none");

		//setTimeout(function(){
		//	$("#openRightNav").css("display","block"); }, 400);
	});
	//END Right navigation  notes
	$("#jumpToPage").click(function() {
        jumpToPage();
	});
	
	
	$("#index-tab").click(function() {
		$("#leftTabContent #bookIndexId .mainIndexDiv").css("height", $(window).height() - 240);
		$('#leftTabContent #bookIndexId .mainIndexDiv').slimScroll({ height : $(window).height() - (240 + $('#coverImageDiv').height()), distance : '10px', color : '#000', railVisible : true, railColor : '#fff', size : '5px'});
	});

	$("#leftTabContent #tocTab div.toc").css("height", $(window).height() - 130);
	$('#leftTabContent #tocTab div.toc').slimScroll({ height : $(window).height() - (130 + + $('#coverImageDiv').height()), distance : '10px', color : '#000', railVisible : true, railColor : '#fff', size : '5px'});

	$("#close-tab").click(function() {
		setTimeout(function(){ 
			 window.top.close();
		}, 100);
	});

	// When + or - buttons are clicked the font size of the h1 is increased/decreased by 2
	// The max is set to 50px for this demo, the min is set by min font in the user's style sheet

	function getSize() {
		size = $(".chapter").css("font-size")|| $(".XSLTFrontViewArea").css("font-size");
		size = parseInt(size, 10);
		$("#font-size").text(size);
	}

	//get inital font size
	getSize();

	$("#up").on("click", function() {
		// parse font size, if less than 50 increase font size
		if ((size + 2) <= 20) {
			$(".chapter").css("font-size", "+=2");
			$(".chapterTitle").css("font-size", "+=2");
			$("h2").css("font-size", "+=2");
			$(".psubchapter").css("font-size", "+=2");
			$(".blockquotestyle").css("font-size", "+=2");
			$(".all th, .all td").css("font-size", "+=2");
			$(".figureData").css("font-size", "+=2");
			$(".titleSpan").css("font-size", "+=2");
			$(".XSLTFrontViewArea").css("font-size", "+=2");
			$(".bookTitleFull").css("font-size", "+=2");
			$(".prefaceTitle").css("font-size", "+=2");
			$("#font-size").text(size += 2);
			
		}
	});

	$("#down").on("click", function() {
		if ((size - 2) >= 12) {
			$(".chapter").css("font-size", "-=2");
			$(".chapterTitle").css("font-size", "-=2");
			$("h2").css("font-size", "-=2");
			$(".psubchapter").css("font-size", "-=2");
			$(".blockquotestyle").css("font-size", "-=2");
			$(".all th, .all td").css("font-size", "-=2");
			$(".figureData").css("font-size", "-=2");
			$(".titleSpan").css("font-size", "-=2");
			$(".XSLTFrontViewArea").css("font-size", "-=2");
			$(".bookTitleFull").css("font-size", "-=2");
			$(".prefaceTitle").css("font-size", "-=2");
			$("#font-size").text(size -= 2);
			
		}
	});
	
	$("#bookmarkChapter").on("click", function() {
		var chapterId = $("#chapterId").val();
		$.ajax({
			  url: "/bookmarkChapter",
			  data: {
			        chapterId: chapterId
			  }
		})
		.always(function(data) {
			if(data.saveSuccess == true) {
				    alert("Bookmark saved successfully"); 
				  } else { 
				alert("Failed to save Bookmark");
			}
		});
	});
	
	
	$("body").on("click", "#saveNotes", function() {
		var noteId = $("#noteId").val();
		var chapterId = $("#chapterId").val();
		var notesTitle = $("#notesTitle").val();
		var notesDesc = $("#notesDesc").val();
		
		var error = 0;
		
		if(notesTitle == ''){
			$("#notesTitleError").html("Notes title is required").css('color', 'red').css('display', 'block');
			error = 1;
			$('#notesTitle').css('border', '1px solid red');
        }else{
        	
        	if(notesTitle.length > 30){
        		$("#notesTitleError").html("Notes title cannot be more than 30 characters").css('color', 'red').css('display', 'block');
    			error = 1;
    			$('#notesTitle').css('border', '1px solid red');
        	}else{
        		$('#notesTitle').css('border', '1px solid #CCCCCC');
    			$("#notesTitleError").css('display', 'none');
        	}
        }
		
		if(notesDesc == ''){
			$("#notesDescError").html("Notes Desc is required").css('color', 'red').css('display', 'block');
			error = 1;
			$('#notesDesc').css('border', '1px solid red');
        }
        	else if(notesDesc.length > 200){
            		$("#notesDescError").html("Notes Desc cannot be more than 200 characters").css('color', 'red').css('display', 'block');
        			error = 1;
        			$('#notesTitle').css('border', '1px solid red');
            	}
            	else
            		{
			$('#notesDesc').css('border', '1px solid #CCCCCC');
			$("#notesDescError").css('display', 'none');
        }
		
		
		if(chapterId == ''){
			error = 1;
		}
		
		if(error == 0) {
		document.getElementById("saveNotes").disabled = true;
			$.ajax({
				  method: "POST",
				  url: "/saveNotes",
				  data: {
				        chapterId: chapterId,
				        noteId: noteId,
				        notesTitle: encodeURI(notesTitle),
				        notesDesc: encodeURI(notesDesc) 
				  }
			})
			.always(function(data) {
				console.log(data.saveSuccess);
				document.getElementById("saveNotes").disabled = false;
				if(data.saveSuccess == true) {
					  if(noteId == 0){ 
					    alert("Notes saved successfully"); 
					  } else { 
					  	alert("Notes updated successfully"); 
					  }
					  
					  $("#noteId").val("");
					  $("#notesTitle").val("");
					  $("#notesDesc").val("");
					  var fetchSaveNotesUrl = "/fetchSavedNotes?chapterId=" + chapterId; 
					  $("#firstViewNotes").html("");
					  $("#firstViewNotes").load(fetchSaveNotesUrl + ' #content');
					  $("#saveNotes").text("Save");
				} else {
					alert("Failed to save Notes");
				}
			});
		}
		
	});
	
	$("#clearNotes").on("click", function() {
		$("#noteId").val("").focus();
		$("#notesTitle").val("").focus();
		$("#notesDesc").val("");
		$("#saveNotes").text("Save");
		$("#notesTitleError").html("");
		$("#notesDescError").html("");
		$('#notesTitle').css('border', '1px solid #CCCCCC');
		$('#notesDesc').css('border', '1px solid #CCCCCC');
	});
	
	$("body").on("click",".notesItemBlock",function(){
		$("#noteId").val($(this).find(".viewNoteId").text());
		$("#notesTitle").val($(this).find(".viewNoteTitle").text());
		$("#notesDesc").val($(this).find(".viewNoteDesc").html());
		$("#saveNotes").text("Update");
	});
	
	$("body").on("click",".delNote",function() {
		var chapterId = $("#chapterId").val();
		var noteId = $(this).find(".deleteNoteId").text();
//		console.log('Delete...',noteId);
		
		if(noteId != '') {
			$.ajax({
				  url: "/deleteNotes",
				  data: {
				        chapterId: chapterId,
				        noteId: noteId
				  }
			})
			.always(function(data) {
//				console.log(data.deleteSuccess);
				if(data.deleteSuccess == true) {
					  alert("Note deleted successfully");
					  $("#noteId").val("");
					  $("#notesTitle").val("");
					  $("#notesDesc").val("");
					  var subAlphasbetsURL = "/fetchSavedNotes?chapterId=" + chapterId; 
					  $("#firstViewNotes").html("");
					  $("#firstViewNotes").load(subAlphasbetsURL + ' #content');
				} else {
					  alert( "Failed to delete Note" );
				}
			});
		}
	});
	
	/* Highlight functionalities */
//	jQuery.fn.highlight = function (pat) {
//		function checkExit(node, pat, pos) {
//			   var match = false;
//			   var test = node.data.split(' ');
//			   var postion = (pos == 0) ? 0 : pos - 1;
//			   var first = node.data.substr(postion, 1).toUpperCase();
//
//			   var end = node.data.substr(pos + pat.length, 1).toUpperCase();
//			   var endSpecal = /^[a-zA-Z0-9- ]*$/.test(end);
//			   var startSpecal = /^[a-zA-Z0-9- ]*$/.test(first);
//			   if ((node.data.toUpperCase().startsWith(pat) && end == ' ') || (first == ' ' && !endSpecal) || (!startSpecal && end == ' ') || (first == ' ' && (end == ' ' || end == '')) || (first == ' ' && end == '.') || (first == ' ' && end == ',') ||
//			    (first == '(' && end == ')') ||
//			    (first == '{' && end == '}')
//			   ) {
//			    match = true;
//			   }
//			   if (node.data.toUpperCase() == pat) {
//			    match = true;
//			   }
//
//			   return match;
//		}
//
//
//		function innerHighlight(node, pat) {
//			var skip = 0;
//
//			if (node.nodeType == 3) {
//				var regex = new RegExp(pat, 'gi');
//
//				var result, indices = [];
//				while ((result = regex.exec(node.data.toUpperCase()))) {
//					indices.push(result.index);
//				}
//				var pos; // = node.data.toUpperCase().indexOf(pat);
//				indices.forEach(element => {
//					pos = element;
//					pos -= (node.data.substr(0, pos).toUpperCase().length - node.data.substr(0, pos).length);
//					if (pos >= 0 && checkExit(node, pat, pos)) {
//						//debugger;
//						var spannode = document.createElement('mark');
//						spannode.className = 'highlight';
//						var middlebit = node.splitText(pos);
//						var endbit = middlebit.splitText(pat.length);
//						var middleclone = middlebit.cloneNode(true);
//						spannode.appendChild(middleclone);
//						middlebit.parentNode.replaceChild(spannode, middlebit);
//						skip = 1;
//					}
//				});
//
//			} else if (node.nodeType == 1 && node.childNodes && !/(script|style)/i.test(node.tagName)) {
//				for (var i = 0; i < node.childNodes.length; ++i) {
//					i += innerHighlight(node.childNodes[i], pat);
//				}
//			}
//			return skip;
//		}
//		return this.length && pat && pat.length ? this.each(function () {
//			innerHighlight(this, pat.toUpperCase());
//		}) : this;
//	};

	jQuery.fn.removeHighlight = function () {
		return this.find(".highlight").each(function () {
			this.parentNode.firstChild.nodeName;
			with(this.parentNode) {
				replaceChild(this.firstChild, this);
				normalize();
			   }
		}).end();
		return this.find(".highlight").each(function () {
			this.parentNode.firstChild.nodeName;
			with(this.parentNode) {
				replaceChild(this.firstChild, this);
				normalize();
			}
		}).end();
	};
	
	// the input field
	var $input = $("#searchInChapter");
	var $searchField = $("#searchString");
	var $clearBtn = $("a[data-search='clear']");
	var $closeBtn = $("#closeSearch");
	var $prevBtn = $("a[data-search='prev']");
	var $nextBtn = $("a[data-search='next']");
	var $results;
	var currentClass = "current";
	var offsetTop = 80;
	var currentIndex = 0;

	/**
	 * Searches for the entered keyword in the
	 * specified context on input
	 */
	$input.on("click", function () {
		hightLightSearch();
	});
	
	/**
	 * Next and previous search jump to
	 */
	$nextBtn.add($prevBtn).on("click", function () {
		if ($results.length) {
			currentIndex += $(this).is($prevBtn) ? -1 : 1;
			if (currentIndex < 0) {
				currentIndex = $results.length - 1;
			}
			if (currentIndex > $results.length - 1) {
				currentIndex = 0;
			}
			jumpTo();
		}
	});

	/* Styling CSS Start*/
	$("#dayTheme").click(function(){
		document.getElementById('themeCSS').href = '../../../assets/css/extlib/reader/theme/light.css';
    });
	$("#sepiaTheme").click(function(){
		document.getElementById('themeCSS').href = '../../../assets/css/extlib/reader/theme/sepia.css';
    });
	$("#nightTheme").click(function(){
		document.getElementById('themeCSS').href = '../../../assets/css/extlib/reader/theme/dark.css';
    });
	
     $("#defaultStyle").click(function(){
	    	document.getElementById('fontStyleCSS').href = '../../../assets/css/extlib/reader/style/default.css';
	    });
     $("#fontStyle1").click(function(){
	    	document.getElementById('fontStyleCSS').href = '../../../assets/css/extlib/reader/style/style1.css';
	    });
     $("#fontStyle2").click(function(){
	    	document.getElementById('fontStyleCSS').href = '../../../assets/css/extlib/reader/style/style2.css';
	    });
    $("#fontStyle3").click(function(){
    	document.getElementById('fontStyleCSS').href = '../../../assets/css/extlib/reader/style/style3.css';
    });
    
    
    $("#smallSpace").click(function(){
    	document.getElementById('textSpacingCSS').href = '../../../assets/css/extlib/reader/text-spacing/small.css';
    });
	 $("#largeSpace").click(function(){
	    	document.getElementById('textSpacingCSS').href = '../../../assets/css/extlib/reader/text-spacing/large.css';
	    });
	 $("#mediumSpace").click(function(){
	    	document.getElementById('textSpacingCSS').href = '../../../assets/css/extlib/reader/text-spacing/normal.css';
	    });
	/* Styling CSS End*/

	function hightLightSearch() {
		var content = $("#XSLTViewAreaId");
		var searchCount=  $("#searchCount")
		var searchVal = $searchField.val();
		// $content.unmark({
		// 	done: function () {
		// 		$content.mark(searchVal, {
		// 			accuracy: {
		// 				value: "exactly",
		// 				limiters: [",", ".", "(", ")"]
		// 			},
		// 			done: function () {
		// 				$results = $content.find("mark");
		// 				currentIndex = 0;
		// 				jumpTo();
		// 			}
		// 		});
		// 	}
		// });
		content.removeHighlight();

		content.highlight(searchVal);
		$results = content.find(".highlight");
		if( $results.length<1){alert('No Result Found');}
		
		if($results.length == 0){
			searchCount.val(currentIndex +' | '+ $results.length);
		}else {
			searchCount.val(currentIndex+1+' | '+ $results.length);
		}
		
		
		currentIndex = 0;
		jumpTo();
	}

	/**
	 * Jumps to the element matching the currentIndex
	 */
	function jumpTo() {
		if ($results.length) {
			var position;
			var searchCount=  $("#searchCount");
			searchCount.val(currentIndex+1+' | '+ $results.length);
			var $current = $results.eq(currentIndex);
			$results.removeClass(currentClass);
			if ($current.length) {
				$current.addClass(currentClass);
				position = $current.offset().top - offsetTop;
				window.scrollTo(0, position);
			}
		}
	}

	function jumpToPage() {
		var position;
		var pageNo=  $("#jumpToPageNo").val();
		var $current = $("a[name='page"+pageNo+"']");
		if ($current.length) {
			position = $current.offset().top - offsetTop - 10;
			window.scrollTo(0, position);
		}else{
			alert('Page not found.');
		}
	}

	/**
	 * Clears the search
	 */
	$clearBtn.on("click", function () {
		var content = $(".fulltextData");
		content.removeHighlight();
		$searchField.val("").focus();
		$("#searchCount").val("");
	});

	$closeBtn.on("click", function () {
		var content = $(".fulltextData");
		content.removeHighlight();
		$searchField.val("").focus();
		$("#searchCount").val("");
	});
	

	$searchField.keypress(function (e) {
		var key = e.which;
		if (key == 13) // the enter key code
		{
			hightLightSearch();
		}
	});
	
	$('#main').attr("oncopy","return false");
	
	 highlightData();
	
	/* Annotation functionality */
	function highlightData() {
		var s = $("#XSLTViewAreaId").html();
	  
	    var item = $('#annotationData').val();
	    if (item) {
	      var jsonString = decodeURIComponent(item.replace(/\+/g, '%20'));
//	      console.log(jsonString);
	      item = JSON.parse(jsonString);
	  
	      for (var i = 0; i < item.length; i++) {
		    var nth = 0;
		    item[i].divId;
		    var replacewith = new RegExp(item[i].selectedText, 'g');
		    console.log(replacewith);
		    s = s.replace(replacewith, function (match, j, original) {
			var ntth = nth;
			nth++;
	  
			var id = 'high' + i
			var newNode = document.createElement("span");
			newNode.setAttribute("id", id);
				newNode.setAttribute("class", "highlight");
			newNode.textContent = match;
			return (ntth === item[i].divId) ? newNode.outerHTML : match;
		    });
	      }
		  $("#XSLTViewAreaId").html(s);
	    }
	  }
	function highlightPageData(selectedValue) {
		var item = selectedValue;
		if (item) {
		  var jsonString = decodeURIComponent(item.replace(/\+/g, '%20'));
		  item = JSON.parse(jsonString);
		  console.log(item);
		  var selectedValue = [];
		  for (var i = 0; i < item.length; i++) {
			  selectedValue.push(item[i].selectedText);
		  }
		}
		if(typeof selectedValue !== "undefined"){
			//$("body").highlight(selectedValue);
			$("body").annotationHighlight(selectedValue);
		}
		/*var s = $("#XSLTViewAreaId").html();
		console.log("selectedValue--->"+selectedValue);
	    var item = selectedValue;//$('#annotationData').val();
	    if (item) {
	      var jsonString = decodeURIComponent(item.replace(/\+/g, '%20'));
//	      console.log(jsonString);
	      item = JSON.parse(jsonString);
		  
	      for (var i = 0; i < item.length; i++) {
		    var nth = 0;
		    item[i].divId;
		    var replacewith = new RegExp(item[i].selectedText, 'g');
		    console.log(replacewith);
		    s = s.replace(replacewith, function (match, j, original) {
				var ntth = nth;
				nth++;
	
				var id = 'high' + i
				var newNode = document.createElement("span");
				newNode.setAttribute("id", id);
				newNode.setAttribute("class", "hightlight");
				newNode.textContent = match;
				return (ntth === item[i].divId) ? newNode.outerHTML : match;
		    });
	      }
		  $("#XSLTViewAreaId").html(s);
	    }*/
	  }
	  $('#removeTextSelection').on('click', function () {
	    getHTMLOfSelectionfoRemove();
	  })
	$('#textSelection').on('click', function () {
	    getHTMLOfSelection();
	  })
	  function getHTMLOfSelectionfoRemove() {
	    var range;
	    if (document.selection && document.selection.createRange) {
	      range = document.selection.createRange();
//	      console.log(range.htmlText);
	    } else if (window.getSelection) {
	      var selection = window.getSelection();
	      if (selection.rangeCount > 0) {
	        range = selection.getRangeAt(0);
	        var clonedSelection = range.cloneContents();
	        var div = document.createElement('span');
	        div.appendChild(clonedSelection);
		    removeAnnotation(div.textContent);
		   // console.log('div.textContent--->'+div.textContent);
	      } else {
	      }
	    } else {
//	      console.log('');
	    }
	  }
	  function getHTMLOfSelection() {
	    var range;
	    if (document.selection && document.selection.createRange) {
	      range = document.selection.createRange();
//	      console.log(range.htmlText);
	    } else if (window.getSelection) {
	      var selection = window.getSelection();
	      if (selection.rangeCount > 0) {
	        range = selection.getRangeAt(0);
	    var idd = highlightRange(range);
	        var clonedSelection = range.cloneContents();
	        var div = document.createElement('span');
	        div.appendChild(clonedSelection);
		    var count = findPostionInHTML(idd, div.textContent);
		    saveAnnotation(div.textContent, count);
	//	    console.log('selected sec,selected html:', div.innerHTML, '');
	      } else {
//	        console.log('');
	      }
	    } else {
//	      console.log('');
	    }
	  }

	  function findPostionInHTML(idd, word) {
		  $("#" + idd).html('12121')
		  var count = 0;
		  var a = $("#fulltext").text().split('12121');
		  $("#" + idd).html(word);
		  if (a && a[0]) {
		   
		    a = a[0].split(/\s+/);
		    for (var i = 0; i < a.length; i++) {
		      // if match found increase count 
		      if (word == a[i])
		    	  count++;
		    }
		  }
		  return count;
     }

	  function highlightRange(range) {
		var id = getNewID();
	    var newNode = document.createElement("span");
		newNode.setAttribute("id", id);
		newNode.setAttribute("class", "annotationHighlight");
	    range.surroundContents(newNode);
		return id;
	  }
	  
	  function getNewID() {
		  var elemLen = $(".annotationHighlight").length;
		  console.log("list ", elemLen);
		  return "high" + elemLen;
     }
	  
	  function saveAnnotation(text, count) {
//		console.log('sendDataToApi.........');
	    var url = "/saveAnnotation";
	    var chapterId = $('#chapterId').val();
	    $.post(url, 
    		{
	    	chapterId: chapterId,
		    	divId: count,
		        html: text
    		})
    		.always(function(data) {
//				console.log(data.saveSuccess);
				if(data.ajaxResponse !="Error") {
					highlightPageData(data.ajaxResponse);
					  alert("Annotation saved successfully");
				} else {
					  alert( "Failed to save Annotation" );
				}
	      });
	  }
	  function removeAnnotation(text, count) {
			console.log('sendDataToApi.........'+text+" : count-->"+count);
	/*		var spans = document.getElementsByClassName("hightlight");
	  
			for(i=0;i<spans.length;i++)
			{
				if(spans[i].innerHTML === text){
					$('span').removeAttr("hightlight");
				}
			  //alert(spans[i].innerHTML);
			}
			
			*/
		    var url = "/removeAnnotation";
		    var chapterId = $('#chapterId').val();
		    $.post(url, 
				{
			    	chapterId: chapterId,
			        html: text
				})
				.always(function(data) {
					console.log(data.ajaxResponse);
					if(data.ajaxResponse != "Empty" && data.ajaxResponse != "Error") {
						$("body").find('.annotationHighlight').removeClass();
						$("body").find('.highlight').removeClass();
						highlightPageData(data.ajaxResponse);
						  alert("Annotation Removed successfully");
						 // location.reload();
					} else if(data.ajaxResponse == "Empty"){
						  alert( "Please Select any highlighted annotation text first." );
					}else{
						 alert( "Annotation Removed Failed." );
					}
				});
		  }
});

//add/remove no scroll class to body
function toggleNoScroll(off) {
	//	test if already exist:
	var a = Array.prototype.indexOf.call(document.body.classList, 'no-scroll') + 1;
	//	remove if does exist, so as not to double up
	document.body.className = document.body.className.replace(' no-scroll', '');
	//	add only if off IS False OR off is empty & it did not previously exist (thus "toggle")
	if (off === false || (off !== true && !a))
		document.body.className += " no-scroll";
	return document.body.classList;
}
// run once
toggleNoScroll();
/*$(window).resize(function () {
	 $.fn.colorbox.resize({
	   height: "92%",
      width: "92%"
	 });
});*/
// mozfullscreenerror event handler
function errorHandler() {
	alert('mozfullscreenerror');
}
function zoomout(){

	console.log($("body").find("#sky").attr('src'));
//    var myImg = document.getElementById("sky");
//    var currWidth = myImg.clientWidth;
//    if(currWidth == 50){
//        alert("Maximum zoom-out level reached.");
//    } else{
//        myImg.style.width = (currWidth - 50) + "px";
//    }
}
document.documentElement.addEventListener('mozfullscreenerror', errorHandler, false);

window.toggleFullScreen = function() {
	if (!document.fullscreenElement && !document.mozFullScreenElement && !document.webkitFullscreenElement) {
		toggleNoScroll(true);
		if (document.documentElement.requestFullscreen)
			document.documentElement.requestFullscreen();
		else if (document.documentElement.mozRequestFullScreen)
			document.documentElement.mozRequestFullScreen();
		else if (document.documentElement.webkitRequestFullscreen)
			document.documentElement.webkitRequestFullscreen(Element.ALLOW_KEYBOARD_INPUT);
		$('.expandIcon > i').toggleClass('fa-expand fa-compress');
	} else {
		toggleNoScroll(false);
		$('.expandIcon > i').toggleClass('fa-compress fa-expand');
		if (document.cancelFullScreen)
			document.cancelFullScreen();
		else if (document.mozCancelFullScreen)
			document.mozCancelFullScreen();
		else if (document.webkitCancelFullScreen)
			document.webkitCancelFullScreen();
	}

}
