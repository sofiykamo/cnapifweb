package ua.cnapif.cnapifweb.repo;

import ua.cnapif.cnapifweb.domain.Community;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommunityRepository extends JpaRepository<Community, Long> {

    Optional<Community> findByNameAndDistrictId(String name, Long districtId);

    List<Community> findAllByOrderByNameAsc();
}