<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Inicio" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<c:set var="img" value="${applicationScope.imagenes}" />

<%-- ====================== PORTADA ====================== --%>
<header class="portada" id="inicio">
    <c:if test="${not empty img['banner']}">
        <img src="${ctx}/${img['banner']}" alt="Dental Nova – Centro Odontológico" class="portada-imagen">
    </c:if>
    <div class="portada-texto">
        <div class="container text-center">
            <h1 class="h2 fw-bold mb-1">Dental Nova – Centro Odontológico</h1>
            <p class="lead eslogan mb-2">“Sonrisas saludables, confianza en cada atención.”</p>
            <p class="mb-3">Atención odontológica cercana, moderna y de confianza en San Borja.</p>
            <a href="#servicios" class="btn btn-light me-2">Ver servicios</a>
            <c:if test="${usuario.rol != 'ADMIN'}">
                <a href="${ctx}/paciente/reservar" class="btn btn-reservar">Reservar cita</a>
            </c:if>
        </div>
    </div>
</header>

<c:if test="${not empty applicationScope.errorConfiguracion}">
    <div class="container mt-3">
        <div class="alert alert-warning"><c:out value="${applicationScope.errorConfiguracion}"/></div>
    </div>
</c:if>

<%-- ====================== NOSOTROS ====================== --%>
<section class="container seccion" id="nosotros">
    <div class="row align-items-center g-4">
        <div class="col-md-5">
            <c:choose>
                <c:when test="${not empty img['dentista']}">
                    <img src="${ctx}/${img['dentista']}" class="img-fluid rounded-4 shadow foto-dentista"
                         alt="Dr. Sebastián Alejandro Ramírez Castillo en su consultorio">
                </c:when>
                <c:otherwise><div class="foto-faltante">Foto del doctor no disponible</div></c:otherwise>
            </c:choose>
        </div>
        <div class="col-md-7">
            <h2 class="titulo-seccion">Nosotros</h2>
            <p class="eslogan-secundario">“Sonrisas saludables, confianza en cada atención.”</p>
            <p>Dental Nova nace con el propósito de ofrecer una atención odontológica cercana, moderna y de confianza.
               Nuestro compromiso es ayudar a cada paciente a mantener una sonrisa saludable mediante tratamientos
               personalizados, tecnología adecuada y un trato amable. Buscamos que cada visita sea una experiencia
               cómoda y satisfactoria.</p>
            <h3 class="h5 mt-4 mb-1">Dr. Sebastián Alejandro Ramírez Castillo</h3>
            <p class="text-muted mb-0">Odontología General, Ortodoncia y Estética Dental.</p>
        </div>
    </div>

    <%-- Galería pequeña con las fotos complementarias, solo si existen --%>
    <c:if test="${not empty img['presentacion'] or not empty img['consultoria']}">
        <div class="row g-3 mt-4">
            <c:if test="${not empty img['presentacion']}">
                <div class="col-md-6">
                    <img src="${ctx}/${img['presentacion']}" class="img-fluid rounded-4 galeria-foto" alt="Presentación del consultorio Dental Nova">
                </div>
            </c:if>
            <c:if test="${not empty img['consultoria']}">
                <div class="col-md-6">
                    <img src="${ctx}/${img['consultoria']}" class="img-fluid rounded-4 galeria-foto" alt="Atención en el consultorio Dental Nova">
                </div>
            </c:if>
        </div>
    </c:if>
</section>

<%-- ====================== SERVICIOS ====================== --%>
<section class="seccion fondo-claro" id="servicios">
    <div class="container">
        <h2 class="titulo-seccion text-center">Servicios odontológicos</h2>
        <p class="text-center text-muted nota-precios">
            Precios referenciales para fines demostrativos; pueden variar según la evaluación odontológica.
        </p>
        <c:if test="${not empty avisoServicios and empty applicationScope.errorConfiguracion}">
            <div class="alert alert-warning"><c:out value="${avisoServicios}"/></div>
        </c:if>
        <div class="row g-4 mt-1">
            <c:forEach var="s" items="${servicios}">
                <div class="col-sm-6 col-lg-4">
                    <div class="card h-100 tarjeta-servicio">
                        <c:choose>
                            <c:when test="${not empty s.imagen and not empty img[s.imagen]}">
                                <img src="${ctx}/${img[s.imagen]}" class="card-img-top" alt="${fn:escapeXml(s.nombre)}">
                            </c:when>
                            <c:otherwise><div class="card-img-top foto-faltante">Imagen no disponible</div></c:otherwise>
                        </c:choose>
                        <div class="card-body d-flex flex-column">
                            <h3 class="h5 card-title"><c:out value="${s.nombre}"/></h3>
                            <p class="card-text flex-grow-1"><c:out value="${s.descripcion}"/></p>
                            <p class="precio mb-1"><c:out value="${s.precioTexto}"/></p>
                            <c:if test="${s.precioDesde}">
                                <p class="small text-muted mb-2">El costo final depende de la evaluación.</p>
                            </c:if>
                            <c:if test="${usuario.rol != 'ADMIN'}">
                                <a href="${ctx}/paciente/reservar?servicioId=${s.id}" class="btn btn-outline-primary btn-sm mt-auto">Reservar este servicio</a>
                            </c:if>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</section>

<%-- ====================== UBICACIÓN Y HORARIO ====================== --%>
<section class="container seccion" id="ubicacion">
    <h2 class="titulo-seccion text-center">Ubicación y horario</h2>
    <div class="row g-4 mt-1 justify-content-center">
        <div class="col-md-6">
            <div class="card h-100 p-4">
                <h3 class="h5">Dirección</h3>
                <p>Av. Javier Prado Este 2450, San Borja, Lima, Perú.</p>
                <h3 class="h5">Teléfono</h3>
                <p><a href="tel:987321654">987 321 654</a></p>
                <a href="https://maps.app.goo.gl/b3GK9GjMWd2unusy6" target="_blank" rel="noopener"
                   class="btn btn-primary align-self-start">Ver ubicación en Google Maps</a>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card h-100 p-4">
                <h3 class="h5">Horario de atención</h3>
                <table class="table table-sm mb-0">
                    <tbody>
                        <tr><th scope="row">Lunes a viernes</th><td>9:00 a. m. a 7:00 p. m.</td></tr>
                        <tr><th scope="row">Sábados</th><td>9:00 a. m. a 3:00 p. m.</td></tr>
                        <tr><th scope="row">Domingos</th><td>Cerrado</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
