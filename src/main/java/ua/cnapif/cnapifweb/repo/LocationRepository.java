package ua.cnapif.cnapifweb.repo;

import ua.cnapif.cnapifweb.domain.Location;
import ua.cnapif.cnapifweb.domain.LocationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {
    Optional<Location> findBySlug(String slug);
    Optional<Location> findByExternalId(String externalId);
    long countByType(LocationType type);
    long countByPublishedTrue();

    @Query("""
        select l from Location l
        left join l.district d
        left join l.community c
        left join l.settlement s
        where l.published = true
          and (:type is null or l.type = :type)
          and (:districtId is null or d.id = :districtId)
          and (:q is null or :q = ''
               or lower(l.name) like lower(concat('%', :q, '%'))
               or lower(coalesce(l.address,'')) like lower(concat('%', :q, '%'))
               or lower(coalesce(c.name,'')) like lower(concat('%', :q, '%'))
               or lower(coalesce(s.name,'')) like lower(concat('%', :q, '%')))
        """)
    Page<Location> searchPublished(@Param("q") String q,
                                   @Param("type") LocationType type,
                                   @Param("districtId") Long districtId,
                                   Pageable pageable);

    @Query("""
        select l from Location l
        left join l.district d
        left join l.community c
        where l.published = true
          and l.latitude is not null and l.longitude is not null
          and (:type is null or l.type = :type)
          and (:districtId is null or d.id = :districtId)
          and (:q is null or :q = ''
               or lower(l.name) like lower(concat('%', :q, '%'))
               or lower(coalesce(l.address,'')) like lower(concat('%', :q, '%'))
               or lower(coalesce(c.name,'')) like lower(concat('%', :q, '%')))
        """)
    List<Location> mapPoints(@Param("q") String q,
                             @Param("type") LocationType type,
                             @Param("districtId") Long districtId);
}