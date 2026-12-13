<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Error" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion text-center">
    <h1 class="h3">Ocurrió un problema</h1>
    <c:if test="${empty requestScope.error}">
        <p>No se pudo completar la operación. Intente nuevamente en unos minutos.</p>
    </c:if>
    <a href="${ctx}/inicio" class="btn btn-primary mt-3">Volver al inicio</a>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
