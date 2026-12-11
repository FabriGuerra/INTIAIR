<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Flota y rutas" modo="admin" activo="${seccion}" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>${seccion == 'rutas' ? 'Rutas' : 'Flota de aeronaves'}</h1><p>${seccion == 'rutas' ? 'Red de rutas operadas y su duración estimada.' : 'Administra la flota disponible. La capacidad define el mapa de asientos.'}</p></div>
  <button type="button" class="btn btn-gold" data-nuevo="${seccion == 'rutas' ? 'form-ruta' : 'form-aeronave'}"><svg class="i"><use href="#i-plus"/></svg>${seccion == 'rutas' ? 'Nueva ruta' : 'Nueva aeronave'}</button></div>
 
<c:if test="${seccion == 'aeronaves'}">
<form id="form-aeronave" class="panel-form hidden" method="post" action="${ctx}/admin/aeronaves-rutas">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="tipo" value="aeronave"><input type="hidden" name="id" id="air-id">
  <h2>Registrar / editar aeronave</h2>
  <div class="form-grid">
    <div class="field"><label>Matrícula</label><input name="matricula" id="air-matricula" maxlength="30" required placeholder="OB-2107"></div>
    <div class="field"><label>Modelo</label><input name="modelo" id="air-modelo" maxlength="100" required placeholder="Airbus A320"></div>
    <div class="field"><label>Capacidad (asientos)</label><input type="number" name="capacidad" id="air-capacidad" min="6" max="600" step="6" required><div class="hint">Múltiplo de 6 (filas de 6 asientos)</div></div>
    <div class="field"><label>Estado</label><select name="estado" id="air-estado"><option>Disponible</option><option>En vuelo</option><option>Mantenimiento</option></select></div>
  </div>
  <div class="row"><button class="btn btn-gold" type="submit">Guardar aeronave</button><button class="btn btn-ghost" type="button" data-cerrar-form>Cancelar</button></div>
</form>
<div class="table-wrap table-responsive"><table class="table table-hover align-middle"><thead><tr><th>Matrícula</th><th>Modelo</th><th>Capacidad</th><th>Filas</th><th>Vuelos próximos</th><th>Estado</th><th></th></tr></thead><tbody>
<c:forEach var="a" items="${aeronaves}"><tr>
  <td><b><c:out value="${a.matricula}"/></b></td><td><c:out value="${a.modelo}"/></td><td>${a.capacidad} asientos</td><td>${a.capacidad / 6}</td><td>${a.proximos}</td>
  <td><span class="badge ${ia:badge(a.estado)}"><c:out value="${a.estado}"/></span></td>
  <td><button type="button" class="btn btn-sm btn-ghost" data-edit-air data-id="${a.id}" data-matricula="<c:out value='${a.matricula}'/>" data-modelo="<c:out value='${a.modelo}'/>" data-capacidad="${a.capacidad}" data-estado="${a.estado}"><svg class="i"><use href="#i-edit"/></svg>Editar</button></td></tr></c:forEach>
</tbody></table></div>
</c:if>
 
<c:if test="${seccion == 'rutas'}">
<form id="form-ruta" class="panel-form hidden" method="post" action="${ctx}/admin/aeronaves-rutas">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="tipo" value="ruta"><input type="hidden" name="id" id="route-id">
  <h2>Registrar / editar ruta</h2>
  <div class="form-grid">
    <div class="field"><label>Origen</label><select name="origen" id="route-origen" required><option value="">Selecciona…</option>
      <c:forEach var="ap" items="${aeropuertos}"><option value="<c:out value='${ap.ciudad}'/>"><c:out value="${ap.ciudad}"/> (${ap.iata})</option></c:forEach></select></div>
    <div class="field"><label>Destino</label><select name="destino" id="route-destino" required><option value="">Selecciona…</option>
      <c:forEach var="ap" items="${aeropuertos}"><option value="<c:out value='${ap.ciudad}'/>"><c:out value="${ap.ciudad}"/> (${ap.iata})</option></c:forEach></select></div>
    <div class="field"><label>Código</label><input name="codigo" id="route-codigo" maxlength="20" placeholder="Automático (LIM-CUZ)"></div>
    <div class="field"><label>Duración (min)</label><input type="number" name="duracion" id="route-duracion" min="20" max="1200" required></div>
    <div class="field"><label>Estado</label><select name="estado" id="route-estado"><option>Activa</option><option>Inactiva</option></select></div>
  </div>
  <div class="row"><button class="btn btn-gold" type="submit">Guardar ruta</button><button class="btn btn-ghost" type="button" data-cerrar-form>Cancelar</button></div>
</form>
<div class="table-wrap table-responsive"><table class="table table-hover align-middle"><thead><tr><th>Código</th><th>Origen</th><th>Destino</th><th>Duración</th><th>Estado</th><th></th></tr></thead><tbody>
<c:forEach var="r" items="${rutas}"><tr>
  <td><b><c:out value="${r.codigo}"/></b></td><td><c:out value="${r.origen}"/> (${ia:iata(r.origen)})</td><td><c:out value="${r.destino}"/> (${ia:iata(r.destino)})</td><td>${ia:duracion(r.duracion_min)}</td>
  <td><span class="badge ${ia:badge(r.estado)}"><c:out value="${r.estado}"/></span></td>
  <td><button type="button" class="btn btn-sm btn-ghost" data-edit-route data-id="${r.id}" data-codigo="<c:out value='${r.codigo}'/>" data-origen="<c:out value='${r.origen}'/>" data-destino="<c:out value='${r.destino}'/>" data-duracion="${r.duracion_min}" data-estado="${r.estado}"><svg class="i"><use href="#i-edit"/></svg>Editar</button></td></tr></c:forEach>
</tbody></table></div>
</c:if>
</t:layout>
 