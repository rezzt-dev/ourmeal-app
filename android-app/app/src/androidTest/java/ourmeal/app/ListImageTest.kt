package ourmeal.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.click
import ourmeal.app.Ui.entryEnabled
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.waitFor
import ourmeal.app.controller.DataManager
import ourmeal.app.model.ListItem
import ourmeal.app.model.SharedListRow
import ourmeal.app.model.UserList
import java.io.File
import kotlin.random.Random

@RunWith(AndroidJUnit4::class)
class ListImageTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val context = InstrumentationRegistry.getInstrumentation().targetContext
  private val rows = listOf(
    SharedListRow("Tomates", "2,40\u00A0€", isBought = false),
    SharedListRow("Leche entera × 6", "5,70\u00A0€", isBought = false),
    SharedListRow("Pan", null, isBought = false),
    SharedListRow("Aceite de oliva virgen extra de cosecha temprana, botella de un litro", "9,95\u00A0€", isBought = false),
    SharedListRow("Huevos camperos", "2,85\u00A0€", isBought = false),
    SharedListRow("Piña", "1,99\u00A0€", isBought = false),
    SharedListRow("Queso fresco", null, isBought = false),
    SharedListRow("Arroz bomba", "3,10\u00A0€", isBought = true),
    SharedListRow("Café molido", "4,25\u00A0€", isBought = true)
  )

  private fun render(rows: List<SharedListRow>, total: String?, seed: Int): Bitmap = onMain {
    context.renderListCard("Compra de la semana", "2 de 9 productos comprados", rows, total, Random(seed))
  }

  @Test
  fun theImageIsWrittenAndItsCrookedProductsChange() {
    val first = render(rows, "Total estimado: 30,24\u00A0€ · 2 sin precio", seed = 1)
    val second = render(rows, "Total estimado: 30,24\u00A0€ · 2 sin precio", seed = 2)
    assertEquals(1200, first.width)
    assertEquals(first.height, second.height)
    assertFalse(first.sameAs(second))

    val uri = context.cacheSharedImage(first, "list-test.png")
    val decoded = context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) }
    assertNotNull(decoded)
    assertTrue(first.sameAs(decoded))
    context.cacheSharedImage(second, "list-test-2.png")
  }

  @Test
  fun aVeryLongListStaysWithinTheMemoryLimit() {
    val long = List(500) { SharedListRow("Producto $it", null, isBought = false) }
    val bitmap = render(long, total = null, seed = 3)
    assertTrue(bitmap.width.toLong() * bitmap.height <= 24_000_000L)
    assertTrue(bitmap.width < 1200)
  }

  @Test
  fun pricesAreOnlyOfferedWhenTheListHasThem() {
    launchDetail(priceCents = null) {
      click(R.id.btnShare)
      waitFor { entryEnabled(context.getString(R.string.share_list_as_image)) == true }
      assertNull(entryEnabled(context.getString(R.string.share_list_image_with_prices)))
    }
    launchDetail(priceCents = 120L) {
      click(R.id.btnShare)
      waitFor { entryEnabled(context.getString(R.string.share_list_image_with_prices)) == true }
      assertEquals(true, entryEnabled(context.getString(R.string.share_list_image_plain)))
    }
  }

  @Test
  fun choosingTheImageWritesItAndEnablesSharingAgain() {
    val file = File(context.cacheDir, "shared/lista-de-la-compra.png")
    file.delete()
    try {
      launchDetail(priceCents = null) { scenario ->
        click(R.id.btnShare)
        Ui.clickEntry(context.getString(R.string.share_list_as_image))
        waitFor { file.length() > 0 }
        var button: View? = null
        // The share sheet covers the screen, so the view is read without needing it resumed.
        scenario.onActivity { button = it.findViewById(R.id.btnShare) }
        waitFor { onMain { button!!.isEnabled } }
        assertNotNull(BitmapFactory.decodeFile(file.path))
      }
    } finally {
      InstrumentationRegistry.getInstrumentation().uiAutomation
        .performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
    }
  }

  private fun launchDetail(priceCents: Long?, block: (ActivityScenario<ListDetailActivity>) -> Unit) {
    val item = ListItem(1, "Pan", createdAt = 1, priceCents = priceCents)
    DataManager(context).saveLists(listOf(UserList(7, "Compra", mutableListOf(item), createdAt = 0L)))
    val intent = Intent(context, ListDetailActivity::class.java).putExtra(ListDetailActivity.EXTRA_LIST_ID, 7L)
    ActivityScenario.launch<ListDetailActivity>(intent).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.btnShare).isEnabled }
      block(scenario)
    }
  }
}
