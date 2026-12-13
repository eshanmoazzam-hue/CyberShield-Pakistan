
package com.cybershield.repository;

import com.cybershield.domain.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnalyticsRepository extends JpaRepository<Incident, Long> {

    @Query(value = """
            SELECT COALESCE(NULLIF(BTRIM(province), ''), 'Not specified'),
                   COUNT(*)
            FROM incidents
            GROUP BY 1
            ORDER BY 2 DESC
            """, nativeQuery = true)
    List<Object[]> countByProvince();

    @Query(value = """
            SELECT COALESCE(NULLIF(BTRIM(city), ''), 'Not specified'),
                   COUNT(*)
            FROM incidents
            GROUP BY 1
            ORDER BY 2 DESC
            """, nativeQuery = true)
    List<Object[]> countByCity();

    @Query("SELECT i.category.name, COUNT(i) " +
            "FROM Incident i GROUP BY i.category.name " +
            "ORDER BY COUNT(i) DESC")
    List<Object[]> countByCategory();

    @Query(value = """
            SELECT TO_CHAR(created_at, 'YYYY-MM'), COUNT(*)
            FROM incidents
            GROUP BY TO_CHAR(created_at, 'YYYY-MM')
            ORDER BY 1
            """, nativeQuery = true)
    List<Object[]> countByMonth();

    @Query(value = """
            SELECT COALESCE(NULLIF(BTRIM(city), ''), 'Not specified'),
                   COUNT(*)
            FROM incidents
            WHERE LOWER(BTRIM(province)) = LOWER(BTRIM(:province))
            GROUP BY 1
            ORDER BY 2 DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Object[]> findTopCitiesByProvince(
            @Param("province") String province);
}
