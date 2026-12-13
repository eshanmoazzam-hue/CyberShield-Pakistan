/* CyberShield Pakistan — Chart.js dark theme helpers. Presentation only: callers pass the data. */
window.CS = (function () {
  'use strict';
  var palette = ['#3B82F6', '#22D3EE', '#22C55E', '#F59E0B', '#A78BFA', '#F472B6', '#EF4444', '#94A3B8'];
  var GRID = 'rgba(148,163,184,.14)';
  var CARD = '#18263B';

  function applyDefaults() {
    if (!window.Chart || applyDefaults.done) return;
    applyDefaults.done = true;
    var d = Chart.defaults;
    d.color = '#94A3B8';
    d.font.family = "'IBM Plex Sans', system-ui, sans-serif";
    d.font.size = 12;
    d.borderColor = GRID;
    d.maintainAspectRatio = false;
    d.plugins.legend.labels.usePointStyle = true;
    d.plugins.legend.labels.boxWidth = 8;
    d.plugins.legend.labels.boxHeight = 8;
    d.plugins.legend.labels.padding = 14;
    d.plugins.tooltip.backgroundColor = '#0F1A2D';
    d.plugins.tooltip.borderColor = '#26364F';
    d.plugins.tooltip.borderWidth = 1;
    d.plugins.tooltip.titleColor = '#F8FAFC';
    d.plugins.tooltip.bodyColor = '#CBD5E1';
    d.plugins.tooltip.padding = 10;
    d.plugins.tooltip.cornerRadius = 8;
    d.plugins.tooltip.displayColors = true;
  }

  function split(rows) {
    rows = Array.isArray(rows) ? rows : [];
    return {
      labels: rows.map(function (r) { return String(r[0]); }),
      values: rows.map(function (r) { return Number(r[1]) || 0; })
    };
  }
  function setEmpty(id, empty) {
    var el = document.getElementById(id);
    var box = el && el.closest('.chart-box');
    if (box) box.classList.toggle('is-empty', !!empty);
    return el;
  }
  function instance(id) { return window.Chart && Chart.getChart ? Chart.getChart(id) : null; }
  function reset(id) { var c = instance(id); if (c) c.destroy(); }

  function bar(id, rows, opts) {
    opts = opts || {};
    applyDefaults();
    var s = split(rows);
    var el = setEmpty(id, !s.values.some(function (v) { return v > 0; }));
    if (!el || el.closest('.chart-box').classList.contains('is-empty')) return null;
    reset(id);
    var horizontal = !!opts.horizontal;
    return new Chart(el, {
      type: 'bar',
      data: { labels: s.labels, datasets: [{
        label: opts.label || 'Reported incidents', data: s.values,
        backgroundColor: 'rgba(59,130,246,.72)', borderColor: '#3B82F6', borderWidth: 1,
        hoverBackgroundColor: '#22D3EE', borderRadius: 6, maxBarThickness: 34
      }] },
      options: {
        indexAxis: horizontal ? 'y' : 'x', responsive: true,
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { display: !horizontal, color: GRID }, ticks: { precision: 0, maxRotation: 40 }, beginAtZero: true },
          y: { grid: { display: horizontal ? false : true, color: GRID }, ticks: { precision: 0 }, beginAtZero: true }
        }
      }
    });
  }

  function doughnut(id, rows, opts) {
    opts = opts || {};
    applyDefaults();
    var s = split(rows);
    var el = setEmpty(id, !s.values.some(function (v) { return v > 0; }));
    if (!el || el.closest('.chart-box').classList.contains('is-empty')) return null;
    reset(id);
    var colors = opts.colors || s.labels.map(function (_, i) { return palette[i % palette.length]; });
    return new Chart(el, {
      type: 'doughnut',
      data: { labels: opts.displayLabels || s.labels, datasets: [{
        data: s.values, backgroundColor: colors, borderColor: CARD, borderWidth: 3, hoverOffset: 6
      }] },
      options: { responsive: true, cutout: '68%',
        plugins: { legend: { position: 'bottom' } } }
    });
  }

  function line(id, rows, opts) {
    opts = opts || {};
    applyDefaults();
    var s = split(rows);
    var el = setEmpty(id, !s.values.some(function (v) { return v > 0; }));
    if (!el || el.closest('.chart-box').classList.contains('is-empty')) return null;
    reset(id);
    var ctx = el.getContext('2d');
    var g = ctx.createLinearGradient(0, 0, 0, el.clientHeight || 280);
    g.addColorStop(0, 'rgba(34,211,238,.32)');
    g.addColorStop(1, 'rgba(34,211,238,0)');
    return new Chart(el, {
      type: 'line',
      data: { labels: s.labels, datasets: [{
        label: opts.label || 'Reported incidents', data: s.values,
        borderColor: '#22D3EE', backgroundColor: g, fill: true, tension: .35,
        borderWidth: 2.5, pointRadius: 4, pointHoverRadius: 6,
        pointBackgroundColor: '#0B1220', pointBorderColor: '#22D3EE', pointBorderWidth: 2
      }] },
      options: { responsive: true,
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { display: false } },
          y: { beginAtZero: true, grid: { color: GRID }, ticks: { precision: 0 } }
        } }
    });
  }

  return { palette: palette, applyDefaults: applyDefaults, bar: bar, doughnut: doughnut, line: line, setEmpty: setEmpty };
})();
