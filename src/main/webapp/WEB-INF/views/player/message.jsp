<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<div class="chat-sidebar open" id="chatSidebar" aria-hidden="false"
     data-conversation-id="${conversationId}"
     data-current-user-id="${currentUserId}"
     data-context-path="${pageContext.request.contextPath}">
    <div class="chat-header">
        <a href="${pageContext.request.contextPath}/home?chat=open" id="chatCloseBtn" title="Back" aria-label="Back" class="chat-back">
            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><polyline points="15 18 9 12 15 6"/><path d="M20 12H9"/></svg>
        </a>
        <img src="${empty conversationImage ? pageContext.request.contextPath.concat('/static/img/avatar.svg') : conversationImage}" alt="Avatar" class="chat-title-avatar">
        <h2 class="chat-title chat-title--sm">${conversationTitle}</h2>
        <span class="ml-auto"></span>
    </div>
    <div class="chat-content">
        <c:if test="${empty messages}">
            <p class="text-muted">No messages yet. Say hello</p>
        </c:if>
        <c:forEach var="msg" items="${messages}">
            <c:choose>
                <c:when test="${msg.sender.id == currentUserId}">
                    <div class="message-item mine">
                        <div class="msg mine">
                            <div class="text">${msg.content}</div>
                            <span class="timestamp"><fmt:formatDate value="${msg.createdAtDate}" pattern="HH:mm dd/MM/yyyy"/></span>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="message-item theirs">
                        <div class="message-row">
                            <img class="msg-avatar" src="${empty msg.sender.imageUrl ? pageContext.request.contextPath.concat('/static/img/avatar.svg') : msg.sender.imageUrl}" alt="${msg.sender.username}">
                            <div class="msg theirs">
                                <div class="msg-username">${msg.sender.username}</div>
                                <div class="text">${msg.content}</div>
                                <span class="timestamp"><fmt:formatDate value="${msg.createdAtDate}" pattern="HH:mm dd/MM/yyyy"/></span>
                            </div>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:forEach>
    </div>
    <form class="form" action="${pageContext.request.contextPath}/messages" method="post" autocomplete="off">
        <input type="hidden" name="conversationId" value="${conversationId}">
        <label for="msgContent" class="sr-only">Message</label>
        <input id="msgContent" class="input" type="text" name="content" placeholder="Write your message..." required>
        <button class="btn" type="submit">Send</button>
    </form>
</div>
<script src="${pageContext.request.contextPath}/static/js/message-ui.js"></script>
<script src="${pageContext.request.contextPath}/static/js/message-ws.js"></script>
