<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Home</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/home.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/chat.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/message.css">
</head>
<body>
<div class="layout">
    <div class="container">
        <div class="card">
            <div>
                <h1 class="title">Welcome to Caro Chat</h1>
                <p class="subtitle">Start a conversation and keep in touch with your friends.</p>
                <p class="info">Current user ID: ${sessionScope.playerId}</p>
            </div>
            <div>
                <c:set var="avatarUrl" value="${pageContext.request.contextPath}/static/img/avatar.svg"/>
                <c:if test="${not empty sessionScope.imageUrl}">
                    <c:set var="avatarUrl" value="${sessionScope.imageUrl}"/>
                </c:if>
                <div style="display:flex; align-items:center; gap:10px;">
                    <img class="chat-title-avatar" src="${avatarUrl}" alt="${sessionScope.username}" onerror="this.src='${pageContext.request.contextPath}/static/img/avatar.svg'"/>
                    <span style="font-weight:600; color:#111827;">${sessionScope.username}</span>
                    <form action="${pageContext.request.contextPath}/logout" method="post" style="margin:0">
                        <button class="btn" type="submit" title="Sign out">Sign out</button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <div class="actions">
        <button class="btn btn-chat" type="button" id="openChatBtn">Open Chat</button>
    </div>

    <c:choose>
        <c:when test="${not empty param.conversationId}">
            <jsp:include page="/messages">
                <jsp:param name="include" value="true"/>
                <jsp:param name="conversationId" value="${param.conversationId}"/>
            </jsp:include>
        </c:when>
        <c:otherwise>
            <jsp:include page="/chat">
                <jsp:param name="include" value="true"/>
                <jsp:param name="q" value="${param.q}"/>
            </jsp:include>
        </c:otherwise>
    </c:choose>
</div>
<script>
(function(){
  const sidebar = document.getElementById('chatSidebar');
  const openBtn = document.getElementById('openChatBtn');
  const closeBtn = document.getElementById('chatCloseBtn');
  const params = new URLSearchParams(window.location.search);

  function open(){ if(sidebar){ sidebar.classList.add('open'); sidebar.setAttribute('aria-hidden','false'); } }
  function close(){ if(sidebar){ sidebar.classList.remove('open'); sidebar.setAttribute('aria-hidden','true'); } }

  if(openBtn) openBtn.addEventListener('click', open);
  if(closeBtn) closeBtn.addEventListener('click', function(){
      close();
      try{
        const url = new URL(window.location);
        url.searchParams.delete('chat');
        url.searchParams.delete('q');
        url.searchParams.delete('conversationId');
        window.history.replaceState({}, '', url);
      }catch(e){}
  });

  if(params.get('chat') === 'open' || params.has('conversationId')){ open(); }
})();
</script>
</body>
</html>
