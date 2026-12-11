(function () {
  'use strict';
  var box = document.getElementById('google-box');
  if (!box) return;
  var errorBox = document.getElementById('google-error');

  function mostrarError(texto) {
    if (!errorBox) return;
    errorBox.querySelector('span').textContent = texto;
    errorBox.classList.remove('hidden');
  }

  function alRecibirCredencial(respuesta) {
    if (errorBox) errorBox.classList.add('hidden');
    box.style.opacity = '.55';
    box.style.pointerEvents = 'none';
    var cuerpo = '_csrf=' + encodeURIComponent(box.getAttribute('data-csrf'))
      + '&next=' + encodeURIComponent(box.getAttribute('data-next') || '')
      + '&credential=' + encodeURIComponent(respuesta.credential);
    fetch(box.getAttribute('data-url'), {
      method: 'POST', credentials: 'same-origin',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: cuerpo
    }).then(function (r) {
      return r.json().catch(function () { return { ok: false, error: 'Sesión expirada. Recarga la página e inténtalo de nuevo.' }; });
    }).then(function (d) {
      if (d.ok) { window.location.href = d.redirect; return; }
      mostrarError(d.error || 'No se pudo iniciar sesión con Google.');
    }).catch(function () {
      mostrarError('No se pudo conectar con el servidor. Inténtalo de nuevo.');
    }).then(function () { box.style.opacity = ''; box.style.pointerEvents = ''; });
  }

  function iniciar() {
    if (!window.google || !google.accounts || !google.accounts.id) return false;
    google.accounts.id.initialize({ client_id: box.getAttribute('data-client-id'), callback: alRecibirCredencial });
    google.accounts.id.renderButton(box, {
      type: 'standard', theme: 'outline', size: 'large', text: 'continue_with', shape: 'pill', logo_alignment: 'left',
      width: Math.min(Math.max(box.clientWidth, 220), 400), locale: 'es'
    });
    return true;
  }

  var intentos = 0;
  var reloj = setInterval(function () {
    if (iniciar() || ++intentos > 100) {
      clearInterval(reloj);
      if (intentos > 100) mostrarError('No se pudo cargar el acceso con Google. Revisa tu conexión.');
    }
  }, 100);
})();
