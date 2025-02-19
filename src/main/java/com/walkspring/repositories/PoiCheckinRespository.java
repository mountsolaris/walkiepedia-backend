package com.walkspring.repositories;

import com.walkspring.entities.PoiCheckin;
import com.walkspring.entities.PoiCheckin_PK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface PoiCheckinRespository extends JpaRepository<PoiCheckin, PoiCheckin_PK> {
}
