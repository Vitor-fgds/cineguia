<p><img src="docs/design/cineguia-logo.svg" alt="CineGuia" width="220"></p>

# CineGuia

Ache o filme certo em poucos cliques. O CineGuia é um catálogo web de filmes: o visitante
busca, filtra por gênero e classificação, lê a sinopse e abre o streaming. O administrador
mantém os filmes, os gêneros e as classificações.

![Java 25](https://img.shields.io/badge/Java-25-11242f?style=flat-square)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-11242f?style=flat-square)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-11242f?style=flat-square)
![React 19](https://img.shields.io/badge/React-19-11242f?style=flat-square)
![Vite](https://img.shields.io/badge/Vite-TypeScript-11242f?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-2%20containers-e3a21a?style=flat-square)
![Railway](https://img.shields.io/badge/Railway-branch%20railway-e3a21a?style=flat-square)

## Sumário

- [Visão geral](#visão-geral)
- [Pré-requisitos](#pré-requisitos)
- [Início rápido](#início-rápido)
- [Configuração](#configuração)
- [Como usar](#como-usar)
- [Comandos do dia a dia](#comandos-do-dia-a-dia)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Banco de dados](#banco-de-dados)
- [Solução de problemas](#solução-de-problemas)
- [Créditos](#créditos)

## Visão geral

- Dois containers: `db` (PostgreSQL 17) e `app` (Spring Boot servindo a API e o site React).
- O banco nasce sozinho: o Flyway cria as tabelas e a aplicação cadastra o administrador e
  os 10 filmes de demonstração.
- Tudo fica acessível só no seu computador (`127.0.0.1`).

```mermaid
flowchart LR
  N["Navegador<br/>localhost:47080"] --> A["Container app<br/>Spring Boot: API /api + site React"]
  A --> P[("Container db<br/>PostgreSQL 17")]
  A --- U[("Volume uploads<br/>/data/uploads")]
```

## Pré-requisitos

Só duas ferramentas. Você não precisa instalar Java, Node nem PostgreSQL.

| Ferramenta | Versão | Como verificar |
|---|---|---|
| Docker (com Compose v2) | 24 ou mais nova | `docker --version` e `docker compose version` |
| Git | qualquer | `git --version` |

No Windows e no macOS, abra o Docker Desktop e espere ele indicar que está rodando.

## Início rápido

**1. Baixe o projeto.** Esta é a branch `main`, que já traz só o que roda.

```bash
git clone https://github.com/Vitor-fgds/cineguia.git
cd cineguia
```

**2. Crie o arquivo `.env`.**

```bash
cp .env.example .env
```

```powershell
Copy-Item .env.example .env
```

**3. Gere o `JWT_SECRET`** (a chave que assina o login) e cole no `.env`, na linha `JWT_SECRET=`.

```bash
openssl rand -base64 48
```

```powershell
[Convert]::ToBase64String((1..48 | % { Get-Random -Max 256 }))
```

> [!NOTE]
> O `.env.example` já traz senhas de demonstração para o banco e para o administrador. Elas
> servem só para o seu computador. O `.env` nunca vai para o Git.

**4. Suba tudo.**

```bash
docker compose up -d --build
```

A primeira vez demora alguns minutos: o Docker baixa as imagens e compila o projeto.

**5. Confira.** Você deve ver `db` e `app` com o estado `healthy` (o `app` leva cerca de
30 segundos para ficar pronto).

```bash
docker compose ps
```

**6. Abra** [http://localhost:47080](http://localhost:47080). Você deve ver o Início com os
filmes de demonstração (8 por página; os outros 2 estão na página seguinte).

## Configuração

O arquivo `.env` (copiado de `.env.example`) controla tudo. Estas são as que você mais usa:

| Variável | Para que serve | Exemplo |
|---|---|---|
| `JWT_SECRET` | Chave que assina o login. Obrigatória. | saída do `openssl rand -base64 48` |
| `ADMIN_EMAIL` | E-mail do administrador inicial | `maria@cineguia.com` |
| `ADMIN_SENHA` | Senha do administrador (10 ou mais caracteres, e não pode ser `cineguia123`) | `demo-local-2026` |
| `POSTGRES_PASSWORD` | Senha do banco, igual a `DB_PASSWORD` | `cineguia-local-db` |
| `CINEGUIA_SEED_DEMO` | `true` cadastra os 10 filmes de demonstração | `true` |
| `COOKIE_SECURE` | `false` em `http://localhost`; `true` só atrás de HTTPS | `false` |

O administrador e os filmes só são criados quando o banco está vazio. Mudar `ADMIN_SENHA`
depois não altera um banco que já existe (veja [zerar tudo](#comandos-do-dia-a-dia)).

## Como usar

**Login de demonstração** (só no seu computador): entre em
[http://localhost:47080/admin/login](http://localhost:47080/admin/login) com o e-mail e a
senha que estão no seu `.env` (`ADMIN_EMAIL` e `ADMIN_SENHA`). Com o `.env.example` sem
alterações: `maria@cineguia.com` e `demo-local-2026`.

Roteiro de 2 minutos:

1. No Início, digite parte de um título na busca.
2. Filtre por gênero e por classificação; mude a ordenação.
3. Abra um filme, leia a sinopse e clique em **Assistir agora** (abre o streaming).
4. Entre como administrador.
5. Em **Cadastrar filme**, preencha título, ano, sinopse, ao menos um gênero, uma classificação
   e o link. Para a capa, envie uma imagem (até 2 MB) ou cole uma URL `https://`. Salve.
6. Em **Filmes**, ache o que você criou e clique em **Excluir**. Confirme no diálogo.

A sessão do administrador termina após 30 minutos sem uso.

## Comandos do dia a dia

| O que fazer | Comando |
|---|---|
| Ver os logs da aplicação | `docker compose logs -f app` |
| Parar sem perder dados | `docker compose stop` |
| Subir de novo | `docker compose up -d` |
| Atualizar depois de baixar código novo | `git pull` e `docker compose up -d --build` |
| Apagar tudo, inclusive banco e capas enviadas | `docker compose down -v` |

> [!WARNING]
> `down -v` apaga o banco. Na próxima subida o CineGuia recomeça do zero, com os dados do `.env`.

## Estrutura de pastas

```
backend/    API em Spring Boot (Java 25, Maven)
frontend/   Site em React + Vite + TypeScript
docs/       Banco de dados (docs/banco), diagrama e identidade visual
Dockerfile  Compila o frontend e o backend e gera a imagem da aplicação
docker-compose.yml  Sobe o banco e a aplicação
.env.example        Modelo de configuração (copie para .env)
```

## Banco de dados

```mermaid
erDiagram
    CLASSIFICACAO ||--o{ FILME : "classifica"
    FILME ||--|{ FILME_GENERO : "tem"
    GENERO ||--o{ FILME_GENERO : "agrupa"
    FILME ||--o{ AVALIACAO : "recebe"
    ADMINISTRADOR ||--o{ AVALIACAO : "dá"

    CLASSIFICACAO {
        int id PK
        varchar nome UK
        varchar descricao
    }
    GENERO {
        int id PK
        varchar nome UK
    }
    FILME {
        int id PK
        varchar titulo
        text sinopse
        varchar imagem_url
        varchar link_streaming
        varchar plataforma
        smallint ano_lancamento
        smallint duracao_min
        int classificacao_id FK
    }
    FILME_GENERO {
        int filme_id PK, FK
        int genero_id PK, FK
    }
    ADMINISTRADOR {
        int id PK
        varchar nome
        varchar email UK
        varchar senha_hash
    }
    AVALIACAO {
        int id PK
        int filme_id FK
        int administrador_id FK
        numeric nota
    }
```

Detalhes e regras em [`docs/BANCO_DE_DADOS.md`](docs/BANCO_DE_DADOS.md). Os scripts estão em
[`docs/banco/`](docs/banco).

## Solução de problemas

<details>
<summary>Docker não está rodando (<code>Cannot connect to the Docker daemon</code>)</summary>

Abra o Docker Desktop (Windows/macOS) ou inicie o serviço no Linux
(`sudo systemctl start docker`) e tente de novo.
</details>

<details>
<summary>Porta 47080 ou 47432 ocupada (<code>address already in use</code>)</summary>

Descubra quem usa a porta e encerre esse programa. Não troque o número.

```bash
lsof -i :47080
```

```powershell
netstat -ano | findstr :47080
```
</details>

<details>
<summary>O container <code>app</code> reinicia sem parar</summary>

Veja o motivo no log: `docker compose logs app`. Causas comuns:

- `JWT_SECRET` vazio: preencha no `.env`.
- `ADMIN_SENHA` com menos de 10 caracteres ou igual a `cineguia123`: o modo produção recusa.
  Troque no `.env`. Se o banco já foi criado, rode `docker compose down -v` e suba de novo.
- `POSTGRES_PASSWORD` diferente do que o banco guardou: use `docker compose down -v`.

Depois de corrigir, rode `docker compose up -d`.
</details>

<details>
<summary><code>mvnw: not found</code> ou <code>/bin/sh^M</code> no build (Windows)</summary>

O arquivo `backend/mvnw` foi baixado com fim de linha do Windows (CRLF). O `.gitattributes`
do projeto corrige isso em clones novos. Se o erro aparecer, apague a pasta e
clone de novo.
</details>

<details>
<summary>Erro de checksum do Flyway (<code>Migration checksum mismatch</code>)</summary>

Uma migration já aplicada foi alterada. Num ambiente local sem dados importantes, apague o
banco com `docker compose down -v` e suba de novo.
</details>

<details>
<summary>Erro 403 ao salvar ou entrar</summary>

O navegador precisa do cookie `XSRF-TOKEN`. Recarregue a página (F5), apague os cookies de
`localhost` e tente de novo. Acesse sempre por `http://localhost:47080`.
</details>

<details>
<summary>Uma capa não aparece</summary>

As capas de demonstração vêm dentro da aplicação. Se você cadastrou uma capa por URL, ela
precisa começar com `https://` e o site de origem precisa estar no ar. Capas enviadas pelo painel
ficam no volume `uploads`: o comando `docker compose down -v` apaga esse volume junto com o banco.
</details>

## Créditos

Projeto da disciplina de Engenharia Web (UFVJM, 2026/2), feito pela equipe **DJVI Sistemas
Web**: Dayvid, João Marcos, Vitor e Isabella.

Capas e dados de referência: This product uses the TMDB API but is not endorsed or certified
by TMDB.

Quem vai mexer no código encontra guias em [`backend/README.md`](backend/README.md) e
[`frontend/README.md`](frontend/README.md). Para publicar na Railway, use a branch `railway`.
