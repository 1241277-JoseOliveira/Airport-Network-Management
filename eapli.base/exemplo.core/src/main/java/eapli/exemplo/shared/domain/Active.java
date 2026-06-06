package eapli.exemplo.shared.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Active implements ValueObject {

    private static final long serialVersionUID = 1L;

    @Column(name = "is_active")
    private boolean isActive;

    protected Active() {
        // for ORM
    }

    private Active(boolean isActive) {
        this.isActive = isActive;
    }

    public static Active valueOf(boolean isActive) {
        return new Active(isActive);
    }

    public boolean isActive() {
        return isActive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Active)) return false;
        Active active1 = (Active) o;
        return isActive == active1.isActive;
    }

    @Override
    public int hashCode() {
        return (isActive ? 1 : 0);
    }

    @Override
    public String toString() {
        return Boolean.toString(isActive);
    }
}
