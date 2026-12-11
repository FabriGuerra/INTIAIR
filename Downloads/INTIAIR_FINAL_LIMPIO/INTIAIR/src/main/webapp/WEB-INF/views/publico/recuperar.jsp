<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Recuperar contraseña" modo="publico" sinFooter="1">
<div class="auth">
  <div class="auth-side"><h2>Recupera tu acceso</h2><p>Te enviamos un código de 6 dígitos a tu correo. Con él eliges una contraseña nueva y entras automáticamente.</p></div>
  <div class="auth-main"><div class="auth-card">
    <h1>Recuperar contraseña</h1>
    <div class="steps" aria-hidden="true">
      <span class="${paso == 'correo' ? 'on' : 'done'}">1 · Correo</span><span class="${paso == 'codigo' ? 'on' : (paso == 'nueva' ? 'done' : '')}">2 · Código</span><span class="${paso == 'nueva' ? 'on' : ''}">3 · Nueva contraseña</span>
    </div>
    <c:if test="${not empty msg}"><div class="alert alert-${msg[0]}" role="alert"><svg class="i"><use href="#i-${msg[0] == 'ok' ? 'check' : (msg[0] == 'info' ? 'user' : 'alert')}"/></svg><span><c:out value="${msg[1]}"/></span></div></c:if>

    <c:choose>
    
    <c:when test="${paso == 'correo'}">
      <p class="muted">Escribe el correo con el que te registraste.</p>
      <c:if test="${not correoDisponible}"><div class="alert alert-error" role="alert"><svg class="i"><use href="#i-alert"/></svg><span>El envío de correos aún no está configurado en este servidor.</span></div></c:if>
      <form class="card" action="${ctx}/recuperar" method="post">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="solicitar">
        <div class="field"><label for="correo">Correo electrónico</label><input id="correo" name="correo" type="email" required autofocus maxlength="100" placeholder="tu@correo.com"></div>
        <button class="btn btn-gold btn-block btn-lg" type="submit" <c:if test="${not correoDisponible}">disabled</c:if>>Enviarme el código</button>
      </form>
    </c:when>

    
    <c:when test="${paso == 'codigo'}">
      <p class="muted">Escribe el código de 6 dígitos que enviamos a <b><c:out value="${correo}"/></b>. Vence en ${vigencia} minutos.</p>
      <form class="card" action="${ctx}/recuperar" method="post" autocomplete="off">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="verificar">
        <div class="field"><label for="codigo">Código de verificación</label>
          <input id="codigo" name="codigo" class="codigo-input" required autofocus inputmode="numeric" pattern="[0-9 ]{6,7}" maxlength="7" autocomplete="one-time-code" placeholder="000000"></div>
        <button class="btn btn-gold btn-block btn-lg" type="submit">Verificar código</button>
      </form>
      <div class="row between mt" style="margin-top:1rem">
        <form action="${ctx}/recuperar" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="solicitar"><button class="btn btn-ghost btn-sm" type="submit">Reenviar código</button></form>
        <form action="${ctx}/recuperar" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="reiniciar"><button class="btn btn-ghost btn-sm" type="submit">Usar otro correo</button></form>
      </div>
      <p class="muted small-text" style="margin-top:.8rem">Podrás pedir otro código pasados 60 segundos.</p>
    </c:when>

    
    <c:otherwise>
      <p class="muted">Elige tu nueva contraseña. Al guardarla entrarás a tu cuenta automáticamente.</p>
      <form class="card" action="${ctx}/recuperar" method="post" autocomplete="off">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="nueva">
        <div class="field"><label for="clave">Nueva contraseña</label><input id="clave" name="clave" type="password" required minlength="8" autofocus autocomplete="new-password"><div class="hint">8+ caracteres, con letras y números</div></div>
        <div class="field"><label for="clave2">Repite la contraseña</label><input id="clave2" name="clave2" type="password" required minlength="8" autocomplete="new-password"></div>
        <button class="btn btn-gold btn-block btn-lg" type="submit">Guardar y entrar</button>
      </form>
    </c:otherwise>
    </c:choose>
    <p class="center small-text muted mt"><a href="${ctx}/login"><b>← Volver a iniciar sesión</b></a></p>
  </div></div>
</div>
</t:layout>
