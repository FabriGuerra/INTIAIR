<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Mi perfil" modo="pasajero" activo="perfil" js="perfil.js">
<main class="page container" style="max-width:860px">
  <div class="page-head"><div><h1>Mi perfil</h1><p>Tus datos se usan para autocompletar tus reservas.</p></div><t:avatar u="${perfil}" tam="64"/></div>
  <section class="card mb">
    <h2>Foto de perfil</h2>
    <div class="foto-row">
      <div id="foto-preview"><t:avatar u="${perfil}" tam="96"/></div>
      <div class="grow">
        <p class="muted small-text" style="margin-bottom:.8rem">Sube una foto JPG o PNG: se recorta en cuadrado automáticamente.
          <c:if test="${perfil.google}"><span class="badge ok" style="margin-left:.4rem"><svg class="i"><use href="#i-check"/></svg>Cuenta vinculada con Google</span></c:if></p>
        <div id="foto-error" class="alert alert-error hidden" role="alert"></div>
        <div class="row">
          <form method="post" action="${ctx}/pasajero/perfil" class="row" style="gap:.6rem">
            <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="foto">
            <input type="hidden" name="foto" id="foto-data">
            <input type="file" id="foto-archivo" accept="image/jpeg,image/png,image/webp,image/gif" class="hidden">
            <button class="btn btn-outline" type="button" id="foto-elegir"><svg class="i"><use href="#i-user"/></svg>Elegir foto</button>
            <button class="btn btn-gold hidden" type="submit" id="foto-guardar">Guardar foto</button>
          </form>
          <c:if test="${perfil.tieneFoto}">
            <form method="post" action="${ctx}/pasajero/perfil" data-confirm="¿Quitar tu foto de perfil?">
              <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="quitarfoto">
              <button class="btn btn-ghost btn-sm" type="submit">Quitar foto</button>
            </form>
          </c:if>
        </div>
      </div>
    </div>
  </section>
  <form class="card mb" method="post" action="${ctx}/pasajero/perfil">
    <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="datos">
    <h2>Datos personales</h2>
    <div class="form-grid">
      <div class="field"><label>Nombres y apellidos completos</label><input name="nombre" required maxlength="100" value="<c:out value='${perfil.nombre}'/>"></div>
      <div class="field"><label>Correo</label><input value="<c:out value='${perfil.correo}'/>" disabled></div>
      <div class="field"><label>DNI / Pasaporte</label><input name="documento" maxlength="12" pattern="[A-Za-z0-9]{6,12}" value="<c:out value='${perfil.documento}'/>"></div>
      <div class="field"><label>Teléfono</label><input name="telefono" maxlength="20" value="<c:out value='${perfil.telefono}'/>"></div>
    </div>
    <button class="btn btn-gold" type="submit">Guardar cambios</button>
  </form>
  <form class="card" method="post" action="${ctx}/pasajero/perfil" autocomplete="off">
    <input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="clave">
    <h2><svg class="i"><use href="#i-lock"/></svg> <c:out value="${perfil.sinClave ? 'Crear contraseña' : 'Cambiar contraseña'}"/></h2>
    <c:if test="${perfil.sinClave}"><p class="muted small-text">Entraste con Google, así que aún no tienes contraseña propia. Si quieres, crea una para también poder entrar con tu correo.</p></c:if>
    <div class="form-grid">
      <c:if test="${not perfil.sinClave}"><div class="field"><label>Contraseña actual</label><input type="password" name="actual" required autocomplete="current-password"></div></c:if>
      <div class="field"><label>Nueva contraseña</label><input type="password" name="nueva" required minlength="8" autocomplete="new-password"></div>
      <div class="field"><label>Repite la nueva</label><input type="password" name="nueva2" required minlength="8" autocomplete="new-password"></div>
    </div>
    <button class="btn btn-outline" type="submit"><c:out value="${perfil.sinClave ? 'Crear contraseña' : 'Actualizar contraseña'}"/></button>
  </form>
</main>
</t:layout>
