package ourmeal.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import com.google.android.material.checkbox.MaterialCheckBox
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.click
import ourmeal.app.Ui.clickEntry
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.snackbarText
import ourmeal.app.Ui.waitFor
import ourmeal.app.Ui.windowView
import ourmeal.app.controller.DataManager
import ourmeal.app.model.ListItem
import ourmeal.app.model.UserList

/** Quick, repeated changes to a list: several products added, marked or deleted in a row. */
@RunWith(AndroidJUnit4::class)
class QuickListEditingTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val context = InstrumentationRegistry.getInstrumentation().targetContext
  private val lists = DataManager(context)
  private val listId = 7L

  @After
  fun closeOpenedScreens() = Ui.finishResumedActivities()

  private fun seed(vararg names: String) {
    val items = names.mapIndexed { index, name -> ListItem(index + 1L, name, createdAt = index + 1L) }
    lists.saveLists(listOf(UserList(listId, "Compra", items.toMutableList(), createdAt = 0L)))
  }

  private fun stored(): UserList = lists.getListById(listId)!!

  @Test
  fun severalProductsMarkedWithoutWaitingAreAllSaved() {
    seed("Pan", "Leche", "Huevos", "Arroz")
    launchDetail { scenario ->
      scenario.onActivity { screen ->
        val boxes = screen.rows().map { it.findViewById<MaterialCheckBox>(R.id.cbItemCompleted) }
        boxes.take(3).forEach { it.performClick() }
      }
      waitFor { stored().getCompletedCount() == 3 }
    }
  }

  @Test
  fun marksAreWrittenEvenIfTheScreenClosesAtOnce() {
    seed("Pan", "Leche")
    launchDetail { scenario ->
      scenario.onActivity { screen ->
        screen.rows().forEach { it.findViewById<MaterialCheckBox>(R.id.cbItemCompleted).performClick() }
        screen.finish()
      }
      waitFor { stored().getCompletedCount() == 2 }
    }
  }

  @Test
  fun theFormStaysOpenToAddSeveralProducts() {
    seed("Pan")
    launchDetail { _ ->
      click(R.id.btnAddItem)
      submitWithKeyboard("Leche")
      submitWithKeyboard("Huevos")
      waitFor { stored().items.map { it.name } == listOf("Huevos", "Leche", "Pan") }
      assertNotNull(onMain { windowView<EditText>(R.id.etItemName) })
      // What is still written when closing is added too, not lost.
      onMain { windowView<EditText>(R.id.etItemName)!!.setText("Arroz") }
      click(android.R.id.button2)
      waitFor { stored().items.first().name == "Arroz" }
      waitFor { onMain { windowView<EditText>(R.id.etItemName) == null } }
    }
  }

  /** In landscape the keyboard leaves room for one row: the field and its buttons share it. */
  @Test
  fun theButtonsStayNextToTheFieldInAShortWindow() {
    seed("Pan")
    launchDetail { scenario ->
      scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
      eventually(scenario) {
        it.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE && it.rows().isNotEmpty()
      }
      click(R.id.btnAddItem)
      waitFor {
        onMain {
          val row = windowView<View>(R.id.itemNameField)?.parent
          row != null && row === windowView<View>(android.R.id.button1)?.parent
        }
      }
      submitWithKeyboard("Leche")
      waitFor { stored().items.map { it.name } == listOf("Leche", "Pan") }
      click(android.R.id.button2)
      waitFor { onMain { windowView<EditText>(R.id.etItemName) == null } }
    }
  }

  @Test
  fun aProductIsDeletedAtOnceAndComesBackWithUndo() {
    seed("Pan", "Leche")
    launchDetail { scenario ->
      scenario.onActivity { it.rows().first().findViewById<View>(R.id.btnItemActions).performClick() }
      clickEntry(context.getString(R.string.delete))
      waitFor { stored().items.map { it.name } == listOf("Leche") }
      waitFor { snackbarText() == context.getString(R.string.item_deleted, "Pan") }
      click(com.google.android.material.R.id.snackbar_action)
      waitFor { stored().items.map { it.name } == listOf("Pan", "Leche") }
    }
  }

  @Test
  fun theMenuKeyboardOffersNextAndDone() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity {
        assertEquals(EditorInfo.IME_ACTION_NEXT, it.imeAction(R.id.etComida))
        assertEquals(EditorInfo.IME_ACTION_DONE, it.imeAction(R.id.etCena))
      }
    }
  }

  /** The action the keyboard is told to show; a line break key would replace it. */
  private fun MainActivity.imeAction(id: Int): Int {
    val info = EditorInfo()
    findViewById<EditText>(id).onCreateInputConnection(info)
    assertEquals("Enter must run the action", 0, info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION)
    return info.imeOptions and EditorInfo.IME_MASK_ACTION
  }

  private fun submitWithKeyboard(name: String) {
    waitFor { onMain { windowView<EditText>(R.id.etItemName) != null } }
    onMain {
      windowView<EditText>(R.id.etItemName)!!.run {
        setText(name)
        onEditorAction(EditorInfo.IME_ACTION_NEXT)
      }
    }
    waitFor { onMain { windowView<EditText>(R.id.etItemName)!!.text.isEmpty() } }
  }

  private fun ListDetailActivity.rows(): List<View> {
    val recycler = findViewById<RecyclerView>(R.id.recyclerViewItems)
    return (0 until recycler.childCount).map(recycler::getChildAt)
      .sortedBy { recycler.getChildAdapterPosition(it) }
      .onEach { checkNotNull(it.findViewById<TextView>(R.id.tvItemName)) }
  }

  private fun launchDetail(block: (ActivityScenario<ListDetailActivity>) -> Unit) {
    val intent = Intent(context, ListDetailActivity::class.java).putExtra(ListDetailActivity.EXTRA_LIST_ID, listId)
    ActivityScenario.launch<ListDetailActivity>(intent).use { scenario ->
      eventually(scenario) { it.rows().isNotEmpty() }
      block(scenario)
    }
  }
}
