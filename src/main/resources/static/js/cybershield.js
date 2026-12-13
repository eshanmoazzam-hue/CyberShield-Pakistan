/* CyberShield Pakistan — presentation-only behaviour (navigation, password reveal, video fallback). */
(function () {
  'use strict';
  var body = document.body;

  /* Off-canvas sidebar on small screens */
  function setNav(open) {
    body.classList.toggle('nav-open', open);
    document.querySelectorAll('[data-cs-nav-toggle]').forEach(function (b) {
      b.setAttribute('aria-expanded', open ? 'true' : 'false');
    });
  }
  document.addEventListener('click', function (e) {
    if (e.target.closest('[data-cs-nav-toggle]')) { setNav(!body.classList.contains('nav-open')); return; }
    if (e.target.closest('.cs-scrim')) { setNav(false); }
  });
  document.addEventListener('keydown', function (e) { if (e.key === 'Escape') setNav(false); });
  window.addEventListener('resize', function () { if (window.innerWidth >= 992) setNav(false); });

  /* Password reveal (visual only; the input keeps its name/id and submits unchanged) */
  document.querySelectorAll('[data-reveal]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var input = document.getElementById(btn.getAttribute('data-reveal'));
      if (!input) return;
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
      btn.setAttribute('aria-pressed', show ? 'true' : 'false');
      var use = btn.querySelector('use');
      if (use) {
        var href = use.getAttribute('href') || '';
        use.setAttribute('href', href.replace(/#.*$/, '#' + (show ? 'eye-off' : 'eye')));
      }
    });
  });

  /* Login/register background video: fall back to the static poster when needed */
  var shell = document.querySelector('.auth-shell');
  var video = document.querySelector('.auth-video');
  if (shell && video) {
    var fallback = function () { shell.classList.add('no-video'); try { video.pause(); } catch (e) {} };
    var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var saveData = navigator.connection && navigator.connection.saveData;
    if (reduce || saveData) { fallback(); }
    else {
      video.muted = true;
      video.addEventListener('error', fallback, true);
      var src = video.querySelector('source');
      if (src) src.addEventListener('error', fallback);
      var p = video.play && video.play();
      if (p && p.catch) p.catch(function () { /* autoplay blocked: poster stays visible */ });
    }
  }
})();
