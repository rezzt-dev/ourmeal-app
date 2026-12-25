package ourmeal.app

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import app.ourmeat.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.click
import ourmeal.app.Ui.clickEntry
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.waitFor
import ourmeal.app.Ui.windowView
import ourmeal.app.controller.DataManager
import ourmeal.app.controller.MealDataManager
import ourmeal.app.controller.PurchaseHistoryManager
import ourmeal.app.model.ListItem
import ourmeal.app.model.PurchaseHistory
import ourmeal.app.model.PurchaseTrip
import ourmeal.app.model.PurchasedItem
import ourmeal.app.model.UserList

/** The three sections of the app: moving between them, going back and what is saved on the way. */
@RunWith(AndroidJUnit4::class)
class MainNavigationTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val context = InstrumentationRegistry.getInstrumentation().targetContext
  private val lists = DataManager(context)
  private val history = PurchaseHistoryManager(context)
  private val dayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L

  /** Closing a section uncovers the menu below it, so it takes more than one round. */
  @After
  fun closeOpenedScreens() = repeat(3) {
    Ui.finishResumedActivities()
    InstrumentationRegistry.getInstrumentation().waitForIdleSync()
  }

  @Test
  fun everySectionIsOneTapAwayFromTheOthers() = inTheMenu {
    val order = listOf(
      R.id.sectionLists to ListActivity::class.java,
      R.id.sectionPurchases to PurchaseHistoryActivity::class.java,
      R.id.sectionLists to ListActivity::class.java,
      R.id.sectionMenu to MainActivity::class.java,
      R.id.sectionPurchases to PurchaseHistoryActivity::class.java,
      R.id.sectionMenu to MainActivity::class.java
    )
    order.forEach { (section, screen) ->
      tap(section)
      awaitScreen(screen)
      onMain { assertTrue(resumed()!!.findViewById<View>(section).isSelected) }
    }
    waitFor { alive() == listOf<Class<*>>(MainActivity::class.java) }
  }

  @Test
  fun quickChangesDoNotPileUpScreens() = inTheMenu {
    val order = listOf(
      R.id.sectionLists to ListActivity::class.java,
      R.id.sectionPurchases to PurchaseHistoryActivity::class.java,
      R.id.sectionMenu to MainActivity::class.java
    )
    repeat(10) { turn ->
      val (section, screen) = order[turn % order.size]
      // The second tap of a double tap must not open the section twice.
      onMain { repeat(2) { resumed()!!.findViewById<View>(section).performClick() } }
      awaitScreen(screen)
    }
    waitFor { alive().sortedBy { it.simpleName } == listOf<Class<*>>(ListActivity::class.java, MainActivity::class.java) }
  }

  @Test
  fun backReturnsToTheMenuAsItWasLeft() = inTheMenu {
    click(R.id.btnNextWeek)
    waitFor {
      onMain {
        val menu = resumed()!!
        menu.findViewById<View>(R.id.btnToday).isVisible && menu.findViewById<View>(R.id.btnMenuTools).isEnabled
      }
    }
    onMain {
      resumed()!!.dayChip(2).performClick()
      resumed()!!.findViewById<EditText>(R.id.etComida).setText("Arroz con verduras")
    }
    tap(R.id.sectionLists)
    awaitScreen(ListActivity::class.java)
    // What was being written is saved on the way out.
    waitFor {
      MealDataManager(context).loadWeeklyMeals().any { week -> week.meals.values.any { it.comida == "Arroz con verduras" } }
    }
    tap(R.id.sectionPurchases)
    awaitScreen(PurchaseHistoryActivity::class.java)
    back()
    awaitScreen(MainActivity::class.java)
    onMain {
      val menu = resumed()!!
      assertTrue(menu.findViewById<View>(R.id.btnToday).isVisible)
      assertTrue(menu.dayChip(2).isSelected)
      assertEquals("Arroz con verduras", menu.findViewById<EditText>(R.id.etComida).text.toString())
      assertTrue(menu.findViewById<View>(R.id.sectionMenu).isSelected)
    }
  }

  @Test
  fun aNewListIsKeptWhenLeavingAtOnce() = inTheMenu {
    openLists()
    click(R.id.btnAddList)
    writeName("Compra del domingo")
    confirmAndLeave(R.id.sectionPurchases)
    waitFor { lists.loadLists().map { it.name } == listOf("Compra del domingo") }
  }

  @Test
  fun aRenamedListIsKeptWhenLeavingAtOnce() {
    seedList()
    inTheMenu {
      openLists()
      openRowActions()
      clickEntry(context.getString(R.string.rename_action))
      writeName("Mercado")
      confirmAndLeave(R.id.sectionMenu)
      waitFor { lists.loadLists().map { it.name } == listOf("Mercado") }
    }
  }

  @Test
  fun aDeletedListStaysDeletedWhenLeavingAtOnce() {
    seedList()
    inTheMenu {
      openLists()
      openRowActions()
      clickEntry(context.getString(R.string.delete))
      confirmAndLeave(R.id.sectionPurchases)
      waitFor { lists.loadLists().isEmpty() }
    }
  }

  @Test
  fun aDeletedTripStaysDeletedWhenLeavingAtOnce() {
    seedTrip()
    inTheMenu {
      tap(R.id.sectionPurchases)
      awaitScreen(PurchaseHistoryActivity::class.java)
      click(R.id.btnDeleteTrip)
      confirmAndLeave(R.id.sectionMenu)
      waitFor { history.load().isEmpty }
    }
  }

  @Test
  fun aRepeatedTripOpensItsListWithoutBarAndGoesBackToTheTrips() {
    seedTrip()
    inTheMenu {
      tap(R.id.sectionPurchases)
      awaitScreen(PurchaseHistoryActivity::class.java)
      click(R.id.btnRepeatTrip)
      awaitScreen(ListDetailActivity::class.java)
      onMain { assertNull(resumed()!!.findViewById<View>(R.id.mainNavigation)) }
      back()
      awaitScreen(PurchaseHistoryActivity::class.java)
    }
  }

  @Test
  fun theEmptyHistoryLeadsToTheLists() = inTheMenu {
    tap(R.id.sectionPurchases)
    awaitScreen(PurchaseHistoryActivity::class.java)
    waitFor { onMain { resumed()!!.findViewById<View>(R.id.btnStateAction).isShown } }
    click(R.id.btnStateAction)
    awaitScreen(ListActivity::class.java)
  }

  @Test
  fun screenReadersGetTheNameThePlaceAndTheStateOfEachSection() = inTheMenu {
    onMain {
      val names = listOf(R.string.section_menu, R.string.section_lists, R.string.section_purchases)
      val target = 48 * context.resources.displayMetrics.density
      listOf(R.id.sectionMenu, R.id.sectionLists, R.id.sectionPurchases).forEachIndexed { index, id ->
        val item = resumed()!!.findViewById<View>(id)
        val node: AccessibilityNodeInfo = item.createAccessibilityNodeInfo()
        assertTrue(node.contentDescription.toString().contains(context.getString(names[index])))
        assertEquals(index, maxOf(node.collectionItemInfo.columnIndex, node.collectionItemInfo.rowIndex))
        assertEquals(index == 0, node.isSelected)
        assertTrue(item.width >= target && item.height >= target)
      }
    }
  }

  private fun seedList() {
    lists.saveLists(listOf(UserList(7L, "Compra", mutableListOf(ListItem(1, "Pan", createdAt = 1)), createdAt = 0L)))
  }

  private fun seedTrip() {
    history.update {
      PurchaseHistory(trips = listOf(PurchaseTrip(dayAgo, 99L, "Semana", listOf(PurchasedItem(1, "Leche", 110, dayAgo)))))
    }
  }

  private fun inTheMenu(block: () -> Unit) {
    ActivityScenario.launch(MainActivity::class.java).use {
      waitFor { onMain { resumed()?.findViewById<View>(R.id.btnMenuTools)?.isEnabled == true } }
      block()
    }
  }

  private fun openLists() {
    tap(R.id.sectionLists)
    awaitScreen(ListActivity::class.java)
    waitFor { onMain { resumed()!!.findViewById<View>(R.id.btnAddList).isEnabled } }
  }

  private fun openRowActions() {
    waitFor { onMain { resumed()!!.findViewById<RecyclerView>(R.id.recyclerViewLists).childCount == 1 } }
    click(R.id.btnListRowActions)
  }

  private fun writeName(name: String) {
    waitFor { onMain { windowView<EditText>(R.id.etListName) != null } }
    onMain { windowView<EditText>(R.id.etListName)!!.setText(name) }
  }

  /** Changes section right after the tap that starts the write, before the screen hears its result. */
  private fun confirmAndLeave(section: Int) {
    waitFor { onMain { windowView<View>(android.R.id.button1)?.isEnabled == true } }
    onMain {
      val screen = resumed()!!
      windowView<View>(android.R.id.button1)!!.performClick()
      context.mainExecutor.execute { screen.findViewById<View>(section).performClick() }
    }
  }

  private fun back() = onMain { (resumed() as ComponentActivity).onBackPressedDispatcher.onBackPressed() }

  private fun tap(section: Int) = onMain { resumed()!!.findViewById<View>(section).performClick() }

  private fun awaitScreen(screen: Class<out Activity>) = waitFor { onMain { resumed()?.javaClass == screen } }

  private fun Activity.dayChip(index: Int): View = findViewById<ViewGroup>(R.id.layoutDaySelector).getChildAt(index)

  private fun resumed(): Activity? =
    ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).firstOrNull()

  private fun alive(): List<Class<*>> = onMain {
    Stage.values().filter { it != Stage.DESTROYED && it != Stage.PRE_ON_CREATE }
      .flatMap { ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(it) }
      .filterNot { it.isFinishing }
      .map { it.javaClass }
  }
}
