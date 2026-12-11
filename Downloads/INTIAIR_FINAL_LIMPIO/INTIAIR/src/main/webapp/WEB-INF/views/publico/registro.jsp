<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Crear cuenta" modo="publico" sinFooter="1">
<div class="auth">
  <div class="auth-side"><h2>Tu próximo viaje empieza aquí</h2><p>Crea tu cuenta para reservar vuelos, elegir asiento, hacer check-in online y guardar todo tu historial.</p></div>
  <div class="auth-main"><div class="auth-card" style="width:min(520px,100%)">
    <h1>Crear cuenta</h1>
    <p class="muted">Solo toma un minuto.</p>
    <c:if test="${not empty error}"><div class="alert alert-error" role="alert"><svg class="i"><use href="#i-alert"/></svg><span><c:out value="${error}"/></span></div></c:if>
    <form class="card" action="${ctx}/registro" method="post">
      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="next" value="<c:out value='${next}'/>">
      <div class="field"><label for="nombre">Nombres y apellidos completos</label><input id="nombre" name="nombre" required maxlength="100" value="<c:out value='${nombre}'/>" placeholder="Como figura en tu documento"></div>
      <div class="field"><label for="correo">Correo electrónico</label><input id="correo" name="correo" type="email" required maxlength="100" value="<c:out value='${correo}'/>"></div>
      <div class="form-grid">
        <div class="field"><label for="documento">DNI / Pasaporte</label><input id="documento" name="documento" maxlength="12" pattern="[A-Za-z0-9]{6,12}" value="<c:out value='${documento}'/>" placeholder="Opcional"></div>
        <div class="field"><label for="telefono">Teléfono</label><input id="telefono" name="telefono" maxlength="20" value="<c:out value='${telefono}'/>" placeholder="+51 999 999 999"></div>
      </div>
      <div class="form-grid">
        <div class="field"><label for="clave">Contraseña</label><input id="clave" name="clave" type="password" required minlength="8" autocomplete="new-password"><div class="hint">8+ caracteres, con letras y números</div></div>
        <div class="field"><label for="clave2">Repite la contraseña</label><input id="clave2" name="clave2" type="password" required minlength="8" autocomplete="new-password"></div>
      </div>
      <label class="check"><input type="checkbox" name="terminos" required> <span>Acepto los términos y condiciones y la política de privacidad.</span></label>
      <button class="btn btn-gold btn-block btn-lg mt" type="submit">Crear mi cuenta</button>
      <t:google-btn next="${next}" texto="o regístrate con"/>
      <p class="center small-text muted mt" style="margin-bottom:0">¿Ya tienes cuenta? <a href="${ctx}/login<c:if test="${not empty next}">?next=<c:out value='${next}'/></c:if>"><b>Inicia sesión</b></a></p>
    </form>
  </div></div>
</div>
</t:layout>
