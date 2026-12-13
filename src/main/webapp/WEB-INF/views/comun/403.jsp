<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Acceso denegado" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion text-center">
    <h1 class="h3">Acceso denegado</h1>
    <p>No tiene permiso para ver esta página.</p>
    <a href="${ctx}/inicio" class="btn btn-primary mt-3">Volver al inicio</a>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
