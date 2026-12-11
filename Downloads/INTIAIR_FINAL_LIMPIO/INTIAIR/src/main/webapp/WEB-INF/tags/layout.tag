<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ia" uri="http://intiair.com/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="modo" description="publico | pasajero | admin" %>
<%@ attribute name="activo" %>
<%@ attribute name="js" description="scripts de la página separados por coma, p. ej. asientos.js" %>
<%@ attribute name="sinFooter" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="u" value="${sessionScope.usuario}"/>
<c:set var="m" value="${empty modo ? 'publico' : modo}"/>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="theme-color" content="#15005D">
<title><c:out value="${titulo}"/> · INTI AIR</title>
<link rel="icon" href="${ctx}/img/logo.jpg">

<link rel="stylesheet" href="${ctx}/css/bootstrap-capa.css?v=2.1">
<link rel="stylesheet" href="${ctx}/css/app.css?v=2.1">
</head>
<body>
<svg width="0" height="0" style="position:absolute" aria-hidden="true"><defs>
<symbol id="i-plane" viewBox="0 0 24 24"><path d="M17.8 19.2 16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z"/></symbol>
<symbol id="i-calendar" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></symbol>
<symbol id="i-user" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></symbol>
<symbol id="i-users" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75"/></symbol>
<symbol id="i-ticket" viewBox="0 0 24 24"><path d="M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z"/><path d="M13 5v2M13 11v2M13 17v2"/></symbol>
<symbol id="i-check" viewBox="0 0 24 24"><path d="M20 6 9 17l-5-5"/></symbol>
<symbol id="i-logout" viewBox="0 0 24 24"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/></symbol>
<symbol id="i-chart" viewBox="0 0 24 24"><path d="M3 3v18h18M7 16v-4M12 16V8M17 16v-7"/></symbol>
<symbol id="i-search" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></symbol>
<symbol id="i-clock" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></symbol>
<symbol id="i-dash" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/></symbol>
<symbol id="i-route" viewBox="0 0 24 24"><circle cx="6" cy="19" r="3"/><path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15"/><circle cx="18" cy="5" r="3"/></symbol>
<symbol id="i-list" viewBox="0 0 24 24"><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><rect x="8" y="2" width="8" height="4" rx="1"/><path d="M9 12h6M9 16h6"/></symbol>
<symbol id="i-shield" viewBox="0 0 24 24"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="m9 12 2 2 4-4"/></symbol>
<symbol id="i-print" viewBox="0 0 24 24"><path d="M6 9V2h12v7M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"/><rect x="6" y="14" width="12" height="8"/></symbol>
<symbol id="i-download" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M7 10l5 5 5-5M12 15V3"/></symbol>
<symbol id="i-arrow" viewBox="0 0 24 24"><path d="M5 12h14M12 5l7 7-7 7"/></symbol>
<symbol id="i-back" viewBox="0 0 24 24"><path d="M19 12H5M12 19l-7-7 7-7"/></symbol>
<symbol id="i-x" viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12"/></symbol>
<symbol id="i-plus" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></symbol>
<symbol id="i-edit" viewBox="0 0 24 24"><path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/></symbol>
<symbol id="i-card" viewBox="0 0 24 24"><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/></symbol>
<symbol id="i-lock" viewBox="0 0 24 24"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></symbol>
<symbol id="i-menu" viewBox="0 0 24 24"><path d="M3 12h18M3 6h18M3 18h18"/></symbol>
<symbol id="i-eye" viewBox="0 0 24 24"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/></symbol>
<symbol id="i-alert" viewBox="0 0 24 24"><path d="M10.3 3.9 1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0zM12 9v4M12 17h.01"/></symbol>
<symbol id="i-seat" viewBox="0 0 24 24"><path d="M6 11V6a3 3 0 0 1 3-3h6a3 3 0 0 1 3 3v5M4 15a2 2 0 0 1 4 0v2h8v-2a2 2 0 0 1 4 0v5H4zM8 21v-2M16 21v-2"/></symbol>
<symbol id="i-gate" viewBox="0 0 24 24"><path d="M4 21V5a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v16M2 21h20M14 12v.01"/></symbol>
<symbol id="i-money" viewBox="0 0 24 24"><rect x="2" y="6" width="20" height="12" rx="2"/><circle cx="12" cy="12" r="3"/><path d="M6 12h.01M18 12h.01"/></symbol>
<symbol id="i-mail" viewBox="0 0 24 24"><rect x="2" y="4" width="20" height="16" rx="2"/><path d="m22 7-10 6L2 7"/></symbol>
</defs></svg>
 
<c:choose>

<c:when test="${m == 'admin'}">
<div class="admin-top no-print">
  <a class="brand" href="${ctx}/admin/panel"><span class="brand-mark"></span>INTI AIR</a>
  <button class="nav-toggle" type="button" data-sidebar aria-label="Menú" style="display:inline-flex;color:#fff;border-color:#3D2F74"><svg class="i"><use href="#i-menu"/></svg></button>
</div>
<div class="admin">
  <aside class="sidebar" id="sidebar">
    <a class="brand" href="${ctx}/admin/panel"><span class="brand-mark"></span><span>INTI AIR<small>ADMIN</small></span></a>
    <small class="sec">OPERACIÓN</small>
    <a class="link ${activo=='panel'?'active':''}" href="${ctx}/admin/panel"><svg class="i"><use href="#i-dash"/></svg>Panel de control</a>
    <a class="link ${activo=='vuelos'?'active':''}" href="${ctx}/admin/vuelos"><svg class="i"><use href="#i-plane"/></svg>Vuelos</a>
    <a class="link ${activo=='pasajeros'?'active':''}" href="${ctx}/admin/pasajeros-vuelo"><svg class="i"><use href="#i-list"/></svg>Pasajeros por vuelo</a>
    <a class="link ${activo=='reservas'?'active':''}" href="${ctx}/admin/reservas"><svg class="i"><use href="#i-ticket"/></svg>Reservas y tickets</a>
    <small class="sec">RED</small>
    <a class="link ${activo=='aeronaves'?'active':''}" href="${ctx}/admin/aeronaves-rutas?seccion=aeronaves"><svg class="i"><use href="#i-seat"/></svg>Flota de aeronaves</a>
    <a class="link ${activo=='rutas'?'active':''}" href="${ctx}/admin/aeronaves-rutas?seccion=rutas"><svg class="i"><use href="#i-route"/></svg>Rutas</a>
    <small class="sec">GESTIÓN</small>
    <a class="link ${activo=='reportes'?'active':''}" href="${ctx}/admin/reportes"><svg class="i"><use href="#i-chart"/></svg>Reportes</a>
    <a class="link ${activo=='usuarios'?'active':''}" href="${ctx}/admin/usuarios"><svg class="i"><use href="#i-users"/></svg>Usuarios</a>
    <small class="sec">PASAJEROS</small>
    
    <a class="link ${activo=='estado'?'active':''}" href="${ctx}/estado-vuelos"><svg class="i"><use href="#i-clock"/></svg>Estado de vuelos</a>
    
    <div class="me"><t:avatar u="${u}"/><div><b><c:out value="${u.nombre}"/></b><a href="${ctx}/logout">Cerrar sesión</a></div></div>
  </aside>
  <main class="admin-main">
    <c:if test="${not empty flash}"><div class="alert alert-${flash[0]}" role="alert"><svg class="i"><use href="#i-${flash[0]=='ok'?'check':'alert'}"/></svg><span><c:out value="${flash[1]}"/></span></div></c:if>
    <jsp:doBody/>
  </main>
</div>
</c:when>
 

<c:otherwise>
<header class="topbar no-print"><div class="container">
  <a class="brand" href="${ctx}/"><span class="brand-mark"></span><span>INTI AIR<small>ANDEAN · AVIATION</small></span></a>
  <button class="nav-toggle" type="button" data-nav aria-label="Menú"><svg class="i"><use href="#i-menu"/></svg></button>
  <nav class="nav-links" id="navlinks">
    <c:choose>
      <c:when test="${not empty u}">
        <a class="${activo=='vuelos'?'active':''}" href="${ctx}/vuelos"><svg class="i"><use href="#i-plane"/></svg>Vuelos</a>
        <a class="${activo=='historial'?'active':''}" href="${ctx}/pasajero/historial"><svg class="i"><use href="#i-ticket"/></svg>Mis viajes</a>
        <a class="${activo=='estado'?'active':''}" href="${ctx}/estado-vuelos"><svg class="i"><use href="#i-clock"/></svg>Estado</a>
        <c:if test="${u.admin}"><a href="${ctx}/admin/panel"><svg class="i"><use href="#i-dash"/></svg>Administración</a></c:if>
        <a class="user-chip ${activo=='perfil'?'active':''}" href="${ctx}/pasajero/perfil"><t:avatar u="${u}"/><span class="user-name"><c:out value="${u.nombre}"/></span></a>
        <a href="${ctx}/logout" title="Cerrar sesión"><svg class="i"><use href="#i-logout"/></svg></a>
      </c:when>
      <c:otherwise>
        <a href="${ctx}/#destinos">Destinos</a>
        <a class="${activo=='estado'?'active':''}" href="${ctx}/estado-vuelos">Estado de vuelos</a>
        <a href="${ctx}/login">Iniciar sesión</a>
        <a class="btn btn-gold btn-sm" href="${ctx}/registro">Crear cuenta</a>
      </c:otherwise>
    </c:choose>
  </nav>
</div></header>
<c:if test="${m == 'pasajero' && not empty flash}"><div class="container mt"><div class="alert alert-${flash[0]}" role="alert" style="margin-bottom:0"><svg class="i"><use href="#i-${flash[0]=='ok'?'check':'alert'}"/></svg><span><c:out value="${flash[1]}"/></span></div></div></c:if>
<jsp:doBody/>
<c:if test="${empty sinFooter}">
<footer class="footer no-print"><div class="container">
  <div class="cols">
    <div><a class="brand" href="${ctx}/" style="color:#fff"><span class="brand-mark" style="background-color:#fff;border-radius:10px"></span>INTI AIR</a>
      <p style="margin-top:1rem;max-width:340px">Conectamos el Perú y Sudamérica con vuelos puntuales, reserva en minutos y embarque digital.</p></div>
    <div><h4>Pasajeros</h4><a href="${ctx}/vuelos">Buscar vuelos</a><a href="${ctx}/estado-vuelos">Estado de vuelos</a><a href="${ctx}/pasajero/historial">Mis viajes</a><a href="${ctx}/registro">Crear cuenta</a></div>
    <div><h4>Información</h4><span class="fl">Check-in online desde 48 h antes</span><span class="fl">Cambios y cancelaciones hasta 2 h antes</span></div>
  </div>
  <div class="copy">© INTI AIR · Todos los derechos reservados</div>
</div></footer>
</c:if>
</c:otherwise>
</c:choose>
<script src="${ctx}/webjars/bootstrap/5.3.3/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/js/bootstrap-init.js?v=2.1"></script>
<script src="${ctx}/js/app.js?v=2.0"></script>
<c:if test="${not empty js}"><c:forTokens items="${js}" delims="," var="f"><script src="${ctx}/js/${f}?v=2.0"></script></c:forTokens></c:if>
</body>
</html>
 