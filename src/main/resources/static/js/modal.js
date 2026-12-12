// Modal reutilizable sobre <dialog>. Cualquier elemento con data-modal-open="id" lo abre,
// y data-modal-close, Escape o un clic fuera de la tarjeta lo cierran.
// Un mismo modal sirve para varias filas: el botón que lo abre puede traer
//   data-form-action="/ruta"   → se usa como action del formulario del modal
//   data-modal-context="texto" → se muestra en el elemento [data-modal-context] del modal
(function () {
  function open(id, opener) {
    var dialog = document.getElementById(id);
    if (!dialog || dialog.open) return;
    if (opener) {
      var form = dialog.querySelector('form');
      if (form && opener.dataset.formAction) form.action = opener.dataset.formAction;
      var context = dialog.querySelector('[data-modal-context]');
      if (context && opener.dataset.modalContext) context.textContent = opener.dataset.modalContext;
    }
    dialog.showModal();
  }

  function close(id) {
    var dialog = document.getElementById(id);
    if (dialog && dialog.open) dialog.close();
  }

  document.addEventListener('click', function (e) {
    var opener = e.target.closest('[data-modal-open]');
    if (opener) {
      e.preventDefault();
      // Pasar de un modal a otro (p. ej. de "Agendar cita" a "Agregar mascota") cierra el primero.
      var current = opener.closest('dialog');
      if (current) current.close();
      open(opener.dataset.modalOpen, opener);
      return;
    }
    var closer = e.target.closest('[data-modal-close]');
    if (closer && closer.closest('dialog')) closer.closest('dialog').close();
  });

  document.querySelectorAll('dialog.modal').forEach(function (dialog) {
    // Solo cerrar si el clic empezó y terminó en el fondo, para no cerrar al seleccionar texto.
    var downOnBackdrop = false;
    dialog.addEventListener('mousedown', function (e) { downOnBackdrop = e.target === dialog; });
    dialog.addEventListener('click', function (e) {
      if (downOnBackdrop && e.target === dialog) dialog.close();
    });
    dialog.addEventListener('close', function () {
      dialog.querySelectorAll('form').forEach(function (form) { form.reset(); });
    });
  });

  // El servidor pide reabrir un modal (p. ej. tras un error de validación) con <body data-open-modal="id">.
  if (document.body.dataset.openModal) open(document.body.dataset.openModal);

  window.PawModal = { open: open, close: close };
})();
