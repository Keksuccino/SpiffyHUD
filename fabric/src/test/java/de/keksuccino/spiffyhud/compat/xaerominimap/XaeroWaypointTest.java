package de.keksuccino.spiffyhud.compat.xaerominimap;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XaeroWaypointTest {

    @ParameterizedTest
    @ValueSource(ints = {0xFFFFFFFF, 0xFFFFFF55, 0xFF55FF55, 0xFF55FFFF, 0xFFFFAA00, 0xFFFF55FF})
    void brightWaypointColorsGetADarkSymbol(int waypointColor) {
        assertEquals(XaeroWaypoint.DARK_SYMBOL_COLOR, XaeroWaypoint.getSymbolColor(waypointColor));
    }

    @ParameterizedTest
    @ValueSource(ints = {0xFF000000, 0xFFAA0000, 0xFF0000AA, 0xFF5555FF, 0xFFFF5555, 0xFF555555, 0xFFAA00AA})
    void darkWaypointColorsGetALightSymbol(int waypointColor) {
        assertEquals(XaeroWaypoint.LIGHT_SYMBOL_COLOR, XaeroWaypoint.getSymbolColor(waypointColor));
    }

    @ParameterizedTest
    @ValueSource(ints = {0xFFFFFF55, 0x80FFFF55, 0x00FFFF55, 0xFFAA0000, 0x40AA0000})
    void alphaOfTheWaypointColorDoesNotMatter(int waypointColor) {
        assertEquals(XaeroWaypoint.getSymbolColor(waypointColor | 0xFF000000), XaeroWaypoint.getSymbolColor(waypointColor));
    }

}
