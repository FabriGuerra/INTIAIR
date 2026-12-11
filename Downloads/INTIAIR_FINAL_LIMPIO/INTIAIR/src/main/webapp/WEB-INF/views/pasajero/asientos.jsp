<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Elige tus asientos" modo="pasajero" activo="vuelos" js="asientos.js">
<main class="page container">
  <div class="page-head"><div><a href="${ctx}/vuelos" class="small-text"><svg class="i"><use href="#i-back"/></svg> Volver a vuelos</a>
    <h1>Elige tus asientos</h1>
    <p>Vuelo <b>${vuelo.codigo}</b> · <c:out value="${vuelo.origen}"/> (${ia:iata(vuelo.origen)}) → <c:out value="${vuelo.destino}"/> (${ia:iata(vuelo.destino)}) · ${ia:fechaLarga(vuelo.salida)} · ${ia:hora(vuelo.salida)}</p></div></div>
  <div class="steps"><div class="step now"><b>1</b>Asientos y pasajeros</div><div class="step"><b>2</b>Pago</div><div class="step"><b>3</b>Confirmación</div></div>

  <div class="booking">
    <section class="card">
      <h2>Cabina del avión</h2>
      <div class="legend"><span><i class="prem"></i>Premium (+80%)</span><span><i class="biz"></i>Ejecutiva (+40%)</span><span><i class="eco"></i>Económica</span><span><i class="occ"></i>Ocupado</span><span><i class="sel"></i>Tu selección</span></div>
      <div class="cabin-wrap"><div class="cabin">
        <div class="cabin-front">▲ FRENTE DEL AVIÓN ▲</div>
        <div class="cabin-head"><span></span><span>A</span><span>B</span><span>C</span><span></span><span>D</span><span>E</span><span>F</span></div>
        <c:forEach begin="1" end="${filas}" var="fila">
          <c:if test="${fila == 1}"><div class="zone">Premium</div></c:if>
          <c:if test="${fila == filasPremium + 1}"><div class="zone">Ejecutiva</div></c:if>
          <c:if test="${fila == filasEjecutiva + 1}"><div class="zone">Económica</div></c:if>
          <c:set var="zc" value="${fila <= filasPremium ? 'prem' : (fila <= filasEjecutiva ? 'biz' : 'eco')}"/>
          <c:set var="zn" value="${fila <= filasPremium ? 'Premium' : (fila <= filasEjecutiva ? 'Ejecutiva' : 'Economica')}"/>
          <c:set var="zm" value="${fila <= filasPremium ? '1.8' : (fila <= filasEjecutiva ? '1.4' : '1')}"/>
          <div class="seat-row"><span class="row-num">${fila}</span>
            <c:forEach items="${letras}" var="letra" varStatus="st">
              <c:if test="${st.index == 3}"><span></span></c:if>
              <c:set var="cod" value="${fila}${letra}"/>
              <c:choose>
                <c:when test="${(fila - 1) * 6 + st.index >= vuelo.capacidad}"><span></span></c:when>
                <c:otherwise>
                  <button type="button" class="seat ${zc} ${ocupados.contains(cod) ? 'occupied' : ''} ${(fila == 11 || fila == 12) ? 'exit' : ''}"
                          data-seat="${cod}" data-clase="${zn}" data-mult="${zm}" ${ocupados.contains(cod) ? 'disabled' : ''}
                          aria-label="Asiento ${cod} ${ocupados.contains(cod) ? 'ocupado' : 'libre'}">${cod}</button>
                </c:otherwise>
              </c:choose>
            </c:forEach></div>
        </c:forEach>
      </div></div>
      <p class="muted small-text mt" style="margin-bottom:0">Las filas 11 y 12 (borde naranja) son salida de emergencia. Puedes seleccionar hasta ${maxAsientos} asientos.</p>
    </section>

    <aside class="card summary">
      <h2>Tu reserva</h2>
      <form method="post" action="${ctx}/asientos" id="bookingForm" data-base="${vuelo.precio}" data-max="${maxAsientos}"
            data-nombre="<c:out value='${perfil.nombre}'/>" data-doc="<c:out value='${perfil.documento}'/>">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="vuelo" value="${vuelo.id}">
        <div id="paxList"><p class="muted" id="paxEmpty">Selecciona un asiento en el mapa para empezar.</p></div>
        <div id="totals" class="hidden">
          <div class="line-item"><span>Tarifa base <span class="muted">(S/ ${ia:money(vuelo.precio)})</span></span><span id="nPax"></span></div>
          <div class="line-item total"><span>Total</span><span id="total">S/ 0.00</span></div>
        </div>
        <button class="btn btn-gold btn-block btn-lg mt" id="confirmBtn" type="submit" disabled>Continuar al pago <svg class="i"><use href="#i-arrow"/></svg></button>
        <p class="muted small-text mt" style="margin-bottom:0">El asiento se asegura al completar el pago.</p>
      </form>
    </aside>
  </div>
</main>
</t:layout>
