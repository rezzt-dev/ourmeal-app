package ourmeal.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import com.google.android.material.checkbox.MaterialCheckBox
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.clickEntry
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.waitFor
import ourmeal.app.controller.DataManager
import ourmeal.app.controller.PurchaseHistoryManager
import ourmeal.app.controller.ShoppingRouteManager
import ourmeal.app.model.ListItem
import ourmeal.app.model.RouteChange
import ourmeal.app.model.UserList

/** Marked products stay in their row for a moment and then move together. */
@RunWith(AndroidJUnit4::class)
class MarkedOrderTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val instrumentation = InstrumentationRegistry.getInstrumentation()
  private val context = instrumentation.targetContext
  private val lists = DataManager(context)
  private val routes = ShoppingRouteManager(context)
  private val listId = 7L

  @After
  fun closeOpenedScreens() = Ui.finishResumedActivities()

  @Test
  fun quickMarksKeepTheRowsStillAndThenMoveThemTogether() {
    launchDetail("Pan", "Leche", "Huevos", "Arroz", "Fruta") { scenario ->
      scenario.onActivity { screen ->
        repeat(3) { screen.mark(it) }
        assertEquals(listOf("Pan", "Leche", "Huevos", "Arroz", "Fruta"), screen.names())
        assertTrue((0..2).all { screen.box(it).isChecked })
      }
      SystemClock.sleep(300)
      scenario.onActivity { assertEquals(listOf("Pan", "Leche", "Huevos", "Arroz", "Fruta"), it.names()) }
      eventually(scenario) { it.names() == listOf("Arroz", "Fruta", "Pan", "Leche", "Huevos") }
      waitFor { stored().getCompletedCount() == 3 }
    }
  }

  @Test
  fun eachMarkStartsTheWaitAgain() {
    launchDetail("Pan", "Leche", "Huevos") { scenario ->
      scenario.onActivity { it.mark(0) }
      SystemClock.sleep(500)
      scenario.onActivity { it.mark(1) }
      SystemClock.sleep(500)
      // One second after the first mark, only half after the last one.
      scenario.onActivity { assertEquals(listOf("Pan", "Leche", "Huevos"), it.names()) }
      eventually(scenario) { it.names() == listOf("Huevos", "Pan", "Leche") }
    }
  }

  @Test
  fun aProductPutBackAlsoWaits() {
    launchDetail("Pan", "Leche") { scenario ->
      scenario.onActivity { it.mark(0) }
      eventually(scenario) { it.names() == listOf("Leche", "Pan") }
      scenario.onActivity {
        it.mark(1)
        assertEquals(listOf("Leche", "Pan"), it.names())
      }
      eventually(scenario) { it.names() == listOf("Pan", "Leche") }
    }
  }

  @Test
  fun deletingAnotherProductSettlesTheOrderAtOnce() {
    launchDetail("Pan", "Leche", "Huevos") { scenario ->
      scenario.onActivity {
        it.mark(0)
        it.row(1).findViewById<View>(R.id.btnItemActions).performClick()
      }
      clickEntry(context.getString(R.string.delete))
      eventually(scenario) { it.names() == listOf("Huevos", "Pan") }
      waitFor { stored().items.map { it.name to it.isCompleted } == listOf("Pan" to true, "Huevos" to false) }
    }
  }

  @Test
  fun closingBeforeTheMoveKeepsTheMarkTheRouteAndTheTrip() {
    launchDetail("Pan", "Leche") { scenario ->
      scenario.onActivity {
        it.mark(0)
        it.finish()
      }
      waitFor { stored().items.first().isCompleted }
      waitFor { routes.load().trip.map { it.key } == listOf("pan") }
      waitFor { PurchaseHistoryManager(context).load().open.singleOrNull()?.items?.map { it.name } == listOf("Pan") }
    }
  }

  @Test
  fun nothingMovesWithoutTheRoute() {
    routes.update { RouteChange(it.copy(keepListOrder = true)) }
    launchDetail("Pan", "Leche") { scenario ->
      scenario.onActivity { it.mark(0) }
      SystemClock.sleep(1300)
      scenario.onActivity { assertEquals(listOf("Pan", "Leche"), it.names()) }
    }
  }

  @Test
  fun keyboardFocusStaysInTheRowOfTheProductThatMoves() {
    instrumentation.setInTouchMode(false)
    launchDetail("Pan", "Leche", "Huevos") { scenario ->
      scenario.onActivity {
        assertTrue(it.box(0).requestFocus())
        it.mark(0)
      }
      eventually(scenario) { it.names() == listOf("Leche", "Huevos", "Pan") && it.box(0).isFocused }
    }
  }

  /** As a screen reader does it: the focus must not travel to the end of the list. */
  @Test
  fun screenReaderFocusStaysInTheRowOfTheProductThatMoves() {
    val automation = instrumentation.uiAutomation
    val flags = automation.serviceInfo.flags
    automation.serviceInfo = automation.serviceInfo.apply {
      this.flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE
    }
    try {
      launchDetail("Pan", "Leche", "Huevos") { scenario ->
        eventually(scenario) {
          it.box(0).performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
          it.box(0).isAccessibilityFocused
        }
        scenario.onActivity { it.mark(0) }
        eventually(scenario) { it.names() == listOf("Leche", "Huevos", "Pan") && it.box(0).isAccessibilityFocused }
      }
    } finally {
      automation.serviceInfo = automation.serviceInfo.apply { this.flags = flags }
    }
  }

  private fun stored(): UserList = lists.getListById(listId)!!

  private fun ListDetailActivity.recycler(): RecyclerView = findViewById(R.id.recyclerViewItems)

  private fun ListDetailActivity.row(position: Int): View =
    recycler().findViewHolderForAdapterPosition(position)!!.itemView

  private fun ListDetailActivity.box(position: Int): MaterialCheckBox = row(position).findViewById(R.id.cbItemCompleted)

  private fun ListDetailActivity.mark(position: Int) {
    box(position).performClick()
  }

  /** Names in adapter order; empty until every row has been laid out. */
  private fun ListDetailActivity.names(): List<String> = (0 until recycler().adapter!!.itemCount).map {
    val holder = recycler().findViewHolderForAdapterPosition(it) ?: return emptyList()
    holder.itemView.findViewById<TextView>(R.id.tvItemName).text.toString()
  }

  private fun launchDetail(vararg names: String, block: (ActivityScenario<ListDetailActivity>) -> Unit) {
    val items = names.mapIndexed { index, name -> ListItem(index + 1L, name, createdAt = index + 1L) }
    lists.saveLists(listOf(UserList(listId, "Compra", items.toMutableList(), createdAt = 0L)))
    val intent = Intent(context, ListDetailActivity::class.java).putExtra(ListDetailActivity.EXTRA_LIST_ID, listId)
    ActivityScenario.launch<ListDetailActivity>(intent).use { scenario ->
      eventually(scenario) { it.names().size == names.size }
      block(scenario)
    }
  }
}
