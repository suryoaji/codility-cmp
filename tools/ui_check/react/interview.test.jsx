// Same scenarios as InterviewWidgetsTest (Compose), with Vitest fake timers.
import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import DebouncedSearch, { createFakeSearchApi } from '../../../composeApp/solutions/react/DebouncedSearch.jsx';
import FormWizard from '../../../composeApp/solutions/react/FormWizard.jsx';
import OtpInput from '../../../composeApp/solutions/react/OtpInput.jsx';
import PaginatedList, { createFakePageApi } from '../../../composeApp/solutions/react/PaginatedList.jsx';
import RefreshableFeed, { createFakeFeedApi } from '../../../composeApp/solutions/react/RefreshableFeed.jsx';
import Stopwatch from '../../../composeApp/solutions/react/Stopwatch.jsx';
import TicTacToe from '../../../composeApp/solutions/react/TicTacToe.jsx';
import UndoRedoEditor from '../../../composeApp/solutions/react/UndoRedoEditor.jsx';

beforeEach(() => vi.useFakeTimers());
afterEach(() => {
  cleanup();
  vi.useRealTimers();
});

const el = (id) => screen.getByTestId(id);
const all = (id) => screen.queryAllByTestId(id);
const text = (id) => el(id).textContent;
const type = (id, value) => fireEvent.change(el(id), { target: { value } });
const click = (id) => fireEvent.click(el(id));
const wait = (ms) => act(async () => { await vi.advanceTimersByTimeAsync(ms); });

test('DebouncedSearch: one request after typing', async () => {
  const api = createFakeSearchApi();
  render(<DebouncedSearch api={api} />);
  el('dsearch-hint');
  type('dsearch-input', 'i');
  await wait(500);
  expect(api.queries).toEqual([]);
  type('dsearch-input', 'in');
  await wait(100);
  type('dsearch-input', 'ind');
  await wait(200);
  expect(api.queries).toEqual([]);
  await wait(150);
  expect(api.queries).toEqual(['ind']);
  el('dsearch-loading');
  await wait(450);
  expect(all('dsearch-result')).toHaveLength(2);
});

test('DebouncedSearch: stale response ignored', async () => {
  const api = createFakeSearchApi();
  render(<DebouncedSearch api={api} />);
  type('dsearch-input', 'ind');
  await wait(350);
  type('dsearch-input', 'indo');
  await wait(1000);
  expect(api.queries).toEqual(['ind', 'indo']);
  expect(all('dsearch-result').map((n) => n.textContent)).toEqual(['Indonesia']);
});

test('DebouncedSearch: empty, error, retry', async () => {
  const api = createFakeSearchApi();
  render(<DebouncedSearch api={api} />);
  type('dsearch-input', 'zz');
  await wait(1000);
  el('dsearch-empty');
  api.failNext = true;
  type('dsearch-input', 'spa');
  await wait(1000);
  expect(text('dsearch-error')).toBe('Network error');
  click('dsearch-retry');
  await wait(1000);
  expect(text('dsearch-result')).toBe('Spain');
});

test('PaginatedList: pages, no duplicates, retry, end', async () => {
  const api = createFakePageApi({ total: 45, failOnce: [1] });
  render(<PaginatedList api={api} />);
  await wait(600);
  expect(text('page-count')).toBe('20 items loaded');
  fireEvent.scroll(el('page-list'));
  await wait(50);
  fireEvent.scroll(el('page-list')); // while loading: must not request again
  await wait(600);
  expect(api.requested).toEqual([0, 1]);
  el('page-error');
  fireEvent.scroll(el('page-list')); // error: scrolling doesn't retry
  await wait(2000);
  expect(api.requested).toEqual([0, 1]);
  click('page-retry');
  await wait(600);
  expect(text('page-count')).toBe('40 items loaded');
  fireEvent.scroll(el('page-list'));
  await wait(600);
  expect(text('page-count')).toBe('45 items loaded');
  el('page-end');
  expect(api.requested).toEqual([0, 1, 1, 2]);
});

test('RefreshableFeed: states', async () => {
  const api = createFakeFeedApi({ outcomes: [false, true, false] });
  render(<RefreshableFeed api={api} />);
  el('feed-loading');
  await wait(700);
  expect(text('feed-error')).toBe('Server error (500)');
  click('feed-retry');
  await wait(700);
  expect(all('feed-post')).toHaveLength(5);
  expect(all('feed-post')[0].textContent).toBe('Post 1 · version 2');
  click('feed-refresh');
  await wait(100);
  el('feed-refreshing');
  expect(all('feed-post')).toHaveLength(5);
  await wait(700);
  expect(text('feed-refresh-error')).toContain("Couldn't refresh");
  expect(all('feed-post')[0].textContent).toBe('Post 1 · version 2');
  click('feed-refresh');
  await wait(700);
  expect(all('feed-post')[0].textContent).toBe('Post 1 · version 4');
  expect(all('feed-refresh-error')).toHaveLength(0);
});

test('OtpInput: typing, paste, verify', () => {
  render(<OtpInput />);
  type('otp-field', '12');
  expect(text('otp-box-0')).toBe('1');
  expect(text('otp-box-1')).toBe('2');
  type('otp-field', '1');
  expect(text('otp-box-1')).toBe('');
  type('otp-field', '9a9 999-9');
  expect(text('otp-status')).toBe('Wrong code, try again');
  expect(text('otp-box-0')).toBe('');
  type('otp-field', '123456');
  expect(text('otp-status')).toBe('Verified');
  expect(text('otp-box-5')).toBe('6');
});

test('Stopwatch: pause keeps time', async () => {
  render(<Stopwatch />);
  expect(el('sw-reset').disabled).toBe(true);
  click('sw-start');
  await wait(1500);
  expect(text('sw-time')).toBe('00:01.5');
  click('sw-lap');
  el('sw-lap-1');
  click('sw-start');
  await wait(5000);
  expect(text('sw-time')).toBe('00:01.5');
  expect(el('sw-lap').disabled).toBe(true);
  expect(text('sw-start')).toBe('Resume');
  click('sw-start');
  await wait(1000);
  expect(text('sw-time')).toBe('00:02.5');
  click('sw-start');
  click('sw-reset');
  expect(text('sw-time')).toBe('00:00.0');
  expect(all('sw-lap-1')).toHaveLength(0);
});

test('FormWizard: validates and keeps data', () => {
  render(<FormWizard />);
  expect(text('wiz-step')).toBe('Step 1 of 3');
  expect(el('wiz-next').disabled).toBe(true);
  type('wiz-email', 'ryo@');
  el('wiz-error');
  type('wiz-email', 'ryo@mail.dev');
  click('wiz-next');
  type('wiz-name', 'Ryo');
  type('wiz-age', '15');
  expect(el('wiz-next').disabled).toBe(true);
  type('wiz-age', '30');
  click('wiz-back');
  expect(el('wiz-email').value).toBe('ryo@mail.dev');
  click('wiz-next');
  expect(el('wiz-age').value).toBe('30');
  click('wiz-next');
  expect(text('wiz-summary')).toBe('Email: ryo@mail.dev\nName: Ryo\nAge: 30');
  click('wiz-submit');
  expect(text('wiz-done')).toBe('Account created for Ryo');
});

test('UndoRedoEditor: stacks', () => {
  render(<UndoRedoEditor />);
  const value = () => el('ur-input').value;
  expect(el('ur-undo').disabled).toBe(true);
  type('ur-input', 'a');
  type('ur-input', 'ab');
  click('ur-undo');
  expect(value()).toBe('a');
  click('ur-undo');
  expect(value()).toBe('');
  expect(el('ur-undo').disabled).toBe(true);
  click('ur-redo');
  expect(value()).toBe('a');
  expect(text('ur-count')).toBe('Undo 1 · Redo 1');
  type('ur-input', 'ac');
  expect(el('ur-redo').disabled).toBe(true);
  expect(text('ur-count')).toBe('Undo 2 · Redo 0');
});

test('TicTacToe: win, ignored taps, draw', () => {
  render(<TicTacToe />);
  const play = (...cells) => cells.forEach((c) => click(`ttt-cell-${c}`));
  expect(text('ttt-status')).toBe("X's turn");
  play(0, 0);
  expect(text('ttt-status')).toBe("O's turn");
  play(3, 1, 4, 2);
  expect(text('ttt-status')).toBe('X wins');
  play(8);
  expect(text('ttt-status')).toBe('X wins');
  click('ttt-reset');
  play(0, 1, 2, 4, 3, 5, 7, 6, 8);
  expect(text('ttt-status')).toBe('Draw');
});
