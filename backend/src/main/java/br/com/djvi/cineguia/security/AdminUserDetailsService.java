package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.admin.AdministradorRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carrega o administrador pelo e-mail (sem diferenciar maiúsculas) para o login. */
@Service
@Transactional(readOnly = true)
public class AdminUserDetailsService implements UserDetailsService {

	private final AdministradorRepository administradores;

	public AdminUserDetailsService(AdministradorRepository administradores) {
		this.administradores = administradores;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return administradores.findByEmailIgnoreCase(email)
				.map(a -> new AdminAutenticado(a.getId(), a.getEmail(), a.getSenhaHash()))
				.orElseThrow(() -> new UsernameNotFoundException("Administrador não encontrado."));
	}
}
