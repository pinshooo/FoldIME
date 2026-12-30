package dev.foldime

import org.junit.Assert.*
import org.junit.Test

class SetupTest {
    @Test fun supportedBrands() {
        assertTrue(isVivoFamily("vivo","other"))
        assertTrue(isVivoFamily("other","iQOO"))
        assertTrue(isVivoFamily("VIVO","vivo"))
    }
    @Test fun genericDevices() {
        assertFalse(isVivoFamily("samsung","samsung"))
        assertFalse(isVivoFamily("Google","google"))
        assertFalse(isVivoFamily("",""))
        assertFalse(isVivoFamily("vivo-like","other"))
    }
    @Test fun notificationStates() {
        assertEquals(Access.ALLOWED, notificationAccess(true,true))
        assertEquals(Access.DENIED, notificationAccess(true,false))
        assertEquals(Access.DENIED, notificationAccess(false,true))
        assertEquals(Access.DENIED, notificationAccess(false,null))
        assertEquals(Access.CHECK, notificationAccess(true,null))
    }
    @Test fun layoutUsesAvailableWidth() {
        assertFalse(useTwoColumns(320))
        assertFalse(useTwoColumns(635))
        assertTrue(useTwoColumns(636))
        assertTrue(useTwoColumns(900))
    }
}
