package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PositionTest {

    @Test
    public void ensurePositionCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> new Position(null));
    }

    @Test
    public void ensurePositionCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new Position("   "));
    }

    @Test
    public void ensurePositionIsCreatedSuccessfully() {
        Position position = new Position("Gestor de Frota");
        assertNotNull(position);
    }
}