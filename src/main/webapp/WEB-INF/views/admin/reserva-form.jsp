<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Modificar reserva" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="row justify-content-center">
        <div class="col-lg-7">
            <div class="card p-4 shadow-sm">
                <h1 class="h3 mb-1">Reserva N.° ${reserva.id}</h1>
                <p class="text-muted small">
                    Paciente: <strong><c:out value="${reserva.nombrePaciente}"/></strong> · Celular: <c:out value="${reserva.telefonoPaciente}"/><br>
                    Solicitada el ${reserva.fechaCreacionTexto}
                    <c:if test="${not empty reserva.observacion}"><br>Observación: <c:out value="${reserva.observacion}"/></c:if>
                </p>
                <form action="${ctx}/admin/reservas" method="post" id="formReservaAdmin" novalidate
                      data-url-disponibilidad="${ctx}/admin/disponibilidad">
                    <input type="hidden" name="accion" value="guardar">
                    <input type="hidden" name="id" value="${reserva.id}">
                    <div class="mb-3">
                        <label for="servicioId" class="form-label">Servicio</label>
                        <select class="form-select" id="servicioId" name="servicioId" required>
                            <c:forEach var="s" items="${servicios}">
                                <option value="${s.id}" ${s.id == reserva.servicioId ? 'selected' : ''}>
                                    <c:out value="${s.nombre}"/>${s.activo ? '' : ' (inactivo)'}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="row">
                        <div class="col-sm-6 mb-3">
                            <label for="fecha" class="form-label">Fecha</label>
                            <input type="date" class="form-control" id="fecha" name="fecha" required value="${reserva.fechaIso}">
                            <div class="invalid-feedback">Elija una fecha (lunes a sábado).</div>
                        </div>
                        <div class="col-sm-6 mb-3">
                            <label for="hora" class="form-label">Hora</label>
                            <select class="form-select" id="hora" name="hora" required data-hora-previa="${reserva.horaTexto}">
                                <option value="${reserva.horaTexto}">${reserva.horaTexto}</option>
                            </select>
                            <div class="invalid-feedback">Seleccione una hora.</div>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label for="estado" class="form-label">Estado</label>
                        <select class="form-select" id="estado" name="estado">
                            <c:forEach var="e" items="${estados}">
                                <option value="${e}" ${e == reserva.estado ? 'selected' : ''}>${e}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary">Guardar cambios</button>
                        <a href="${ctx}/admin/reservas" class="btn btn-outline-secondary">Volver</a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
