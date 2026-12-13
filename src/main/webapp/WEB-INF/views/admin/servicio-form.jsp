<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="${servicio.id == 0 ? 'Nuevo servicio' : 'Modificar servicio'}" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="row justify-content-center">
        <div class="col-lg-7">
            <div class="card p-4 shadow-sm">
                <h1 class="h3 mb-3">${titulo}</h1>
                <form action="${ctx}/admin/servicios" method="post" id="formServicio" novalidate>
                    <input type="hidden" name="accion" value="guardar">
                    <input type="hidden" name="id" value="${servicio.id}">
                    <div class="mb-3">
                        <label for="nombre" class="form-label">Nombre</label>
                        <input type="text" class="form-control" id="nombre" name="nombre" maxlength="80" required
                               value="<c:out value='${servicio.nombre}'/>">
                        <div class="invalid-feedback">Entre 3 y 80 caracteres.</div>
                    </div>
                    <div class="mb-3">
                        <label for="descripcion" class="form-label">Descripción</label>
                        <textarea class="form-control" id="descripcion" name="descripcion" rows="3" maxlength="300" required><c:out value="${servicio.descripcion}"/></textarea>
                        <div class="invalid-feedback">Entre 10 y 300 caracteres.</div>
                    </div>
                    <div class="row">
                        <div class="col-sm-6 mb-3">
                            <label for="precio" class="form-label">Precio (S/)</label>
                            <input type="number" class="form-control" id="precio" name="precio" min="0.01" max="99999" step="0.01" required
                                   value="${servicio.precio}">
                            <div class="invalid-feedback">Ingrese un precio mayor que cero.</div>
                        </div>
                        <div class="col-sm-6 mb-3">
                            <label for="imagen" class="form-label">Imagen (nombre del archivo sin extensión)</label>
                            <input type="text" class="form-control" id="imagen" name="imagen" maxlength="50"
                                   value="<c:out value='${servicio.imagen}'/>" placeholder="ejemplo: limpieza">
                            <div class="form-text">El archivo debe estar en la carpeta img del proyecto.</div>
                        </div>
                    </div>
                    <div class="form-check mb-2">
                        <input class="form-check-input" type="checkbox" id="precioDesde" name="precioDesde" ${servicio.precioDesde ? 'checked' : ''}>
                        <label class="form-check-label" for="precioDesde">Mostrar como “Desde S/ …”</label>
                    </div>
                    <div class="form-check mb-3">
                        <input class="form-check-input" type="checkbox" id="activo" name="activo" ${servicio.activo ? 'checked' : ''}>
                        <label class="form-check-label" for="activo">Servicio activo</label>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary">Guardar</button>
                        <a href="${ctx}/admin/servicios" class="btn btn-outline-secondary">Volver</a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
