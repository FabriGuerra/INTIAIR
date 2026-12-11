(function () {
  'use strict';
  var input = document.getElementById('foto-archivo');
  if (!input) return;
  var btnElegir = document.getElementById('foto-elegir');
  var btnGuardar = document.getElementById('foto-guardar');
  var campo = document.getElementById('foto-data');
  var vista = document.getElementById('foto-preview');
  var error = document.getElementById('foto-error');
  var LADO = 320;

  function mostrarError(t) { error.textContent = t; error.classList.toggle('hidden', !t); }

  btnElegir.addEventListener('click', function () { input.click(); });

  input.addEventListener('change', function () {
    mostrarError('');
    var archivo = input.files && input.files[0];
    if (!archivo) return;
    if (!/^image\//.test(archivo.type)) { mostrarError('El archivo debe ser una imagen (JPG o PNG).'); return; }
    if (archivo.size > 15 * 1024 * 1024) { mostrarError('La imagen es demasiado pesada (máximo 15 MB).'); return; }
    var lector = new FileReader();
    lector.onerror = function () { mostrarError('No se pudo leer el archivo.'); };
    lector.onload = function () {
      var img = new Image();
      img.onerror = function () { mostrarError('No se pudo abrir la imagen. Prueba con un JPG o PNG.'); };
      img.onload = function () {
        var lado = Math.min(img.width, img.height);
        var lienzo = document.createElement('canvas');
        lienzo.width = LADO; lienzo.height = LADO;
        var ctx = lienzo.getContext('2d');
        ctx.fillStyle = '#fff'; ctx.fillRect(0, 0, LADO, LADO);
        ctx.imageSmoothingQuality = 'high';
        ctx.drawImage(img, (img.width - lado) / 2, (img.height - lado) / 2, lado, lado, 0, 0, LADO, LADO);
        var datos = lienzo.toDataURL('image/jpeg', 0.88);
        campo.value = datos;
        var vp = document.createElement('img');
        vp.className = 'avatar'; vp.alt = ''; vp.src = datos;
        vp.style.width = '96px'; vp.style.height = '96px';
        vista.innerHTML = ''; vista.appendChild(vp);
        btnGuardar.classList.remove('hidden');
      };
      img.src = lector.result;
    };
    lector.readAsDataURL(archivo);
  });
})();
