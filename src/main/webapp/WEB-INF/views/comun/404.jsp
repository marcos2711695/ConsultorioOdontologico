<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Página no encontrada" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion text-center">
    <h1 class="h3">Página no encontrada</h1>
    <p>La dirección solicitada no existe.</p>
    <a href="${ctx}/inicio" class="btn btn-primary mt-3">Volver al inicio</a>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
