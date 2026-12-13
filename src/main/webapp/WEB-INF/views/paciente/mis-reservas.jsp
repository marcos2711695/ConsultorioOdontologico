<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Mis reservas" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
        <h1 class="h3 mb-0">Mis reservas</h1>
        <a href="${ctx}/paciente/reservar" class="btn btn-primary">Nueva reserva</a>
    </div>
    <c:choose>
        <c:when test="${empty reservas}">
            <div class="alert alert-info">Aún no tiene reservas registradas.</div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-hover align-middle bg-white">
                    <thead class="table-light">
                        <tr><th>N.°</th><th>Servicio</th><th>Fecha</th><th>Hora</th><th>Estado</th><th>Observación</th><th>Solicitada el</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${reservas}">
                            <tr>
                                <td>${r.id}</td>
                                <td><c:out value="${r.nombreServicio}"/></td>
                                <td>${r.fechaTexto}</td>
                                <td>${r.horaTexto}</td>
                                <td><span class="badge estado-${r.estado}">${r.estado}</span></td>
                                <td><c:out value="${r.observacion}"/></td>
                                <td class="small">${r.fechaCreacionTexto}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <p class="small text-muted">Las solicitudes PENDIENTES serán confirmadas por el consultorio.</p>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
