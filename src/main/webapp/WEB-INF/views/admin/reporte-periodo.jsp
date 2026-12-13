<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Reporte de reservas por periodo" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <h1 class="h3 mb-3">Reporte de reservas por periodo</h1>
    <form action="${ctx}/admin/reportes" method="get" class="row g-2 align-items-end mb-4" id="formReportePeriodo" novalidate>
        <input type="hidden" name="tipo" value="periodo">
        <div class="col-sm-4 col-md-3">
            <label for="desde" class="form-label small">Fecha inicial</label>
            <input type="date" class="form-control" id="desde" name="desde" value="${desde}" required>
        </div>
        <div class="col-sm-4 col-md-3">
            <label for="hasta" class="form-label small">Fecha final</label>
            <input type="date" class="form-control" id="hasta" name="hasta" value="${hasta}" required>
            <div class="invalid-feedback">Debe ser igual o posterior a la fecha inicial.</div>
        </div>
        <div class="col-auto"><button class="btn btn-primary">Generar</button></div>
        <div class="col-auto"><button type="button" class="btn btn-outline-secondary" onclick="window.print()">Imprimir</button></div>
    </form>

    <c:if test="${not empty totales}">
        <div class="row g-3 mb-4">
            <c:forEach var="t" items="${totales}">
                <div class="col-6 col-md-3">
                    <div class="card p-3 text-center"><span class="small">${t.key}</span><span class="fs-3 fw-bold">${t.value}</span></div>
                </div>
            </c:forEach>
            <div class="col-6 col-md-3">
                <div class="card p-3 text-center tarjeta-total"><span class="small">TOTAL</span><span class="fs-3 fw-bold">${totalGeneral}</span></div>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty reservas}">
                <div class="alert alert-info">No hay reservas en el periodo seleccionado.</div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-sm table-striped bg-white">
                        <thead class="table-light"><tr><th>Fecha</th><th>Hora</th><th>Paciente</th><th>Servicio</th><th>Estado</th></tr></thead>
                        <tbody>
                        <c:forEach var="r" items="${reservas}">
                            <tr>
                                <td>${r.fechaTexto}</td><td>${r.horaTexto}</td>
                                <td><c:out value="${r.nombrePaciente}"/></td>
                                <td><c:out value="${r.nombreServicio}"/></td>
                                <td>${r.estado}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
