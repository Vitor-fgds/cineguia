-- =====================================================================
-- CineGuia · dados de referência (rodam em todos os ambientes)
-- Fonte da migration V2__dados_referencia.sql
-- =====================================================================

INSERT INTO classificacao (nome, descricao) VALUES
  ('Livre',   'Para todos os públicos'),
  ('10 anos', 'Não recomendado para menores de 10 anos'),
  ('12 anos', 'Não recomendado para menores de 12 anos'),
  ('14 anos', 'Não recomendado para menores de 14 anos'),
  ('16 anos', 'Não recomendado para menores de 16 anos'),
  ('18 anos', 'Não recomendado para menores de 18 anos');

INSERT INTO genero (nome) VALUES
  ('Ação'), ('Animação'), ('Aventura'), ('Comédia'), ('Documentário'), ('Drama'),
  ('Faroeste'), ('Ficção científica'), ('Musical'), ('Romance'), ('Suspense'), ('Terror');
