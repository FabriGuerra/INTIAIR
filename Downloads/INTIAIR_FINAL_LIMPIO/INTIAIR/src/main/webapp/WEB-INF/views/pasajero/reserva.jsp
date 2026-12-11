<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Reserva ${r0.pnr}" modo="pasajero" activo="historial">
<main class="page container">
  <c:if test="${nueva}">
    <div class="card mt row" style="gap:1.4rem;border-color:#BFE6D4;background:linear-gradient(90deg,#F2FBF7,#fff)">
      <div class="success-ring"><svg class="i"><use href="#i-check"/></svg></div>
      <div><h1 style="margin:0">¡Reserva confirmada!</h1><p class="muted" style="margin:0">Pago aprobado. Guarda tu código de reserva: lo necesitarás en el aeropuerto.</p></div></div>
  </c:if>
  <div class="page-head"><div><a href="${ctx}/pasajero/historial" class="small-text"><svg class="i"><use href="#i-back"/></svg> Mis viajes</a><h1 style="margin-top:.3rem">Detalle de la reserva</h1></div>
    <button type="button" class="btn btn-outline" data-print><svg class="i"><use href="#i-print"/></svg>Imprimir comprobante</button></div>

  <div class="pnr-hero mb">
    <div><small>Código de reserva (PNR)</small><div class="pnr">${r0.pnr}</div></div>
    <div style="z-index:1"><small>Vuelo</small><div style="font-size:1.5rem;font-weight:800">${r0.codigoVuelo}</div><span class="badge ${ia:badge(r0.estadoVuelo)}">${r0.estadoVuelo}</span></div>
    <div style="z-index:1"><small>Salida</small><div style="font-size:1.1rem;font-weight:700">${ia:fechaLarga(r0.salida)}</div><div>${ia:hora(r0.salida)} h · Puerta <b>${empty r0.puerta ? 'por asignar' : r0.puerta}</b> · Terminal <b>${empty r0.terminal ? '—' : r0.terminal}</b></div></div>
  </div>

  <div class="card mb">
    <div class="route">
      <div class="pt"><b>${ia:iata(r0.origen)}</b><span><c:out value="${r0.origen}"/> · ${ia:hora(r0.salida)}</span></div>
      <div class="line"><svg class="i"><use href="#i-plane"/></svg>${ia:duracion(r0.duracionMin)}</div>
      <div class="pt end"><b>${ia:iata(r0.destino)}</b><span><c:out value="${r0.destino}"/> · ${ia:hora(r0.llegada)}</span></div>
    </div>
  </div>

  <c:if test="${r0.vueloCancelado}"><div class="alert alert-error"><svg class="i"><use href="#i-alert"/></svg><span>Este vuelo fue cancelado. Tus tickets fueron reembolsados al 100 % a tu medio de pago original.</span></div></c:if>

  <c:set var="porCheckin" value="false"/>
  <c:forEach var="x" items="${tickets}"><c:if test="${x.checkinAbierto}"><c:set var="porCheckin" value="true"/></c:if></c:forEach>
  <c:choose>
    <c:when test="${porCheckin}">
      <form class="card mb no-print" method="post" action="${ctx}/pasajero/checkin" style="border-color:#F4A3B6;background:#FFFBF0">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="pnr" value="${r0.pnr}">
        <div class="row between"><div><h2 style="margin:0"><svg class="i"><use href="#i-check"/></svg> Check-in online abierto</h2>
          <p class="muted" style="margin:.2rem 0 0">Cierra el ${ia:fechaHora(r0.checkinCierre)}. Al terminar podrás ver tu pase de abordar.</p></div>
          <button class="btn btn-gold btn-lg" type="submit">Hacer check-in ahora</button></div>
        <c:forEach var="x" items="${tickets}"><c:if test="${x.checkinAbierto}"><input type="hidden" name="reservaId" value="${x.id}"></c:if></c:forEach>
      </form>
    </c:when>
    <c:when test="${r0.confirmada && !r0.vueloCancelado && !r0.pasado && !r0.checkinPorAbrir && !hayCheckinHecho && !hayBoarding}"><div class="alert alert-info no-print"><svg class="i"><use href="#i-clock"/></svg><span>El check-in online ya cerró (60 minutos antes de la salida). Puedes hacerlo en el mostrador del aeropuerto.</span></div></c:when>
    <c:when test="${r0.checkinPorAbrir}"><div class="alert alert-info no-print"><svg class="i"><use href="#i-clock"/></svg><span>El check-in online abre el <b>${ia:fechaHora(r0.checkinApertura)}</b> y cierra 60 minutos antes de la salida.</span></div></c:when>
  </c:choose>

  <div class="card mb">
    <div class="row between"><h2 style="margin:0">Pasajeros y tickets</h2>
      <c:if test="${hayBoarding}"><a class="btn btn-gold btn-sm no-print" href="${ctx}/pasajero/boarding-pass?pnr=${r0.pnr}"><svg class="i"><use href="#i-ticket"/></svg>Ver todos los pases</a></c:if></div>
    <c:forEach var="x" items="${tickets}">
      <div class="ticket-row">
        <div><div class="name"><c:out value="${x.pasajeroNombre}"/></div><div class="muted small-text">Doc. <c:out value="${empty x.pasajeroDocumento ? 'no registrado' : x.pasajeroDocumento}"/> · Ticket ${x.ticket}</div></div>
        <div><span class="bp-label">Asiento</span><b>${empty x.asiento ? '—' : x.asiento}</b> <span class="muted small-text">${x.claseNombre}</span></div>
        <div><span class="bp-label">Importe</span><b>S/ ${ia:money(x.total)}</b>
          <c:if test="${x.reembolso.signum() > 0}"><div class="small-text" style="color:var(--ok)">Reembolso S/ ${ia:money(x.reembolso)}</div></c:if></div>
        <div><span class="badge ${ia:badge(x.estado)}">${x.estado}</span>
          <c:if test="${x.confirmada}"> <span class="badge ${ia:badge(x.checkinEstado)}">Check-in: ${x.checkinEstado}</span></c:if></div>
        <div class="row no-print" style="gap:.4rem;justify-content:flex-end">
          <c:if test="${x.puedeBoarding}"><a class="btn btn-sm btn-gold" href="${ctx}/pasajero/boarding-pass?pnr=${x.pnr}&id=${x.id}">Pase de abordar</a></c:if>
          <c:if test="${x.puedeCancelar}">
            <form method="post" action="${ctx}/pasajero/cancelar" data-confirm="¿Cancelar el ticket de ${fn:escapeXml(x.pasajeroNombre)}? Recibirás un reembolso de S/ ${ia:money(x.reembolsoEstimado)}.">
              <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="pnr" value="${x.pnr}"><input type="hidden" name="reservaId" value="${x.id}">
              <button class="btn btn-sm btn-danger" type="submit">Cancelar</button></form></c:if>
        </div>
      </div>
    </c:forEach>
    <div class="line-item total"><span>Total pagado (tickets activos)</span><span>S/ ${ia:money(totalActivo)}</span></div>
    <p class="muted small-text" style="margin:.5rem 0 0">Pagado con ${r0.metodoPago} terminada en ${r0.tarjetaUlt4} · Comprado el ${ia:fechaHora(r0.fecha)} · Cancelación gratuita de asiento hasta 2 h antes (reembolso 90 % con más de 24 h, 50 % después).</p>
  </div>
</main>
</t:layout>
