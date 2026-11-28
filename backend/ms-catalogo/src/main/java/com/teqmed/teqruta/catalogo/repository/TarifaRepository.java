package com.teqmed.teqruta.catalogo.repository;

import com.teqmed.teqruta.catalogo.model.TarifaCombustibleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarifaRepository extends JpaRepository<TarifaCombustibleEntity, Long> {}
