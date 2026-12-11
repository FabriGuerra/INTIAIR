<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Pasajeros por vuelo" modo="admin" activo="pasajeros" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>Lista de pasajeros por vuelo</h1><p>Manifiesto y atención de mostrador. El pasajero hace su check-in online desde “Mis viajes”; aquí solo se registra el check-in presencial o se corrige.</p></div></div>
<form class="toolbar" method="get" action="${ctx}/admin/pasajeros-vuelo">
  <div class="field" style="max-width:180px"><label>Fecha</label><input type="date" name="fecha" value="${param.fecha}"></div>
  <div class="field grow" style="min-width:280px"><label>Vuelo</label><select name="vueloId"><option value="">— Selecciona un vuelo —</option>
    <c:forEach var="v" items="${listaVuelos}"><option value="${v.id}" ${param.vueloId == v.id ? 'selected' : ''}>[${v.codigo}] ${ia:iata(v.origen)} → ${ia:iata(v.destino)} · ${ia:fechaHora(v.salida)}</option></c:forEach></select></div>
  <button class="btn" type="submit"><svg class="i"><use href="#i-search"/></svg>Consultar</button>
  <button class="btn btn-outline" type="submit" name="export" value="csv"><svg class="i"><use href="#i-download"/></svg>Descargar CSV</button>
</form>
 
<c:if test="${not empty vueloSeleccionado}">
<section class="card">
  <div class="row between mb" style="border-bottom:1px solid var(--line);padding-bottom:1rem">
    <div><h2 style="margin:0">Vuelo ${vueloSeleccionado.codigo} · ${ia:iata(vueloSeleccionado.origen)} → ${ia:iata(vueloSeleccionado.destino)}</h2>
      <span class="muted">${ia:fechaLarga(vueloSeleccionado.salida)} · ${ia:hora(vueloSeleccionado.salida)} · <c:out value="${vueloSeleccionado.matricula}"/> · <span class="badge ${ia:badge(vueloSeleccionado.estadoVisible)}">${vueloSeleccionado.estadoVisible}</span></span></div>
    <div class="row"><span class="badge info"><b>${totalPasajeros}</b> / ${vueloSeleccionado.capacidad} pasajeros</span><span class="badge ok">${totalCheckin} con check-in</span>
      <button type="button" class="btn btn-sm btn-outline" data-print><svg class="i"><use href="#i-print"/></svg>Imprimir</button></div>
  </div>
  <div class="table-wrap table-responsive"><table class="table table-hover align-middle"><thead><tr><th>N.º</th><th>Pasajero</th><th>Documento</th><th>Clase</th><th>Asiento</th><th>Reserva</th><th>Check-in</th></tr></thead><tbody>
  <c:forEach var="p" items="${listaPasajeros}" varStatus="s"><tr>
    <td class="muted">${s.count}</td><td><b><c:out value="${p.pasajeroNombre}"/></b></td>
    <td><c:choose><c:when test="${not empty p.pasajeroDocumento}"><c:out value="${p.pasajeroDocumento}"/></c:when><c:otherwise>
      <form method="post" action="${ctx}/admin/pasajeros-vuelo" class="inline"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="documento"><input type="hidden" name="reservaId" value="${p.id}"><input type="hidden" name="vueloId" value="${param.vueloId}"><input type="hidden" name="fecha" value="${param.fecha}">
        <input name="documento" pattern="[A-Za-z0-9]{6,12}" maxlength="12" placeholder="DNI" required style="width:110px"><button class="btn btn-sm btn-ghost" type="submit">Guardar</button></form></c:otherwise></c:choose></td>
    <td>${p.claseNombre}</td><td><b>${p.asiento}</b></td><td>${p.pnr}</td>
    <td><form method="post" action="${ctx}/admin/pasajeros-vuelo" class="inline"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="checkin"><input type="hidden" name="reservaId" value="${p.id}"><input type="hidden" name="vueloId" value="${param.vueloId}"><input type="hidden" name="fecha" value="${param.fecha}">
      <select name="estado"><option ${p.checkinEstado=='Pendiente'?'selected':''}>Pendiente</option><option ${p.checkinEstado=='Realizado'?'selected':''}>Realizado</option></select><button class="btn btn-sm btn-ghost" type="submit">Guardar</button></form></td></tr></c:forEach>
  <c:if test="${empty listaPasajeros}"><tr><td colspan="7" class="center muted" style="padding:2rem">No hay pasajeros registrados para este vuelo.</td></tr></c:if>
  </tbody></table></div>
  <p class="muted small-text" style="margin:1rem 0 0">Ordenado alfabéticamente. Solo se listan tickets confirmados.</p>
</section>
</c:if>
</t:layout>
 