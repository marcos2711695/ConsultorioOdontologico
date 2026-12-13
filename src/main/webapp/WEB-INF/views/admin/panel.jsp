<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Panel del doctor" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <h1 class="h3">Bienvenido, <c:out value="${usuario.nombre}"/></h1>
    <div class="row g-3 my-3">
        <div class="col-sm-6 col-lg-3">
            <a href="${ctx}/admin/reservas?estado=PENDIENTE" class="card p-3 text-decoration-none tarjeta-panel">
                <span class="display-6 fw-bold">${pendientes}</span><span>Reservas pendientes</span>
            </a>
        </div>
        <div class="col-sm-6 col-lg-3">
            <a href="${ctx}/admin/servicios" class="card p-3 text-decoration-none tarjeta-panel">
                <span class="fw-bold fs-5">Servicios</span><span>Registrar y modificar</span>
            </a>
        </div>
        <div class="col-sm-6 col-lg-3">
            <a href="${ctx}/admin/usuarios" class="card p-3 text-decoration-none tarjeta-panel">
                <span class="fw-bold fs-5">Pacientes</span><span>Consultar y administrar</span>
            </a>
        </div>
        <div class="col-sm-6 col-lg-3">
            <a href="${ctx}/admin/reportes?tipo=periodo" class="card p-3 text-decoration-none tarjeta-panel">
                <span class="fw-bold fs-5">Reportes</span><span>Por periodo y por servicio</span>
            </a>
        </div>
    </div>

    <h2 class="h5 mt-4">Citas de hoy</h2>
    <c:choose>
        <c:when test="${empty reservasHoy}">
            <p class="text-muted">No hay citas registradas para hoy.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-sm align-middle bg-white">
                    <thead class="table-light"><tr><th>Hora</th><th>Paciente</th><th>Celular</th><th>Servicio</th><th>Estado</th></tr></thead>
                    <tbody>
                    <c:forEach var="r" items="${reservasHoy}">
                        <tr>
                            <td>${r.horaTexto}</td>
                            <td><c:out value="${r.nombrePaciente}"/></td>
                            <td><c:out value="${r.telefonoPaciente}"/></td>
                            <td><c:out value="${r.nombreServicio}"/></td>
                            <td><span class="badge estado-${r.estado}">${r.estado}</span></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
