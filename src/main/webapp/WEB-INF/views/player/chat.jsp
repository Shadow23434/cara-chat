<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<div class="chat-sidebar" id="chatSidebar" aria-hidden="true">
    <div class="chat-header">
        <h2 class="chat-title">Chats</h2>
        <button type="button" class="chat-close" id="chatCloseBtn" title="Close" aria-label="Close">✕</button>
    </div>
    <form class="form" action="${pageContext.request.contextPath}/home" method="get" role="search" id="chatSearchForm">
        <input type="hidden" name="chat" value="open"/>
        <label for="q" class="sr-only">Search conversations</label>
        <input id="q" type="text" name="q" class="input" placeholder="Search by title..." value="${fn:escapeXml(param.q)}"/>
        <button class="chat-search-btn" type="submit">Search</button>
        <c:if test="${not empty param.q}">
            <a href="${pageContext.request.contextPath}/home?chat=open" class="chat-clear" title="Clear" aria-label="Clear">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                    <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
            </a>
        </c:if>
    </form>
    <div class="chat-list">
        <c:forEach var="conversation" items="${conversations}">
            <c:url var="convUrl" value="${pageContext.request.contextPath}/home">
                <c:param name="conversationId" value="${conversation.id}"/>
                <c:param name="chat" value="open"/>
            </c:url>
            <a class="chat-item" href="${convUrl}">
                <img class="chat-avatar" src="${empty conversation.imageUrl ? pageContext.request.contextPath.concat('/static/img/avatar.svg') : conversation.imageUrl}" alt="Avatar">
                <div class="chat-item-main">
                    <div class="chat-item-title">${conversation.title}</div>
                    <div class="chat-item-meta">
                        <c:choose>
                            <c:when test="${conversation.sender != null && conversation.sender.id == sessionScope.playerId}">You</c:when>
                            <c:otherwise>${conversation.sender != null ? conversation.sender.username : ''}</c:otherwise>
                        </c:choose>
                        <c:if test="${not empty conversation.lastMessage}">: ${conversation.lastMessage}</c:if>
                    </div>
                </div>
                <div class="chat-item-time">
                    <fmt:formatDate value="${conversation.lastMessageAtDate}" pattern="HH:mm dd/MM/yyyy"/>
                </div>
            </a>
        </c:forEach>
        <c:if test="${empty conversations}">
            <div class="chat-empty">No conversations found.</div>
        </c:if>
    </div>
</div>
