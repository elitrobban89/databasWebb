// databasWebb: liten hjälpkod. Ingen inline-JS på sidorna (CSP: script-src 'self').
(function () {
  // Bekräfta borttagning: <form data-bekrafta="Ta bort …?">
  document.addEventListener('submit', function (e) {
    var text = e.target.getAttribute('data-bekrafta');
    if (text && !window.confirm(text)) e.preventDefault();
  });

  // Skicka formuläret direkt när ett val ändras: <select data-skicka>
  document.addEventListener('change', function (e) {
    if (e.target.hasAttribute('data-skicka')) e.target.form.submit();
  });

  // På mobilen är "Testa reglerna" hopfälld från början, så att schemat syns direkt
  if (window.matchMedia('(max-width: 600px)').matches) {
    document.querySelectorAll('details.tips[open]').forEach(function (d) { d.removeAttribute('open'); });
  }

  // Inglidning: varje ruta får sitt nummer, så att de kommer en i taget (högst ~0,5 s fördröjning)
  document.querySelectorAll('.kort').forEach(function (k, i) { k.style.setProperty('--i', Math.min(i, 9)); });

  var lugn = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var finPekare = window.matchMedia('(hover: hover) and (pointer: fine)').matches;

  // Gul ljuskägla och kantglöd: rutan under musen får musens position i --mx/--my.
  // requestAnimationFrame håller det till högst en uppdatering per bildruta.
  if (finPekare) {
    var senaste = null, planerad = false;
    document.addEventListener('pointermove', function (e) {
      senaste = e;
      if (planerad) return;
      planerad = true;
      requestAnimationFrame(function () {
        planerad = false;
        var ev = senaste;
        var kort = ev.target.closest && ev.target.closest('.kort');
        if (!kort) return;
        var r = kort.getBoundingClientRect();
        kort.style.setProperty('--mx', (ev.clientX - r.left) + 'px');
        kort.style.setProperty('--my', (ev.clientY - r.top) + 'px');

        // Projektkorten lutar lite mot musen
        if (!lugn && kort.classList.contains('projekt')) {
          var x = (ev.clientX - r.left) / r.width - 0.5;
          var y = (ev.clientY - r.top) / r.height - 0.5;
          kort.style.setProperty('--ry', (x * 8).toFixed(2) + 'deg');
          kort.style.setProperty('--rx', (-y * 8).toFixed(2) + 'deg');
        }
      });
    }, { passive: true });

    document.querySelectorAll('.projekt').forEach(function (k) {
      k.addEventListener('pointerleave', function () {
        k.style.setProperty('--rx', '0deg');
        k.style.setProperty('--ry', '0deg');
      });
    });
  }

  // I en iframe på elitrobban.se: berätta sidans höjd, så att ramen växer med innehållet.
  if (window.parent !== window) {
    var senast = 0;
    var skicka = function (ny) {
      // Mät innehållet, inte fönstret: scrollHeight krymper aldrig under iframens egen höjd
      var sida = document.querySelector('.sida') || document.body;
      var h = Math.ceil(sida.getBoundingClientRect().height) + 4;
      if (h === senast && !ny) return;
      senast = h;
      window.parent.postMessage({ typ: 'databaswebb-hojd', hojd: h, ny: !!ny }, '*');
    };
    window.addEventListener('load', function () { skicka(true); });
    if ('ResizeObserver' in window) new ResizeObserver(function () { skicka(false); }).observe(document.body);
  }
})();
