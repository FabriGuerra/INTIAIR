<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Mis viajes" modo="pasajero" activo="historial">
<main class="page container">
  <div class="page-head"><div><h1>Mis viajes</h1><p>Tus reservas, check-in y pases de abordar.</p></div>
    <a class="btn btn-gold" href="${ctx}/vuelos"><svg class="i"><use href="#i-plus"/></svg>Nueva reserva</a></div>

  <div class="tabs" role="tablist">
    <button class="tab active" type="button" data-tab="proximas">Próximos<span class="count">${fn:length(proximas)}</span></button>
    <button class="tab" type="button" data-tab="pasadas">Pasados<span class="count">${fn:length(pasadas)}</span></button>
    <button class="tab" type="button" data-tab="canceladas">Cancelados<span class="count">${fn:length(canceladas)}</span></button>
  </div>

  <c:forEach var="seccion" items="proximas,pasadas,canceladas" varStatus="sec">
    <div class="tab-panel ${sec.first ? '' : 'hidden'}" id="tab-${seccion}">
      <c:set var="lista" value="${seccion=='proximas' ? proximas : (seccion=='pasadas' ? pasadas : canceladas)}"/>
      <c:forEach var="g" items="${lista}">
        <c:set var="r" value="${g[0]}"/><c:set var="suma" value="0"/>
        <c:forEach var="x" items="${g}"><c:if test="${x.confirmada}"><c:set var="suma" value="${suma + x.total}"/></c:if></c:forEach>
        <a class="reserva-card" href="${ctx}/pasajero/reserva?pnr=${r.pnr}">
          <div class="date-tile"><b>${ia:dia(r.salida).split(' ')[1]}</b><span>${ia:dia(r.salida).split(' ')[2]}</span></div>
          <div>
            <div class="row" style="gap:.6rem"><b style="font-size:1.1rem;color:var(--navy)"><c:out value="${r.origen}"/> (${ia:iata(r.origen)}) → <c:out value="${r.destino}"/> (${ia:iata(r.destino)})</b>
              <span class="badge ${ia:badge(r.estadoVisible)}">${r.estadoVisible}</span>
              <c:if test="${r.estadoVuelo == 'Retrasado'}"><span class="badge warn">Vuelo retrasado</span></c:if></div>
            <div class="muted small-text" style="margin-top:.3rem">Vuelo ${r.codigoVuelo} · ${ia:hora(r.salida)} · Reserva <b>${r.pnr}</b> · ${fn:length(g)} pasajero(s) ·
              <c:forEach var="x" items="${g}" varStatus="s">${x.asiento}${s.last ? '' : ', '}</c:forEach></div>
            <c:if test="${seccion=='proximas' && r.checkinAbierto}"><span class="badge gold mt" style="margin-top:.5rem"><svg class="i"><use href="#i-check"/></svg> Haz tu check-in online aquí →</span></c:if>
            <c:if test="${seccion=='proximas' && r.checkinRealizado}"><span class="badge ok mt" style="margin-top:.5rem"><svg class="i"><use href="#i-ticket"/></svg> Pase de abordar listo</span></c:if>
          </div>
          <div class="right"><b style="font-size:1.2rem;color:var(--navy)">S/ ${ia:money(r.confirmada || suma != 0 ? suma : r.total)}</b><br><span class="small-text">Ver detalle →</span></div>
        </a>
      </c:forEach>
      <c:if test="${empty lista}"><div class="card empty"><svg class="i"><use href="#i-ticket"/></svg><h3>No hay viajes en esta sección</h3>
        <c:if test="${seccion=='proximas'}"><a class="btn btn-gold" href="${ctx}/vuelos">Buscar vuelos</a></c:if></div></c:if>
    </div>
  </c:forEach>
</main>
</t:layout>
