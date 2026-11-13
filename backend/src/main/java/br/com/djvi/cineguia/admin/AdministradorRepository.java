package br.com.djvi.cineguia.admin;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministradorRepository extends JpaRepository<Administrador, Integer> {

	Optional<Administrador> findByEmailIgnoreCase(String email);
}
