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
