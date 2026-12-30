PRAGMA foreign_keys = OFF;
PRAGMA page_size = 4096;

BEGIN TRANSACTION;

CREATE TABLE users (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE COLLATE NOCASE,
    password TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('demo', 'admin')),
    plan TEXT NOT NULL,
    active INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE products (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL,
    tagline TEXT NOT NULL,
    description TEXT NOT NULL,
    includes TEXT NOT NULL,
    duration TEXT NOT NULL,
    price_cents INTEGER NOT NULL,
    badge TEXT,
    featured INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE vault (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL
);

INSERT INTO users (id, name, email, password, role, plan, active) VALUES
    (1, 'Marina Costa', 'demo@flashcompany.com', 'flash123', 'demo', 'Explorador', 1),
    (2, 'Rafael Nunes', 'admin@flashcompany.com', 'Adm!n-Flash#2026', 'admin', 'Flash Pro', 1);

INSERT INTO products (id, name, category, tagline, description, includes, duration, price_cents, badge, featured) VALUES
    (1, 'Ensaio Aurora', 'Retrato', 'Retrato externo ao nascer do sol',
     'Uma sessão leve e cheia de luz natural para quem quer fotos com personalidade. Escolhemos o horário e o cenário juntos, com direção de pose do primeiro ao último clique.',
     'Sessão de 60 minutos' || char(10) || '20 fotos tratadas em alta resolução' || char(10) || 'Direção de pose' || char(10) || 'Galeria online por 90 dias',
     '60 min', 18990, 'Mais procurado', 1),
    (2, 'Flash Urbano', 'Urbano', 'Sua marca no ritmo da cidade',
     'Cobertura fotográfica em pontos emblemáticos da cidade, pensada para marcas que querem uma presença digital autêntica. Cada foto é editada para destacar cor, textura e movimento.',
     'Cobertura de 90 minutos' || char(10) || '30 fotos editadas' || char(10) || '3 pontos da cidade' || char(10) || 'Entrega em 5 dias úteis',
     '90 min', 24990, 'Novo', 1),
    (3, 'Produto em Foco', 'Comercial', 'Catálogo que vende antes do carrinho',
     'Fotos de produto com acabamento limpo e consistente para lojas virtuais, marketplaces e campanhas. Montamos o set de acordo com a identidade da sua marca.',
     'Até 15 produtos' || char(10) || 'Fundo neutro ou lifestyle' || char(10) || '25 imagens tratadas' || char(10) || 'Uso comercial liberado',
     '2 h', 34990, NULL, 1),
    (4, 'Família em Luz', 'Estúdio', 'Memórias que merecem parede',
     'Um encontro tranquilo em estúdio para registrar afeto, risadas e personalidade. O ritmo é conduzido pelas crianças, com espaço de sobra para brincar entre um clique e outro.',
     'Sessão em estúdio de 50 minutos' || char(10) || '15 fotos tratadas' || char(10) || '6 trocas de ambiente' || char(10) || 'Impressão 20x30 inclusa',
     '50 min', 21990, NULL, 0),
    (5, 'Editorial Flash', 'Editorial', 'Moda e beleza com assinatura Flash',
     'Produção completa para editoriais, portfólios e campanhas de moda. Direção criativa, iluminação dedicada e seleção final pensada para contar uma história coerente.',
     'Direção criativa' || char(10) || 'Equipe de beleza parceira' || char(10) || '40 fotos selecionadas' || char(10) || 'Lookbook digital',
     '3 h', 49990, 'Premium', 0),
    (6, 'Mini Ensaio', 'Express', 'Sua próxima foto de perfil',
     'Uma sessão curta e objetiva para atualizar retratos profissionais ou redes sociais. Em menos de uma hora você sai com imagens prontas para publicar.',
     '30 minutos de sessão' || char(10) || '12 fotos tratadas' || char(10) || '2 trocas de roupa' || char(10) || 'Entrega em 48 horas',
     '30 min', 9990, 'Presente', 0);

INSERT INTO vault (key, value) VALUES
    ('flag', 'FLASH{sq1_1nj3ct10n_1s_4n_0p1n10n}');

COMMIT;

PRAGMA user_version = 1;
VACUUM;
