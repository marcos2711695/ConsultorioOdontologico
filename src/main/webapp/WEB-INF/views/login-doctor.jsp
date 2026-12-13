<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Acceso del doctor" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-4">
            <div class="card p-4 shadow-sm tarjeta-doctor">
                <h1 class="h3 mb-1">Acceso del doctor</h1>
                <p class="text-muted small">Ingreso exclusivo para la administración del consultorio.</p>
                <form action="${ctx}/acceso-doctor" method="post" id="formLoginDoctor" novalidate>
                    <div class="mb-3">
                        <label for="usuario" class="form-label">Nombre de usuario</label>
                        <input type="text" class="form-control" id="usuario" name="usuario" maxlength="40"
                               value="<c:out value='${usuarioIngresado}'/>" required autocomplete="username">
                        <div class="invalid-feedback">Ingrese su nombre de usuario.</div>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Contraseña</label>
                        <input type="password" class="form-control" id="password" name="password" required autocomplete="current-password">
                        <div class="invalid-feedback">Ingrese su contraseña.</div>
                    </div>
                    <button type="submit" class="btn btn-dark w-100">Ingresar al panel</button>
                </form>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
