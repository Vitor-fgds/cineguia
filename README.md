<p><img src="docs/design/cineguia-logo.svg" alt="CineGuia" width="220"></p>

# CineGuia na Railway

Esta é a branch **`railway`**: o CineGuia pronto para ser publicado na
[Railway](https://railway.com) com endereço público e HTTPS (RNF01). Ela tem o mesmo código
da `main`, sem o `docker-compose.yml`, porque na Railway o banco é o PostgreSQL gerenciado
por ela.

> [!NOTE]
> Guia conferido em 13/11/2026 contra docs.railway.com e o código da versão 1.0. A Railway muda
> o painel com frequência: se um nome de menu estiver diferente, procure pelo mesmo termo.
> Planos e preços: railway.com/pricing.

## Sumário

- [Pré-requisitos](#pré-requisitos)
- [Como fica na Railway](#como-fica-na-railway)
- [Passo a passo](#passo-a-passo)
- [Variáveis](#variáveis)
- [Conferir o resultado](#conferir-o-resultado)
- [Atualizar o site](#atualizar-o-site)
- [Solução de problemas](#solução-de-problemas)

## Pré-requisitos

| O que | Para quê |
|---|---|
| Conta no GitHub | Entrar na Railway e dar acesso ao repositório |
| Branch `railway` publicada no repositório | É a origem do deploy (veja [Atualizar o site](#atualizar-o-site)) |
| Git Bash, Linux ou macOS | Gerar o `JWT_SECRET` com `openssl rand -base64 48` |

## Como fica na Railway

```mermaid
flowchart LR
  V["Visitante<br/>navegador"] -- HTTPS --> A["Serviço cineguia<br/>imagem do Dockerfile<br/>React + API Spring"]
  A -- "rede privada" --> P[("PostgreSQL<br/>da Railway")]
  A --- U[("Volume /data<br/>capas enviadas")]
  G["GitHub<br/>branch railway"] -- "deploy automático" --> A
```

- A Railway encontra o `Dockerfile` na raiz e constrói a imagem sozinha.
- A Railway termina o HTTPS e repassa o pedido ao Spring, que lê `X-Forwarded-Proto` para
  saber que a conexão é segura (cookie `Secure` e HSTS).
- O Flyway cria as tabelas no primeiro start. Com `CINEGUIA_SEED_DEMO=true`, entram os 10
  filmes de demonstração.
- A porta vem da variável `PORT`, que a Railway define sozinha. Você não configura porta.
- Não há `railway.json`: a Railway descontinuou esse formato (serviços novos não podem usá-lo
  e os antigos deixam de lê-lo em 01/12/2026). Tudo fica no painel.

## Passo a passo

1. **Conta**: entre em railway.com com a sua conta do GitHub.
2. **Projeto**: **New Project → Deploy from GitHub repo** e escolha o repositório do
   CineGuia. Se ele não aparecer, autorize o acesso e clique em **Refresh**. O primeiro
   deploy **vai falhar**: faltam as variáveis. É esperado.
3. **Banco**: no canvas do projeto, **+ New → Database → Add PostgreSQL**. Deixe o nome
   `Postgres`: as variáveis abaixo usam esse nome.
4. **Branch**: clique no serviço do CineGuia → **Settings → Source** e escolha a branch
   `railway`. Renomeie o serviço para `cineguia`.
5. **Variáveis**: no serviço `cineguia`, aba **Variables → Raw Editor**, cole o bloco da
   seção [Variáveis](#variáveis), troque os valores marcados e salve (**Update Variables**).
   Depois, **Deploy** para aplicar.
6. **Healthcheck**: **Settings → Healthcheck Path** = `/actuator/health`. O tempo limite
   padrão da Railway já é de 300 segundos, suficiente para as migrations do primeiro start.
7. **Volume** (necessário para guardar as capas enviadas pelo painel): clique com o botão direito no canvas (ou `Ctrl/Cmd + K`) →
   **Volume**, escolha o serviço `cineguia` e use o caminho `/data`. Mantenha
   `RAILWAY_RUN_UID=0` nas variáveis.
8. **Endereço**: **Settings → Networking → Public Networking → Generate Domain**. Você
   recebe algo como `cineguia-production.up.railway.app`. Se o painel pedir a porta, use a
   que aparece no log do deploy (`Tomcat started on port ...`).
9. **Deploy**: acompanhe em **Deployments → View logs**. Você deve ver
   `Using detected Dockerfile!` no build e `Started CineguiaApplication` no deploy.
10. **Teste**: siga [Conferir o resultado](#conferir-o-resultado).

> [!NOTE]
> O Volume no plano gratuito e no trial tem 0,5 GB (plano gratuito: 1 volume por projeto).
> As capas enviadas pelo painel (RF19) são gravadas em `/data/uploads`. Sem o Volume elas somem
> a cada novo deploy; as capas por URL e as capas de demonstração não dependem dele. A
> Railway monta o Volume só quando o container inicia, nunca durante o build.

## Variáveis

```bash
DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
DB_USER=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
SPRING_PROFILES_ACTIVE=prod
JWT_SECRET=COLE_AQUI_UM_SEGREDO_GERADO
ADMIN_NOME=Seu Nome
ADMIN_EMAIL=voce@exemplo.com
ADMIN_SENHA=COLE_AQUI_UMA_SENHA_FORTE
CINEGUIA_SEED_DEMO=true
COOKIE_SECURE=true
CLIENT_IP_HEADER=X-Real-IP
UPLOAD_DIR=/data/uploads
RAILWAY_RUN_UID=0
```

| Variável | Para que serve |
|---|---|
| `DB_*` | Conexão com o PostgreSQL pela rede privada, montada com as variáveis `PG*` do serviço `Postgres`. O `DATABASE_URL` pronto da Railway não serve ao Java (formato `postgresql://`, não JDBC). |
| `SPRING_PROFILES_ACTIVE` | `prod` liga as regras de produção: Swagger fora do ar, erros sem detalhes internos, senha do administrador com 10 ou mais caracteres. |
| `JWT_SECRET` | Assina a sessão. Precisa estar em Base64 e ter 32 bytes ou mais. Gere com `openssl rand -base64 48` (Git Bash, Linux ou macOS). Nunca guarde no repositório. |
| `ADMIN_*` | Cria o primeiro administrador, só se a tabela estiver vazia. Trocar depois não muda quem já existe. |
| `CINEGUIA_SEED_DEMO` | `true` coloca os 10 filmes de demonstração se o catálogo estiver vazio. |
| `COOKIE_SECURE` | Cookie de sessão só por HTTPS. Deixe `true`. |
| `CLIENT_IP_HEADER` | Cabeçalho com o IP real do visitante, usado no limite de tentativas de login. A Railway documenta `X-Real-IP`. Sem isso, todos os visitantes pareceriam ter o IP do proxy. |
| `UPLOAD_DIR`, `RAILWAY_RUN_UID` | Pasta das capas enviadas (no Volume). A Railway monta o Volume como root, por isso o processo roda com UID 0. |

> [!WARNING]
> O site é público. Invente uma senha forte para `ADMIN_SENHA`: o perfil `prod` recusa
> senhas com menos de 10 caracteres e a senha de demonstração `cineguia123`.

> [!TIP]
> Variáveis do tipo `${{Postgres.PGHOST}}` são referências: a Railway troca pelo valor real.
> Se você renomear o serviço do banco, troque `Postgres` nas três linhas `DB_*`.

## Conferir o resultado

1. Abra o endereço público: o catálogo aparece com os filmes e as capas.
2. O navegador mostra o cadeado (HTTPS).
3. Entre em `/admin/login` com `ADMIN_EMAIL` e `ADMIN_SENHA`, cadastre um filme e exclua-o.
4. Confira os cabeçalhos de produção:

```bash
curl -s -D - -o /dev/null https://SEU-ENDERECO.up.railway.app/ | grep -iE "strict-transport|cache-control"
```

Você deve ver `Strict-Transport-Security: max-age=31536000 ; includeSubDomains` e
`Cache-Control: no-cache`.

5. Confirme que o Swagger não existe: `https://SEU-ENDERECO.up.railway.app/swagger-ui.html`
   deve dar "não encontrado".
6. Deixe o painel aberto e parado por 30 minutos: a próxima ação deve pedir login de novo.

## Atualizar o site

O deploy acontece sozinho a cada publicação na branch `railway`:

```bash
git switch dev && git pull
bash scripts/publicar.sh railway
git push origin railway
```

## Solução de problemas

<details><summary>Healthcheck falhou ou o deploy não sobe</summary>

Abra **Deployments → View logs** e procure a causa pelo texto do erro:

- `Could not resolve placeholder 'DB_URL'` ou outra variável: falta a variável. No primeiro
  deploy isso é normal.
- `JWT_SECRET precisa estar em Base64` ou `precisa ter pelo menos 32 bytes`: gere outro com
  `openssl rand -base64 48`.
- `ADMIN_SENHA precisa ter pelo menos 10 caracteres` ou `não pode ser a senha de
  demonstração`: troque a senha.
- `Connection refused` ou `UnknownHost` no banco: o nome do serviço nas referências não é
  `Postgres`, ou o banco ainda está iniciando. Faça **Redeploy**.
</details>

<details><summary>O site abre, mas dá erro 502 ou "Application failed to respond"</summary>

O Spring não está escutando na porta que a Railway espera. Não defina `PORT` nem
`SERVER_PORT` nas variáveis: a Railway injeta `PORT` e a aplicação já a usa.
</details>

<details><summary>Login funciona, mas a sessão cai na hora</summary>

Confira `COOKIE_SECURE=true`, `SPRING_PROFILES_ACTIVE=prod` e acesse pelo endereço
`https://`. O cookie é `Secure` e `SameSite=Strict`: ele não vale em `http://`.
</details>

<details><summary>Login bloqueado por "muitas tentativas"</summary>

O limite é de 5 falhas por minuto para cada par IP e e-mail: espere o tempo que a mensagem
indica (HTTP 429). Se bloquear todo mundo ao mesmo tempo, falta `CLIENT_IP_HEADER=X-Real-IP`.
</details>

<details><summary>Erro de permissão ao gravar em /data/uploads</summary>

Falta `RAILWAY_RUN_UID=0` no serviço. Imagens que rodam como usuário comum não escrevem no
Volume da Railway.
</details>

<details><summary>Capa enviada some depois de um deploy</summary>

Falta o Volume em `/data` ou o `UPLOAD_DIR=/data/uploads`. Sem Volume, o disco do container é
apagado a cada deploy.
</details>

<details><summary>Build falha com "mvnw: not found" ou "^M"</summary>

O `mvnw` foi salvo com fim de linha do Windows. O `.gitattributes` corrige nos próximos
commits: rode `git add --renormalize . && git commit -m "chore: normaliza fins de linha"` na `dev`
e publique de novo.
</details>

<details><summary>Atualizei o site e o navegador mostra a versão antiga</summary>

Os arquivos de `/assets` ficam em cache por um ano, mas o nome muda a cada build, então isso
não deveria acontecer. Recarregue com `Ctrl + Shift + R`. O `index.html` nunca fica em cache.
</details>

---

Um sistema da **DJVI Sistemas Web** · Dayvid, João Marcos, Vitor e Isabella.

Capas e dados de referência: This product uses the TMDB API but is not endorsed or certified
by TMDB.
