<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Registrarse" />
<%@ include file="/WEB-INF/views/comun/cabecera.jspf" %>
<main class="container seccion">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="card p-4 shadow-sm">
                <h1 class="h3 mb-1">Registro de paciente</h1>
                <p class="text-muted small">Cree su cuenta para solicitar citas en línea.</p>
                <form action="${ctx}/registro" method="post" id="formRegistro" novalidate>
                    <div class="mb-3">
                        <label for="nombre" class="form-label">Nombre completo</label>
                        <input type="text" class="form-control" id="nombre" name="nombre" maxlength="100"
                               value="<c:out value='${nombre}'/>" required autocomplete="name">
                        <div class="invalid-feedback">Ingrese su nombre completo (solo letras).</div>
                    </div>
                    <div class="mb-3">
                        <label for="telefono" class="form-label">Número de celular</label>
                        <input type="tel" class="form-control" id="telefono" name="telefono" maxlength="11"
                               placeholder="9XXXXXXXX" value="<c:out value='${telefono}'/>" required autocomplete="tel">
                        <div class="invalid-feedback">El celular debe tener 9 dígitos y empezar con 9.</div>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Contraseña</label>
                        <input type="password" class="form-control" id="password" name="password" maxlength="64"
                               required autocomplete="new-password">
                        <div class="form-text">Mínimo 8 caracteres, con letras y números.</div>
                        <div class="invalid-feedback">Mínimo 8 caracteres, con letras y números.</div>
                    </div>
                    <div class="mb-3">
                        <label for="confirmarPassword" class="form-label">Confirmar contraseña</label>
                        <input type="password" class="form-control" id="confirmarPassword" name="confirmarPassword"
                               maxlength="64" required autocomplete="new-password">
                        <div class="invalid-feedback">Las contraseñas no coinciden.</div>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Registrarme</button>
                </form>
                <p class="small text-center mt-3 mb-0">¿Ya tiene cuenta? <a href="${ctx}/login">Inicie sesión</a></p>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
