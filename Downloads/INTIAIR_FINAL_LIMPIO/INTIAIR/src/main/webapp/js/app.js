(function () {
  'use strict';
  function $all(s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); }

  $all('[data-nav]').forEach(function (b) {
    b.addEventListener('click', function () { document.getElementById('navlinks').classList.toggle('open'); });
  });
  $all('[data-sidebar]').forEach(function (b) {
    b.addEventListener('click', function () { document.getElementById('sidebar').classList.toggle('open'); });
  });

  $all('[data-toggle-pass]').forEach(function (b) {
    b.addEventListener('click', function () {
      var i = document.getElementById(b.getAttribute('data-toggle-pass'));
      i.type = i.type === 'password' ? 'text' : 'password';
    });
  });

  $all('form[data-confirm]').forEach(function (f) {
    f.addEventListener('submit', function (e) { if (!window.confirm(f.getAttribute('data-confirm'))) e.preventDefault(); });
  });

  $all('form[data-pedir-clave]').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      var c = window.prompt('Nueva contraseña para este usuario (mínimo 8 caracteres, con letras y números):');
      if (!c) { e.preventDefault(); return; }
      f.querySelector('input[name=nueva]').value = c;
    });
  });

  $all('[data-autosubmit]').forEach(function (s) {
    s.addEventListener('change', function () { s.form.submit(); });
  });

  $all('[data-print]').forEach(function (b) { b.addEventListener('click', function () { window.print(); }); });

  $all('.tab[data-tab]').forEach(function (t) {
    t.addEventListener('click', function () {
      $all('.tab[data-tab]').forEach(function (x) { x.classList.toggle('active', x === t); });
      $all('.tab-panel').forEach(function (p) { p.classList.toggle('hidden', p.id !== 'tab-' + t.getAttribute('data-tab')); });
    });
  });

  $all('.alert-ok').forEach(function (a) { setTimeout(function () { a.style.transition = 'opacity .6s'; a.style.opacity = '0'; setTimeout(function () { a.style.display = 'none'; }, 700); }, 6000); });
})();
