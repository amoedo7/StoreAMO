package com.desarrollamo.storeamo

import com.desarrollamo.storeamo.model.StoreApp
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class GoodNewsNavigationTest {
    private fun app(id: String, name: String) = StoreApp(
        id = id, name = name, tagline = "", description = "", category = "Herramientas",
        featured = false, audience = "team", status = "candidate", supportedPlatforms = listOf("android"),
        repository = null, artifacts = emptyList(),
    )

    @Test fun selectsArchivAmoByIdNotByDisplayName() {
        val expected = app("archivamo", "ArchivAMO")
        val different = app("some-other-app", "ArchivAMO")
        assertSame(expected, newsCatalogApp(listOf(different, expected), "archivamo"))
    }

    @Test fun missingAppDoesNotOpenUnrelatedCard() {
        assertNull(newsCatalogApp(listOf(app("musicamo", "MusicAMO")), "archivamo"))
    }

    @Test fun blankIdAndSelfUpdateDoNotOpenAnAppCard() {
        assertNull(newsCatalogApp(emptyList(), ""))
        assertNull(newsCatalogApp(listOf(app("storeamo", "StoreAMO")), "storeamo"))
    }
}
