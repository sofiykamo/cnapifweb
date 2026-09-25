package ua.cnapif.cnapifweb.repo;

import ua.cnapif.cnapifweb.domain.District;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DistrictRepository extends JpaRepository<District, Long> {
    Optional<District> findByName(String name);
    List<District> findAllByOrderByNameAsc();
}