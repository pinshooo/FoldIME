package dev.foldime
import org.junit.Assert.*
import org.junit.Test
class CoreTest {
    @Test fun rotation() = assertEquals(key(100,200),key(200,100))
    @Test fun states(){
        assertEquals(OPEN,detect("a","a","b"))
        assertEquals(CLOSED,detect("b","a","b"))
    }
    @Test fun unknown(){
        assertNull(detect("a","a","a"))
        assertNull(detect("","a","b"))
        assertNull(detect("x","a","b"))
        assertNull(detect("a","a",null))
    }
    @Test fun safety(){
        val ids=listOf("a","b")
        assertTrue(shouldWrite("a","b",ids,true))
        assertFalse(shouldWrite("a","a",ids,true))
        assertFalse(shouldWrite("a","b",ids,false))
        assertFalse(shouldWrite("c","b",ids,true))
        assertFalse(shouldWrite("a",null,ids,true))
    }
}
