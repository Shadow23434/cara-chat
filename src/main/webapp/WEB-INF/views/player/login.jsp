<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/home.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/chat.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/message.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/login.css">
</head>
<body>
<div class="container">
    <div class="card login-card" style="grid-template-columns: 1fr;">
        <div class="login-header">
            <h1 class="title">Sign in</h1>
            <p class="subtitle login-subtitle">Enter your credentials to continue</p>
            <c:if test="${not empty requestScope.error}">
                <p class="info error-text">${requestScope.error}</p>
            </c:if>
        </div>
        <form class="form" action="${pageContext.request.contextPath}/login" method="post" autocomplete="off" style="padding:0; background:transparent; border:0; display:block;">
            <div class="form-fields">
                <div class="field">
                    <label for="username" class="field-label">Username <span class="required-mark">*</span></label>
                    <input id="username" name="username" type="text" class="input" placeholder="Enter your username" required autofocus value="${empty requestScope.username ? param.username : requestScope.username}">
                </div>

                <div class="field">
                    <label for="password" class="field-label">Password <span class="required-mark">*</span></label>
                    <input id="password" name="password" type="password" class="input" placeholder="Enter your password" required>
                </div>
            </div>

            <div class="actions">
                <button class="btn primary" type="submit">Sign in</button>
                <c:if test="${not empty sessionScope.playerId}">
                    <a class="btn secondary" href="${pageContext.request.contextPath}/home">Go to home</a>
                </c:if>
            </div>
        </form>
    </div>
</div>
</body>
</html>
