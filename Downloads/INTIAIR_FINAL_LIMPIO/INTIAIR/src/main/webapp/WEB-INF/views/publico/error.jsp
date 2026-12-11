<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="${tituloError}" modo="${empty sessionScope.usuario ? 'publico' : 'pasajero'}">
<main class="page"><div class="error-page"><div>
  <div class="num">${codigoError}</div>
  <h1><c:out value="${tituloError}"/></h1>
  <p class="muted" style="max-width:460px;margin:0 auto 1.5rem"><c:out value="${textoError}"/></p>
  <c:if test="${codigoError == 500}"><p class="muted small-text">Código de incidente: <b>${incidente}</b></p></c:if>
  <c:if test="${not empty detalleError}"><div class="card flat" style="text-align:left;max-width:720px;margin:0 auto 1.5rem;border-color:#F3C2C9"><b>Detalle técnico (solo visible para administradores)</b>
    <p class="small-text muted" style="margin:.3rem 0">Página: <c:out value="${rutaError}"/></p><pre style="white-space:pre-wrap;font-size:.8rem;margin:0"><c:out value="${detalleError}"/></pre></div></c:if>
  <a class="btn btn-gold" href="${ctx}/">Volver al inicio</a>
  <c:if test="${not empty sessionScope.usuario && sessionScope.usuario.admin}"><a class="btn btn-outline" href="${ctx}/admin/panel">Panel de administración</a></c:if>
</div></div></main>
</t:layout>
