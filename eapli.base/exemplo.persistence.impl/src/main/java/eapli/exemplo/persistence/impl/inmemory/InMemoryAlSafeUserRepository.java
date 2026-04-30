package eapli.exemplo.persistence.impl.inmemory;
import eapli.exemplo.usermanagement.domain.AlSafeUser;
import eapli.exemplo.usermanagement.repositories.AlSafeUserRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryAlSafeUserRepository extends InMemoryDomainRepository<AlSafeUser, String> implements AlSafeUserRepository {
    static { InMemoryInitializer.init(); }
    public InMemoryAlSafeUserRepository() { super(AlSafeUser::identity); }
}