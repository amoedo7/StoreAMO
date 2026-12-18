package com.desarrollamo.storeamo

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.desarrollamo.storeamo.data.CatalogRepository
import com.desarrollamo.storeamo.model.StoreApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal const val NEWS_APP_ID_EXTRA = "com.desarrollamo.storeamo.extra.NEWS_APP_ID"

internal fun newsCatalogApp(apps: List<StoreApp>, id: String): StoreApp? =
    if (id.isBlank() || id == "storeamo") null else apps.firstOrNull { it.id == id }

@Composable
internal fun rememberGoodNewsNavigation(
    apps: List<StoreApp>,
    catalogLoading: Boolean,
    onOpenApp: (StoreApp) -> Unit,
    onUnavailable: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    var pendingAppId by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            pendingAppId = result.data?.getStringExtra(NEWS_APP_ID_EXTRA)?.takeIf { it.isNotBlank() }
        }
    }

    LaunchedEffect(pendingAppId, catalogLoading) {
        val id = pendingAppId ?: return@LaunchedEffect
        if (catalogLoading) return@LaunchedEffect
        if (id == "storeamo") {
            pendingAppId = null
            onUnavailable("Las actualizaciones de StoreAMO están en Ajustes.")
            return@LaunchedEffect
        }
        val cached = newsCatalogApp(apps, id)
        val destination = cached ?: try {
            withContext(Dispatchers.IO) { newsCatalogApp(CatalogRepository.fetch(context).apps, id) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        pendingAppId = null
        if (destination != null) onOpenApp(destination)
        else onUnavailable("No encontré esa app en el catálogo. Actualizá y volvé a intentarlo.")
    }
    return { launcher.launch(Intent(context, GoodNewsActivity::class.java)) }
}
