package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PositionTest {

    @Test
    void ensurePositionTitleCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new Position(null));
        assertThrows(IllegalArgumentException.class, () -> new Position(""));
    }
}