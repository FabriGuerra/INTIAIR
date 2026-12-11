
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<fmt:setLocale value="es"/>
<fmt:setBundle basename="com.intiair.i18n.mensajes"/>
<fmt:message key="estado.titulo" var="tituloPagina"/>
<t:layout titulo="${tituloPagina}" modo="${sessionScope.usuario.admin ? 'admin' : 'pasajero'}" activo="estado" js="estado-vuelos.js">
<main class="${sessionScope.usuario.admin ? '' : 'page container'}">
  <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
    <div>
      <h1 class="mb-1"><fmt:message key="estado.titulo"/></h1>
      <p class="text-body-secondary mb-0"><fmt:message key="estado.subtitulo"/></p>
    </div>
    <div class="d-flex gap-2 align-items-center">
      <span class="small text-body-secondary" id="ev-hora"></span>
      <button type="button" class="btn btn-outline btn-sm" id="ev-actualizar"><fmt:message key="estado.actualizar"/></button>
    </div>
  </div>
 
  <div class="d-grid gap-3 mb-4" style="grid-template-columns:repeat(auto-fit,minmax(180px,1fr))" id="ev-resumen">
    <div class="p-3 bg-white border rounded-3 shadow-sm"><div class="small text-body-secondary text-uppercase">Programados</div><div class="fs-3 fw-bold" id="ev-n-prog">–</div></div>
    <div class="p-3 bg-white border rounded-3 shadow-sm"><div class="small text-body-secondary text-uppercase">Retrasados</div><div class="fs-3 fw-bold text-warning" id="ev-n-ret">–</div></div>
    <div class="p-3 bg-white border rounded-3 shadow-sm"><div class="small text-body-secondary text-uppercase">Ciudades</div><div class="fs-3 fw-bold" id="ev-n-ciu">–</div></div>
  </div>
 
  <div class="d-flex flex-wrap gap-2 mb-3">
    <fmt:message key="estado.filtrar" var="phFiltro"/>
    <input type="search" class="form-control" style="max-width:320px" id="ev-filtro" placeholder="${phFiltro}" aria-label="${phFiltro}">
    <select class="form-select" style="max-width:220px" id="ev-ciudad" aria-label="Ciudad"><option value="">Todas las ciudades</option></select>
  </div>
 
  <div id="ev-cargando" class="d-flex align-items-center gap-2 text-body-secondary py-4">
    <div class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></div><fmt:message key="estado.cargando"/>
  </div>
  <div id="ev-error" class="alert alert-error d-none" role="alert"><fmt:message key="estado.error"/></div>
  <div id="ev-vacio" class="alert alert-info d-none" role="status"><fmt:message key="estado.vacio"/></div>
 
  <div class="table-wrap table-responsive d-none" id="ev-tabla-wrap">
    <table class="table table-hover align-middle mb-0">
      <thead><tr><th>Vuelo</th><th>Ruta</th><th>Salida</th><th>Embarque</th><th>Puerta</th><th>Ocupación</th><th>Estado</th><th></th></tr></thead>
      <tbody id="ev-filas"></tbody>
    </table>
  </div>
 
  <div class="toast-container position-fixed bottom-0 end-0 p-3">
    <div id="ev-toast" class="toast" role="status" aria-live="polite" aria-atomic="true" data-bs-delay="2500">
      <div class="toast-body" id="ev-toast-texto"></div>
    </div>
  </div>
  <span class="d-none" id="ev-ctx" data-ctx="${ctx}" data-sesion="${not empty sessionScope.usuario}"
        data-actualizado="<fmt:message key='estado.actualizado'/>"></span>
</main>
</t:layout>
 