<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="next" description="destino interno tras iniciar sesión" %>
<%@ attribute name="texto" description="texto separador" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<c:if test="${not empty googleClientId}">
<div class="or-sep"><span><c:out value="${empty texto ? 'o continúa con' : texto}"/></span></div>
<div id="google-box" class="google-box" data-client-id="<c:out value='${googleClientId}'/>" data-url="${ctx}/login/google" data-csrf="<c:out value='${sessionScope.csrf}'/>" data-next="<c:out value='${next}'/>"></div>
<div id="google-error" class="alert alert-error hidden" role="alert" style="margin:.8rem 0 0"><span></span></div>
<script src="https://accounts.google.com/gsi/client" async defer></script>
<script src="${ctx}/js/google-login.js?v=2.0" defer></script>
</c:if>
