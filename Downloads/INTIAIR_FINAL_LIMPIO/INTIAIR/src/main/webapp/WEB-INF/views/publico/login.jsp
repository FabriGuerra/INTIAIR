<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Iniciar sesión" modo="publico" sinFooter="1">
<div class="auth">
  <div class="auth-side"><h2>Bienvenido a bordo</h2><p>Gestiona tus reservas, haz tu check-in y descarga tu pase de abordar en un solo lugar.</p></div>
  <div class="auth-main"><div class="auth-card">
    <h1>Iniciar sesión</h1>
    <p class="muted">Ingresa con tu correo y contraseña.</p>
    <c:if test="${not empty next && empty error}"><div class="alert alert-info"><svg class="i"><use href="#i-user"/></svg><span>Para reservar y ver tus viajes necesitas una cuenta. <b>Inicia sesión</b> o <a href="${ctx}/registro?next=<c:out value='${next}'/>"><b>crea tu cuenta gratis</b></a>.</span></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-error" role="alert"><svg class="i"><use href="#i-alert"/></svg><span><c:out value="${error}"/></span></div></c:if>
    <c:if test="${param.salio == '1' && empty error}"><div class="alert alert-ok"><svg class="i"><use href="#i-check"/></svg><span>Cerraste sesión correctamente.</span></div></c:if>
    <form class="card" action="${ctx}/login" method="post" autocomplete="on">
      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="next" value="<c:out value='${next}'/>">
      <div class="field"><label for="correo">Correo electrónico</label><input id="correo" name="correo" type="email" required autofocus value="<c:out value='${correo}'/>" placeholder="tu@correo.com"></div>
      <div class="field"><label for="clave">Contraseña</label>
        <div class="input-wrap"><input id="clave" name="clave" type="password" required autocomplete="current-password"><button type="button" data-toggle-pass="clave" aria-label="Mostrar contraseña"><svg class="i"><use href="#i-eye"/></svg></button></div></div>
      <div class="forgot"><a href="${ctx}/recuperar">¿Olvidaste tu contraseña?</a></div>
      <button class="btn btn-gold btn-block btn-lg" type="submit">Entrar</button>
      <t:google-btn next="${next}"/>
      </form>
    <div class="card flat mt center"><b>¿Eres nuevo en INTI AIR?</b><p class="muted small-text" style="margin:.3rem 0 .8rem">Debes registrarte para poder reservar vuelos.</p>
      <a class="btn btn-outline btn-block" href="${ctx}/registro<c:if test="${not empty next}">?next=<c:out value='${next}'/></c:if>">Crear mi cuenta</a></div>
  </div></div>
</div>
</t:layout>
