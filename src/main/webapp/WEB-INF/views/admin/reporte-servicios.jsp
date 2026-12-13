<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Servicios más solicitados" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
        <h1 class="h3 mb-0">Servicios más solicitados</h1>
        <button type="button" class="btn btn-outline-secondary" onclick="window.print()">Imprimir</button>
    </div>
    <p class="text-muted small">Se cuentan las reservas PENDIENTES y CONFIRMADAS. Las canceladas se muestran aparte y no influyen en el orden.</p>
    <div class="table-responsive">
        <table class="table table-striped bg-white">
            <thead class="table-light"><tr><th>#</th><th>Servicio</th><th class="text-end">Solicitudes</th><th class="text-end">Canceladas</th></tr></thead>
            <tbody>
            <c:forEach var="f" items="${filas}" varStatus="i">
                <tr>
                    <td>${i.count}</td>
                    <td><c:out value="${f.nombreServicio}"/></td>
                    <td class="text-end fw-bold">${f.totalSolicitudes}</td>
                    <td class="text-end text-muted">${f.totalCanceladas}</td>
                </tr>
            </c:forEach>
            </tbody>
            <tfoot>
                <tr class="table-light fw-bold"><td></td><td>Total</td><td class="text-end">${totalSolicitudes}</td><td class="text-end">${totalCanceladas}</td></tr>
            </tfoot>
        </table>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
