<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Reservas" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <h1 class="h3 mb-3">Reservas</h1>
    <form action="${ctx}/admin/reservas" method="get" class="row g-2 align-items-end mb-3">
        <div class="col-sm-4 col-md-3">
            <label for="fecha" class="form-label small">Fecha</label>
            <input type="date" class="form-control" id="fecha" name="fecha" value="<c:out value='${fecha}'/>">
        </div>
        <div class="col-sm-4 col-md-3">
            <label for="estado" class="form-label small">Estado</label>
            <select class="form-select" id="estado" name="estado">
                <option value="">Todos</option>
                <c:forEach var="e" items="PENDIENTE,CONFIRMADA,CANCELADA">
                    <option value="${e}" ${e == estado ? 'selected' : ''}>${e}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-auto">
            <button class="btn btn-primary">Filtrar</button>
            <a href="${ctx}/admin/reservas" class="btn btn-outline-secondary">Limpiar</a>
        </div>
    </form>
    <c:choose>
        <c:when test="${empty reservas}">
            <div class="alert alert-info">No hay reservas con esos criterios.</div>
        </c:when>
        <c:otherwise>
            <p class="small text-muted">${reservas.size()} reserva(s) encontrada(s).</p>
            <div class="table-responsive">
                <table class="table table-hover align-middle bg-white">
                    <thead class="table-light">
                        <tr><th>N.°</th><th>Paciente</th><th>Celular</th><th>Servicio</th><th>Fecha</th><th>Hora</th><th>Estado</th><th>Observación</th><th class="text-end">Acciones</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="r" items="${reservas}">
                        <tr>
                            <td>${r.id}</td>
                            <td><c:out value="${r.nombrePaciente}"/></td>
                            <td><c:out value="${r.telefonoPaciente}"/></td>
                            <td><c:out value="${r.nombreServicio}"/></td>
                            <td>${r.fechaTexto}</td>
                            <td>${r.horaTexto}</td>
                            <td><span class="badge estado-${r.estado}">${r.estado}</span></td>
                            <td class="small"><c:out value="${r.observacion}"/></td>
                            <td class="text-end">
                                <div class="d-inline-flex gap-1 flex-wrap justify-content-end">
                                    <a href="${ctx}/admin/reservas?accion=editar&id=${r.id}" class="btn btn-sm btn-outline-primary">Modificar</a>
                                    <c:if test="${r.estado == 'PENDIENTE'}">
                                        <form action="${ctx}/admin/reservas" method="post" class="d-inline">
                                            <input type="hidden" name="id" value="${r.id}">
                                            <input type="hidden" name="accion" value="confirmar">
                                            <button class="btn btn-sm btn-outline-success">Confirmar</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${r.estado != 'CANCELADA'}">
                                        <form action="${ctx}/admin/reservas" method="post" class="d-inline"
                                              data-confirmar="¿Cancelar la reserva N.° ${r.id}?">
                                            <input type="hidden" name="id" value="${r.id}">
                                            <input type="hidden" name="accion" value="cancelar">
                                            <button class="btn btn-sm btn-outline-danger">Cancelar</button>
                                        </form>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
