/* Validaciones del lado del cliente con jQuery + estilos de Bootstrap.
   El servidor vuelve a validar todo; esto solo ayuda al usuario. */
$(function () {

    var celularValido = function (valor) {
        return /^9\d{8}$/.test(valor.replace(/[\s-]/g, ''));
    };
    var nombreValido = function (valor) {
        var v = $.trim(valor);
        return v.length >= 3 && /^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ .'-]+$/.test(v);
    };
    var passwordValida = function (valor) {
        return valor.length >= 8 && /[A-Za-z]/.test(valor) && /\d/.test(valor);
    };

    // Marca el campo como válido o inválido y devuelve el resultado
    function marcar($campo, ok) {
        $campo.toggleClass('is-invalid', !ok);
        return ok;
    }

    // ---------- Registro ----------
    $('#formRegistro').on('submit', function (e) {
        var ok = true;
        ok = marcar($('#nombre'), nombreValido($('#nombre').val())) && ok;
        ok = marcar($('#telefono'), celularValido($('#telefono').val())) && ok;
        ok = marcar($('#password'), passwordValida($('#password').val())) && ok;
        ok = marcar($('#confirmarPassword'),
                $('#confirmarPassword').val() !== '' && $('#confirmarPassword').val() === $('#password').val()) && ok;
        if (!ok) { e.preventDefault(); }
    });

    // ---------- Login paciente ----------
    $('#formLogin').on('submit', function (e) {
        var ok = marcar($('#telefono'), celularValido($('#telefono').val()));
        ok = marcar($('#password'), $('#password').val() !== '') && ok;
        if (!ok) { e.preventDefault(); }
    });

    // ---------- Login doctor ----------
    $('#formLoginDoctor').on('submit', function (e) {
        var ok = marcar($('#usuario'), $.trim($('#usuario').val()) !== '');
        ok = marcar($('#password'), $('#password').val() !== '') && ok;
        if (!ok) { e.preventDefault(); }
    });

    // ---------- Paciente (admin) ----------
    $('#formPaciente').on('submit', function (e) {
        var ok = marcar($('#nombre'), nombreValido($('#nombre').val()));
        ok = marcar($('#telefono'), celularValido($('#telefono').val())) && ok;
        if (!ok) { e.preventDefault(); }
    });

    // ---------- Servicio (admin) ----------
    $('#formServicio').on('submit', function (e) {
        var nombre = $.trim($('#nombre').val());
        var descripcion = $.trim($('#descripcion').val());
        var precio = parseFloat($('#precio').val());
        var ok = marcar($('#nombre'), nombre.length >= 3 && nombre.length <= 80);
        ok = marcar($('#descripcion'), descripcion.length >= 10 && descripcion.length <= 300) && ok;
        ok = marcar($('#precio'), !isNaN(precio) && precio > 0) && ok;
        if (!ok) { e.preventDefault(); }
    });

    // ---------- Reporte por periodo ----------
    $('#formReportePeriodo').on('submit', function (e) {
        var ok = $('#desde').val() !== '' && $('#hasta').val() !== '' && $('#hasta').val() >= $('#desde').val();
        if (!marcar($('#hasta'), ok)) { e.preventDefault(); }
    });

    // ---------- Reserva: carga de horas por AJAX ----------
    var $formReserva = $('#formReserva, #formReservaAdmin');
    if ($formReserva.length) {
        var esAdmin = $formReserva.attr('id') === 'formReservaAdmin';
        var $hora = $('#hora');

        function cargarHoras() {
            var fecha = $('#fecha').val();
            var horaPrevia = $hora.data('hora-previa');
            if (!fecha) { return; }

            $hora.prop('disabled', true).html('<option value="">Cargando horarios...</option>');
            $.getJSON($formReserva.data('url-disponibilidad'), { fecha: fecha })
                .done(function (datos) {
                    $hora.empty();
                    if (datos.horas.length === 0) {
                        $hora.append('<option value="">Domingo: consultorio cerrado</option>');
                        return;
                    }
                    $hora.append('<option value="">-- Seleccione la hora --</option>');
                    $.each(datos.horas, function (i, h) {
                        var esPrevia = h.hora === horaPrevia;
                        var texto = h.hora + (h.libre ? '' : (esPrevia && esAdmin ? ' (actual)' : ' (ocupado)'));
                        var $op = $('<option>').val(h.hora).text(texto);
                        // El paciente no puede elegir horas ocupadas; el doctor sí ve su hora actual
                        if (!h.libre && !(esAdmin && esPrevia)) { $op.prop('disabled', true); }
                        if (esPrevia) { $op.prop('selected', true); }
                        $hora.append($op);
                    });
                })
                .fail(function () {
                    $hora.html('<option value="">No se pudo consultar la disponibilidad</option>');
                })
                .always(function () { $hora.prop('disabled', false); });
        }

        $('#fecha').on('change', function () {
            $hora.data('hora-previa', esAdmin ? $hora.data('hora-previa') : '');
            cargarHoras();
        });
        cargarHoras(); // si la fecha ya viene llena (error de validación o edición)

        $formReserva.on('submit', function (e) {
            var ok = true;
            if ($('#servicioId').length) {
                ok = marcar($('#servicioId'), $('#servicioId').val() !== '') && ok;
            }
            var fecha = $('#fecha').val();
            var domingo = fecha && new Date(fecha + 'T00:00:00').getDay() === 0;
            ok = marcar($('#fecha'), fecha !== '' && !domingo) && ok;
            ok = marcar($hora, $hora.val() !== '' && $hora.val() !== null) && ok;
            if (!ok) { e.preventDefault(); }
        });
    }

    // ---------- Confirmación antes de acciones delicadas ----------
    $('form[data-confirmar]').on('submit', function (e) {
        if (!window.confirm($(this).data('confirmar'))) { e.preventDefault(); }
    });

    // Quita el mensaje de error al corregir el campo
    $('input, select, textarea').on('input change', function () {
        $(this).removeClass('is-invalid');
    });
});
