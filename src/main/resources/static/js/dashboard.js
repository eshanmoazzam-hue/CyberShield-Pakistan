/* CyberShield Pakistan — dashboard live figures.
   Reads the SAME data the existing pages already render (my reports, review queue,
   analytics, public alerts) by fetching those pages and parsing them. No new endpoints,
   no backend change, nothing is invented: when a source cannot be read the card shows "—". */
(function () {
  'use strict';
  var root = document.querySelector('[data-cs-dash]');
  if (!root || !window.CS) return;
  var isMod = root.getAttribute('data-cs-dash') === 'moderator';

  var LABEL = { SUBMITTED: 'Submitted', UNDER_REVIEW: 'Under review', MORE_INFO_NEEDED: 'More info needed',
                VERIFIED: 'Verified', RESOLVED: 'Resolved', REJECTED: 'Rejected' };
  var COLOR = { SUBMITTED: '#60A5FA', UNDER_REVIEW: '#F59E0B', MORE_INFO_NEEDED: '#A78BFA',
                VERIFIED: '#22C55E', RESOLVED: '#22D3EE', REJECTED: '#EF4444' };
  var ORDER = ['SUBMITTED', 'UNDER_REVIEW', 'MORE_INFO_NEEDED', 'VERIFIED', 'RESOLVED', 'REJECTED'];

  function $(sel, scope) { return (scope || root).querySelector(sel); }
  function $all(sel, scope) { return Array.prototype.slice.call((scope || root).querySelectorAll(sel)); }
  function setText(key, value) { $all('[data-kpi="' + key + '"]').forEach(function (n) { n.textContent = value; }); }

  function getDoc(url) {
    return fetch(url, { credentials: 'same-origin', headers: { 'Accept': 'text/html' } }).then(function (r) {
      if (!r.ok || (r.redirected && /\/login/.test(r.url))) throw new Error('unavailable');
      return r.text();
    }).then(function (t) { return new DOMParser().parseFromString(t, 'text/html'); });
  }
  function cellText(tr, cls) { var n = tr.querySelector(cls); return n ? n.textContent.trim() : ''; }

  function readIncidents(doc) {
    return $all('tr[data-status]', doc).map(function (tr) {
      var a = tr.querySelector('a[href]');
      return { status: tr.getAttribute('data-status'), ref: cellText(tr, '.c-ref'), title: cellText(tr, '.c-title'),
               category: cellText(tr, '.c-cat'), date: cellText(tr, '.c-date'), href: a ? a.getAttribute('href') : null };
    });
  }
  function countBy(list) {
    var c = {}; ORDER.forEach(function (s) { c[s] = 0; });
    list.forEach(function (i) { if (c[i.status] !== undefined) c[i.status]++; });
    return c;
  }
  function statusBadge(status) {
    var s = document.createElement('span');
    s.className = 'cs-badge st-' + String(status).toLowerCase();
    s.textContent = LABEL[status] || status;
    return s;
  }
  function renderRecent(list) {
    var body = $('[data-recent-body]'); var empty = $('[data-recent-empty]'); var wrap = $('[data-recent-wrap]');
    if (!body) return;
    body.textContent = '';
    if (!list.length) { if (empty) empty.hidden = false; if (wrap) wrap.hidden = true; return; }
    if (empty) empty.hidden = true; if (wrap) wrap.hidden = false;
    list.slice(0, 6).forEach(function (i) {
      var tr = document.createElement('tr');
      var tdRef = document.createElement('td'); tdRef.className = 'ref';
      if (i.href) { var a = document.createElement('a'); a.href = i.href; a.textContent = i.ref; tdRef.appendChild(a); }
      else tdRef.textContent = i.ref;
      var tdTitle = document.createElement('td'); tdTitle.className = 'title-cell'; tdTitle.textContent = i.title;
      var tdCat = document.createElement('td'); tdCat.textContent = i.category;
      var tdSt = document.createElement('td'); tdSt.appendChild(statusBadge(i.status));
      tr.appendChild(tdRef); tr.appendChild(tdTitle); tr.appendChild(tdCat); tr.appendChild(tdSt);
      body.appendChild(tr);
    });
  }
  function drawStatus(counts) {
    var rows = ORDER.map(function (s) { return [LABEL[s], counts[s]]; });
    CS.doughnut('statusChart', rows, { colors: ORDER.map(function (s) { return COLOR[s]; }) });
  }
  function failed(what) {
    $all('[data-kpi]').forEach(function (n) { if (n.textContent.trim() === '…') n.textContent = '—'; });
    $all('.chart-box').forEach(function (b) { b.classList.add('is-empty'); });
    var note = $('[data-load-note]'); if (note) { note.hidden = false; }
    var empty = $('[data-recent-empty]'); if (empty && what !== 'secondary') empty.hidden = false;
  }

  /* ---- incidents (reporter: own reports; moderator: full queue) ---- */
  var incidentsUrl = root.getAttribute('data-incidents-url');
  var pIncidents = incidentsUrl ? getDoc(incidentsUrl).then(function (doc) {
    var list = readIncidents(doc), c = countBy(list);
    setText('total', list.length);
    setText('submitted', c.SUBMITTED);
    setText('under_review', c.UNDER_REVIEW);
    setText('verified', c.VERIFIED);
    setText('resolved', c.RESOLVED);
    setText('more_info', c.MORE_INFO_NEEDED);
    drawStatus(c); renderRecent(list);
    return { list: list, counts: c };
  }) : Promise.reject();

  pIncidents.catch(function () { failed('primary'); });

  if (!isMod) return;

  /* ---- moderator: analytics JSON embedded in the analytics page ---- */
  var analyticsUrl = root.getAttribute('data-analytics-url');
  if (analyticsUrl) getDoc(analyticsUrl).then(function (doc) {
    var el = doc.getElementById('analytics-data'); if (!el) throw new Error('no data');
    var d = JSON.parse(el.textContent);
    CS.line('monthlyChart', d.monthly || [], { label: 'Reported incidents' });
    CS.doughnut('categoryChart', d.category || []);
    CS.bar('provinceChart', (d.province || []).slice(0, 8), { horizontal: true });
  }).catch(function () {
    ['monthlyChart', 'categoryChart', 'provinceChart'].forEach(function (id) { CS.setEmpty(id, true); });
    var note = $('[data-load-note]'); if (note) note.hidden = false;
  });

  /* ---- moderator: threat posture, derived only from real counts ---- */
  function led(id, level, value, text) {
    var li = document.getElementById(id); if (!li) return;
    var dot = li.querySelector('.led'); dot.className = 'led ' + level;
    li.querySelector('[data-val]').textContent = value;
    if (text) li.querySelector('[data-txt]').textContent = text;
  }
  pIncidents.then(function (r) {
    var n = r.counts.SUBMITTED;
    led('postureBacklog', n === 0 ? 'ok' : (n > 10 ? 'bad' : 'warn'), n,
        n === 0 ? 'Every submitted report has been picked up' : 'Reports waiting for a first review');
    var m = r.counts.MORE_INFO_NEEDED;
    led('postureInfo', m === 0 ? 'ok' : 'warn', m,
        m === 0 ? 'No reports are waiting on reporters' : 'Reports waiting on reporter details');
  }).catch(function () {});

  var alertsUrl = root.getAttribute('data-alerts-url');
  if (alertsUrl) getDoc(alertsUrl).then(function (doc) {
    var risks = $all('[data-risk]', doc).map(function (n) { return n.getAttribute('data-risk'); });
    var rank = { LOW: 1, MEDIUM: 2, HIGH: 3, CRITICAL: 4 }, top = 0, name = '';
    risks.forEach(function (r) { if ((rank[r] || 0) > top) { top = rank[r]; name = r; } });
    var level = top >= 4 ? 'bad' : (top === 3 ? 'warn' : 'ok');
    led('postureAlerts', risks.length ? level : 'ok', risks.length,
        risks.length ? 'Published alerts · highest risk ' + name.toLowerCase() : 'No public alerts are published');
  }).catch(function () {});
})();
