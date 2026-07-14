// JavaScript Document
$(document).ready(function() {
	
 	//code for star rating for news
	      $("#input-id2").rating({ 
	 			min:0,
	 			max:5,
	 			step:1,
	 			size:'xs',
	 			showCaption:false,
	 		    containerClass:'krajee-fa',
	 		    theme:'krajee-fa',
	 		    emptyStar:'<i class="fa fa-star-o"></i>',
	 		    filledStar:'<i class="fa fa-star"></i>' 
	 		 });
	 	
	      $(".redirectLogin").click(function(){
				var staticPath =$(s_path).val();
			      window.location.assign(staticPath);
		  });
	      
	      $(".rateme").click(function(){
	    		$text = $(this).data('id');
	    		$("#myModalStarLabel").html($text);
	    	});
	      
	       
	 		 $('#input-id2').on('rating.change', function(event, value,caption){
	 			 var n_id = $('#input_3').val();
	 			 $('#input-id2').rating('reset');
	 			 $.ajax({
	 				  url:"/saveNewsRating?nid="+ $('#input_3').val() + "&pid=" + $('#input_4').val() + "&rating=" + value, 
	 				  success:function(result){
	 					              if(result.loggedIn =='Y'){
	 					            	var htmll = '';
	 					      			if(result.avgRate==5){
	 					      				htmll='<div><label class="star-filled" ></label><label class="star-filled" ></label><label class="star-filled" ></label><label class="star-filled" ></label><label class="star-filled" ></label></div>';
	 					      			}
	 					      			if(result.avgRate==4){
	 					      				htmll='<div><label class="star-empty" ></label><label class="star-filled" ></label><label class="star-filled" ></label><label class="star-filled" ></label><label class="star-filled" ></label></div>';
	 					      			}
	 					      			if(result.avgRate==3){
	 					      				htmll='<div><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-filled" ></label><label class="star-filled" ></label><label class="star-filled" ></label></div>';
	 					      			}
	 					      			if(result.avgRate==2){
	 					      				htmll='<div><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-filled" ></label><label class="star-filled" ></label></div>';
	 					      			}
	 					      			if(result.avgRate==1){
	 					      				htmll='<div><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-filled" ></label></div>';
	 					      			}
	 					      			if(result.avgRate<1){
	 					      				htmll='<div><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-empty" ></label><label class="star-empty" ></label></div>';
	 					      			}
	 					            	  $('#alpha_' +  n_id).empty();
	 					            	  $('#avgRate_review_' +  n_id).empty();
	 					            	  $('#alpha_' +  n_id).html(htmll);
	 					            	  $('#avgRate_review_' +  n_id).html(result.review +' Review(s)')
	 					            	$( "#close_button" ).trigger( "click" );
	 								  } 
	 				                  if(result.loggedIn =='N'){ 
	 				                	  var staticPath =$(s_path).val();
	 								      window.location.assign(staticPath);
	 								  }
	 				             } 
	 			            }); 
	 		          });
	 		
	 		                  // End code for star rating for news
                  });
