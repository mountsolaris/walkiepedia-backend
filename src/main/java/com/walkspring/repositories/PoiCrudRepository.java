package com.walkspring.repositories;

import com.walkspring.entities.Poi;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PoiCrudRepository extends CrudRepository<Poi, Integer> {

    boolean existsByIdAtSource(String idAtSource);

}