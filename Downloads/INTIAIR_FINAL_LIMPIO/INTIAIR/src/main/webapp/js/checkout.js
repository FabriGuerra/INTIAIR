(function () {
  'use strict';
  var num = document.getElementById('numero'); if (!num) return;
  var name = document.getElementById('titular'), exp = document.getElementById('vencimiento');
  var pvNum = document.getElementById('pvNum'), pvName = document.getElementById('pvName'), pvExp = document.getElementById('pvExp'), pvBrand = document.getElementById('pvBrand');

  function marca(n) {
    if (/^4/.test(n)) return 'VISA';
    if (/^(5[1-5]|2[2-7])/.test(n)) return 'MASTERCARD';
    if (/^3[47]/.test(n)) return 'AMEX';
    if (/^(36|38|30[0-5])/.test(n)) return 'DINERS';
    return 'TARJETA';
  }
  num.addEventListener('input', function () {
    var d = num.value.replace(/\D/g, '').slice(0, 19);
    num.value = d.replace(/(.{4})/g, '$1 ').trim();
    var mask = (d + '                   ').slice(0, 16).replace(/ /g, '•').replace(/(.{4})/g, '$1 ').trim();
    pvNum.textContent = mask; pvBrand.textContent = marca(d);
  });
  exp.addEventListener('input', function () {
    var d = exp.value.replace(/\D/g, '').slice(0, 4);
    exp.value = d.length > 2 ? d.slice(0, 2) + '/' + d.slice(2) : d;
    pvExp.textContent = exp.value || 'MM/AA';
  });
  function nm() { pvName.textContent = (name.value || 'NOMBRE DEL TITULAR').toUpperCase(); }
  name.addEventListener('input', nm); nm();
})();
