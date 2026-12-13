<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Paciente" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <a href="${ctx}/admin/usuarios" class="small">&larr; Volver a pacientes</a>
    <div class="row g-4 mt-1">
        <div class="col-lg-5">
            <div class="card p-4 shadow-sm">
                <h1 class="h4 mb-3">Datos del paciente</h1>
                <form action="${ctx}/admin/usuarios" method="post" id="formPaciente" novalidate>
                    <input type="hidden" name="accion" value="guardar">
                    <input type="hidden" name="id" value="${paciente.id}">
                    <div class="mb-3">
                        <label for="nombre" class="form-label">Nombre completo</label>
                        <input type="text" class="form-control" id="nombre" name="nombre" maxlength="100" required
                               value="<c:out value='${paciente.nombre}'/>">
                        <div class="invalid-feedback">Ingrese un nombre válido.</div>
                    </div>
                    <div class="mb-3">
                        <label for="telefono" class="form-label">Celular</label>
                        <input type="tel" class="form-control" id="telefono" name="telefono" maxlength="11" required
                               value="<c:out value='${paciente.telefono}'/>">
                        <div class="invalid-feedback">9 dígitos, empezando con 9.</div>
                    </div>
                    <p class="small mb-1">Rol: <strong>${paciente.rol}</strong> (no modificable)</p>
                    <p class="small">Registrado el: ${paciente.fechaRegistroTexto}</p>
                    <button type="submit" class="btn btn-primary">Guardar cambios</button>
                </form>
                <hr>
                <form action="${ctx}/admin/usuarios" method="post"
                      data-confirmar="${paciente.activo ? '¿Desactivar esta cuenta? El paciente no podrá iniciar sesión.' : '¿Activar nuevamente esta cuenta?'}">
                    <input type="hidden" name="id" value="${paciente.id}">
                    <input type="hidden" name="accion" value="${paciente.activo ? 'desactivar' : 'activar'}">
                    <span class="me-2">Estado: <span class="badge ${paciente.activo ? 'text-bg-success' : 'text-bg-secondary'}">${paciente.estado}</span></span>
                    <button class="btn btn-sm ${paciente.activo ? 'btn-outline-danger' : 'btn-outline-success'}">
                        ${paciente.activo ? 'Desactivar cuenta' : 'Activar cuenta'}
                    </button>
                </form>
            </div>
        </div>
        <div class="col-lg-7">
            <h2 class="h5">Reservas del paciente</h2>
            <c:choose>
                <c:when test="${empty reservas}"><p class="text-muted">Sin reservas.</p></c:when>
                <c:otherwise>
                    <table class="table table-sm bg-white">
                        <thead class="table-light"><tr><th>N.°</th><th>Servicio</th><th>Fecha</th><th>Hora</th><th>Estado</th></tr></thead>
                        <tbody>
                        <c:forEach var="r" items="${reservas}">
                            <tr>
                                <td><a href="${ctx}/admin/reservas?accion=editar&id=${r.id}">${r.id}</a></td>
                                <td><c:out value="${r.nombreServicio}"/></td>
                                <td>${r.fechaTexto}</td><td>${r.horaTexto}</td>
                                <td><span class="badge estado-${r.estado}">${r.estado}</span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
