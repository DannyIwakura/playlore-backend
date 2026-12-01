package com.playrole.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.playrole.model.AnuncioGuardado;

import jakarta.transaction.Transactional;

public interface AnuncioGuardadoRepository extends JpaRepository<AnuncioGuardado, Integer> {

    Optional<AnuncioGuardado> findByUsuarioUserIdAndAnuncioIdAnuncio(Integer usuarioId, Integer anuncioId);

    boolean existsByUsuarioUserIdAndAnuncioIdAnuncio(Integer usuarioId, Integer anuncioId);

    @Query("SELECT g.anuncio.idAnuncio FROM AnuncioGuardado g "
            + "WHERE g.usuario.userId = :usuarioId AND g.anuncio.idAnuncio IN :anuncioIds")
    List<Integer> findAnuncioIdsGuardados(@Param("usuarioId") Integer usuarioId,
            @Param("anuncioIds") Collection<Integer> anuncioIds);

    @Query("SELECT g.anuncio.idAnuncio AS anuncioId, COUNT(g) AS total FROM AnuncioGuardado g "
            + "WHERE g.anuncio.idAnuncio IN :anuncioIds GROUP BY g.anuncio.idAnuncio")
    List<ConteoGuardados> countByAnuncioIds(@Param("anuncioIds") Collection<Integer> anuncioIds);

    @Query("SELECT g FROM AnuncioGuardado g JOIN FETCH g.anuncio a JOIN FETCH a.personaje "
            + "WHERE g.usuario.userId = :usuarioId ORDER BY g.fechaGuardado DESC")
    List<AnuncioGuardado> findByUsuarioIdWithAnuncio(@Param("usuarioId") Integer usuarioId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM AnuncioGuardado g WHERE g.anuncio.idAnuncio = :anuncioId")
    void deleteByAnuncioId(@Param("anuncioId") Integer anuncioId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM AnuncioGuardado g WHERE g.usuario.userId = :usuarioId")
    void deleteByUsuarioId(@Param("usuarioId") Integer usuarioId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM AnuncioGuardado g WHERE g.anuncio.idAnuncio IN :anuncioIds")
    void deleteByAnuncioIds(@Param("anuncioIds") Collection<Integer> anuncioIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM AnuncioGuardado g WHERE g.anuncio.personaje.userId.userId = :usuarioId")
    void deleteByAnuncioOwnerUsuarioId(@Param("usuarioId") Integer usuarioId);

    interface ConteoGuardados {
        Integer getAnuncioId();
        long getTotal();
    }
}
