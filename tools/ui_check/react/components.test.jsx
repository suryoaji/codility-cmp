// Same behaviour checks as ComponentTasksTest (Compose), keyed by data-testid.
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, test } from 'vitest';
import Accordion from '../../../composeApp/solutions/react/Accordion.jsx';
import BoundedCounter from '../../../composeApp/solutions/react/BoundedCounter.jsx';
import LikeButton from '../../../composeApp/solutions/react/LikeButton.jsx';
import Pagination from '../../../composeApp/solutions/react/Pagination.jsx';
import PasswordStrength from '../../../composeApp/solutions/react/PasswordStrength.jsx';
import SearchFilter from '../../../composeApp/solutions/react/SearchFilter.jsx';
import ShoppingCart from '../../../composeApp/solutions/react/ShoppingCart.jsx';
import SignupForm from '../../../composeApp/solutions/react/SignupForm.jsx';
import StarRating from '../../../composeApp/solutions/react/StarRating.jsx';
import Tabs from '../../../composeApp/solutions/react/Tabs.jsx';
import TagSelector from '../../../composeApp/solutions/react/TagSelector.jsx';
import TodoList from '../../../composeApp/solutions/react/TodoList.jsx';

afterEach(cleanup);
const el = (id) => screen.getByTestId(id);
const text = (id) => el(id).textContent;
const click = (id) => fireEvent.click(el(id));
const type = (id, value) => fireEvent.change(el(id), { target: { value } });
const gone = (id) => expect(screen.queryByTestId(id)).toBeNull();

test('LikeButton', () => {
  render(<LikeButton />);
  expect(text('like-counter')).toBe('100');
  click('like-button');
  expect(text('like-counter')).toBe('101');
  expect(el('like-button').getAttribute('aria-pressed')).toBe('true');
  click('like-button');
  expect(text('like-counter')).toBe('100');
});

test('StarRating', () => {
  render(<StarRating />);
  expect(text('rating-label')).toBe('No rating');
  click('star-3');
  expect(text('rating-label')).toBe('3/5');
  expect(el('star-3').getAttribute('aria-pressed')).toBe('true');
  expect(el('star-4').getAttribute('aria-pressed')).toBe('false');
  click('star-3');
  expect(text('rating-label')).toBe('No rating');
});

test('BoundedCounter', () => {
  render(<BoundedCounter />);
  expect(text('counter-value')).toBe('0');
  expect(el('decrement').disabled).toBe(true);
  expect(el('reset').disabled).toBe(true);
  for (let i = 0; i < 10; i++) click('increment');
  expect(text('counter-value')).toBe('10');
  expect(el('increment').disabled).toBe(true);
  click('decrement');
  expect(text('counter-value')).toBe('9');
  click('reset');
  expect(text('counter-value')).toBe('0');
});

test('Accordion', () => {
  render(<Accordion />);
  [0, 1, 2].forEach((i) => gone(`accordion-body-${i}`));
  click('accordion-header-0');
  el('accordion-body-0');
  click('accordion-header-1');
  gone('accordion-body-0');
  el('accordion-body-1');
  click('accordion-header-1');
  gone('accordion-body-1');
});

test('TodoList', () => {
  render(<TodoList />);
  el('todo-empty');
  expect(el('todo-add').disabled).toBe(true);
  type('todo-input', '   ');
  expect(el('todo-add').disabled).toBe(true);
  type('todo-input', '  Buy milk  ');
  click('todo-add');
  el('todo-item-1');
  screen.getByText('Buy milk');
  expect(el('todo-input').value).toBe('');
  type('todo-input', 'Walk dog');
  click('todo-add');
  expect(text('todo-remaining')).toBe('2 left');
  click('todo-toggle-1');
  expect(text('todo-remaining')).toBe('1 left');
  click('todo-delete-2');
  gone('todo-item-2');
  expect(text('todo-remaining')).toBe('All done');
  type('todo-input', 'Read');
  click('todo-add');
  el('todo-item-3');
});

test('Pagination', () => {
  render(<Pagination />);
  expect(text('page-label')).toBe('Page 1 of 5');
  expect(el('page-prev').disabled).toBe(true);
  gone('page-item-6');
  for (let i = 0; i < 4; i++) click('page-next');
  expect(text('page-label')).toBe('Page 5 of 5');
  expect(el('page-next').disabled).toBe(true);
  el('page-item-23');
  gone('page-item-20');
  click('page-prev');
  expect(text('page-label')).toBe('Page 4 of 5');
});

test('PasswordStrength', () => {
  render(<PasswordStrength />);
  expect(text('strength-label')).toBe('Enter a password');
  type('password-input', 'abc');
  expect(text('strength-label')).toBe('Weak');
  type('password-input', 'abcdefgh1');
  expect(text('strength-label')).toBe('Medium');
  type('password-input', 'abcdefgh1A!');
  expect(text('strength-label')).toBe('Strong');
  expect(el('rule-symbol').getAttribute('aria-checked')).toBe('true');
  expect(el('password-input').type).toBe('password');
  click('password-toggle');
  expect(el('password-input').type).toBe('text');
});

test('SearchFilter', () => {
  render(<SearchFilter />);
  expect(screen.getAllByTestId('search-result')).toHaveLength(12);
  type('search-input', '  BERRY ');
  expect(screen.getAllByTestId('search-result')).toHaveLength(3);
  type('search-input', 'mango');
  expect(text('search-count')).toBe('1 result');
  type('search-input', 'kiwi');
  expect(screen.queryAllByTestId('search-result')).toHaveLength(0);
  expect(text('search-empty')).toBe('No results for “kiwi”');
});

test('Tabs', () => {
  render(<Tabs />);
  expect(el('tab-0').getAttribute('aria-selected')).toBe('true');
  expect(text('tab-content')).toBe('A quick summary of the product.');
  click('tab-2');
  expect(el('tab-0').getAttribute('aria-selected')).toBe('false');
  expect(text('tab-content')).toBe('4.6 average from 312 reviews.');
});

test('TagSelector', () => {
  render(<TagSelector />);
  expect(text('tag-count')).toBe('0/3 selected');
  expect(el('tag-clear').disabled).toBe(true);
  ['Kotlin', 'Dart', 'Swift'].forEach((t) => click(`tag-${t}`));
  expect(text('tag-count')).toBe('3/3 selected');
  expect(el('tag-Rust').disabled).toBe(true);
  click('tag-Kotlin');
  expect(text('tag-count')).toBe('2/3 selected');
  expect(el('tag-Rust').disabled).toBe(false);
  click('tag-clear');
  expect(text('tag-count')).toBe('0/3 selected');
});

test('ShoppingCart', () => {
  render(<ShoppingCart />);
  expect(text('cart-total')).toBe('$0.00');
  expect(el('checkout').disabled).toBe(true);
  expect(el('dec-pen').disabled).toBe(true);
  click('inc-pen');
  click('inc-pen');
  click('inc-notebook');
  expect(text('qty-pen')).toBe('2');
  expect(text('cart-total')).toBe('$7.00');
  expect(text('shipping-note')).toBe('Add $43.00 for free shipping');
  click('inc-backpack');
  click('inc-backpack');
  expect(text('cart-total')).toBe('$66.98');
  expect(text('shipping-note')).toBe('Free shipping');
  click('dec-backpack');
  expect(text('cart-total')).toBe('$36.99');
});

test('SignupForm', () => {
  render(<SignupForm />);
  expect(el('submit').disabled).toBe(true);
  type('email-input', 'ryo@');
  expect(text('email-error')).toBe('Enter a valid email');
  type('email-input', 'ryo@mail.dev');
  gone('email-error');
  type('password-input', 'short');
  el('password-error');
  type('password-input', 'shortenough');
  gone('password-error');
  type('confirm-input', 'shortenoug');
  expect(text('confirm-error')).toBe("Passwords don't match");
  type('confirm-input', 'shortenough');
  gone('confirm-error');
  click('submit');
  expect(text('signup-success')).toBe('Welcome, ryo@mail.dev');
});
