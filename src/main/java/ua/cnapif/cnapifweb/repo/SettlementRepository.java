package ua.cnapif.cnapifweb.repo;

import ua.cnapif.cnapifweb.domain.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    Optional<Settlement> findByNameAndCommunityId(String name, Long communityId);
}