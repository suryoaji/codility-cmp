package dev.suryo.codility

import androidx.compose.runtime.Composable
import dev.suryo.codility.components.Accordion
import dev.suryo.codility.components.UndoRedoEditor
import dev.suryo.codility.components.TicTacToe
import dev.suryo.codility.components.Stopwatch
import dev.suryo.codility.components.RefreshableFeed
import dev.suryo.codility.components.PaginatedList
import dev.suryo.codility.components.OtpInput
import dev.suryo.codility.components.FormWizard
import dev.suryo.codility.components.DebouncedSearch
import dev.suryo.codility.components.BoundedCounter
import dev.suryo.codility.components.LikeButton
import dev.suryo.codility.components.Pagination
import dev.suryo.codility.components.PasswordStrength
import dev.suryo.codility.components.SearchFilter
import dev.suryo.codility.components.ShoppingCart
import dev.suryo.codility.components.SignupForm
import dev.suryo.codility.components.Tabs
import dev.suryo.codility.components.TagSelector
import dev.suryo.codility.components.StarRating
import dev.suryo.codility.components.TodoList

/**
 * A UI component task in the style of Codility's front-end / mobile tasks: build
 * a widget to a spec; hidden tests find elements by test tag and check behaviour.
 * Here the "hidden tests" are the Compose UI tests in ComponentTasksTest.
 */
class ComponentTask(
    val id: String,
    val title: String,
    val summary: String,
    val requirements: List<String>,
    /** Test tag → what the element is. */
    val testTags: List<Pair<String, String>>,
    val content: @Composable () -> Unit,
    /** Section on the home list. */
    val group: String = "Widgets",
) {
    val source: String get() = SOLUTION_SOURCES[id] ?: "// source not found for $id"
}

val COMPONENTS: List<ComponentTask> = listOf(
    ComponentTask(
        id = "LikeButton", title = "Like button", summary = "Toggle a like and update the counter",
        requirements = listOf(
            "Starts not liked, showing 100.",
            "Tapping likes it: counter shows 101 and the button looks active.",
            "Tapping again unlikes it: back to 100.",
            "Button exposes its liked state as selected.",
        ),
        testTags = listOf("like-button" to "the button", "like-counter" to "number of likes"),
        content = { LikeButton() },
    ),
    ComponentTask(
        id = "StarRating", title = "Star rating", summary = "Five stars, tap to rate, tap again to clear",
        requirements = listOf(
            "Five stars, none filled; label reads \"No rating\".",
            "Tapping star k fills stars 1..k and the label reads \"k/5\".",
            "Tapping the star of the current rating clears it back to \"No rating\".",
            "Filled stars are selected, empty ones are not.",
        ),
        testTags = listOf("star-1 … star-5" to "each star", "rating-label" to "current rating text"),
        content = { StarRating() },
    ),
    ComponentTask(
        id = "BoundedCounter", title = "Bounded counter", summary = "Counter clamped to 0..10",
        requirements = listOf(
            "Starts at 0.",
            "+ adds 1 and is disabled at 10; − subtracts 1 and is disabled at 0.",
            "Reset returns to 0 and is disabled when the value is already 0.",
        ),
        testTags = listOf(
            "counter-value" to "displayed value",
            "increment" to "+ button",
            "decrement" to "− button",
            "reset" to "reset button",
        ),
        content = { BoundedCounter() },
    ),
    ComponentTask(
        id = "Accordion", title = "Accordion", summary = "Only one section open at a time",
        requirements = listOf(
            "Three sections, all collapsed: no body is shown.",
            "Tapping a header opens its body and closes any other open section.",
            "Tapping the open header closes it.",
        ),
        testTags = listOf("accordion-header-i" to "header of section i (0-based)", "accordion-body-i" to "body, present only when open"),
        content = { Accordion() },
    ),
    ComponentTask(
        id = "TodoList", title = "Todo list", summary = "Add, complete and delete todos",
        requirements = listOf(
            "Empty list shows \"Nothing to do\".",
            "Add is disabled for blank input; text is trimmed; input clears after adding.",
            "Each item can be checked off and deleted. Item ids start at 1 and are never reused.",
            "Footer shows \"N left\" for unfinished items, or \"All done\".",
        ),
        testTags = listOf(
            "todo-input" to "text field",
            "todo-add" to "add button",
            "todo-item-<id>" to "row for a todo",
            "todo-toggle-<id>" to "its checkbox",
            "todo-delete-<id>" to "its delete button",
            "todo-remaining" to "footer",
            "todo-empty" to "empty state",
        ),
        content = { TodoList() },
    ),
    ComponentTask(
        id = "Pagination", title = "Pagination", summary = "23 items, 5 per page",
        requirements = listOf(
            "Shows Item 1–5 and \"Page 1 of 5\"; Prev is disabled.",
            "Next moves forward a page; the last page shows Item 21–23 and Next is disabled.",
            "Prev moves back a page.",
        ),
        testTags = listOf(
            "page-item-<n>" to "row for Item n",
            "page-prev" to "previous button",
            "page-next" to "next button",
            "page-label" to "\"Page x of y\"",
        ),
        content = { Pagination() },
    ),
    ComponentTask(
        id = "PasswordStrength", title = "Password strength", summary = "Live checklist and strength meter",
        requirements = listOf(
            "Rules: 8+ characters, a digit, an uppercase letter, a symbol.",
            "Label: \"Enter a password\" when empty; \"Weak\" for 0–1 rules met, \"Medium\" for 2–3, \"Strong\" for 4.",
            "Each rule shows as selected once met.",
            "Show/Hide toggles masking of the input.",
        ),
        testTags = listOf(
            "password-input" to "text field",
            "password-toggle" to "show/hide button",
            "strength-label" to "strength text",
            "rule-length, rule-digit, rule-upper, rule-symbol" to "checklist rows",
        ),
        content = { PasswordStrength() },
    ),
    ComponentTask(
        id = "SearchFilter", title = "Search filter", summary = "Live, case-insensitive list filter",
        requirements = listOf(
            "Lists 12 fruits and \"12 results\" when the query is empty.",
            "Filters case-insensitively on the trimmed query; the matching part is bold.",
            "Count reads \"1 result\" / \"N results\".",
            "No match shows \"No results for “query”\".",
        ),
        testTags = listOf(
            "search-input" to "text field",
            "search-result" to "each result row",
            "search-count" to "result count",
            "search-empty" to "empty state",
        ),
        content = { SearchFilter() },
    ),
    ComponentTask(
        id = "Tabs", title = "Tabs", summary = "Switch between three panels",
        requirements = listOf(
            "Three tabs: Overview, Specs, Reviews. Overview starts selected.",
            "Tapping a tab selects it and shows only that tab's panel text.",
            "The selected tab exposes selected semantics.",
        ),
        testTags = listOf("tab-0 … tab-2" to "each tab", "tab-content" to "visible panel text"),
        content = { Tabs() },
    ),
    ComponentTask(
        id = "TagSelector", title = "Tag selector", summary = "Pick up to 3 tags",
        requirements = listOf(
            "Six tags, none selected; counter reads \"0/3 selected\".",
            "Tapping toggles a tag. With 3 selected, unselected tags are disabled.",
            "Clear deselects everything and is disabled when nothing is selected.",
        ),
        testTags = listOf("tag-<Name>" to "chip for a tag", "tag-count" to "\"n/3 selected\"", "tag-clear" to "clear button"),
        content = { TagSelector() },
    ),
    ComponentTask(
        id = "ShoppingCart", title = "Shopping cart", summary = "Quantities, total and free-shipping hint",
        requirements = listOf(
            "Notebook $4.50, Pen $1.25, Backpack $29.99, all at quantity 0; total $0.00.",
            "+ / − change a quantity; − is disabled at 0.",
            "Total updates live. Below $50.00 show \"Add \$X for free shipping\", otherwise \"Free shipping\".",
            "Checkout is enabled only when the total is above 0. Use integer cents, not floats.",
        ),
        testTags = listOf(
            "qty-<id>, inc-<id>, dec-<id>" to "per product (notebook, pen, backpack)",
            "cart-total" to "formatted total",
            "shipping-note" to "shipping hint",
            "checkout" to "checkout button",
        ),
        content = { ShoppingCart() },
    ),
    ComponentTask(
        id = "SignupForm", title = "Signup form", summary = "Validated email / password form",
        requirements = listOf(
            "Fields: email, password, confirm password. Errors show only for non-empty invalid fields.",
            "Email needs the form a@b.c; password needs 8+ characters; confirm must match.",
            "Submit is enabled only when all three are valid.",
            "Submitting replaces the form with \"Welcome, <email>\".",
        ),
        testTags = listOf(
            "email-input, password-input, confirm-input" to "fields",
            "email-error, password-error, confirm-error" to "error texts",
            "submit" to "submit button",
            "signup-success" to "welcome text",
        ),
        content = { SignupForm() },
    ),
    ComponentTask(
        id = "DebouncedSearch", title = "Debounced search", summary = "Search-as-you-type against a slow API",
        group = "Interview · Async UI",
        requirements = listOf(
            "Given: SearchApi.search(query) (fake: 400 ms latency, can fail).",
            "Fewer than 2 characters: show a hint, send no request.",
            "Send a request only after 300 ms without typing (debounce): typing \"ind\" quickly sends one request.",
            "While waiting for the response show a spinner; then results, or \"No matches\", or an error with Retry.",
            "A newer query cancels the older one: a slow stale response must never replace newer results.",
        ),
        testTags = listOf(
            "dsearch-input" to "text field", "dsearch-hint" to "under-2-letters hint", "dsearch-loading" to "spinner",
            "dsearch-result" to "each result", "dsearch-empty" to "no matches", "dsearch-error / dsearch-retry" to "failure state",
        ),
        content = { DebouncedSearch() },
    ),
    ComponentTask(
        id = "PaginatedList", title = "Paginated list", summary = "Infinite scroll with loading, error, retry",
        group = "Interview · Async UI",
        requirements = listOf(
            "Given: PageApi.page(index, size) (fake: 95 items, 500 ms latency, page 3 fails once).",
            "Load page 1 on open; load the next page when within 5 rows of the end.",
            "Never request a page twice at the same time (scrolling during a load must not duplicate it).",
            "A failed page shows an error and Retry in the footer; do not retry in a loop.",
            "At the end the footer reads \"No more items\".",
        ),
        testTags = listOf(
            "page-list" to "the list", "page-row-n" to "row n (1-based)", "page-count" to "\"N items loaded\"",
            "page-loading / page-error / page-retry / page-end" to "footer states",
        ),
        content = { PaginatedList() },
    ),
    ComponentTask(
        id = "RefreshableFeed", title = "Pull-to-refresh feed", summary = "Loading / content / error as one sealed state",
        group = "Interview · Async UI",
        requirements = listOf(
            "Given: FeedApi.load() (fake: 600 ms latency, the first call fails).",
            "Model the screen as one sealed state: Loading, Failed(message), Content(posts, refreshing, refreshError).",
            "First load: spinner, then posts or an error with Retry.",
            "Pull down or tap Refresh: keep showing the old posts while refreshing.",
            "A failed refresh keeps the posts and shows a small error; it never wipes the screen.",
        ),
        testTags = listOf(
            "feed-loading" to "first-load spinner", "feed-error / feed-retry" to "first-load failure",
            "feed-post" to "each post", "feed-refresh / feed-refreshing" to "refresh button / spinner",
            "feed-refresh-error" to "refresh failure message",
        ),
        content = { RefreshableFeed() },
    ),
    ComponentTask(
        id = "OtpInput", title = "OTP input", summary = "6 boxes, auto-advance, paste, verify",
        group = "Interview · Stateful UI",
        requirements = listOf(
            "Six boxes for a 6-digit code; only digits are accepted.",
            "Typing moves to the next box; backspace goes back; pasting a code fills every box.",
            "A complete code is checked at once: 123456 → \"Verified\"; anything else → \"Wrong code, try again\" and the boxes clear.",
        ),
        testTags = listOf("otp-field" to "the input", "otp-box-i" to "box i (0-5)", "otp-status" to "status text", "otp-clear" to "clear button"),
        content = { OtpInput() },
    ),
    ComponentTask(
        id = "Stopwatch", title = "Stopwatch", summary = "Start, pause, resume, lap, reset",
        group = "Interview · Stateful UI",
        requirements = listOf(
            "Display mm:ss.t (tenths). Start / Pause / Resume share one button.",
            "Pausing freezes the time; resuming continues from it (not from 0, not jumping ahead).",
            "Lap records the current time (newest first) and is enabled only while running.",
            "Reset clears time and laps; enabled only while paused.",
            "Measure elapsed time from a clock, not by counting ticks (ticks drift).",
        ),
        testTags = listOf("sw-time" to "display", "sw-start" to "start/pause/resume", "sw-lap / sw-lap-n" to "lap button / lap n", "sw-reset" to "reset"),
        content = { Stopwatch() },
    ),
    ComponentTask(
        id = "FormWizard", title = "Form wizard", summary = "Multi-step form with per-step validation",
        group = "Interview · Stateful UI",
        requirements = listOf(
            "Step 1 email, step 2 name + age (18–120), step 3 review; \"Step x of 3\" on top.",
            "Next is enabled only when the current step is valid; errors show for non-empty invalid input.",
            "Back returns to the previous step with everything still filled in.",
            "Review lists all answers; Submit shows \"Account created for <name>\".",
        ),
        testTags = listOf(
            "wiz-step" to "step label", "wiz-email / wiz-name / wiz-age" to "fields", "wiz-error" to "validation message",
            "wiz-next / wiz-back / wiz-submit" to "buttons", "wiz-summary / wiz-done" to "review / confirmation",
        ),
        content = { FormWizard() },
    ),
    ComponentTask(
        id = "UndoRedoEditor", title = "Undo / redo editor", summary = "Two stacks of snapshots",
        group = "Interview · Stateful UI",
        requirements = listOf(
            "Every edit can be undone; undone edits can be redone.",
            "A new edit after undo clears the redo history.",
            "Undo / Redo are disabled when there is nothing to undo / redo.",
            "Show the stack sizes as \"Undo n · Redo m\".",
        ),
        testTags = listOf("ur-input" to "text field", "ur-undo / ur-redo" to "buttons", "ur-count" to "stack sizes"),
        content = { UndoRedoEditor() },
    ),
    ComponentTask(
        id = "TicTacToe", title = "Tic-tac-toe", summary = "Turns, win/draw detection, reset",
        group = "Interview · Stateful UI",
        requirements = listOf(
            "X starts; players alternate. Status: \"X's turn\" / \"O's turn\" / \"X wins\" / \"Draw\".",
            "Tapping a filled cell, or any cell after the game ends, does nothing.",
            "Detect all 8 winning lines and highlight the winning one.",
            "New game clears the board and X starts again.",
        ),
        testTags = listOf("ttt-cell-i" to "cell i (0-8, row by row)", "ttt-status" to "status", "ttt-reset" to "new game"),
        content = { TicTacToe() },
    ),
)
