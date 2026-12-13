<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Pacientes" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <h1 class="h3 mb-3">Mantenimiento de pacientes</h1>
    <form action="${ctx}/admin/usuarios" method="get" class="row g-2 mb-3">
        <div class="col-sm-8 col-md-6">
            <label for="q" class="visually-hidden">Buscar</label>
            <input type="search" class="form-control" id="q" name="q" placeholder="Buscar por nombre o celular"
                   value="<c:out value='${q}'/>">
        </div>
        <div class="col-auto"><button class="btn btn-primary">Buscar</button></div>
    </form>
    <c:choose>
        <c:when test="${empty usuarios}">
            <div class="alert alert-info">No se encontraron pacientes.</div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-hover align-middle bg-white">
                    <thead class="table-light">
                        <tr><th>Nombre</th><th>Celular</th><th>Registrado</th><th>Reservas</th><th>Estado</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="u" items="${usuarios}">
                        <tr>
                            <td><c:out value="${u.nombre}"/></td>
                            <td><c:out value="${u.telefono}"/></td>
                            <td class="small">${u.fechaRegistroTexto}</td>
                            <td>${u.totalReservas}</td>
                            <td><span class="badge ${u.activo ? 'text-bg-success' : 'text-bg-secondary'}">${u.estado}</span></td>
                            <td class="text-end"><a href="${ctx}/admin/usuarios?accion=ver&id=${u.id}" class="btn btn-sm btn-outline-primary">Ver / modificar</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
