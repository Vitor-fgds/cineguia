-- =====================================================================
-- CineGuia · dados de DEMONSTRAÇÃO para estudo no psql (NÃO é migration)
-- Na aplicação, os mesmos filmes entram pelo seeder Java (filmes-demo.json),
-- que usa o administrador criado a partir das variáveis ADMIN_*.
-- Gerado a partir da mesma fonte de filmes-demo.json: mantenha os dois iguais.
-- Senha do administrador de demonstração: cineguia123 (só para estudo local).
-- =====================================================================

BEGIN;

INSERT INTO administrador (nome, email, senha_hash)
VALUES ('Maria Silva', 'maria@cineguia.com', '$2a$10$.nA0UTlv.g8AtPYiIPhLA..lK.lnEUV5zCHKpktOIb3H4cnVBlMOq');

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Interestelar', 'Com a Terra perdendo a capacidade de produzir alimento, um ex-piloto deixa os dois filhos para comandar uma missão que atravessa um buraco de minhoca. O objetivo é encontrar um planeta onde a humanidade possa recomeçar, enquanto o tempo passa de forma diferente para quem ficou.',
       '/capas/interestelar.jpg', 'https://www.justwatch.com/br/filme/interestelar', NULL, 2014, 169, c.id
  FROM classificacao c WHERE c.nome = '10 anos';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'A Viagem de Chihiro', 'Durante uma mudança, uma menina entra por engano num mundo de espíritos e precisa trabalhar numa casa de banhos para salvar os pais e voltar para casa.',
       '/capas/a-viagem-de-chihiro.jpg', 'https://www.justwatch.com/br/filme/a-viagem-de-chihiro', NULL, 2001, 125, c.id
  FROM classificacao c WHERE c.nome = 'Livre';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Central do Brasil', 'Uma mulher que escreve cartas para quem não sabe escrever, na estação central do Rio, acaba acompanhando um menino que perdeu a mãe numa viagem pelo sertão em busca do pai dele.',
       '/capas/central-do-brasil.jpg', 'https://www.justwatch.com/br/filme/central-do-brasil', NULL, 1998, 113, c.id
  FROM classificacao c WHERE c.nome = '12 anos';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Cidade de Deus', 'Um jovem que sonha em ser fotógrafo acompanha, ao longo de duas décadas, o crescimento do crime organizado na comunidade onde cresceu, no Rio de Janeiro.',
       '/capas/cidade-de-deus.jpg', 'https://www.justwatch.com/br/filme/cidade-de-deus', NULL, 2002, 130, c.id
  FROM classificacao c WHERE c.nome = '16 anos';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'O Auto da Compadecida', 'No sertão nordestino, os amigos João Grilo e Chicó vivem de pequenos golpes, até que as trapaças os levam a um julgamento bem diferente do que esperavam.',
       '/capas/o-auto-da-compadecida.jpg', 'https://www.justwatch.com/br/filme/o-auto-da-compadecida', NULL, 2000, 104, c.id
  FROM classificacao c WHERE c.nome = 'Livre';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Parasita', 'Uma família sem dinheiro consegue, um por um, empregos na casa de uma família rica. Tudo parece dar certo até que um segredo guardado no porão muda o rumo da história.',
       '/capas/parasita.jpg', 'https://www.justwatch.com/br/filme/parasita', NULL, 2019, 132, c.id
  FROM classificacao c WHERE c.nome = '16 anos';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Divertida Mente', 'Dentro da cabeça de Riley, as emoções Alegria, Tristeza, Raiva, Medo e Nojinho tentam ajudar a menina a lidar com a mudança para uma nova cidade.',
       '/capas/divertida-mente.jpg', 'https://www.justwatch.com/br/filme/divertida-mente', NULL, 2015, 95, c.id
  FROM classificacao c WHERE c.nome = 'Livre';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Casablanca', 'Durante a Segunda Guerra, o dono de um bar em Casablanca reencontra a mulher que amou, agora casada com um líder da resistência que precisa fugir.',
       '/capas/casablanca.jpg', 'https://www.justwatch.com/br/filme/casablanca', NULL, 1942, 102, c.id
  FROM classificacao c WHERE c.nome = 'Livre';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'Ainda Estou Aqui', 'No Rio de Janeiro dos anos 1970, a vida de uma família muda quando o pai, ex-deputado, é levado por agentes do regime militar, e a mãe passa a lutar pela verdade.',
       '/capas/ainda-estou-aqui.jpg', 'https://www.justwatch.com/br/filme/ainda-estou-aqui', NULL, 2024, 137, c.id
  FROM classificacao c WHERE c.nome = '14 anos';

INSERT INTO filme (titulo, sinopse, imagem_url, link_streaming, plataforma, ano_lancamento, duracao_min, classificacao_id)
SELECT 'O Iluminado', 'Um escritor aceita cuidar de um hotel isolado nas montanhas durante o inverno, com a esposa e o filho, e passa a ser tomado por forças que habitam o lugar.',
       '/capas/o-iluminado.jpg', 'https://www.justwatch.com/br/filme/o-iluminado', NULL, 1980, 146, c.id
  FROM classificacao c WHERE c.nome = '16 anos';

-- Vínculos filme x gênero
INSERT INTO filme_genero (filme_id, genero_id)
SELECT f.id, g.id
  FROM (VALUES
        ('Interestelar', 2014, 'Ficção científica'),
        ('Interestelar', 2014, 'Aventura'),
        ('A Viagem de Chihiro', 2001, 'Animação'),
        ('A Viagem de Chihiro', 2001, 'Aventura'),
        ('Central do Brasil', 1998, 'Drama'),
        ('Cidade de Deus', 2002, 'Drama'),
        ('Cidade de Deus', 2002, 'Ação'),
        ('O Auto da Compadecida', 2000, 'Comédia'),
        ('Parasita', 2019, 'Suspense'),
        ('Parasita', 2019, 'Drama'),
        ('Divertida Mente', 2015, 'Animação'),
        ('Divertida Mente', 2015, 'Comédia'),
        ('Casablanca', 1942, 'Romance'),
        ('Casablanca', 1942, 'Drama'),
        ('Ainda Estou Aqui', 2024, 'Drama'),
        ('O Iluminado', 1980, 'Terror'),
        ('O Iluminado', 1980, 'Suspense')
       ) AS v(titulo, ano, genero)
  JOIN filme  f ON f.titulo = v.titulo AND f.ano_lancamento = v.ano
  JOIN genero g ON g.nome = v.genero;

-- Avaliações da administradora de demonstração (RF20)
INSERT INTO avaliacao (filme_id, administrador_id, nota)
SELECT f.id, a.id, v.nota
  FROM (VALUES
        ('Interestelar', 2014, 8.7),
        ('A Viagem de Chihiro', 2001, 8.6),
        ('Central do Brasil', 1998, 8.0),
        ('Cidade de Deus', 2002, 8.6),
        ('O Auto da Compadecida', 2000, 8.6),
        ('Parasita', 2019, 8.5),
        ('Divertida Mente', 2015, 8.1),
        ('Casablanca', 1942, 8.5),
        ('Ainda Estou Aqui', 2024, 8.2),
        ('O Iluminado', 1980, 8.4)
       ) AS v(titulo, ano, nota)
  JOIN filme f ON f.titulo = v.titulo AND f.ano_lancamento = v.ano
  JOIN administrador a ON a.email = 'maria@cineguia.com';

COMMIT;
