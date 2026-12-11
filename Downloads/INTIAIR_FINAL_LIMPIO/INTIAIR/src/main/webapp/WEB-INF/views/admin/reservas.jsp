<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Reservas y tickets" modo="admin" activo="reservas" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>Reservas y tickets</h1><p>Busca por localizador, ticket, pasajero, correo o vuelo. Atención de mostrador.</p></div></div>
<form class="toolbar" method="get" action="${ctx}/admin/reservas">
  <div class="field grow" style="min-width:280px"><label>Buscar</label><input name="q" value="<c:out value='${q}'/>" placeholder="PNR, ticket, nombre, correo o código de vuelo"></div>
  <div class="field"><label>Estado</label><select name="estado" data-autosubmit><option value="">Todos</option><option ${fEstado=='Confirmada'?'selected':''}>Confirmada</option><option ${fEstado=='Cancelada'?'selected':''}>Cancelada</option><option ${fEstado=='Reembolsada'?'selected':''}>Reembolsada</option></select></div>
  <button class="btn" type="submit"><svg class="i"><use href="#i-search"/></svg>Buscar</button>
</form>
<p class="muted small-text">Mostrando ${fn:length(reservas)} resultado(s) (máx. 300).</p>
<div class="table-wrap table-responsive"><table class="table table-hover align-middle"><thead><tr><th>PNR</th><th>Pasajero</th><th>Vuelo</th><th>Salida</th><th>Asiento</th><th>Importe</th><th>Estado</th><th>Check-in</th><th></th></tr></thead><tbody>
<c:forEach var="r" items="${reservas}"><tr>
  <td><b>${r.pnr}</b><div class="muted small-text">${r.ticket}</div></td>
  <td><c:out value="${r.pasajeroNombre}"/><div class="muted small-text"><c:out value="${r.usuarioCorreo}"/></div></td>
  <td>${r.codigoVuelo}<div class="muted small-text">${ia:iata(r.origen)} → ${ia:iata(r.destino)}</div></td>
  <td class="nowrap">${ia:dia(r.salida)} · ${ia:hora(r.salida)}</td>
  <td>${empty r.asiento ? '—' : r.asiento}<div class="muted small-text">${r.claseNombre}</div></td>
  <td class="nowrap">S/ ${ia:money(r.total)}</td>
  <td><span class="badge ${ia:badge(r.estado)}">${r.estado}</span></td>
  <td><c:if test="${r.confirmada}"><span class="badge ${ia:badge(r.checkinEstado)}">${r.checkinEstado}</span></c:if></td>
  <td><c:if test="${r.confirmada && !r.pasado}"><div class="inline">
    <c:if test="${!r.checkinRealizado}"><form method="post" action="${ctx}/admin/reservas"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="checkin"><input type="hidden" name="reservaId" value="${r.id}"><input type="hidden" name="q" value="<c:out value='${q}'/>"><input type="hidden" name="estado" value="${fEstado}"><button class="btn btn-sm btn-ghost" type="submit">Check-in</button></form></c:if>
    <form method="post" action="${ctx}/admin/reservas" data-confirm="¿Cancelar el ticket ${r.ticket} de ${fn:escapeXml(r.pasajeroNombre)}? Se reembolsa el 100 %."><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="cancelar"><input type="hidden" name="reservaId" value="${r.id}"><input type="hidden" name="q" value="<c:out value='${q}'/>"><input type="hidden" name="estado" value="${fEstado}"><button class="btn btn-sm btn-danger" type="submit">Cancelar</button></form></div></c:if></td></tr></c:forEach>
<c:if test="${empty reservas}"><tr><td colspan="9" class="center muted" style="padding:2rem">Sin resultados.</td></tr></c:if>
</tbody></table></div>
</t:layout>
 