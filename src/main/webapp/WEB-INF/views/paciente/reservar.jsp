<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Reservar cita" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="row justify-content-center">
        <div class="col-lg-7">
            <div class="card p-4 shadow-sm">
                <h1 class="h3 mb-1">Solicitar una cita</h1>
                <p class="text-muted small mb-4">
                    Paciente: <strong><c:out value="${usuario.nombre}"/></strong> · Celular: <c:out value="${usuario.telefono}"/>
                </p>
                <form action="${ctx}/paciente/reservar" method="post" id="formReserva" novalidate
                      data-url-disponibilidad="${ctx}/paciente/disponibilidad">
                    <div class="mb-3">
                        <label for="servicioId" class="form-label">Servicio</label>
                        <select class="form-select" id="servicioId" name="servicioId" required>
                            <option value="">-- Seleccione un servicio --</option>
                            <c:forEach var="s" items="${servicios}">
                                <option value="${s.id}" ${s.id == servicioElegido ? 'selected' : ''}>
                                    <c:out value="${s.nombre}"/> – <c:out value="${s.precioTexto}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <div class="invalid-feedback">Seleccione un servicio.</div>
                    </div>
                    <div class="row">
                        <div class="col-sm-6 mb-3">
                            <label for="fecha" class="form-label">Fecha</label>
                            <input type="date" class="form-control" id="fecha" name="fecha" required
                                   min="${hoy}" max="${fechaMaxima}" value="<c:out value='${param.fecha}'/>">
                            <div class="invalid-feedback">Elija una fecha válida (lunes a sábado).</div>
                        </div>
                        <div class="col-sm-6 mb-3">
                            <label for="hora" class="form-label">Hora</label>
                            <select class="form-select" id="hora" name="hora" required
                                    data-hora-previa="<c:out value='${param.hora}'/>">
                                <option value="">-- Primero elija la fecha --</option>
                            </select>
                            <div class="invalid-feedback">Seleccione una hora disponible.</div>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label for="observacion" class="form-label">Observación (opcional)</label>
                        <textarea class="form-control" id="observacion" name="observacion" rows="2" maxlength="200"
                                  placeholder="Ejemplo: prefiero que me llamen antes de confirmar"><c:out value="${param.observacion}"/></textarea>
                        <div class="form-text">Máximo 200 caracteres. No escriba información médica.</div>
                    </div>
                    <p class="small text-muted">Horario: lunes a viernes de 9:00 a. m. a 7:00 p. m.; sábados de 9:00 a. m. a 3:00 p. m.; domingos cerrado.
                        Cada cita se reserva en bloques de 30 minutos.</p>
                    <button type="submit" class="btn btn-primary w-100">Enviar solicitud</button>
                </form>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
