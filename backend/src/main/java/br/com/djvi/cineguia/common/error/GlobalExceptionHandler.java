package br.com.djvi.cineguia.common.error;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.springframework.beans.TypeMismatchException;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import br.com.djvi.cineguia.upload.TipoDeArquivoInvalidoException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converte exceções em {@link ProblemDetail} (RFC 9457) com mensagens em português.
 * Erros de validação trazem {@code errors: { campo: mensagem }}. Erros inesperados
 * nunca expõem stack trace.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> erros = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"Há campos inválidos. Corrija e tente de novo.");
		problema.setTitle("Dados inválidos");
		problema.setProperty("errors", erros);
		return ResponseEntity.badRequest().body(problema);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"O corpo da requisição está vazio ou não é um JSON válido.");
		problema.setTitle("Requisição inválida");
		return ResponseEntity.badRequest().body(problema);
	}

	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"O parâmetro '%s' é inválido.".formatted(ex.getPropertyName()));
		problema.setTitle("Requisição inválida");
		return ResponseEntity.badRequest().body(problema);
	}

	@ExceptionHandler(TipoDeArquivoInvalidoException.class)
	public ResponseEntity<ProblemDetail> tipoInvalido(TipoDeArquivoInvalidoException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage());
		problema.setTitle("Tipo de arquivo não aceito");
		return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(problema);
	}

	@Override
	protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE,
				"A imagem passa de 2 MB. Escolha um arquivo menor.");
		problema.setTitle("Arquivo grande demais");
		return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(problema);
	}

	@ExceptionHandler(RequisicaoInvalidaException.class)
	public ProblemDetail requisicaoInvalida(RequisicaoInvalidaException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problema.setTitle("Requisição inválida");
		if (!ex.getErros().isEmpty()) {
			problema.setProperty("errors", ex.getErros());
		}
		return problema;
	}

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ProblemDetail naoEncontrado(RecursoNaoEncontradoException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problema.setTitle("Não encontrado");
		return problema;
	}

	@ExceptionHandler(ConflitoException.class)
	public ProblemDetail conflito(ConflitoException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setTitle("Conflito");
		if (!ex.getErros().isEmpty()) {
			problema.setProperty("errors", ex.getErros());
		}
		return problema;
	}

	@ExceptionHandler(EmUsoException.class)
	public ProblemDetail emUso(EmUsoException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setTitle("Conflito");
		problema.setProperty("qtdFilmes", ex.getQtdFilmes());
		return problema;
	}

	@ExceptionHandler(CredenciaisInvalidasException.class)
	public ProblemDetail credenciaisInvalidas(CredenciaisInvalidasException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
		problema.setTitle("Não autenticado");
		return problema;
	}

	@ExceptionHandler(MuitasTentativasException.class)
	public ResponseEntity<ProblemDetail> muitasTentativas(MuitasTentativasException ex) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
		problema.setTitle("Muitas tentativas");
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				.header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getSegundos()))
				.body(problema);
	}

	/** Rede de proteção: o banco recusou (índice único, chave estrangeira) algo que o service não previu. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail integridade(DataIntegrityViolationException ex) {
		log.warn("Violação de integridade no banco: {}", ex.getMostSpecificCause().getMessage());
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
				"A operação conflita com dados já existentes.");
		problema.setTitle("Conflito");
		return problema;
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail inesperado(Exception ex) throws Exception {
		// 401/403 são tratados pelo Spring Security; não podem virar 500 aqui.
		if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) {
			throw ex;
		}
		log.error("Erro inesperado", ex);
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				"Algo deu errado. Tente novamente em instantes.");
		problema.setTitle("Erro interno");
		return problema;
	}
}
