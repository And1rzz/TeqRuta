package com.teqmed.teqruta.traslados.repository;

import com.teqmed.teqruta.traslados.model.TrasladoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrasladoRepository extends JpaRepository<TrasladoEntity, Long> {
    List<TrasladoEntity> findAllByOrderByIdDesc();
    Optional<TrasladoEntity> findByClienteLocalId(Long clienteLocalId);
}
