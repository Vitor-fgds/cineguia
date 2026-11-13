#!/usr/bin/env bash
# Instala plugins, skills e MCPs do CineGuia com escopo de PROJETO (.claude/), para que todo
# o grupo use o mesmo conjunto. Cada integrante roda uma vez, na raiz do repositório.
# Windows: rode no Git Bash (vem com o Git for Windows).
set -uo pipefail

ok()    { printf '  [ok] %s\n' "$1"; }
aviso() { printf '  [aviso] %s\n' "$1"; }

echo "==> Servidores de linguagem (os plugins LSP só funcionam com eles no PATH)"
npm install -g typescript typescript-language-server >/dev/null && ok "typescript-language-server"
command -v jdtls >/dev/null 2>&1 && ok "jdtls" || aviso "jdtls não encontrado. macOS: brew install jdtls · Linux/Windows: baixe o Eclipse JDT Language Server e coloque 'jdtls' no PATH."

echo "==> Marketplace oficial da Anthropic"
claude plugin marketplace add anthropics/claude-plugins-official >/dev/null 2>&1 || true

echo "==> Plugins oficiais"
for p in jdtls-lsp typescript-lsp context7 security-guidance frontend-design code-simplifier; do
  claude plugin install "$p@claude-plugins-official" --scope project >/dev/null 2>&1 && ok "$p" || aviso "não instalou $p (instale pelo /plugin)"
done

echo "==> Trail of Bits: auditoria de padrões inseguros"
claude plugin install insecure-defaults --marketplace trailofbits/skills --scope project >/dev/null 2>&1 \
  && ok "insecure-defaults" \
  || aviso "rode: claude plugin marketplace add trailofbits/skills  e instale insecure-defaults pelo /plugin"

echo "==> Vercel: React e diretrizes de interface (vão para .claude/skills/)"
for s in vercel-react-best-practices web-design-guidelines; do
  npx -y skills add vercel-labs/agent-skills --skill "$s" --agent claude-code >/dev/null 2>&1 && ok "$s" || aviso "não instalou $s"
done

echo "==> Playwright MCP: o Claude Code abre o navegador e confere as telas de 320 a 2560 px"
claude mcp add playwright --scope project -- npx -y @playwright/mcp@latest >/dev/null 2>&1 && ok "playwright" || aviso "não instalou o Playwright MCP"

echo
echo "Pronto. Abra 'claude' na raiz e confira com /plugin, /skills, /mcp e /context."
