// Muestra los campos profesionales solo para cuentas de veterinario y valida los documentos antes de enviar.
(function () {
  var MAX_DOCS = 3;
  var MAX_BYTES = 5 * 1024 * 1024;
  var form = document.querySelector('[data-register]');
  if (!form) return;
  var fields = form.querySelector('[data-vet-fields]');
  var docs = form.querySelector('[data-docs]');
  var error = form.querySelector('[data-docs-error]');

  function sync() {
    fields.disabled = form.querySelector('input[name=accountType]:checked').value !== 'VET';
  }

  form.addEventListener('change', function (e) {
    if (e.target.name === 'accountType') sync();
  });

  docs.addEventListener('change', function () {
    var msg = '';
    if (docs.files.length > MAX_DOCS) msg = 'Puedes adjuntar máximo ' + MAX_DOCS + ' archivos.';
    Array.prototype.forEach.call(docs.files, function (f) {
      if (!msg && f.size > MAX_BYTES) msg = '"' + f.name + '" pesa más de 5 MB.';
    });
    docs.setCustomValidity(msg);
    error.textContent = msg;
    error.hidden = !msg;
  });

  sync(); // el navegador puede restaurar "Veterinario" al volver atrás
})();
