// Vista previa de la foto y reducción a 800px antes de subirla, para no enviar fotos de celular de varios MB.
(function () {
  var MAX_SIDE = 800;
  var MAX_BYTES = 5 * 1024 * 1024;
  var TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];

  function shrink(file) {
    if (file.type === 'image/gif') return Promise.resolve(file); // conservar la animación
    return createImageBitmap(file).then(function (img) {
      var scale = Math.min(1, MAX_SIDE / Math.max(img.width, img.height));
      if (scale === 1 && file.size < 500 * 1024) return file;
      var canvas = document.createElement('canvas');
      canvas.width = Math.round(img.width * scale);
      canvas.height = Math.round(img.height * scale);
      var ctx = canvas.getContext('2d');
      ctx.fillStyle = '#fff'; // fondo blanco para PNG transparentes al pasar a JPG
      ctx.fillRect(0, 0, canvas.width, canvas.height);
      ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
      return new Promise(function (resolve) {
        canvas.toBlob(function (blob) {
          resolve(blob ? new File([blob], file.name.replace(/\.\w+$/, '') + '.jpg', { type: 'image/jpeg' }) : file);
        }, 'image/jpeg', 0.85);
      });
    }).catch(function () { return file; });
  }

  function init(field) {
    var input = field.querySelector('[data-photo-input]');
    var preview = field.querySelector('[data-photo-preview]');
    var error = field.querySelector('[data-photo-error]');
    var placeholder = preview.src;

    function showPreview(src) {
      if (preview.src.indexOf('blob:') === 0) URL.revokeObjectURL(preview.src);
      preview.src = src;
    }
    function fail(msg) {
      error.textContent = msg;
      error.hidden = false;
      input.value = '';
      showPreview(placeholder);
    }

    field.querySelector('[data-photo-pick]').addEventListener('click', function () { input.click(); });
    input.addEventListener('change', function () {
      error.hidden = true;
      var file = input.files[0];
      if (!file) { showPreview(placeholder); return; }
      if (TYPES.indexOf(file.type) < 0) { fail('Formato no permitido. Usa JPG, PNG, WebP o GIF.'); return; }
      shrink(file).then(function (out) {
        if (out.size > MAX_BYTES) { fail('La foto no puede superar 5 MB.'); return; }
        if (out !== file) {
          var dt = new DataTransfer();
          dt.items.add(out);
          input.files = dt.files;
        }
        showPreview(URL.createObjectURL(out));
      });
    });
    if (input.form) input.form.addEventListener('reset', function () { error.hidden = true; showPreview(placeholder); });
  }

  document.querySelectorAll('[data-photo-field]').forEach(init);
})();
