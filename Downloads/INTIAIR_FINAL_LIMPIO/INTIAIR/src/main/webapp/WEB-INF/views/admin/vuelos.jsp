<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Programación de vuelos" modo="admin" activo="vuelos" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>Programación de vuelos</h1><p>Crea, edita, retrasa o cancela vuelos. Al cancelar se reembolsa a todos los pasajeros.</p></div>
  <button type="button" class="btn btn-gold" data-nuevo-vuelo><svg class="i"><use href="#i-plus"/></svg>Programar vuelo</button></div>
 
<form class="panel-form hidden" id="formVuelo" method="post" action="${ctx}/admin/vuelos">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" id="v-id" value="">
  <h2 id="formVueloTitulo">Programar vuelo</h2>
  <div class="form-grid">
    <div class="field"><label>Código de vuelo</label><input name="codigo" id="v-codigo" required maxlength="6" placeholder="IA123" style="text-transform:uppercase"></div>
    <div class="field"><label>Ruta</label><select name="rutaId" id="v-ruta" required><option value="">Selecciona…</option>
      <c:forEach var="r" items="${rutas}"><option value="${r.id}" data-dur="${r.duracion}" data-key="<c:out value='${r.origen}'/>|<c:out value='${r.destino}'/>"><c:out value="${r.codigo}"/> · <c:out value="${r.origen}"/> → <c:out value="${r.destino}"/></option></c:forEach></select></div>
    <div class="field"><label>Salida</label><input type="datetime-local" name="salida" id="v-salida" required></div>
    <div class="field"><label>Duración (min)</label><input type="number" name="duracion" id="v-duracion" min="20" max="1200" required></div>
    <div class="field"><label>Aeronave</label><select name="aeronaveId" id="v-aeronave" required><option value="">Selecciona…</option>
      <c:forEach var="a" items="${aeronaves}"><option value="${a.id}"><c:out value="${a.matricula}"/> · <c:out value="${a.modelo}"/> (${a.capacidad} asientos)</option></c:forEach></select></div>
    <div class="field"><label>Tarifa base (S/)</label><input type="number" step="0.01" min="1" max="20000" name="precio" id="v-precio" required></div>
    <div class="field"><label>Puerta</label><input name="puerta" id="v-puerta" maxlength="4" placeholder="A4"></div>
    <div class="field"><label>Terminal</label><input name="terminal" id="v-terminal" maxlength="3" placeholder="1"></div>
    <div class="field"><label>Estado</label><select name="estado" id="v-estado"><option>Programado</option><option>Retrasado</option></select></div>
  </div>
  <div class="row"><button class="btn btn-gold" type="submit">Guardar vuelo</button><button class="btn btn-ghost" type="button" data-cerrar-form>Cancelar</button></div>
</form>
 
<form class="toolbar" method="get" action="${ctx}/admin/vuelos">
  <div class="field"><label>Periodo</label><select name="periodo" data-autosubmit><option value="futuros" ${fPeriodo=='futuros'?'selected':''}>Próximos</option><option value="pasados" ${fPeriodo=='pasados'?'selected':''}>Pasados</option><option value="todos" ${fPeriodo=='todos'?'selected':''}>Todos</option></select></div>
  <div class="field"><label>Estado</label><select name="estado" data-autosubmit><option value="">Todos</option><option ${fEstado=='Programado'?'selected':''}>Programado</option><option ${fEstado=='Retrasado'?'selected':''}>Retrasado</option><option ${fEstado=='Cancelado'?'selected':''}>Cancelado</option></select></div>
</form>
 
<div class="table-wrap table-responsive"><table class="table table-hover align-middle"><thead><tr><th>Vuelo</th><th>Ruta</th><th>Salida</th><th>Aeronave</th><th>Tarifa</th><th>Ocupación</th><th>Estado</th><th></th></tr></thead><tbody>
<c:forEach var="v" items="${vuelos}">
  <tr><td><b>${v.codigo}</b></td>
    <td class="nowrap">${ia:iata(v.origen)} → ${ia:iata(v.destino)}<div class="muted small-text">${ia:duracion(v.duracionMin)}</div></td>
    <td class="nowrap">${ia:dia(v.salida)}<div class="muted small-text">${ia:hora(v.salida)} → ${ia:hora(v.llegada)}</div></td>
    <td><c:out value="${v.matricula}"/><div class="muted small-text"><c:out value="${v.modelo}"/> · Pta ${empty v.puerta ? '—' : v.puerta}<c:if test="${not empty v.terminal}"> · T${v.terminal}</c:if></div></td>
    <td class="nowrap">S/ ${ia:money(v.precio)}</td>
    <td style="min-width:140px"><div class="row" style="gap:.5rem;flex-wrap:nowrap"><div class="progress ocupacion grow" role="progressbar" aria-label="Ocupación" aria-valuenow="${v.ocupacion}" aria-valuemin="0" aria-valuemax="100"><div class="progress-bar ${v.ocupacion >= 80 ? 'bg-danger' : ''}" style="width:${v.ocupacion}%"></div></div><span class="small-text nowrap">${v.vendidos}/${v.capacidad}</span></div></td>
    <td><span class="badge ${ia:badge(v.estadoVisible)}">${v.estadoVisible}</span></td>
    <td><div class="inline">
      <c:if test="${v.estado != 'Cancelado'}">
      <button type="button" class="btn btn-sm btn-ghost" data-bs-toggle="tooltip" title="Editar vuelo" data-editar-vuelo
        data-id="${v.id}" data-codigo="${v.codigo}" data-ruta="${v.origen}|${v.destino}" data-salida="${ia:iso(v.salida)}" data-duracion="${v.duracionMin}"
        data-aeronave="${v.aeronaveId}" data-precio="${v.precio}" data-puerta="${v.puerta}" data-terminal="${v.terminal}" data-estado="${v.estado}"><svg class="i"><use href="#i-edit"/></svg></button>
      <form method="post" action="${ctx}/admin/vuelos" data-confirm="¿Cancelar el vuelo ${v.codigo}? Se reembolsará al 100 % a ${v.vendidos} pasajero(s). Esta acción no se puede deshacer.">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="cancelar"><input type="hidden" name="id" value="${v.id}">
        <button class="btn btn-sm btn-danger" type="submit">Cancelar</button></form></c:if>
      <a class="btn btn-sm btn-ghost" href="${ctx}/admin/pasajeros-vuelo?vueloId=${v.id}" data-bs-toggle="tooltip" title="Pasajeros"><svg class="i"><use href="#i-users"/></svg></a>
    </div></td></tr>
</c:forEach>
<c:if test="${empty vuelos}"><tr><td colspan="8" class="center muted" style="padding:2.5rem">No hay vuelos con estos filtros.</td></tr></c:if>
</tbody></table></div>
</t:layout>
 