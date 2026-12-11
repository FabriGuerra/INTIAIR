(function () {
  var meta = document.getElementById('ev-ctx');
  if (!meta) return;
  var ctx = meta.dataset.ctx, conSesion = meta.dataset.sesion === 'true';
  var filas = document.getElementById('ev-filas'), filtro = document.getElementById('ev-filtro'),
      selCiudad = document.getElementById('ev-ciudad');
  var vuelos = [];

  function mostrar(id, si) { document.getElementById(id).classList.toggle('d-none', !si); }
  function hora(iso) { return iso ? iso.substring(11, 16) : '—'; }
  function dia(iso) { return iso ? iso.substring(8, 10) + '/' + iso.substring(5, 7) : ''; }
  function texto(t) { var d = document.createElement('span'); d.textContent = t == null ? '' : String(t); return d.innerHTML; }
  function insignia(estado) {
    var c = { 'Cancelado': 'text-bg-danger', 'Retrasado': 'text-bg-warning', 'En vuelo': 'text-bg-info', 'Finalizado': 'text-bg-secondary' }[estado] || 'text-bg-success';
    return '<span class="badge rounded-pill ' + c + '">' + texto(estado) + '</span>';
  }

  function pintar() {
    var q = filtro.value.trim().toLowerCase(), ciudad = selCiudad.value;
    var lista = vuelos.filter(function (v) {
      var t = (v.codigo + ' ' + v.origen + ' ' + v.destino + ' ' + v.origenIata + ' ' + v.destinoIata).toLowerCase();
      return (!q || t.indexOf(q) >= 0) && (!ciudad || v.origen === ciudad || v.destino === ciudad);
    });
    filas.innerHTML = lista.map(function (v) {
      var barra = v.ocupacionPct >= 80 ? 'bg-danger' : '';
      var accion = !v.vendible ? ''
        : '<a class="btn btn-sm btn-gold" href="' + ctx + (conSesion ? '/asientos?vuelo=' + v.id : '/login') + '">Reservar</a>';
      return '<tr>' +
        '<td><b>' + texto(v.codigo) + '</b><div class="small text-body-secondary">' + texto(v.aeronave || '') + '</div></td>' +
        '<td><b>' + texto(v.origenIata) + ' → ' + texto(v.destinoIata) + '</b><div class="small text-body-secondary">' + texto(v.origen) + ' – ' + texto(v.destino) + '</div></td>' +
        '<td class="nowrap"><b>' + hora(v.salida) + '</b> <span class="small text-body-secondary">' + dia(v.salida) + '</span></td>' +
        '<td>' + hora(v.embarque) + '</td>' +
        '<td>' + texto(v.puerta || '—') + (v.terminal ? ' <span class="small text-body-secondary">T' + texto(v.terminal) + '</span>' : '') + '</td>' +
        '<td style="min-width:120px"><div class="progress ocupacion" role="progressbar" aria-valuenow="' + v.ocupacionPct + '" aria-valuemin="0" aria-valuemax="100">' +
        '<div class="progress-bar ' + barra + '" style="width:' + v.ocupacionPct + '%"></div></div><span class="small">' + v.asientosLibres + ' libres</span></td>' +
        '<td>' + insignia(v.estado) + '</td><td class="right">' + accion + '</td></tr>';
    }).join('');
    mostrar('ev-tabla-wrap', lista.length > 0);
    mostrar('ev-vacio', lista.length === 0);
  }

  function json(url) {
    return fetch(url, { headers: { 'Accept': 'application/json' }, credentials: 'same-origin' })
      .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); });
  }

  function cargar(avisar) {
    mostrar('ev-cargando', true); mostrar('ev-error', false);
    json(ctx + '/api/v1/vuelos').then(function (datos) {
      vuelos = datos;
      document.getElementById('ev-n-prog').textContent = datos.filter(function (v) { return v.estado === 'Programado'; }).length;
      document.getElementById('ev-n-ret').textContent = datos.filter(function (v) { return v.estado === 'Retrasado'; }).length;
      document.getElementById('ev-hora').textContent = meta.dataset.actualizado + ' ' + new Date().toLocaleTimeString().substring(0, 5);
      pintar();
      if (avisar) {
        document.getElementById('ev-toast-texto').textContent = datos.length + ' vuelos actualizados';
        bootstrap.Toast.getOrCreateInstance(document.getElementById('ev-toast')).show();
      }
    }).catch(function () {
      mostrar('ev-error', true); mostrar('ev-tabla-wrap', false); mostrar('ev-vacio', false);
    }).finally(function () { mostrar('ev-cargando', false); });
  }

  json(ctx + '/api/v1/ciudades').then(function (c) {
    document.getElementById('ev-n-ciu').textContent = c.length;
    c.forEach(function (x) {
      var o = document.createElement('option'); o.value = x.ciudad; o.textContent = x.ciudad + ' (' + x.iata + ')'; selCiudad.appendChild(o);
    });
  }).catch(function () { });

  filtro.addEventListener('input', pintar);
  selCiudad.addEventListener('change', pintar);
  document.getElementById('ev-actualizar').addEventListener('click', function () { cargar(true); });
  cargar(false);
  setInterval(function () { cargar(false); }, 60000);
})();