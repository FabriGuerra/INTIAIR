(function () {
  'use strict';
  Array.prototype.forEach.call(document.querySelectorAll('.bp'), function (bp) {
    var qrBox = bp.querySelector('[data-qr]'), bar = bp.querySelector('[data-barcode]');
    try {
      if (qrBox && window.qrcode) {
        var qr = window.qrcode(0, 'M'); qr.addData(bp.getAttribute('data-bcbp')); qr.make();
        qrBox.innerHTML = qr.createSvgTag({ cellSize: 4, margin: 0, scalable: true });
      }
      if (bar && window.JsBarcode) {
        window.JsBarcode(bar, bp.getAttribute('data-ticket'), { format: 'CODE128', displayValue: false, height: 44, width: 1.4, margin: 0 });
      }
    } catch (e) { if (window.console) console.error('No se pudo generar el código', e); }
  });
})();
