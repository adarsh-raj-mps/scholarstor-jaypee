// JavaScript Document

$(document).ready(function() {
	// Function for home page banner
	$('.flexslider').flexslider({
		animation : "slide",
		directionNav: false
	});
	$('.flexslider_journal').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: false,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	
	$('.flexslider_news').flexslider({
		 animation: "slide",
		    slideshow: false,
		    animationLoop: false,
		    directionNav: false,
		    controlNav: false,
		    //minItems: 1,
		    // maxItems: 3,
		    //itemWidth:290
		    //itemMargin: 40,
		    //itemWidth: 190,
	        minItems: getGridSize(), // use function to pull in initial value
	        maxItems: getGridSize()
	});
	
	$('.flexslider_relatedbooks').flexslider({
	    animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: false,
	    controlNav: false,
	  minItems: 1,
	    maxItems: 5,
	    //itemWidth:290
	    itemMargin: 35,
	    itemWidth: 190,
       // minItems: getGridSize(), // use function to pull in initial value
        //maxItems: getGridSize()
	});
	
	
	$('.flexslider_books').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: false,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
	});
	
	
	
	
	$('.flexslider_featured').flexslider({
	    animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: false,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    itemWidth:290,
	    //itemMargin: 40,
	    //itemWidth: 190,
	    minItems: 1, // use function to pull in initial value
        maxItems: getGridSize()
	});
	
	$('.newReleasesVideos').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: true,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    //itemMargin: 40,
	    itemWidth: 185,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	
	$('.prev').on('click', function(){
	    $('.newReleasesVideos').flexslider('prev');
	    return false;
	});

	$('.next').on('click', function(){
	    $('.newReleasesVideos').flexslider('next');
	    return false;
	});
	
	
	$('.mostViewedVideos').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: true,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    //itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	
	$('.prev').on('click', function(){
	    $('.mostViewedVideos').flexslider('prev');
	    return false;
	});

	$('.next').on('click', function(){
	    $('.mostViewedVideos').flexslider('next');
	    return false;
	});
	
	
	$('.relatedBooksVideos').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: true,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    //itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	
	$('.prev').on('click', function(){
	    $('.relatedBooksVideos').flexslider('prev');
	    return false;
	});

	$('.next').on('click', function(){
	    $('.relatedBooksVideos').flexslider('next');
	    return false;
	});
	
	
	
	$('.relatedAtlasVideos').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: true,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    //itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	
	$('.prev').on('click', function(){
	    $('.relatedAtlasVideos').flexslider('prev');
	    return false;
	});

	$('.next').on('click', function(){
	    $('.relatedAtlasVideos').flexslider('next');
	    return false;
	});
	
	
	$('.latestVideos').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: true,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    //itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	$('.allVideos').flexslider({
		animation: "slide",
	    slideshow: false,
	    animationLoop: false,
	    directionNav: true,
	    controlNav: false,
	    //minItems: 1,
	    // maxItems: 3,
	    //itemWidth:290
	    //itemMargin: 40,
	    itemWidth: 246,
        minItems: getGridSize(), // use function to pull in initial value
        maxItems: getGridSize()
        
	});
	
	$('.prev').on('click', function(){
	    $('.latestVideos').flexslider('prev');
	    return false;
	});

	$('.next').on('click', function(){
	    $('.latestVideos').flexslider('next');
	    return false;
	});
	
	$('.prev').on('click', function(){
	    $('.flexslider_journal').flexslider('prev');
	    return false;
	});

	$('.next').on('click', function(){
	    $('.flexslider_journal').flexslider('next');
	    return false;
	});
	
	$('.bookprev').on('click', function(){
	    $('.flexslider_books').flexslider('prev');
	    return false;
	});

	$('.booknext').on('click', function(){
	    $('.flexslider_books').flexslider('next');
	    return false;
	});
	
	$('.rltbookprev').on('click', function(){
	    $('.flexslider_relatedbooks').flexslider('prev');
	    return false;
	});

	$('.rltbooknext').on('click', function(){
	    $('.flexslider_relatedbooks').flexslider('next');
	    return false;
	});
	
	$('.newsprev').on('click', function(){
	    $('.flexslider_news').flexslider('prev');
	    return false;
	});

	$('.newsnext').on('click', function(){
	    $('.flexslider_news').flexslider('next');
	    return false;
	});
	
	$('.featuredprev').on('click', function(){
	    $('.flexslider_featured').flexslider('prev');
	    return false;
	});

	$('.featurednext').on('click', function(){
	    $('.flexslider_featured').flexslider('next');
	    return false;
	});
		
	// END Function for home page banner
});

function getGridSize() {
    return (window.innerWidth < 481) ? 1 :
           (window.innerWidth <= 991) ? 2 : 4;
}

window.resize = function() {
    var gridSize = getGridSize();
    $('.flexslider_journal').flexslider.vars.minItems = gridSize;
    $('.flexslider_journal').flexslider.vars.maxItems = gridSize;
    $('.flexslider_books').flexslider.vars.minItems = gridSize;
    $('.flexslider_books').flexslider.vars.maxItems = gridSize;
};

