#!/usr/bin/env node
/**
 * Regression checks for the Calls page (assets/web/callerx_home.html) inside a DOM.
 *
 * These cover the v1.5.83 bugs, all of which were invisible in a normal browser but broke the
 * app on Android:
 *
 *  1. A tap on "call" must hand the number to the native "Choose calling line" sheet. If the
 *     WebView cannot show the page's own sheet, the page has to call back
 *     `AndroidBridge.chooseLine(...)` instead of silently doing nothing.
 *  2. The SIP route cards must be one per account, carry `data-route="SIP#<real index>"` and
 *     label themselves "SIP 1", "SIP 2", … in display order.
 *  3. Opening a sheet must never leave the page dimmed with the panel off-screen.
 *
 * Usage:  node scripts/test-callerx-home.js      (needs `npm i jsdom` once)
 */
const fs = require('fs');
const path = require('path');

let JSDOM;
try {
  ({ JSDOM } = require('jsdom'));
} catch (e) {
  console.error('jsdom is not installed - run `npm install jsdom` first.');
  process.exit(2);
}

const HTML = path.join(__dirname, '..', 'android', 'app', 'src', 'main', 'assets', 'web', 'callerx_home.html');

function boot(bridge) {
  const errors = [];
  const dom = new JSDOM(fs.readFileSync(HTML, 'utf8'), {
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    url: 'file:///android_asset/web/callerx_home.html',
    beforeParse(win) {
      win.AndroidBridge = bridge;
      win.matchMedia = () => ({ matches: false, addListener() {}, removeListener() {}, addEventListener() {}, removeEventListener() {} });
      win.requestAnimationFrame = (cb) => setTimeout(cb, 16);
      win.addEventListener('error', (e) => errors.push(`error event: ${e.message}`));
      const realError = win.console.error.bind(win.console);
      win.console.error = (...args) => { errors.push(`console.error: ${args.join(' ')}`); realError(...args); };
    }
  });
  return { win: dom.window, errors };
}

const results = [];
function check(name, fn) {
  try {
    fn();
    results.push([true, name]);
  } catch (e) {
    results.push([false, `${name} -> ${e.message}`]);
  }
}
function expect(cond, msg) {
  if (!cond) throw new Error(msg);
}

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

(async () => {
  /* ---------- 1. explicit picker goes to the native sheet ---------- */
  {
    const seen = [];
    const { win, errors } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; },
      callRoute(...a) { seen.push(['callRoute', ...a]); },
      chooseLine(...a) { seen.push(['chooseLine', ...a]); }
    });
    await sleep(250);
    win.initiateCallFlow({ id: 'x', name: 'Test', number: '01711111111' }, true);
    await sleep(80);
    check('call tap opens the native line picker', () => {
      expect(seen.length === 1, `expected exactly one bridge call, got ${JSON.stringify(seen)}`);
      expect(seen[0][0] === 'chooseLine', `expected chooseLine, got ${seen[0][0]}`);
      expect(seen[0][1] === '01711111111', 'number was not forwarded');
      expect(seen[0][2] === 'Test', 'name was not forwarded');
    });
    check('page loads without script errors (bridge path)', () => expect(errors.length === 0, errors.join('; ')));
    win.close();
  }

  /* ---------- 2. a contact default route still dials directly ---------- */
  {
    const seen = [];
    const { win } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; },
      callRoute(...a) { seen.push(['callRoute', ...a]); },
      chooseLine(...a) { seen.push(['chooseLine', ...a]); }
    });
    await sleep(250);
    win.initiateCallFlow({ id: 'y', name: 'Saved', number: '01822222222', defaultRoute: 'SIM 1' }, false);
    await sleep(80);
    check('saved default route dials without asking', () => {
      expect(seen.length === 1 && seen[0][0] === 'callRoute', JSON.stringify(seen));
      expect(seen[0][3] === 'SIM 1', 'route was not forwarded');
    });
    win.close();
  }

  /* ---------- 3. one route card per SIP account, real indices ---------- */
  {
    const { win, errors } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; }, callRoute() {}, chooseLine() {}
    });
    await sleep(250);
    /* Account 0 is switched off in the app, so only 1 and 2 are offered - with their real
       indices, because the bridge resolves "SIP#n" against the full account list. */
    win.CX_setSipAccounts(JSON.stringify([
      { index: 1, label: 'Office', number: '1002', online: true, balance: '12.50' },
      { index: 2, label: 'Home', number: '1003', online: false, balance: '' }
    ]));
    const cards = Array.from(win.document.querySelectorAll('#selector-sip-routes .cx-sip-route'));
    check('one card per enabled SIP account', () => expect(cards.length === 2, `got ${cards.length}`));
    check('cards carry the real account index', () => {
      const routes = cards.map((c) => c.getAttribute('data-route'));
      expect(JSON.stringify(routes) === JSON.stringify(['SIP#1', 'SIP#2']), JSON.stringify(routes));
    });
    check('card labels stay positional', () => {
      const titles = cards.map((c) => c.querySelector('span').textContent.trim());
      expect(JSON.stringify(titles) === JSON.stringify(['SIP 1', 'SIP 2']), JSON.stringify(titles));
    });
    check('page loads without script errors (route cards)', () => expect(errors.length === 0, errors.join('; ')));
    win.close();
  }

  /* ---------- 4. an un-showable sheet falls back, never stays dimmed ---------- */
  {
    const seen = [];
    const { win } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; },
      callRoute(...a) { seen.push(['callRoute', ...a]); },
      chooseLine(...a) { seen.push(['chooseLine', ...a]); }
    });
    await sleep(250);
    /* Simulate the failing WebView: every panel has a zero-size box. */
    win.HTMLElement.prototype.getBoundingClientRect = function () {
      return { x: 0, y: 0, top: 0, left: 0, right: 0, bottom: 0, width: 0, height: 0 };
    };
    win.openCallSelectorSheet({ id: 'z', name: 'Broken', number: '01933333333' });
    await sleep(700);
    check('invisible sheet hands the number to the native picker', () => {
      expect(seen.length === 1, JSON.stringify(seen));
      expect(seen[0][0] === 'chooseLine', seen[0][0]);
      expect(seen[0][1] === '01933333333', 'number was not forwarded');
    });
    check('invisible sheet does not leave the page dimmed', () => {
      const overlay = win.document.getElementById('call-selector-overlay');
      expect(overlay.classList.contains('hidden'), 'overlay stayed visible without a panel');
    });
    win.close();
  }

  /* ---------- 5. keypad call does not leave HTML overlay open behind native picker ---------- */
  {
    const seen = [];
    const { win } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; },
      callRoute(...a) { seen.push(['callRoute', ...a]); },
      chooseLine(...a) { seen.push(['chooseLine', ...a]); }
    });
    await sleep(250);
    win.CX_keyOpen('01755555555');
    win.document.getElementById('cx-key-call').click();
    await sleep(150);
    check('keypad call forwards force=true to native picker without opening HTML overlay', () => {
      expect(seen.length === 1 && seen[0][0] === 'chooseLine', JSON.stringify(seen));
      expect(seen[0][1] === '01755555555', 'keypad number was not forwarded');
      expect(seen[0][3] === true, 'force flag was not forwarded');
      const overlay = win.document.getElementById('call-selector-overlay');
      expect(overlay.classList.contains('hidden'), 'HTML call-selector-overlay should stay hidden when native bridge exists');
    });
    win.close();
  }

  /* ---------- 6. browser preview drag-down anywhere on call-selector-panel dismisses ---------- */
  {
    const { win } = boot(null);
    await sleep(250);
    win.openCallSelectorSheet({ id: 'd', name: 'Drag Test', number: '01644444444' });
    await sleep(80);
    const overlay = win.document.getElementById('call-selector-overlay');
    const panel = win.document.getElementById('call-selector-panel');
    const headerTitle = panel.querySelector('h3');
    headerTitle.dispatchEvent(new win.MouseEvent('mousedown', { bubbles: true, clientY: 200 }));
    win.dispatchEvent(new win.MouseEvent('mousemove', { bubbles: true, clientY: 360 }));
    win.dispatchEvent(new win.MouseEvent('mouseup', { bubbles: true, clientY: 360 }));
    await sleep(340);
    check('dragging down on sheet header dismisses call-selector-overlay', () => {
      expect(overlay.classList.contains('hidden'), 'call-selector-overlay did not close on drag-down');
    });
    win.close();
  }

  /* ---------- 7. missed/incoming/outgoing SIP call history preserves specific SIP account name ---------- */
  {
    const { win, errors } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; }, callRoute() {}, chooseLine() {}
    });
    await sleep(250);
    win.CX_setSipAccounts(JSON.stringify([
      { index: 0, label: 'Amber IT', number: '09611123456', online: true, balance: '' },
      { index: 1, label: 'Brilliant', number: '09638123456', online: true, balance: '' }
    ]));
    win.CX_setData(
      JSON.stringify([
        { id: '01799999999', name: 'Rahim', number: '01799999999', initial: 'R', bg: 'bg-sky-100', text: 'text-sky-700', defaultRoute: 'SIP#1' }
      ]),
      JSON.stringify([
        { id: 1, contactId: '01799999999', group: 'TODAY', direction: 'missed', route: 'SIP · Brilliant', time: '2:55 PM', duration: '', number: '01799999999', ts: 1700000100000 },
        { id: 2, contactId: '01799999999', group: 'TODAY', direction: 'missed', route: 'SIP · Amber IT', time: '2:54 PM', duration: '', number: '01799999999', ts: 1700000040000 }
      ]),
      JSON.stringify(['TODAY'])
    );
    await sleep(80);
    const listText = win.document.getElementById('call-log-container').textContent;
    /* One row per number now: the row shows the newest call (and its exact account),
       the older calls of the same number stay in the contact's Call History below. */
    check('main call log displays exact SIP account for the newest missed call', () => {
      expect(listText.includes('Missed · SIP · Brilliant'), `missing Brilliant in call log: ${listText}`);
      expect(listText.includes('SIP 2 · Brilliant'), `defaultRoute badge did not format SIP#1: ${listText}`);
    });
    check('call log is grouped per number with a subtle call count', () => {
      const rows = win.document.querySelectorAll('#call-log-container .swipe-row-wrapper');
      expect(rows.length === 1, `expected 1 grouped row for one number, got ${rows.length}`);
      const rowText = rows[0].textContent.replace(/\s+/g, ' ').trim();
      expect(/\b2\b/.test(rowText), `call count badge missing: ${rowText}`);
      expect(rows[0].getAttribute('data-log-key') === '01799999999', 'grouped row lost its number key');
    });
    win.openContactProfile('01799999999');
    await sleep(80);
    const profileText = win.document.getElementById('profile-body').textContent;
    check('contact profile Call History displays exact SIP account instead of generic SIP', () => {
      expect(profileText.includes('SIP · Brilliant'), `missing SIP · Brilliant in profile: ${profileText}`);
      expect(profileText.includes('SIP · Amber IT'), `missing SIP · Amber IT in profile: ${profileText}`);
      /* every individual call keeps its own type + time in the history */
      expect(profileText.includes('Outgoing') || profileText.includes('Incoming') || profileText.includes('Missed'),
        `history lost the call type: ${profileText}`);
      expect(profileText.includes('2:55 PM') && profileText.includes('2:54 PM'),
        `history lost a call timestamp: ${profileText}`);
      expect(errors.length === 0, errors.join('; '));
    });
    win.close();
  }

  /* ---------- 8. keypad: the number row is locked right above the 1-2-3 row ---------- */
  {
    const { win, errors } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {},
      analytics() {}, theme() {}, openApp() {}, block() {}, deleteCall() {}, deleteHistory() {},
      pasteNumber() { return ''; }, callRoute() {}, chooseLine() {}
    });
    await sleep(250);
    const doc = win.document;
    const sug = doc.getElementById('cx-key-sug');
    const head = doc.querySelector('.cx-key-head');
    const grid = doc.getElementById('cx-key-grid');
    check('keypad keeps the number row directly above the digit keys', () => {
      expect(!!(sug && head && grid), 'keypad structure missing');
      expect(head.nextElementSibling === grid, 'the number row is not the last thing before the keys');
      expect((sug.compareDocumentPosition(head) & 4) === 4, 'the suggestion list is not above the number row');
    });
    doc.querySelector('.cx-key[data-digit="0"]').click();
    doc.querySelector('.cx-key[data-digit="1"]').click();
    check('keypad shows T9 suggestions in their own scrollable box', () => {
      expect(sug.style.display === 'block' || sug.innerHTML !== '', 'suggestions did not render for a typed number');
      expect(errors.length === 0, errors.join('; '));
    });
    win.close();
  }

  /* ---------- 5. contact data from the phone can never become markup or script ---------- */
  {
    const seen = [];
    const rec = (n) => (...a) => seen.push([n, ...a]);
    const { win, errors } = boot({
      ready() {}, balance() {}, copy() {}, dialer() {}, sip() {}, favorites() {}, analytics() {}, theme() {},
      pasteNumber() { return ''; }, chooseLine: rec('chooseLine'), callRoute: rec('callRoute'),
      sms: rec('sms'), openApp: rec('openApp'), block: rec('block'), deleteCall: rec('deleteCall'), deleteHistory: rec('deleteHistory')
    });
    await sleep(250);
    const evil = '<img src=x onerror="window.__pwn=1">';
    const quote = "');window.__pwn=2;//";
    const contacts = [
      { id: 'a1', name: evil, number: '01711111111', initial: 'E', bg: 'bg-slate-200', text: 'text-slate-700', blocked: false, frequent: true },
      { id: quote, name: quote, number: '01722222222', initial: 'Q', bg: 'bg-slate-200', text: 'text-slate-700', blocked: false, frequent: false },
      { id: '01733333333', name: 'Real Alice', number: '01733333333', initial: 'R', bg: 'bg-slate-200', text: 'text-slate-700', blocked: false, frequent: false }
    ];
    const calls = [
      { id: 1, contactId: 'a1', group: 'TODAY', direction: 'received', route: 'SIM 1', time: '1:00 PM', duration: '5s', number: '01711111111', ts: 1700000000001 },
      { id: 2, contactId: quote, group: 'TODAY', direction: 'missed', route: 'SIM 1', time: '2:00 PM', duration: '', number: '01722222222', ts: 1700000000002 },
      { id: 3, contactId: '', group: 'TODAY', direction: 'received', route: 'SIM 1', time: '3:00 PM', duration: '', number: '', ts: 1700000000003 }
    ];
    win.CX_setData(JSON.stringify(contacts), JSON.stringify(calls), JSON.stringify(['TODAY']));
    await sleep(120);
    const doc = win.document;
    check('a hostile contact name is shown as text, not injected as markup', () => {
      expect(doc.querySelectorAll('img[src="x"]').length === 0, 'an <img> from a contact name was injected');
      expect(!win.__pwn, 'script from a contact name ran');
    });
    check('a call-log row without a number is not shown as the first contact', () => {
      const row = doc.querySelector('.swipe-row-wrapper[data-contact-id=""]');
      expect(!!row, 'the private-number row did not render');
      expect(row.textContent.indexOf('Unknown') !== -1, 'private caller row shows: ' + row.textContent.replace(/\s+/g, ' ').trim().slice(0, 80));
      expect(row.textContent.indexOf('<img') === -1, 'markup leaked into the row');
    });
    /* click every button that carries an inline handler: none of them may execute injected code */
    Array.from(doc.querySelectorAll('[onclick]')).forEach((el) => { try { el.click(); } catch (e) { /* page errors are fine here */ } });
    await sleep(60);
    check('inline handlers built from contact data cannot run injected code', () => expect(!win.__pwn, 'injected code ran: ' + win.__pwn));
    win.close();
  }

  /* ---------- 6. hold 0 types "+" ---------- */
  {
    const { win } = boot({
      ready() {}, balance() {}, copy() {}, sms() {}, dialer() {}, sip() {}, favorites() {}, analytics() {}, theme() {},
      openApp() {}, block() {}, deleteCall() {}, deleteHistory() {}, pasteNumber() { return ''; }, callRoute() {}, chooseLine() {}
    });
    await sleep(250);
    const doc = win.document;
    const zero = doc.querySelector('.cx-key[data-digit="0"]');
    const input = doc.getElementById('cx-key-input');
    zero.dispatchEvent(new win.Event('touchstart', { bubbles: true }));
    await sleep(600);
    zero.dispatchEvent(new win.Event('touchend', { bubbles: true }));
    zero.click();
    check('holding the 0 key types a plus sign and not a zero', () => expect(input && input.value === '+', 'value was ' + (input && input.value)));
    zero.click();
    check('a normal tap on 0 still types a zero', () => expect(input.value === '+0', 'value was ' + input.value));
    win.close();
  }

  let failed = 0;
  for (const [ok, name] of results) {
    console.log(`${ok ? 'ok  ' : 'FAIL'}  ${name}`);
    if (!ok) failed++;
  }
  console.log(`\n${results.length - failed}/${results.length} checks passed`);
  process.exit(failed === 0 ? 0 : 1);
})();
