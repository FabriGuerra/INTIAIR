<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Reportes" modo="admin" activo="reportes" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>Reportes de ocupación y ventas</h1><p>Filtra por rango de fechas de salida y por ruta.</p></div></div>
<form class="toolbar" method="get" action="${ctx}/admin/reportes">
  <div class="field"><label>Desde</label><input type="date" name="desde" value="${desde}" required></div>
  <div class="field"><label>Hasta</label><input type="date" name="hasta" value="${hasta}" required></div>
  <div class="field"><label>Ruta</label><select name="ruta"><option value="">Todas</option>
    <c:forEach var="o" items="${rutasFiltro}"><option value="<c:out value='${o.clave}'/>" ${rutaElegida == o.clave ? 'selected' : ''}><c:out value="${o.nombre}"/></option></c:forEach></select></div>
  <button class="btn" type="submit">Aplicar</button>
  <button class="btn btn-outline" type="submit" name="export" value="csv"><svg class="i"><use href="#i-download"/></svg>Exportar CSV</button>
</form>

<section class="kpis">
  <div class="kpi"><div class="ico"><svg class="i"><use href="#i-plane"/></svg></div><div><b>${reporte.vuelosRealizados}</b><span>Vuelos con salida pasada</span></div></div>
  <div class="kpi green"><div class="ico"><svg class="i"><use href="#i-seat"/></svg></div><div><b>${reporte.ocupacionPromedio}%</b><span>Ocupación promedio</span></div></div>
  <div class="kpi"><div class="ico"><svg class="i"><use href="#i-ticket"/></svg></div><div><b><fmt:formatNumber value="${reporte.reservasConfirmadas}" maxFractionDigits="0"/></b><span>Tickets vendidos</span></div></div>
  <div class="kpi gold"><div class="ico"><svg class="i"><use href="#i-money"/></svg></div><div><b>S/ ${ia:money(reporte.ventasTotales)}</b><span>Ventas confirmadas</span></div></div>
</section>

<div class="grid-2">
  <section class="card"><h2>Ocupación por ruta</h2>
    <c:choose><c:when test="${not empty reporte.ocupacionPorRuta}">
      <div class="vbars"><c:forEach var="f" items="${reporte.ocupacionPorRuta}"><div class="vbar"><span class="val">${f.porcentaje}%</span><span class="fill" style="height:${f.porcentaje * 0.85}%"></span></div></c:forEach></div>
      <div class="vlabels"><c:forEach var="f" items="${reporte.ocupacionPorRuta}"><span title="<c:out value='${f.origen}'/> → <c:out value='${f.destino}'/>"><c:out value="${f.codigo}"/></span></c:forEach></div>
    </c:when><c:otherwise><p class="muted">No hay vuelos en el periodo seleccionado.</p></c:otherwise></c:choose>
  </section>
  <section class="card"><h2>Ventas por clase</h2>
    <div class="donut" id="sales-donut"><div class="donut-hole"><small>TOTAL</small><strong>S/ ${ia:money(reporte.ventasTotales)}</strong></div></div>
    <div class="legend-list"><c:forEach var="cl" items="${reporte.ventasPorClase}"><div class="row between reports-legend-item" data-class="${cl.clase}" data-value="${cl.importe}"><span><i></i><c:out value="${cl.nombre}"/></span><b>S/ ${ia:money(cl.importe)}</b></div></c:forEach></div>
  </section>
</div>
</t:layout>
