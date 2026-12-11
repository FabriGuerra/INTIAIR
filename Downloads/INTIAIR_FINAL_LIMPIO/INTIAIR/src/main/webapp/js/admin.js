(function () {
  'use strict';
  function $all(s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); }
  function $(id) { return document.getElementById(id); }

  function abrir(f) { f.classList.remove('hidden'); f.scrollIntoView({ behavior: 'smooth', block: 'center' }); }
  function limpiar(f) { f.reset(); var h = f.querySelector('input[name=id]'); if (h) h.value = ''; }
  $all('[data-nuevo]').forEach(function (b) { b.addEventListener('click', function () { var f = $(b.getAttribute('data-nuevo')); limpiar(f); abrir(f); }); });
  $all('[data-cerrar-form]').forEach(function (b) { b.addEventListener('click', function () { b.closest('form').classList.add('hidden'); }); });
  $all('[data-edit-air]').forEach(function (b) {
    b.addEventListener('click', function () {
      var f = $('form-aeronave'); limpiar(f);
      ['id', 'matricula', 'modelo', 'capacidad', 'estado'].forEach(function (c) { $('air-' + c).value = b.getAttribute('data-' + c); });
      abrir(f);
    });
  });
  $all('[data-edit-route]').forEach(function (b) {
    b.addEventListener('click', function () {
      var f = $('form-ruta'); limpiar(f);
      ['id', 'codigo', 'origen', 'destino', 'duracion', 'estado'].forEach(function (c) { $('route-' + c).value = b.getAttribute('data-' + c); });
      abrir(f);
    });
  });

  var fv = $('formVuelo');
  if (fv) {
    var ruta = $('v-ruta');
    ruta.addEventListener('change', function () {
      var o = ruta.options[ruta.selectedIndex];
      if (o && o.getAttribute('data-dur')) $('v-duracion').value = o.getAttribute('data-dur');
    });
    $all('[data-nuevo-vuelo]').forEach(function (b) {
      b.addEventListener('click', function () { limpiar(fv); $('formVueloTitulo').textContent = 'Programar vuelo'; abrir(fv); });
    });
    $all('[data-editar-vuelo]').forEach(function (b) {
      b.addEventListener('click', function () {
        limpiar(fv); $('formVueloTitulo').textContent = 'Editar vuelo ' + b.getAttribute('data-codigo');
        $('v-id').value = b.getAttribute('data-id'); $('v-codigo').value = b.getAttribute('data-codigo');
        $('v-salida').value = b.getAttribute('data-salida'); $('v-duracion').value = b.getAttribute('data-duracion');
        $('v-aeronave').value = b.getAttribute('data-aeronave'); $('v-precio').value = b.getAttribute('data-precio');
        $('v-puerta').value = b.getAttribute('data-puerta') || ''; $('v-terminal').value = b.getAttribute('data-terminal') || '';
        $('v-estado').value = b.getAttribute('data-estado');
        var key = b.getAttribute('data-ruta');
        Array.prototype.forEach.call(ruta.options, function (o) { if (o.getAttribute('data-key') === key) ruta.value = o.value; });
        abrir(fv);
      });
    });
  }

  $all('[data-chart="area"]').forEach(function (box) {
    var labels = box.getAttribute('data-labels').split(','), vals = box.getAttribute('data-values').split(',').map(Number);
    var W = 640, H = 240, L = 46, R = 14, T = 14, B = 28, max = Math.max.apply(null, vals.concat([1]));
    var step = Math.pow(10, Math.floor(Math.log10(max))); max = Math.ceil(max / step) * step;
    var x = function (i) { return L + (vals.length === 1 ? 0 : i * (W - L - R) / (vals.length - 1)); };
    var y = function (v) { return T + (H - T - B) * (1 - v / max); };
    var s = '<svg viewBox="0 0 ' + W + ' ' + H + '" preserveAspectRatio="none"><defs><linearGradient id="ag" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#E81A40" stop-opacity=".45"/><stop offset="1" stop-color="#E81A40" stop-opacity="0"/></linearGradient></defs>';
    for (var g = 0; g <= 4; g++) {
      var gv = max * g / 4, gy = y(gv);
      s += '<line x1="' + L + '" x2="' + (W - R) + '" y1="' + gy + '" y2="' + gy + '" stroke="#E7E4F2"/><text x="' + (L - 6) + '" y="' + (gy + 3) + '" text-anchor="end">' + (gv >= 1000 ? Math.round(gv / 1000) + 'k' : Math.round(gv)) + '</text>';
    }
    var pts = vals.map(function (v, i) { return x(i) + ',' + y(v); });
    s += '<polygon fill="url(#ag)" points="' + x(0) + ',' + y(0) + ' ' + pts.join(' ') + ' ' + x(vals.length - 1) + ',' + y(0) + '"/>';
    s += '<polyline fill="none" stroke="#E81A40" stroke-width="2.5" stroke-linejoin="round" points="' + pts.join(' ') + '"/>';
    vals.forEach(function (v, i) {
      s += '<circle cx="' + x(i) + '" cy="' + y(v) + '" r="3.5" fill="#fff" stroke="#15005D" stroke-width="2"><title>' + labels[i] + ': S/ ' + v.toLocaleString('en-US') + '</title></circle>';
      if (i % 2 === 0 || vals.length < 9) s += '<text x="' + x(i) + '" y="' + (H - 8) + '" text-anchor="middle">' + labels[i] + '</text>';
    });
    box.innerHTML = s + '</svg>';
  });

  var donut = $('sales-donut');
  if (donut) {
    var colores = { Economica: '#15005D', Ejecutiva: '#3A1D9A', Premium: '#E81A40', SinClase: '#A59DC5' }, total = 0;
    var datos = $all('.reports-legend-item').map(function (el) {
      var v = Math.max(0, Number(el.getAttribute('data-value')) || 0), c = colores[el.getAttribute('data-class')] || colores.SinClase;
      var i = el.querySelector('i'); if (i) i.style.background = c; total += v; return { v: v, c: c };
    });
    if (total > 0) {
      var acc = 0, seg = datos.filter(function (d) { return d.v > 0; }).map(function (d) {
        var ini = acc; acc += 100 * d.v / total; return d.c + ' ' + ini.toFixed(3) + '% ' + acc.toFixed(3) + '%';
      });
      donut.style.background = 'conic-gradient(' + seg.join(',') + ')';
    }
  }
})();
