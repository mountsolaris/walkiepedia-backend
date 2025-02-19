package com.walkspring.repositories;

import com.walkspring.entities.PoiCheckin;
import com.walkspring.entities.PoiCheckin_PK;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckinCrudRepository extends JpaRepository<PoiCheckin, PoiCheckin_PK> {
}
