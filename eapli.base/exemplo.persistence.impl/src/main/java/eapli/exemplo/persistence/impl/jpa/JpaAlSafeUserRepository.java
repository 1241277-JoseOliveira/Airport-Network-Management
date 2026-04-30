package eapli.exemplo.persistence.impl.jpa;
import eapli.exemplo.usermanagement.domain.AlSafeUser;
import eapli.exemplo.usermanagement.repositories.AlSafeUserRepository;

public class JpaAlSafeUserRepository extends BaseJpaRepositoryBase<AlSafeUser, String, String> implements AlSafeUserRepository {
    public JpaAlSafeUserRepository() { super("email"); }
}