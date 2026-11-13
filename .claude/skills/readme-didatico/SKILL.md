---
name: readme-didatico
description: Estilo dos READMEs e guias do CineGuia (README do kit, docs/produto/README.md, deploy/railway/README.md, backend/README.md, frontend/README.md). Use ao criar ou reescrever qualquer README ou guia de uso.
---

# READMEs bonitos, elegantes e didáticos

Público: colegas, professor e qualquer pessoa que **nunca viu o projeto** e precisa rodá-lo
em 10 minutos, mesmo sem saber Java ou React.

## Qual README vai para onde

| Arquivo na `dev` | Vira | Foco |
|---|---|---|
| `README.md` | fica na `dev` | Guia do kit: fases, branches, como trabalhar com o Claude Code |
| `docs/produto/README.md` | `README.md` da `main` | Rodar com Docker em qualquer PC; usar o sistema |
| `deploy/railway/README.md` | `README.md` da `railway` | Publicar e manter na Railway |
| `backend/README.md`, `frontend/README.md` | iguais nas três | Para quem vai mexer no código |

## Estrutura (adapte por README)

1. **Cabeçalho**: `docs/design/cineguia-logo.svg`, uma linha do que é, badges shields.io em
   `flat-square` com as cores da marca (`color=11242f`, destaque `e3a21a`): Java 25, Spring
   Boot, PostgreSQL, React, Vite, Docker, Railway.
2. **Sumário** com links âncora.
3. **Visão geral**: 3–5 bullets + diagrama Mermaid da arquitetura
   (`Navegador → App Spring (React + API) → PostgreSQL`).
4. **Pré-requisitos**: tabela `Ferramenta | Versão | Como verificar` (`docker --version`...).
   No README da `main`, só Docker e Git.
5. **Início rápido**: passos numerados, cada um com bloco copiável e "Você deve ver…".
   Linux/macOS e Windows (PowerShell) quando os comandos diferirem.
6. **Configuração**: tabela `Variável | Para que serve | Exemplo` (igual ao `.env.example`).
7. **Como usar**: login de demonstração (avisando que é só local), roteiro de 2 minutos
   (buscar, filtrar, abrir filme, Assistir agora, entrar, cadastrar, excluir com confirmação).
8. **Estrutura de pastas**: árvore comentada só com o que importa.
9. Backend: tabela de endpoints. Frontend: tabela de telas e rotas.
10. **Banco**: diagrama Mermaid (copiado de `docs/BANCO_DE_DADOS.md`) e link para os scripts.
11. **Solução de problemas**: `<details>` com os erros prováveis (porta 47432/47080/47173 ocupada,
    Docker parado, `mvnw` com CRLF, Flyway checksum, 403 por CSRF, capa que não aparece,
    healthcheck da Railway falhando).
12. **Créditos**: DJVI Sistemas Web (Dayvid, João Marcos, Vitor, Isabella); capas e dados de
    referência do TMDB ("This product uses the TMDB API but is not endorsed or certified by TMDB").

## Estilo

- Tom de voz da marca: português claro, "você", frases curtas, voz ativa, sem exclamação.
- Callouts do GitHub (`> [!TIP]`, `> [!NOTE]`, `> [!WARNING]`) com moderação.
- Todo comando em bloco com linguagem (`bash`, `powershell`, `sql`).
- Sem emojis.
- Nada de promessa que o código não cumpre: confira cada comando antes de escrever.
