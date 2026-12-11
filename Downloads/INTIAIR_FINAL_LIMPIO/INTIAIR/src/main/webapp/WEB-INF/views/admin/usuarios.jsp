<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="ia" uri="http://intiair.com/tags"%>
<%@taglib prefix="t" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:layout titulo="Usuarios" modo="admin" activo="usuarios" js="admin.js">
<div class="page-head" style="margin-top:0"><div><h1>Usuarios</h1><p>Cuentas de pasajeros y administradores.</p></div></div>
<form class="toolbar" method="get" action="${ctx}/admin/usuarios">
  <div class="field grow" style="min-width:260px"><label>Buscar</label><input name="q" value="<c:out value='${q}'/>" placeholder="Nombre, correo o documento"></div>
  <div class="field"><label>Rol</label><select name="rol" data-autosubmit><option value="">Todos</option><option value="PASAJERO" ${fRol=='PASAJERO'?'selected':''}>Pasajeros</option><option value="ADMIN" ${fRol=='ADMIN'?'selected':''}>Administradores</option></select></div>
  <button class="btn" type="submit"><svg class="i"><use href="#i-search"/></svg>Buscar</button>
</form>
<div class="table-wrap table-responsive"><table class="table table-hover align-middle"><thead><tr><th>Usuario</th><th>Documento</th><th>Rol</th><th>Estado</th><th>Último acceso</th><th>Acciones</th></tr></thead><tbody>
<c:forEach var="x" items="${usuarios}"><tr>
  <td><div class="row" style="gap:.7rem;flex-wrap:nowrap"><t:avatar u="${x}"/><div><b><c:out value="${x.nombre}"/></b><div class="muted small-text"><c:out value="${x.correo}"/></div></div></div></td>
  <td><c:out value="${empty x.documento ? '—' : x.documento}"/></td>
  <td><span class="badge ${ia:badge(x.rol)}">${x.admin ? 'Administrador' : 'Pasajero'}</span></td>
  <td><span class="badge ${x.activo ? 'ok' : 'bad'}">${x.activo ? 'Activo' : 'Desactivado'}</span></td>
  <td class="muted nowrap">${empty x.ultimoAcceso ? 'Nunca' : ia:fechaHora(x.ultimoAcceso)}</td>
  <td><div class="inline">
    <c:if test="${x.id != sessionScope.usuario.id}">
    <form method="post" action="${ctx}/admin/usuarios" data-confirm="${x.activo ? '¿Desactivar' : '¿Activar'} la cuenta de ${fn:escapeXml(x.nombre)}?"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="estado"><input type="hidden" name="id" value="${x.id}"><input type="hidden" name="q" value="<c:out value='${q}'/>"><button class="btn btn-sm ${x.activo ? 'btn-danger' : 'btn-ghost'}" type="submit">${x.activo ? 'Desactivar' : 'Activar'}</button></form>
    <form method="post" action="${ctx}/admin/usuarios" data-confirm="¿Cambiar el rol de ${fn:escapeXml(x.nombre)}?"><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="rol"><input type="hidden" name="id" value="${x.id}"><input type="hidden" name="q" value="<c:out value='${q}'/>"><button class="btn btn-sm btn-ghost" type="submit">${x.admin ? 'Quitar admin' : 'Hacer admin'}</button></form>
    </c:if>
    <form method="post" action="${ctx}/admin/usuarios" class="inline" data-pedir-clave><input type="hidden" name="_csrf" value="${sessionScope.csrf}"><input type="hidden" name="accion" value="clave"><input type="hidden" name="id" value="${x.id}"><input type="hidden" name="nueva" value=""><button class="btn btn-sm btn-ghost" type="submit" data-bs-toggle="tooltip" title="Restablecer contraseña"><svg class="i"><use href="#i-lock"/></svg></button></form>
  </div></td></tr></c:forEach>
<c:if test="${empty usuarios}"><tr><td colspan="6" class="center muted" style="padding:2rem">Sin resultados.</td></tr></c:if>
</tbody></table></div>
</t:layout>
 