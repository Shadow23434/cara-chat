(function(){
  var sidebar = document.getElementById('chatSidebar');
  if (!sidebar) return;
  var convId = parseInt(sidebar.getAttribute('data-conversation-id'), 10);
  var currentUserId = parseInt(sidebar.getAttribute('data-current-user-id'), 10);
  var ctx = sidebar.getAttribute('data-context-path') || '';

  var contentEl = sidebar.querySelector('.chat-content');
  var form = sidebar.querySelector('.form');
  var input = document.getElementById('msgContent');

  function appendMine(text, createdAtISO){
    var wrap = document.createElement('div');
    wrap.className = 'message-item mine';
    var msg = document.createElement('div');
    msg.className = 'msg mine';
    var txt = document.createElement('div');
    txt.className = 'text';
    txt.textContent = text;
    var ts = document.createElement('span');
    ts.className = 'timestamp';
    ts.textContent = formatTime(createdAtISO);
    msg.appendChild(txt);
    msg.appendChild(ts);
    wrap.appendChild(msg);
    contentEl.appendChild(wrap);
  }

  function appendTheirs(username, avatar, text, createdAtISO){
    var wrap = document.createElement('div');
    wrap.className = 'message-item theirs';
    var row = document.createElement('div');
    row.className = 'message-row';
    var img = document.createElement('img');
    img.className = 'msg-avatar';
    img.alt = username || 'User';
    img.src = (avatar && avatar.length) ? avatar : (ctx + '/static/img/avatar.svg');
    var msg = document.createElement('div');
    msg.className = 'msg theirs';
    var name = document.createElement('div');
    name.className = 'msg-username';
    name.textContent = username || 'Unknown';
    var txt = document.createElement('div');
    txt.className = 'text';
    txt.textContent = text;
    var ts = document.createElement('span');
    ts.className = 'timestamp';
    ts.textContent = formatTime(createdAtISO);
    msg.appendChild(name);
    msg.appendChild(txt);
    msg.appendChild(ts);
    row.appendChild(img);
    row.appendChild(msg);
    wrap.appendChild(row);
    contentEl.appendChild(wrap);
  }

  function formatTime(iso){
    try{
      var d = new Date(iso);
      var dd = (d.getDate()<10?'0':'') + d.getDate();
      var mm = (d.getMonth()+1<10?'0':'') + (d.getMonth()+1);
      var hh = (d.getHours()<10?'0':'') + d.getHours();
      var mi = (d.getMinutes()<10?'0':'') + d.getMinutes();
      return hh + ':' + mi + ' ' + dd + '/' + mm + '/' + d.getFullYear();
    }catch(e){ return ''; }
  }

  function scrollToLast(){
    try{ var items = contentEl.querySelectorAll('.message-item'); if(items.length) items[items.length-1].scrollIntoView({behavior:'smooth',block:'end'}); }catch(e){}
    contentEl.scrollTop = contentEl.scrollHeight;
  }

  var wsScheme = (location.protocol === 'https:') ? 'wss://' : 'ws://';
  var wsUrl = wsScheme + location.host + ctx + '/ws/' + convId;

  if (!window._chatWS) {
    try {
      var ws = new WebSocket(wsUrl);
      window._chatWS = ws;
      ws.addEventListener('open', function(){ /* ready */ });
      ws.addEventListener('message', function(ev){
        try{
          var data = JSON.parse(ev.data);
          if (data && data.type === 'message' && data.conversationId === convId) {
            if (data.senderId === currentUserId) {
              appendMine(data.content, data.createdAt);
            } else {
              appendTheirs(data.senderUsername, data.senderImageUrl, data.content, data.createdAt);
            }
            scrollToLast();
          }
        }catch(e){}
      });
      ws.addEventListener('close', function(){ /* closed */ });
      ws.addEventListener('error', function(){ /* ignore */ });
    } catch(e) {
      console.warn('WebSocket init failed', e);
    }
  }

  if (form) {
    form.addEventListener('submit', function(e){
      var text = input && input.value ? input.value.trim() : '';
      if (!text) return; // let required attribute handle empty
      var ws = window._chatWS;
      if (ws && ws.readyState === 1) { // OPEN
        e.preventDefault();
        try { ws.send(JSON.stringify({ type: 'message', content: text })); } catch(err) {}
        input.value = '';
        input.focus();
      } else {
        // Fallback: submit normally to servlet which persists then redirects
      }
    });
  }
})();

