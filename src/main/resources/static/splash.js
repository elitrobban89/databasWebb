/* databasWebb — (c) 2026 Robert Andersson Kopler. Alla rättigheter förbehållna. */
// Uppstartsskärm för databaserna: Docker-valen bär MySQL, SQL-skripten bygger två databaser.
//
// Visas på startsidan (templates/start.html).
(function () {
  'use strict';

  function tabeller(i, db, e) {
    var d = (i.databaser || {})[db];
    return d ? '<b>' + tal(d.rader * e) + '</b> rader i ' + d.tabeller + ' tabeller' : '';
  }

  // Två cylindrar av skivor som faller på plats, en databas var.
  function cylinder(x, farg, mork, ikon, d0) {
    var s = '';
    for (var i = 0; i < 3; i++) {
      var y = 82 - i * 17;
      s += '<g class="skiva" data-s="--d:' + (d0 + i * 0.32).toFixed(2) + 's"><path d="M' + (x - 30) + ' ' + y + 'v12a30 9 0 0 0 60 0v-12z" fill="' + mork + '"/>' +
        '<ellipse cx="' + x + '" cy="' + y + '" rx="30" ry="9" fill="' + farg + '"/><circle cx="' + (x + 20) + '" cy="' + (y + 13) + '" r="1.8" fill="#eafff4"/></g>';
    }
    return s + '<text class="ikon" x="' + x + '" y="30" text-anchor="middle" font-size="19" data-s="--d:' + (d0 + 1.1).toFixed(2) + 's">' + ikon + '</text>';
  }
  function scen() {
    var sql = [['CREATE TABLE bil', 3, 14, -1], ['INSERT INTO pet', 74, 12, 1], ['JOIN bokning', 3, 42, -1], ['COMMIT', 82, 42, 1], ['FOREIGN KEY', 2, 68, -1], ['GROUP BY', 81, 68, 1]];
    return '<svg viewBox="0 0 440 150" preserveAspectRatio="xMidYMid meet"><g class="val">' +
      '<path d="M112 106h196c0 24-20 38-48 38h-92c-32 0-52-14-56-38z" fill="#2496ed"/><path d="M308 108c16 2 24-6 26-16 8 6 8 18-2 25-8 5-18 5-27 1z" fill="#2496ed"/>' +
      '<path d="M126 118c30 8 100 8 140 0" stroke="#7cc4f8" stroke-width="2" fill="none" opacity=".7"/><circle cx="138" cy="118" r="3.4" fill="#fff"/><circle cx="139" cy="118" r="1.6" fill="#0f1424"/>' +
      cylinder(176, '#fbbf24', '#b4780c', '🔧', 0.5) + cylinder(248, '#34d399', '#0f8a63', '🐾', 1.3) + '</g>' +
      '<path class="vag" d="M-40 137q20-8 40 0t40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0v16H-40z" fill="#1c2c5c"/>' +
      '<path class="vag v2" d="M-40 143q20-6 40 0t40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0 40 0v10H-40z" fill="#2f4590"/></svg>' +
      sql.map(function (r, i) {
        return '<code class="sql" data-s="left:' + r[1] + '%;top:' + r[2] + '%;--r:' + (r[3] * -24) + 'deg;--d:' + (0.2 + i * 0.42).toFixed(2) + 's">' + r[0] + '</code>';
      }).join('');
  }

  var APP = {
    id: 'databaser', namn: 'Databaser', under: 'Bilverkstaden och veterinärkliniken, live i Docker', logga: '🛢️', adress: '/api/system',
    boot: ['docker run mysql …', 'kör /docker-entrypoint-initdb.d …', 'SELECT COUNT(*) FROM …'], klart: 'databaserna svarar, välkommen in',
    scen: scen,
    rader: [
      ['☕', 'Java', 'STARTAD', function (i) { return ihop(java(i), i.springBoot && 'Spring Boot ' + esc(i.springBoot)) || 'plattformen startad'; }],
      ['🐳', 'Docker', 'EN CONTAINER', function (i) { return ihop(i.image && '<b>' + esc(i.image) + '</b>', 'databas och app ihop'); }],
      ['🐬', 'MySQL', 'ONLINE', function (i) { return ihop(i.db && '<b>' + esc(i.db) + '</b>', 'byggd från SQL-skript'); }],
      ['🧩', 'JPA och Hibernate', '', function (i) { return ihop(i.hibernate && '<b>Hibernate ' + esc(i.hibernate) + '</b>', 'EntityManager · JPQL'); }],
      ['🔧', 'Bilverkstaden', 'LIVE', function (i, e) { return tabeller(i, 'bilverkstad', e) || 'mekaniker · tider · bilar'; }],
      ['🐾', 'Veterinärkliniken', 'LIVE', function (i, e) { return tabeller(i, 'vetclinic', e) || 'ägare · djur · besök'; }],
      ['🛡️', 'Regler', '', function () { return 'PRIMARY · FOREIGN · UNIQUE · CHECK'; }],
      ['↩️', 'Transaktioner', 'REDO', function () { return 'COMMIT eller ROLLBACK · PreparedStatement'; }]
    ],
    stil: ':host{--bak:radial-gradient(900px 480px at 50% -10%,rgba(99,102,241,.35),transparent 65%),radial-gradient(600px 400px at 90% 100%,rgba(251,191,36,.12),transparent 60%),#0f1424;--text:#e5e7ff;--dim:#a5b4fc;--stark:#fde68a;' +
      '--kort:linear-gradient(160deg,#1b2443,#1d1940);--kant:rgba(129,140,248,.28);--skugga:0 24px 70px rgba(0,0,0,.55),0 0 50px rgba(251,191,36,.08);--logga:linear-gradient(150deg,#6366f1,#2d1f5e);--scen:linear-gradient(180deg,#131a35,#1a2550);' +
      '--rad:rgba(99,102,241,.1);--ikon:rgba(129,140,248,.2);--ton:#fbbf24;--bock:#059669;--pill:rgba(251,191,36,.15);--pilltext:#fcd34d;--fyll:linear-gradient(90deg,#6366f1,#fbbf24)}' +
      'svg{position:absolute;inset:0;width:100%;height:100%}.val{transform-origin:220px 120px;animation:gunga 4s ease-in-out infinite}@keyframes gunga{0%,100%{transform:translateY(0) rotate(-.6deg)}50%{transform:translateY(-4px) rotate(.8deg)}}' +
      '.skiva{animation:fall .55s cubic-bezier(.3,1.35,.5,1) var(--d) both}@keyframes fall{from{opacity:0;transform:translateY(-95px)}}.ikon{animation:upp .5s ease var(--d) both}@keyframes upp{from{opacity:0;transform:translateY(14px)}}' +
      '.vag{animation:vag 5s linear infinite}.v2{animation-duration:3.4s;animation-direction:reverse}@keyframes vag{from{transform:translateX(0)}to{transform:translateX(40px)}}' +
      '.sql{position:absolute;padding:2px 8px;border-radius:6px;font:11px ui-monospace,Consolas,monospace;color:#c7d2fe;background:rgba(10,14,26,.8);border:1px solid rgba(129,140,248,.35);transform:rotateY(var(--r));animation:sql .7s cubic-bezier(.22,1,.36,1) var(--d) both}' +
      '@keyframes sql{from{opacity:0;transform:rotateY(calc(var(--r)*3)) translateZ(190px)}}@media (max-width:480px){.sql{font-size:9px;padding:1px 5px}}'
  };

  // ── Motorn: lika i databasWebb, dokumentlasaren och fangdjupet-web ──────────────────────
  //
  //   · en gång per flik (sessionStorage), eller vid varje sidladdning om APP.varje är satt. ?splash=1 tvingar fram den, window.visaSplash() också.
  //   · siffrorna och versionerna kommer ur /api/system, alltså ur det som kör. Saknas de visas
  //     raden utan tal, aldrig med påhittade.
  //   · den väntar på svaret, men aldrig längre än MAX_VANTA. Esc eller Hoppa över stänger.
  //   · allt ligger i en shadow root, så sidans stilar och splashens inte rör varandra. Stilarna
  //     läggs in som CSSStyleSheet och style-attribut sätts via CSSOM: båda går genom en CSP utan
  //     'unsafe-inline'.
  var RADTID = 270, MAX_VANTA = 9000;
  var lugnt = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var iRam = window.self !== window.top;

  function esc(s) {
    return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; });
  }
  function tal(n) { return Math.round(n).toLocaleString('sv-SE'); }
  function java(i) { return i.java ? '<b>Java ' + esc(String(i.java).split(/[+-]/)[0]) + '</b>' : ''; }
  function ihop() { return Array.prototype.filter.call(arguments, Boolean).join(' · '); }

  var GRUNDSTIL =
    ':host{all:initial}*{box-sizing:border-box}' +
    '.lager{position:fixed;inset:0;z-index:2147483000;display:flex;align-items:' + (iRam ? 'flex-start' : 'center') + ';justify-content:center;padding:52px 14px 18px;overflow:auto;' +
      'background:var(--bak);color:var(--text);font:14px/1.35 var(--font,Inter,system-ui,-apple-system,"Segoe UI",sans-serif);transition:opacity .45s ease,transform .45s ease}' +
    '.lager.ut{opacity:0;transform:scale(1.025);pointer-events:none}' +
    '.kort{position:relative;width:min(480px,100%);padding:20px 20px 15px;border-radius:20px;background:var(--kort);border:1px solid var(--kant);box-shadow:var(--skugga);animation:in .5s cubic-bezier(.22,1,.36,1) both;overflow:hidden}' +
    '@keyframes in{from{opacity:0;transform:perspective(900px) translateY(16px) rotateX(-7deg)}}' +
    '.huvud{display:flex;align-items:center;gap:12px}.logga{flex:none;width:46px;height:46px;border-radius:13px;display:grid;place-items:center;font-size:25px;background:var(--logga);box-shadow:0 6px 16px rgba(0,0,0,.22)}' +
    '.logga img{width:34px;height:34px}h1{margin:0;font-size:19px;line-height:1.2;font-weight:750;letter-spacing:-.01em}.under{font-size:12.5px;color:var(--dim);margin-top:1px}' +
    '.scen{position:relative;height:150px;margin:14px 0 10px;border-radius:14px;overflow:hidden;background:var(--scen);border:1px solid var(--kant);perspective:620px}' +
    '.boot{margin:0 0 8px;padding:6px 11px;border-radius:9px;background:var(--rad);border:1px solid var(--kant);font:12px/1.4 ui-monospace,"Cascadia Code",Consolas,monospace;color:var(--dim)}.boot b{color:var(--ton)}' +
    '.rader{display:grid;grid-template-columns:minmax(0,1fr);gap:4px}.rad{display:flex;align-items:center;gap:11px;padding:5px 10px;border-radius:10px;background:var(--rad);border:1px solid transparent;opacity:0;transform:translateY(7px);transition:opacity .28s,transform .28s,border-color .3s}' +
    '.rad.syns{opacity:1;transform:none}.rad.klar{border-color:var(--kant)}' +
    '.ik{flex:none;width:29px;height:29px;border-radius:8px;display:grid;place-items:center;font-size:15px;background:var(--ikon);filter:grayscale(.7);opacity:.7;transition:filter .4s,opacity .4s}.klar .ik{filter:none;opacity:1}' +
    '.klar .ik span{animation:guppa 2.6s ease-in-out var(--d,0s) infinite}@keyframes guppa{0%,100%{transform:rotate(-6deg)}45%{transform:rotate(7deg) translateY(-2px)}}' +
    '.tx{flex:1;min-width:0}.tx strong{display:flex;align-items:center;gap:7px;font-size:13.5px;font-weight:650}.tx em{display:block;min-height:1.35em;font-style:normal;font-size:12px;color:var(--dim);white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.tx em b{color:var(--stark);font-variant-numeric:tabular-nums}' +
    '.pill{font-size:9px;font-weight:750;letter-spacing:.07em;padding:1px 6px;border-radius:20px;background:var(--pill);color:var(--pilltext)}' +
    '.st{flex:none;width:19px;height:19px;display:grid;place-items:center}.st::before{content:"";box-sizing:border-box;width:13px;height:13px;border-radius:50%;border:2px solid var(--kant);border-top-color:var(--ton);animation:snurr .6s linear infinite}' +
    '.klar .st::before{content:"✓";width:19px;height:19px;border:0;display:grid;place-items:center;background:var(--bock);color:#fff;font:800 11px/1 system-ui;animation:pop .3s cubic-bezier(.22,1.4,.36,1)}' +
    '@keyframes snurr{to{transform:rotate(360deg)}}@keyframes pop{from{transform:scale(.3)}}' +
    '.stapel{height:5px;margin-top:12px;border-radius:5px;background:var(--rad);overflow:hidden}.stapel i{display:block;height:100%;transform:scaleX(0);transform-origin:0 50%;border-radius:5px;background:var(--fyll);transition:transform .3s ease}' +
    '.fot{display:flex;justify-content:space-between;gap:10px;margin-top:8px;font-size:11.5px;color:var(--dim)}.fot b{color:var(--stark)}.fot code{font:11px ui-monospace,Consolas,monospace}' +
    '.hoppa{position:fixed;top:12px;right:14px;z-index:2;padding:6px 14px;border-radius:20px;border:1px solid var(--kant);background:var(--kort);color:var(--text);font-family:inherit;font-size:12.5px;font-weight:600;cursor:pointer}.hoppa:hover,.hoppa:focus-visible{border-color:var(--ton);outline:2px solid var(--ton);outline-offset:1px}' +
    '@media (max-width:480px){.kort{padding:16px 13px 12px;border-radius:17px}.scen{height:122px}.logga{width:40px;height:40px}h1{font-size:17px}}' +
    '@media (prefers-reduced-motion:reduce){*,*::before,*::after{animation-duration:.01ms!important;animation-iteration-count:1!important;animation-delay:0s!important;transition:none!important}}';

  function kor() {
    var vard = document.createElement('div');
    vard.id = 'splash-' + APP.id;
    var rot = vard.attachShadow({ mode: 'open' });
    var stil = new CSSStyleSheet();
    stil.replaceSync(GRUNDSTIL + APP.stil);
    rot.adoptedStyleSheets = [stil];

    var info = {}, slutat = false, stangd = false, start = Date.now();
    rot.innerHTML = '<div class="lager" role="dialog" aria-label="' + esc(APP.namn) + ' startar">' +
      '<button class="hoppa" type="button">Hoppa över</button><div class="kort">' +
      '<div class="huvud"><span class="logga">' + APP.logga + '</span><div><h1>' + esc(APP.namn) + '</h1><div class="under">' + esc(APP.under) + '</div></div></div>' +
      '<div class="scen" aria-hidden="true">' + APP.scen() + '</div>' +
      '<p class="boot"><b>›</b> <span></span></p>' +
      '<div class="rader">' + APP.rader.map(function (r, i) {
        return '<div class="rad" data-s="--d:' + (i * 0.12).toFixed(2) + 's"><span class="ik"><span>' + r[0] + '</span></span><span class="tx"><strong>' + esc(r[1]) +
          (r[2] ? '<span class="pill">' + r[2] + '</span>' : '') + '</strong><em></em></span><span class="st"></span></div>';
      }).join('') + '</div><div class="stapel"><i></i></div>' +
      '<div class="fot"><span>Driftsatt via <b>Render</b> <code></code></span><b class="pct">0 %</b></div></div></div>';
    rot.querySelectorAll('[data-s]').forEach(function (e) { e.style.cssText = e.getAttribute('data-s'); });

    var lager = rot.querySelector('.lager'), kort = rot.querySelector('.kort'), rader = rot.querySelectorAll('.rad');
    var boot = rot.querySelector('.boot span'), fyll = rot.querySelector('.stapel i'), pct = rot.querySelector('.pct');

    function text(i, e) { rader[i].querySelector('em').innerHTML = APP.rader[i][3](info, e); }
    // Talen rullar upp.
    function rulla(i) {
      if (lugnt) { text(i, 1); return; }
      var t0 = performance.now();
      (function steg(nu) {
        if (stangd) return;
        var p = Math.min(1, Math.max(0, (nu - t0) / 650));
        text(i, 1 - Math.pow(1 - p, 3));
        if (p < 1) requestAnimationFrame(steg);
      })(t0);
    }
    function satt(p) { fyll.style.transform = 'scaleX(' + p + ')'; pct.textContent = Math.round(p * 100) + ' %'; }
    // Kortet krymps så att hela ryms i fönstret eller i sin iframe.
    function passa() {
      kort.style.zoom = '';
      var ledig = lager.clientHeight - 70;
      if (ledig > 200 && kort.offsetHeight > ledig) kort.style.zoom = Math.max(0.6, ledig / kort.offsetHeight).toFixed(3);
    }

    function stang() {
      if (stangd) return;
      stangd = true;
      window.removeEventListener('keydown', tangent);
      window.removeEventListener('resize', passa);
      lager.classList.add('ut');
      setTimeout(function () { vard.remove(); }, lugnt ? 0 : 460);
    }
    function tangent(e) { if (e.key === 'Escape') stang(); }
    rot.querySelector('.hoppa').addEventListener('click', stang);
    window.addEventListener('keydown', tangent);
    window.addEventListener('resize', passa);

    document.body.appendChild(vard);
    passa();

    var klara = 0, svarat = false;
    // En rad får sin bock först när servern har svarat: en sovande databas är inte ONLINE.
    function bocka(i) { rader[i].classList.add('klar'); rulla(i); }
    function slut() {
      if (slutat || klara < rader.length || !(svarat || Date.now() - start > MAX_VANTA)) return;
      slutat = true;
      if (svarat) satt(1);
      boot.textContent = svarat ? APP.klart : 'servern vaknar, det tar en stund till…';
      // Utan animationer (Windows: Animeringseffekter av) kommer allt på en gång. Låt det hinna läsas.
      setTimeout(stang, lugnt ? 2500 : 750);
    }
    fetch(APP.adress, { cache: 'no-store' }).then(function (r) { return r.ok ? r.json() : {}; }).catch(function () { return {}; })
      .then(function (d) {
        info = d || {};
        svarat = true;
        if (info.deployCommit) rot.querySelector('.fot code').textContent = 'main · ' + info.deployCommit;
        for (var i = 0; i < klara; i++) bocka(i);
        satt(0.92 * klara / rader.length);
        slut();
      });
    setTimeout(slut, MAX_VANTA + 50);

    rader.forEach(function (rad, i) {
      setTimeout(function () {
        if (stangd) return;
        rad.classList.add('syns');
        text(i, 0);
        boot.textContent = APP.boot[Math.floor(i / rader.length * APP.boot.length)];
      }, lugnt ? 0 : 250 + i * RADTID);
      setTimeout(function () {
        if (stangd) return;
        klara++;
        if (svarat) bocka(i);
        satt((svarat ? 0.92 : 0.5) * klara / rader.length);
        if (klara === rader.length && !svarat) boot.textContent = 'servern vaknar…';
        slut();
      }, lugnt ? 10 : 250 + i * RADTID + 330);
    });
  }

  window.visaSplash = kor;
  var NYCKEL = 'splash_' + APP.id + '_v1', sedd = false;
  try { sedd = !!sessionStorage.getItem(NYCKEL); sessionStorage.setItem(NYCKEL, '1'); } catch (e) { /* lagringen avstängd: visa den */ }
  var tvinga = /[?&]splash=1/.test(location.search);
  // Äldre webbläsare utan adoptedStyleSheets får appen direkt, utan uppstartsskärm.
  var kan = 'adoptedStyleSheets' in Document.prototype && 'replaceSync' in CSSStyleSheet.prototype;
  if (kan && (tvinga || APP.varje || !sedd)) {
    if (document.body) kor(); else document.addEventListener('DOMContentLoaded', kor);
  }
})();
