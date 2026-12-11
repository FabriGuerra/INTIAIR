<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ia" uri="http://intiair.com/tags" %>
<%@ attribute name="u" required="true" type="com.intiair.dto.UsuarioDTO" description="usuario cuyo avatar se dibuja" %>
<%@ attribute name="tam" description="tamaño en píxeles (por defecto 32)" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:choose>
  <c:when test="${u.tieneFoto}"><img class="avatar" src="${ctx}/foto?id=${u.id}&amp;v=${u.fotoVer}" alt=""<c:if test="${not empty tam}"> style="width:${tam}px;height:${tam}px"</c:if>></c:when>
  <c:otherwise><span class="avatar"<c:if test="${not empty tam}"> style="width:${tam}px;height:${tam}px;font-size:${tam / 2.6}px"</c:if>>${ia:iniciales(u.nombre)}</span></c:otherwise>
</c:choose>
