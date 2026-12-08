package dev.suryo.codility

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import dev.suryo.codility.components.Accordion
import dev.suryo.codility.components.BoundedCounter
import dev.suryo.codility.components.FRUITS
import dev.suryo.codility.components.LikeButton
import dev.suryo.codility.components.Pagination
import dev.suryo.codility.components.PasswordStrength
import dev.suryo.codility.components.SearchFilter
import dev.suryo.codility.components.StarRating
import dev.suryo.codility.components.ShoppingCart
import dev.suryo.codility.components.SignupForm
import dev.suryo.codility.components.Tabs
import dev.suryo.codility.components.TagSelector
import dev.suryo.codility.components.TodoList
import dev.suryo.codility.components.formatCents
import dev.suryo.codility.components.isValidEmail
import dev.suryo.codility.components.filterItems
import dev.suryo.codility.components.passwordStrength
import kotlin.test.Test
import kotlin.test.assertEquals

/** The "hidden tests" for the UI component tasks: tag-based, behaviour only. */
@OptIn(ExperimentalTestApi::class)
class ComponentTasksTest {

    @Test fun likeButton() = runComposeUiTest {
        setContent { LikeButton() }
        onNodeWithTag("like-counter", useUnmergedTree = true).assertTextEquals("100")
        onNodeWithTag("like-button").assertIsNotSelected().performClick()
        onNodeWithTag("like-counter", useUnmergedTree = true).assertTextEquals("101")
        onNodeWithTag("like-button").assertIsSelected().performClick()
        onNodeWithTag("like-counter", useUnmergedTree = true).assertTextEquals("100")
        onNodeWithTag("like-button").assertIsNotSelected()
    }

    @Test fun starRating() = runComposeUiTest {
        setContent { StarRating() }
        onNodeWithTag("rating-label").assertTextEquals("No rating")
        onNodeWithTag("star-3").performClick()
        onNodeWithTag("rating-label").assertTextEquals("3/5")
        (1..3).forEach { onNodeWithTag("star-$it").assertIsSelected() }
        (4..5).forEach { onNodeWithTag("star-$it").assertIsNotSelected() }
        onNodeWithTag("star-5").performClick()
        onNodeWithTag("rating-label").assertTextEquals("5/5")
        onNodeWithTag("star-5").performClick()
        onNodeWithTag("rating-label").assertTextEquals("No rating")
        onNodeWithTag("star-1").assertIsNotSelected()
    }

    @Test fun boundedCounter() = runComposeUiTest {
        setContent { BoundedCounter() }
        onNodeWithTag("counter-value").assertTextEquals("0")
        onNodeWithTag("decrement").assertIsNotEnabled()
        onNodeWithTag("reset").assertIsNotEnabled()
        repeat(10) { onNodeWithTag("increment").performClick() }
        onNodeWithTag("counter-value").assertTextEquals("10")
        onNodeWithTag("increment").assertIsNotEnabled()
        onNodeWithTag("decrement").assertIsEnabled().performClick()
        onNodeWithTag("counter-value").assertTextEquals("9")
        onNodeWithTag("reset").assertIsEnabled().performClick()
        onNodeWithTag("counter-value").assertTextEquals("0")
    }

    @Test fun accordion() = runComposeUiTest {
        setContent { Accordion() }
        (0..2).forEach { onNodeWithTag("accordion-body-$it").assertDoesNotExist() }
        onNodeWithTag("accordion-header-0").performClick()
        onNodeWithTag("accordion-body-0").assertExists()
        onNodeWithTag("accordion-header-1").performClick()
        onNodeWithTag("accordion-body-0").assertDoesNotExist()
        onNodeWithTag("accordion-body-1").assertExists()
        onNodeWithTag("accordion-header-1").performClick()
        (0..2).forEach { onNodeWithTag("accordion-body-$it").assertDoesNotExist() }
    }

    @Test fun todoList() = runComposeUiTest {
        setContent { TodoList() }
        onNodeWithTag("todo-empty").assertExists()
        onNodeWithTag("todo-add").assertIsNotEnabled()
        onNodeWithTag("todo-input").performTextInput("   ")
        onNodeWithTag("todo-add").assertIsNotEnabled()
        onNodeWithTag("todo-input").performTextClearance()
        onNodeWithTag("todo-input").performTextInput("  Buy milk  ")
        onNodeWithTag("todo-add").performClick()
        onNodeWithTag("todo-item-1").assertExists()
        onNodeWithText("Buy milk").assertExists()
        onNodeWithTag("todo-input").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")))
        onNodeWithTag("todo-empty").assertDoesNotExist()
        onNodeWithTag("todo-input").performTextInput("Walk dog")
        onNodeWithTag("todo-add").performClick()
        onNodeWithTag("todo-remaining").assertTextEquals("2 left")
        onNodeWithTag("todo-toggle-1").performClick()
        onNodeWithTag("todo-remaining").assertTextEquals("1 left")
        onNodeWithTag("todo-delete-2").performClick()
        onNodeWithTag("todo-item-2").assertDoesNotExist()
        onNodeWithTag("todo-remaining").assertTextEquals("All done")
        onNodeWithTag("todo-input").performTextInput("Read")
        onNodeWithTag("todo-add").performClick()
        onNodeWithTag("todo-item-3").assertExists() // ids are never reused
        onNodeWithTag("todo-delete-1").performClick()
        onNodeWithTag("todo-delete-3").performClick()
        onNodeWithTag("todo-empty").assertExists()
    }

    @Test fun pagination() = runComposeUiTest {
        setContent { Pagination() }
        onNodeWithTag("page-label").assertTextEquals("Page 1 of 5")
        onNodeWithTag("page-prev").assertIsNotEnabled()
        (1..5).forEach { onNodeWithTag("page-item-$it").assertExists() }
        onNodeWithTag("page-item-6").assertDoesNotExist()
        repeat(4) { onNodeWithTag("page-next").performClick() }
        onNodeWithTag("page-label").assertTextEquals("Page 5 of 5")
        onNodeWithTag("page-next").assertIsNotEnabled()
        (21..23).forEach { onNodeWithTag("page-item-$it").assertExists() }
        onNodeWithTag("page-item-20").assertDoesNotExist()
        onNodeWithTag("page-prev").performClick()
        onNodeWithTag("page-label").assertTextEquals("Page 4 of 5")
        onNodeWithTag("page-item-16").assertExists()
    }

    @Test fun passwordStrength() = runComposeUiTest {
        setContent { PasswordStrength() }
        onNodeWithTag("strength-label").assertTextEquals("Enter a password")
        onNodeWithTag("password-input").performTextInput("abc")
        onNodeWithTag("strength-label").assertTextEquals("Weak")
        onNodeWithTag("rule-length").assertIsNotSelected()
        onNodeWithTag("password-input").performTextInput("defgh1")
        onNodeWithTag("strength-label").assertTextEquals("Medium")
        onNodeWithTag("rule-length").assertIsSelected()
        onNodeWithTag("rule-digit").assertIsSelected()
        onNodeWithTag("password-input").performTextInput("A!")
        onNodeWithTag("strength-label").assertTextEquals("Strong")
        onNodeWithTag("rule-upper").assertIsSelected()
        onNodeWithTag("rule-symbol").assertIsSelected()
        onNodeWithTag("password-toggle").assertTextContains("Show").performClick()
        onNodeWithTag("password-toggle").assertTextContains("Hide")
    }

    @Test fun passwordStrengthLogic() {
        assertEquals("Enter a password", passwordStrength(""))
        assertEquals("Weak", passwordStrength("aaaaaaaa".take(3)))
        assertEquals("Weak", passwordStrength("abcdefgh"))
        assertEquals("Medium", passwordStrength("abcdefg1"))
        assertEquals("Medium", passwordStrength("Abcdefg1"))
        assertEquals("Strong", passwordStrength("Abcdef1!"))
    }

    @Test fun searchFilter() = runComposeUiTest {
        setContent { SearchFilter() }
        onAllNodesWithTag("search-result").assertCountEquals(FRUITS.size)
        onNodeWithTag("search-count").assertTextEquals("12 results")
        onNodeWithTag("search-input").performTextInput("  BERRY ")
        onAllNodesWithTag("search-result").assertCountEquals(3)
        onNodeWithTag("search-count").assertTextEquals("3 results")
        onNodeWithTag("search-input").performTextClearance()
        onNodeWithTag("search-input").performTextInput("mango")
        onNodeWithTag("search-count").assertTextEquals("1 result")
        onNodeWithTag("search-input").performTextClearance()
        onNodeWithTag("search-input").performTextInput("kiwi")
        onAllNodesWithTag("search-result").assertCountEquals(0)
        onNodeWithTag("search-empty").assertTextEquals("No results for “kiwi”")
    }

    @Test fun filterLogic() {
        assertEquals(FRUITS, filterItems(FRUITS, "  "))
        assertEquals(listOf("Apple", "Pineapple"), filterItems(FRUITS, "APPLE"))
    }

    @Test fun tabs() = runComposeUiTest {
        setContent { Tabs() }
        onNodeWithTag("tab-0").assertIsSelected()
        onNodeWithTag("tab-content").assertTextEquals("A quick summary of the product.")
        onNodeWithTag("tab-2").performClick()
        onNodeWithTag("tab-2").assertIsSelected()
        onNodeWithTag("tab-0").assertIsNotSelected()
        onNodeWithTag("tab-content").assertTextEquals("4.6 average from 312 reviews.")
    }

    @Test fun tagSelector() = runComposeUiTest {
        setContent { TagSelector() }
        onNodeWithTag("tag-count").assertTextEquals("0/3 selected")
        onNodeWithTag("tag-clear").assertIsNotEnabled()
        listOf("Kotlin", "Dart", "Swift").forEach { onNodeWithTag("tag-$it").performClick() }
        onNodeWithTag("tag-count").assertTextEquals("3/3 selected")
        onNodeWithTag("tag-Rust").assertIsNotEnabled()
        onNodeWithTag("tag-Kotlin").assertIsEnabled().assertIsSelected().performClick()
        onNodeWithTag("tag-count").assertTextEquals("2/3 selected")
        onNodeWithTag("tag-Rust").assertIsEnabled()
        onNodeWithTag("tag-clear").performClick()
        onNodeWithTag("tag-count").assertTextEquals("0/3 selected")
        onNodeWithTag("tag-Dart").assertIsNotSelected()
    }

    @Test fun shoppingCart() = runComposeUiTest {
        setContent { ShoppingCart() }
        onNodeWithTag("cart-total").assertTextEquals("$0.00")
        onNodeWithTag("checkout").assertIsNotEnabled()
        onNodeWithTag("dec-pen").assertIsNotEnabled()
        repeat(2) { onNodeWithTag("inc-pen").performClick() }
        onNodeWithTag("inc-notebook").performClick()
        onNodeWithTag("qty-pen").assertTextEquals("2")
        onNodeWithTag("cart-total").assertTextEquals("$7.00")
        onNodeWithTag("shipping-note").assertTextEquals("Add $43.00 for free shipping")
        onNodeWithTag("checkout").assertIsEnabled()
        repeat(2) { onNodeWithTag("inc-backpack").performClick() }
        onNodeWithTag("cart-total").assertTextEquals("$66.98")
        onNodeWithTag("shipping-note").assertTextEquals("Free shipping")
        onNodeWithTag("dec-backpack").performClick()
        onNodeWithTag("cart-total").assertTextEquals("$36.99")
    }

    @Test fun signupForm() = runComposeUiTest {
        setContent { SignupForm() }
        onNodeWithTag("submit").assertIsNotEnabled()
        onNodeWithTag("email-error").assertDoesNotExist()
        onNodeWithTag("email-input").performTextInput("ryo@")
        onNodeWithTag("email-error").assertTextEquals("Enter a valid email")
        onNodeWithTag("email-input").performTextInput("mail.dev")
        onNodeWithTag("email-error").assertDoesNotExist()
        onNodeWithTag("password-input").performTextInput("short")
        onNodeWithTag("password-error").assertExists()
        onNodeWithTag("password-input").performTextInput("enough")
        onNodeWithTag("password-error").assertDoesNotExist()
        onNodeWithTag("confirm-input").performTextInput("shortenoug")
        onNodeWithTag("confirm-error").assertTextEquals("Passwords don't match")
        onNodeWithTag("submit").assertIsNotEnabled()
        onNodeWithTag("confirm-input").performTextInput("h")
        onNodeWithTag("confirm-error").assertDoesNotExist()
        onNodeWithTag("submit").assertIsEnabled().performClick()
        onNodeWithTag("signup-success").assertTextEquals("Welcome, ryo@mail.dev")
    }

    @Test fun helpers() {
        assertEquals("$0.05", formatCents(5))
        assertEquals("$29.99", formatCents(2999))
        kotlin.test.assertTrue(isValidEmail(" a@b.co "))
        kotlin.test.assertFalse(isValidEmail("a@b"))
        kotlin.test.assertFalse(isValidEmail("a b@c.d"))
    }

    @Test fun everyComponentHasSpecAndSource() {
        assertEquals(COMPONENTS.size, COMPONENTS.map { it.id }.toSet().size)
        COMPONENTS.forEach {
            kotlin.test.assertTrue(it.requirements.isNotEmpty() && it.testTags.isNotEmpty(), it.id)
            kotlin.test.assertTrue(it.source.contains("@Composable"), it.id)
        }
    }
}
