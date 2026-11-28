package com.ximasak.ximasak_backend.repositories;
import com.ximasak.ximasak_backend.models.AuditoriaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IAuditoriaRepository extends JpaRepository<AuditoriaModel, Long> {
    List<AuditoriaModel> findAllByOrderByFechaHoraDesc();
    List<AuditoriaModel> findByUsernameOrderByFechaHoraDesc(String username);
}
