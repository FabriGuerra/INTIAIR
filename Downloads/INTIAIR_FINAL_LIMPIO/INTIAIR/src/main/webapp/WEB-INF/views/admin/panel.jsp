<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Panel de control" modo="admin" activo="panel" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>Panel de control</h1><p>Resumen operativo y comercial de INTI AIR.</p></div>
  <div class="row"><a class="btn btn-outline" href="${ctx}/admin/reportes"><svg class="i"><use href="#i-chart"/></svg>Reportes</a><a class="btn btn-gold" href="${ctx}/admin/vuelos"><svg class="i"><use href="#i-plus"/></svg>Programar vuelo</a></div></div>
 
<section class="kpis">
  <div class="kpi gold"><div class="ico"><svg class="i"><use href="#i-money"/></svg></div><div><b>S/ ${ia:money(k.ventasMes)}</b><span>Ventas del mes</span></div></div>
  <div class="kpi"><div class="ico"><svg class="i"><use href="#i-ticket"/></svg></div><div><b>${k.reservasHoy}</b><span>Tickets vendidos hoy</span></div></div>
  <div class="kpi green"><div class="ico"><svg class="i"><use href="#i-seat"/></svg></div><div><b>${k.ocupacionProx}%</b><span>Ocupación próximos 14 días</span></div></div>
  <div class="kpi"><div class="ico"><svg class="i"><use href="#i-plane"/></svg></div><div><b>${k.vuelosSemana}</b><span>Vuelos en los próximos 7 días</span></div></div>
  <div class="kpi"><div class="ico"><svg class="i"><use href="#i-check"/></svg></div><div><b>${k.checkinsPendientes}</b><span>Check-ins pendientes (48 h)</span></div></div>
  <div class="kpi"><div class="ico"><svg class="i"><use href="#i-users"/></svg></div><div><b>${k.pasajeros}</b><span>Pasajeros registrados</span></div></div>
  <div class="kpi red"><div class="ico"><svg class="i"><use href="#i-x"/></svg></div><div><b>${k.cancelaciones}</b><span>Cancelaciones (30 días)</span></div></div>
  <div class="kpi gold"><div class="ico"><svg class="i"><use href="#i-card"/></svg></div><div><b>S/ ${ia:money(k.ventasTotal)}</b><span>Ventas acumuladas</span></div></div>
</section>
 
<div class="grid-2">
  <section class="card"><div class="row between"><h2 style="margin:0">Ventas de los últimos 14 días</h2><span class="muted small-text">Soles (S/) por fecha de compra</span></div>
    <div class="chart mt" data-chart="area" data-labels="${etiquetas}" data-values="${valores}"></div></section>
  <section class="card"><h2>Rutas con más ingresos</h2>
    <div class="rank">
      <c:forEach var="r" items="${topRutas}" varStatus="s">
        <div class="it"><span class="n">${s.count}</span><div><b>${ia:iata(r.origen)} → ${ia:iata(r.destino)}</b><div class="muted small-text"><c:out value="${r.origen}"/> – <c:out value="${r.destino}"/> · ${r.tickets} tickets</div></div><b>S/ ${ia:money(r.ingresos)}</b></div>
      </c:forEach>
      <c:if test="${empty topRutas}"><p class="muted">Aún no hay ventas.</p></c:if>
    </div>
    <h3 class="mt" style="margin-top:1.5rem">Estado de la flota</h3>
    <div class="fleet"><div><b style="color:var(--ok)">${k.flota['Disponible']}</b><span class="muted small-text">Disponibles</span></div><div><b style="color:var(--warn)">${k.flota['En vuelo']}</b><span class="muted small-text">En vuelo</span></div><div><b style="color:var(--bad)">${k.flota['Mantenimiento']}</b><span class="muted small-text">Mantenimiento</span></div></div>
  </section>
</div>
 
<section class="card mb"><div class="row between"><h2 style="margin:0">Próximos vuelos</h2><a href="${ctx}/admin/vuelos" class="small-text">Ver programación completa →</a></div>
  <div class="table-wrap table-responsive mt"><table class="table table-hover align-middle"><thead><tr><th>Vuelo</th><th>Ruta</th><th>Salida</th><th>Aeronave</th><th>Ocupación</th><th>Estado</th><th></th></tr></thead><tbody>
    <c:forEach var="v" items="${proximos}">
      <tr><td><b>${v.codigo}</b></td><td>${ia:iata(v.origen)} → ${ia:iata(v.destino)}</td><td class="nowrap">${ia:dia(v.salida)} · ${ia:hora(v.salida)}</td><td><c:out value="${v.matricula}"/></td>
        <td style="min-width:150px"><div class="row" style="gap:.6rem;flex-wrap:nowrap"><div class="progress ocupacion grow" role="progressbar" aria-label="Ocupación" aria-valuenow="${v.ocupacion}" aria-valuemin="0" aria-valuemax="100"><div class="progress-bar ${v.ocupacion >= 80 ? 'bg-danger' : (v.ocupacion < 40 ? 'bg-info' : '')}" style="width:${v.ocupacion}%"></div></div><b class="small-text">${v.ocupacion}%</b></div></td>
        <td><span class="badge ${ia:badge(v.estadoVisible)}">${v.estadoVisible}</span></td><td><a class="btn btn-sm btn-ghost" data-bs-toggle="tooltip" title="Ver manifiesto" href="${ctx}/admin/pasajeros-vuelo?vueloId=${v.id}">Pasajeros</a></td></tr>
    </c:forEach></tbody></table></div></section>
 
<section class="card"><div class="row between"><h2 style="margin:0">Últimas reservas</h2><a href="${ctx}/admin/reservas" class="small-text">Ver todas →</a></div>
  <div class="table-wrap table-responsive mt"><table class="table table-hover align-middle"><thead><tr><th>Reserva</th><th>Pasajero</th><th>Vuelo</th><th>Asiento</th><th>Importe</th><th>Comprado</th></tr></thead><tbody>
    <c:forEach var="r" items="${recientes}">
      <tr><td><b>${r.pnr}</b></td><td><c:out value="${r.pasajeroNombre}"/></td><td>${r.codigoVuelo} · ${ia:iata(r.origen)}→${ia:iata(r.destino)}</td><td>${r.asiento}</td><td>S/ ${ia:money(r.total)}</td><td class="muted nowrap">${ia:fechaHora(r.fecha)}</td></tr>
    </c:forEach></tbody></table></div></section>
</t:layout>
 