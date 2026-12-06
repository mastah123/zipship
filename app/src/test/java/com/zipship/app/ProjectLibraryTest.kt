package com.zipship.app

import com.zipship.app.data.LibraryCodec
import com.zipship.app.data.ProjectLibrary
import com.zipship.app.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectLibraryTest {
    private fun project(id: String) = Project(id, "P$id", "https://github.com/me/$id.git", "master", "/s/$id")
    private val three = ProjectLibrary().save(project("a")).save(project("b")).save(project("c"))

    @Test fun savingOpensAndSelects() {
        assertEquals(listOf("a", "b", "c"), three.openIds)
        assertEquals("c", three.activeId)
    }

    @Test fun closingActiveSelectsNeighbour() {
        assertEquals("c", three.open("b").close("b").activeId)
        assertEquals("b", three.close("c").activeId)
        assertNull(three.close("a").close("b").close("c").activeId)
    }

    @Test fun editingKeepsOneCopy() {
        val edited = three.save(project("a").copy(name = "New"))
        assertEquals(3, edited.projects.size)
        assertEquals("New", edited.active?.name)
    }

    @Test fun removingClosesTab() {
        val left = three.remove("c")
        assertEquals(2, left.projects.size)
        assertEquals(listOf("a", "b"), left.openIds)
    }

    @Test fun survivesRoundTrip() {
        val library = three.close("a")
        assertEquals(library, LibraryCodec.decode(LibraryCodec.encode(library)))
    }
}
