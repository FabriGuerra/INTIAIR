(function () {
  'use strict';
  var form = document.getElementById('bookingForm');
  if (!form) return;
  var base = parseFloat(form.getAttribute('data-base')), max = parseInt(form.getAttribute('data-max'), 10);
  var perfilNombre = form.getAttribute('data-nombre') || '', perfilDoc = form.getAttribute('data-doc') || '';
  var list = document.getElementById('paxList'), vacio = document.getElementById('paxEmpty');
  var totals = document.getElementById('totals'), btn = document.getElementById('confirmBtn');
  var sel = [], datos = {};

  function money(n) { return 'S/ ' + n.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 }); }
  function el(tag, cls, txt) { var e = document.createElement(tag); if (cls) e.className = cls; if (txt) e.textContent = txt; return e; }
  function field(label, name, value, attrs) {
    var w = el('div', 'field'), l = el('label', null, label), i = el('input');
    i.name = name; i.value = value || ''; i.required = true;
    Object.keys(attrs || {}).forEach(function (k) { i.setAttribute(k, attrs[k]); });
    w.appendChild(l); w.appendChild(i); return { wrap: w, input: i };
  }
  function nombreClase(c) { return c === 'Economica' ? 'Económica' : c; }

  function render() {
    list.innerHTML = '';
    var total = 0;
    sel.forEach(function (s, idx) {
      var d = datos[s.seat] || (datos[s.seat] = { nombre: idx === 0 ? perfilNombre : '', doc: idx === 0 ? perfilDoc : '' });
      var precio = base * s.mult; total += precio;
      var card = el('div', 'pax'), head = el('div', 'head');
      var t = el('span', null, 'Asiento ' + s.seat);
      var b = el('span', 'badge ' + (s.clase === 'Premium' ? 'gold' : s.clase === 'Ejecutiva' ? 'info' : ''), nombreClase(s.clase));
      t.appendChild(b);
      var x = el('button', 'btn btn-sm btn-ghost', 'Quitar'); x.type = 'button';
      x.addEventListener('click', function () { toggle(document.querySelector('.seat[data-seat="' + s.seat + '"]')); });
      head.appendChild(t); head.appendChild(x); card.appendChild(head);
      var h = el('input'); h.type = 'hidden'; h.name = 'asiento'; h.value = s.seat; card.appendChild(h);
      var fn = field('Nombre completo del pasajero', 'nombre', d.nombre, { maxlength: 100, autocomplete: 'off', placeholder: 'Como figura en el documento' });
      var fd = field('DNI / Pasaporte', 'documento', d.doc, { maxlength: 12, pattern: '[A-Za-z0-9]{6,12}', autocomplete: 'off' });
      fn.input.addEventListener('input', function () { d.nombre = fn.input.value; });
      fd.input.addEventListener('input', function () { d.doc = fd.input.value; });
      card.appendChild(fn.wrap); card.appendChild(fd.wrap);
      card.appendChild(el('div', 'line-item', '')).innerHTML = '<span class="muted">Tarifa ' + nombreClase(s.clase) + '</span><b>' + money(precio) + '</b>';
      list.appendChild(card);
    });
    if (!sel.length) list.appendChild(vacio);
    totals.classList.toggle('hidden', !sel.length);
    document.getElementById('nPax').textContent = sel.length + ' asiento(s)';
    document.getElementById('total').textContent = money(total);
    btn.disabled = !sel.length;
  }

  function toggle(b) {
    if (!b || b.disabled) return;
    var seat = b.getAttribute('data-seat'), i = sel.findIndex(function (s) { return s.seat === seat; });
    if (i >= 0) { sel.splice(i, 1); b.classList.remove('selected'); }
    else {
      if (sel.length >= max) { window.alert('Puedes seleccionar hasta ' + max + ' asientos por compra.'); return; }
      sel.push({ seat: seat, clase: b.getAttribute('data-clase'), mult: parseFloat(b.getAttribute('data-mult')) });
      b.classList.add('selected');
    }
    render();
  }
  Array.prototype.forEach.call(document.querySelectorAll('.seat:not(:disabled)'), function (b) {
    b.addEventListener('click', function () { toggle(b); });
  });
  render();
})();
