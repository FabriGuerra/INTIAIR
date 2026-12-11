<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Pase de abordar" modo="pasajero" activo="historial" js="qrcode.js,JsBarcode.all.min.js,boarding.js">
<main class="page container">
  <div class="page-head no-print"><div><a href="${ctx}/pasajero/reserva?pnr=${pnr}" class="small-text"><svg class="i"><use href="#i-back"/></svg> Volver a la reserva</a><h1 style="margin-top:.3rem">Pase${fn:length(pases) > 1 ? 's' : ''} de abordar</h1>
    <p>Preséntalo desde tu celular o imprímelo. Para guardarlo como PDF elige “Guardar como PDF” en el diálogo de impresión.</p></div>
    <button type="button" class="btn btn-gold" data-print><svg class="i"><use href="#i-download"/></svg>Imprimir / guardar PDF</button></div>

  <div class="bp-list">
  <c:forEach var="p" items="${pases}">
    <article class="bp" data-bcbp="<c:out value='${p.codigoBcbp}'/>" data-ticket="${p.ticket}">
      <div class="bp-main">
        <div class="bp-head"><div class="brand"><span class="brand-mark"></span><span>INTI AIR</span></div>
          <div class="title">TARJETA DE EMBARQUE<small>BOARDING PASS</small></div></div>
        <div class="bp-body">
          <span class="bp-label">Pasajero / Passenger</span>
          <div class="bp-name"><c:out value="${ia:mayus(p.pasajeroNombre)}"/></div>
          <div class="bp-route">
            <div><div class="code">${ia:iata(p.origen)}</div><div class="city"><c:out value="${p.origen}"/></div></div>
            <div class="mid"><svg class="i"><use href="#i-plane"/></svg><small>${ia:duracion(p.duracionMin)}</small></div>
            <div class="end"><div class="code">${ia:iata(p.destino)}</div><div class="city"><c:out value="${p.destino}"/></div></div>
          </div>
          <div class="bp-grid">
            <div><span class="bp-label">Vuelo / Flight</span><span class="bp-value big">${p.codigoVuelo}</span></div>
            <div><span class="bp-label">Fecha / Date</span><span class="bp-value">${ia:fecha(p.salida)}</span></div>
            <div><span class="bp-label">Salida / Departs</span><span class="bp-value">${ia:hora(p.salida)}</span></div>
            <div class="hl"><span class="bp-label">Embarque / Boarding</span><span class="bp-value">${ia:hora(p.embarque)}</span></div>
            <div><span class="bp-label">Puerta / Gate</span><span class="bp-value big">${empty p.puerta ? '—' : p.puerta}</span></div>
            <div><span class="bp-label">Terminal</span><span class="bp-value big">${empty p.terminal ? '—' : p.terminal}</span></div>
            <div class="hl"><span class="bp-label">Asiento / Seat</span><span class="bp-value big">${p.asiento}</span></div>
            <div><span class="bp-label">Clase / Class</span><span class="bp-value">${p.claseNombre}</span></div>
          </div>
        </div>
      </div>
      <div class="bp-stub">
        <span class="group-chip">GRUPO ${p.grupo}</span>
        <div class="qr" data-qr></div>
        <svg class="barcode" data-barcode></svg>
        <div class="mini">
          <div><span class="bp-label">Reserva</span><b>${p.pnr}</b></div>
          <div><span class="bp-label">Asiento</span><b>${p.asiento}</b></div>
          <div style="grid-column:1/-1"><span class="bp-label">Ticket</span><b class="small-text">${p.ticket}</b></div>
          <div style="grid-column:1/-1"><span class="bp-label">Documento</span><b class="small-text"><c:out value="${empty p.pasajeroDocumento ? '—' : p.pasajeroDocumento}"/></b></div>
        </div>
      </div>
    </article>
    <p class="bp-note no-print" style="margin-top:-1rem">El embarque cierra 20 minutos antes de la salida. Presenta un documento de identidad vigente.</p>
  </c:forEach>
  </div>
</main>
</t:layout>
