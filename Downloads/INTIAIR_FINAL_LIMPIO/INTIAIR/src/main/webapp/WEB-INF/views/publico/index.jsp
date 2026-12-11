<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Vuela por el Perú y Sudamérica" modo="publico" activo="inicio">
<section class="hero">
  <div class="container">
    <span class="tag"><svg class="i"><use href="#i-shield"/></svg> Reserva segura · Check-in online · Embarque digital</span>
    <h1>Vuela con el <span>espíritu del Inti</span>, de los Andes al mundo</h1>
    <p class="lead">Reserva tu vuelo en minutos, elige tu asiento en el mapa de cabina y lleva tu pase de abordar en el celular.</p>
    <div class="row mt">
      <a class="btn btn-gold btn-lg" href="${ctx}/vuelos">Reservar ahora <svg class="i"><use href="#i-arrow"/></svg></a>
      <c:if test="${empty sessionScope.usuario}"><a class="btn btn-lg" style="background:rgba(255,255,255,.14);border-color:rgba(255,255,255,.4)" href="${ctx}/registro">Crear cuenta gratis</a></c:if>
    </div>
  </div>
</section>

<div class="container">
  <form class="search-box" action="${ctx}/vuelos" method="get">
    <div><label for="o">Origen</label>
      <select id="o" name="origen"><option value="">Todos</option>
        <c:forEach var="ci" items="${ciudades}"><option value="${ci}"><c:out value="${ci}"/> (${ia:iata(ci)})</option></c:forEach></select></div>
    <div><label for="d">Destino</label>
      <select id="d" name="destino"><option value="">Todos</option>
        <c:forEach var="ci" items="${ciudades}"><option value="${ci}"><c:out value="${ci}"/> (${ia:iata(ci)})</option></c:forEach></select></div>
    <div><label for="f">Fecha de salida</label><input id="f" type="date" name="fecha"></div>
    <button class="btn btn-gold btn-lg" type="submit"><svg class="i"><use href="#i-search"/></svg>Buscar vuelos</button>
    <c:if test="${empty sessionScope.usuario}"><p class="muted small-text" style="grid-column:1/-1;margin:0"><svg class="i"><use href="#i-user"/></svg> Para reservar necesitas una cuenta: <a href="${ctx}/registro"><b>regístrate gratis</b></a> o <a href="${ctx}/login"><b>inicia sesión</b></a>.</p></c:if>
  </form>
</div>

<section class="section" id="destinos"><div class="container">
  <h2>Destinos con vuelos programados</h2>
  <p class="sub">Tarifas desde, por persona y por tramo, en clase económica.</p>
  <div class="dest-grid">
    <c:forEach var="d" items="${destinos}">
      <a class="dest" href="${ctx}/vuelos?origen=<c:out value='${d.origen}'/>&destino=<c:out value='${d.destino}'/>">
        <div><div class="ruta"><c:out value="${d.origen}"/> → <c:out value="${d.destino}"/></div><div class="code">${ia:iata(d.destino)}</div></div>
        <div class="row between" style="align-items:flex-end"><div class="price">Desde<b>S/ ${ia:money(d.desde)}</b></div><span class="small-text">${d.vuelos} vuelo(s) · ${ia:duracion(d.duracion)}</span></div>
      </a>
    </c:forEach>
    <c:if test="${empty destinos}"><div class="empty" style="grid-column:1/-1">Pronto publicaremos nuevos vuelos.</div></c:if>
  </div>
</div></section>

<section class="section" style="padding-top:0"><div class="container">
  <h2>Todo tu viaje, sin complicaciones</h2>
  <div class="features">
    <div class="feature"><div class="ico"><svg class="i"><use href="#i-seat"/></svg></div><h3>Elige tu asiento</h3><p class="muted">Mapa de cabina en tiempo real con zonas Premium, Ejecutiva y Económica.</p></div>
    <div class="feature"><div class="ico"><svg class="i"><use href="#i-check"/></svg></div><h3>Check-in online</h3><p class="muted">Hazlo desde tu casa hasta 48 horas antes y evita las colas del aeropuerto.</p></div>
    <div class="feature"><div class="ico"><svg class="i"><use href="#i-ticket"/></svg></div><h3>Pase de abordar digital</h3><p class="muted">Con código QR y de barras. Descárgalo en PDF o muéstralo desde el celular.</p></div>
    <div class="feature"><div class="ico"><svg class="i"><use href="#i-lock"/></svg></div><h3>Pago protegido</h3><p class="muted">Nunca guardamos el número completo de tu tarjeta ni tu código CVV.</p></div>
  </div>
</div></section>

<section class="stats"><div class="container">
  <div><b>${fn:length(destinos)}+</b>rutas activas</div><div><b>48 h</b>check-in anticipado</div><div><b>3</b>clases de cabina</div><div><b>24/7</b>reservas en línea</div>
</div></section>
</t:layout>
