package br.com.djvi.cineguia.classificacao;

import br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClassificacaoService {

	private final ClassificacaoRepository classificacoes;

	public ClassificacaoService(ClassificacaoRepository classificacoes) {
		this.classificacoes = classificacoes;
	}

	public List<ClassificacaoResponse> listar() {
		return classificacoes.listarComQtdFilmes();
	}
}
