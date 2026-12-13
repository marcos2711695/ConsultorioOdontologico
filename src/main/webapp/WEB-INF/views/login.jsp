<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Iniciar sesión" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-4">
            <div class="card p-4 shadow-sm">
                <h1 class="h3 mb-1">Iniciar sesión</h1>
                <p class="text-muted small">Acceso para pacientes.</p>
                <form action="${ctx}/login" method="post" id="formLogin" novalidate>
                    <div class="mb-3">
                        <label for="telefono" class="form-label">Número de celular</label>
                        <input type="tel" class="form-control" id="telefono" name="telefono" maxlength="11"
                               placeholder="9XXXXXXXX" value="<c:out value='${telefono}'/>" required autocomplete="tel">
                        <div class="invalid-feedback">Ingrese un celular de 9 dígitos que empiece con 9.</div>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Contraseña</label>
                        <input type="password" class="form-control" id="password" name="password" required autocomplete="current-password">
                        <div class="invalid-feedback">Ingrese su contraseña.</div>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Ingresar</button>
                </form>
                <p class="small text-center mt-3 mb-0">¿No tiene cuenta? <a href="${ctx}/registro">Regístrese</a></p>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
