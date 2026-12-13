<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Servicios" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
        <h1 class="h3 mb-0">Mantenimiento de servicios</h1>
        <a href="${ctx}/admin/servicios?accion=nuevo" class="btn btn-primary">Nuevo servicio</a>
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle bg-white">
            <thead class="table-light">
                <tr><th>Nombre</th><th>Precio</th><th>Reservas</th><th>Estado</th><th class="text-end">Acciones</th></tr>
            </thead>
            <tbody>
            <c:forEach var="s" items="${servicios}">
                <tr>
                    <td><c:out value="${s.nombre}"/></td>
                    <td><c:out value="${s.precioTexto}"/></td>
                    <td>${s.totalReservas}</td>
                    <td>
                        <c:choose>
                            <c:when test="${s.activo}"><span class="badge text-bg-success">ACTIVO</span></c:when>
                            <c:otherwise><span class="badge text-bg-secondary">INACTIVO</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="text-end">
                        <div class="d-inline-flex gap-1 flex-wrap justify-content-end">
                            <a href="${ctx}/admin/servicios?accion=editar&id=${s.id}" class="btn btn-sm btn-outline-primary">Modificar</a>
                            <form action="${ctx}/admin/servicios" method="post" class="d-inline">
                                <input type="hidden" name="id" value="${s.id}">
                                <input type="hidden" name="accion" value="${s.activo ? 'desactivar' : 'activar'}">
                                <button class="btn btn-sm btn-outline-secondary">${s.activo ? 'Desactivar' : 'Activar'}</button>
                            </form>
                            <c:if test="${s.totalReservas == 0}">
                                <form action="${ctx}/admin/servicios" method="post" class="d-inline"
                                      data-confirmar="¿Eliminar definitivamente este servicio?">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <button class="btn btn-sm btn-outline-danger">Eliminar</button>
                                </form>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <p class="small text-muted">Los servicios inactivos no aparecen en la página pública ni en nuevas reservas.
        Solo se pueden eliminar los servicios sin reservas.</p>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
