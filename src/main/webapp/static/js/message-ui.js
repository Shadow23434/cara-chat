(function(){
  var sidebar = document.getElementById('chatSidebar');
  if(!sidebar) return;

  function scrollToLast(){
    var content = sidebar.querySelector('.chat-content');
    if(!content) return;
    var items = content.querySelectorAll('.message-item');
    if(items && items.length){
      try { items[items.length - 1].scrollIntoView({behavior: 'auto', block: 'end'}); } catch(e) {}
    }
    content.scrollTop = content.scrollHeight;
  }

  function bindImageLoadScroll(){
    var content = sidebar.querySelector('.chat-content');
    if(!content) return;
    var imgs = content.querySelectorAll('img');
    for(var i=0;i<imgs.length;i++){
      var img = imgs[i];
      if(!img.complete){ img.addEventListener('load', scrollToLast, { once: true }); }
    }
  }

  function focusInput(){
    var input = document.getElementById('msgContent');
    if(input){ try { input.focus(); } catch(e){} }
  }

  if(document.readyState === 'loading'){
    document.addEventListener('DOMContentLoaded', function(){
      setTimeout(scrollToLast, 0);
      bindImageLoadScroll();
      focusInput();
    });
  } else {
    setTimeout(scrollToLast, 0);
    bindImageLoadScroll();
    focusInput();
  }
})();

