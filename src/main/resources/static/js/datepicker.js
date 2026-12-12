(function () {
  var MONTHS = ['Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio', 'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'];
  var DAYS = ['Lu', 'Ma', 'Mi', 'Ju', 'Vi', 'Sa', 'Do'];
  var pad = function (n) { return String(n).padStart(2, '0'); };
  var iso = function (y, m, d) { return y + '-' + pad(m + 1) + '-' + pad(d); };

  function init(input) {
    var today = new Date();
    // data-range="future": solo fechas desde hoy hasta un año (citas). Por defecto: solo pasadas (nacimiento).
    var future = input.dataset.range === 'future';
    var minDate = new Date(today.getFullYear(), today.getMonth(), today.getDate());
    var maxDate = future ? new Date(today.getFullYear() + 1, today.getMonth(), today.getDate()) : minDate;
    if (!future) minDate = new Date(today.getFullYear() - 40, 0, 1);
    var years = [];
    for (var yy = maxDate.getFullYear(); yy >= minDate.getFullYear(); yy--) years.push(yy);
    // Un input readonly no participa en la validación nativa: "required" se revisa a mano al enviar.
    var required = input.required;
    input.required = false;
    var name = input.name;
    var hidden = document.createElement('input');
    hidden.type = 'hidden';
    hidden.name = name;
    input.removeAttribute('name');
    input.readOnly = true;

    var wrap = document.createElement('div');
    wrap.className = 'dp-wrap';
    input.parentNode.insertBefore(wrap, input);
    wrap.appendChild(input);
    wrap.appendChild(hidden);

    var pop = document.createElement('div');
    pop.className = 'dp-pop';
    pop.hidden = true;
    wrap.appendChild(pop);

    var selected = null; // {y, m, d}
    var view = { y: today.getFullYear(), m: today.getMonth() };

    function isOutOfRange(y, m, d) {
      var date = new Date(y, m, d);
      return date < minDate || date > maxDate;
    }

    function render() {
      var first = new Date(view.y, view.m, 1);
      var offset = (first.getDay() + 6) % 7; // semana empieza en lunes
      var days = new Date(view.y, view.m + 1, 0).getDate();
      var html = '<div class="dp-head">' +
        '<button type="button" class="dp-nav" data-nav="-1" aria-label="Mes anterior">‹</button>' +
        '<select class="dp-month" aria-label="Mes">' + MONTHS.map(function (n, i) {
          return '<option value="' + i + '"' + (i === view.m ? ' selected' : '') + '>' + n + '</option>';
        }).join('') + '</select>' +
        '<select class="dp-year" aria-label="Año">';
      years.forEach(function (y) {
        html += '<option value="' + y + '"' + (y === view.y ? ' selected' : '') + '>' + y + '</option>';
      });
      html += '</select><button type="button" class="dp-nav" data-nav="1" aria-label="Mes siguiente">›</button></div>' +
        '<div class="dp-grid">' + DAYS.map(function (d) { return '<span class="dp-dow">' + d + '</span>'; }).join('');
      for (var i = 0; i < offset; i++) html += '<span></span>';
      for (var d = 1; d <= days; d++) {
        var cls = 'dp-day';
        if (selected && selected.y === view.y && selected.m === view.m && selected.d === d) cls += ' is-selected';
        if (view.y === today.getFullYear() && view.m === today.getMonth() && d === today.getDate()) cls += ' is-today';
        var dis = isOutOfRange(view.y, view.m, d) ? ' disabled' : '';
        html += '<button type="button" class="' + cls + '" data-day="' + d + '"' + dis + '>' + d + '</button>';
      }
      html += '</div><div class="dp-foot"><button type="button" class="dp-link" data-act="clear">Borrar</button>' +
        '<button type="button" class="dp-link" data-act="today">Hoy</button></div>';
      pop.innerHTML = html;
    }

    function choose(y, m, d) {
      selected = { y: y, m: m, d: d };
      hidden.value = iso(y, m, d);
      input.value = pad(d) + '/' + pad(m + 1) + '/' + y;
      close();
    }
    function open() { render(); pop.hidden = false; }
    function close() { pop.hidden = true; }

    // No navegar a meses fuera del rango permitido.
    function clampView() {
      var first = new Date(view.y, view.m, 1);
      var last = new Date(view.y, view.m + 1, 0);
      if (last < minDate) { view.y = minDate.getFullYear(); view.m = minDate.getMonth(); }
      if (first > maxDate) { view.y = maxDate.getFullYear(); view.m = maxDate.getMonth(); }
    }

    if (required && input.form) {
      input.form.addEventListener('submit', function (e) {
        if (!hidden.value) { e.preventDefault(); input.focus(); open(); }
      });
    }

    input.addEventListener('click', function () { pop.hidden ? open() : close(); });
    input.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); open(); }
      if (e.key === 'Escape' && !pop.hidden) { e.preventDefault(); close(); } // no cerrar el modal que lo contiene
    });
    // form.reset() no limpia inputs hidden, así que se limpia a mano (p. ej. al cerrar el modal).
    if (input.form) input.form.addEventListener('reset', function () { selected = null; hidden.value = ''; close(); });
    pop.addEventListener('click', function (e) {
      var t = e.target;
      if (t.dataset.nav) {
        view.m += Number(t.dataset.nav);
        if (view.m < 0) { view.m = 11; view.y--; }
        if (view.m > 11) { view.m = 0; view.y++; }
        clampView();
        render();
      } else if (t.dataset.day) {
        choose(view.y, view.m, Number(t.dataset.day));
      } else if (t.dataset.act === 'today') {
        choose(today.getFullYear(), today.getMonth(), today.getDate());
      } else if (t.dataset.act === 'clear') {
        selected = null; hidden.value = ''; input.value = ''; close();
      }
    });
    pop.addEventListener('change', function (e) {
      if (e.target.classList.contains('dp-month')) view.m = Number(e.target.value);
      if (e.target.classList.contains('dp-year')) view.y = Number(e.target.value);
      clampView();
      render();
    });
    document.addEventListener('click', function (e) { if (!wrap.contains(e.target)) close(); });
  }

  document.querySelectorAll('input.datepicker').forEach(init);
})();
