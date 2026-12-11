<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Pago" modo="pasajero" activo="vuelos" js="checkout.js">
<main class="page container">
  <div class="page-head"><div><a href="${ctx}/asientos?vuelo=${vuelo.id}" class="small-text"><svg class="i"><use href="#i-back"/></svg> Cambiar asientos</a><h1>Pago seguro</h1></div></div>
  <div class="steps"><div class="step done"><b>✓</b>Asientos y pasajeros</div><div class="step now"><b>2</b>Pago</div><div class="step"><b>3</b>Confirmación</div></div>
  <div class="booking">
    <section class="card">
      <h2><svg class="i"><use href="#i-card"/></svg> Datos de la tarjeta</h2>
      <div class="card-preview"><div class="row between"><b>INTI AIR PAY</b><span id="pvBrand">Tarjeta</span></div>
        <div class="num" id="pvNum">•••• •••• •••• ••••</div>
        <div class="meta"><span id="pvName">NOMBRE DEL TITULAR</span><span id="pvExp">MM/AA</span></div></div>
      <form method="post" action="${ctx}/checkout" autocomplete="off">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <div class="field"><label for="titular">Titular de la tarjeta</label><input id="titular" name="titular" required maxlength="60" autocomplete="cc-name" value="<c:out value='${sessionScope.usuario.nombre}'/>"></div>
        <div class="field"><label for="numero">Número de tarjeta</label><input id="numero" name="numero" required inputmode="numeric" maxlength="23" placeholder="4111 1111 1111 1111" autocomplete="cc-number"></div>
        <div class="form-grid">
          <div class="field"><label for="vencimiento">Vencimiento</label><input id="vencimiento" name="vencimiento" required placeholder="MM/AA" maxlength="5" inputmode="numeric" autocomplete="cc-exp"></div>
          <div class="field"><label for="cvv">CVV</label><input id="cvv" name="cvv" required type="password" inputmode="numeric" maxlength="4" placeholder="•••" autocomplete="cc-csc"></div>
        </div>
        <button class="btn btn-gold btn-block btn-lg" type="submit"><svg class="i"><use href="#i-lock"/></svg> Pagar S/ ${ia:money(borrador.total)}</button>
        <div class="secure"><svg class="i"><use href="#i-shield"/></svg> Pago simulado de demostración. Guardamos solo la marca y los 4 últimos dígitos.</div>
      </form>
    </section>
    <aside class="card summary">
      <h2>Resumen del viaje</h2>
      <div class="route" style="margin:1rem 0">
        <div class="pt"><b>${ia:iata(vuelo.origen)}</b><span><c:out value="${vuelo.origen}"/></span></div>
        <div class="line"><svg class="i"><use href="#i-plane"/></svg>${ia:duracion(vuelo.duracionMin)}</div>
        <div class="pt end"><b>${ia:iata(vuelo.destino)}</b><span><c:out value="${vuelo.destino}"/></span></div></div>
      <p class="muted small-text">Vuelo <b>${vuelo.codigo}</b> · ${ia:fechaLarga(vuelo.salida)} · sale ${ia:hora(vuelo.salida)}, llega ${ia:hora(vuelo.llegada)}</p>
      <c:forEach var="it" items="${borrador.items}">
        <div class="line-item"><span><b><c:out value="${it.nombre}"/></b><br><span class="muted small-text">Asiento ${it.asiento} · ${it.claseNombre}</span></span><span>S/ ${ia:money(it.precio)}</span></div>
      </c:forEach>
      <div class="line-item total"><span>Total</span><span>S/ ${ia:money(borrador.total)}</span></div>
      <p class="muted small-text" style="margin:.6rem 0 0">Reembolso del 90 % si cancelas con más de 24 h de anticipación.</p>
    </aside>
  </div>
</main>
</t:layout>
