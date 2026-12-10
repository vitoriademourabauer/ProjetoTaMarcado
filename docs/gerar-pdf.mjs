import { spawnSync } from 'node:child_process';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, readdirSync, rmSync, statSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const docsDirectory = dirname(fileURLToPath(import.meta.url));
const projectDirectory = resolve(docsDirectory, '..');
const pdfPath = join(docsDirectory, 'Projeto-TáMarcado-Documentacao-ABNT.pdf');
const htmlPath = join(docsDirectory, 'Projeto-TáMarcado-Documentacao-ABNT.html');
const documentFiles = [
  '01-TAP.md',
  '02-Planejamento.md',
  '03-Testes.md',
  '04-Dicionario-de-Dados.md',
  '05-Manual-de-Instalacao.md',
  '06-Manual-de-Operacao.md',
  '07-Codigo-Fonte-Comentado.md',
  '08-Termo-de-Encerramento.md',
];
const highlightedSourceFiles = [
  {
    path: 'tamarcado-backend/src/main/java/com/tamarcado/App.java',
    explanation: 'Ponto de composição: instancia as implementações JDBC e conecta interfaces, repositórios, serviços e controllers.',
  },
  {
    path: 'tamarcado-backend/src/main/java/com/tamarcado/daos/CompromissoDAO.java',
    explanation: 'Contrato da persistência de compromissos, usado para desacoplar as regras de negócio do JDBC.',
  },
  {
    path: 'tamarcado-backend/src/main/java/com/tamarcado/model/Compromisso.java',
    explanation: 'Modelo que encapsula dados, validações e transições de estado do compromisso.',
  },
  {
    path: 'tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java',
    explanation: 'Camada de serviço com validação de regras e associação do compromisso ao usuário autenticado.',
  },
  {
    path: 'tamarcado-backend/src/main/java/com/tamarcado/errors/ApplicationException.java',
    explanation: 'Exceção específica da aplicação, derivada de RuntimeException, que associa erros a códigos HTTP.',
  },
  {
    path: 'tamarcado-backend/src/test/java/com/tamarcado/model/CompromissoTest.java',
    explanation: 'Testes automatizados das regras de validação e das transições de estado do modelo.',
  },
];

function escapeHtml(value) {
  return value
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function slugify(value) {
  return value
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');
}

function renderInline(value) {
  const codeSpans = [];
  let text = value.replace(/`([^`]+)`/g, (_, code) => {
    const token = `@@CODE${codeSpans.length}@@`;
    codeSpans.push(`<code>${escapeHtml(code)}</code>`);
    return token;
  });

  text = escapeHtml(text);
  text = text.replace(/!\[([^\]]*)\]\(([^)]+)\)/g, (_, alt, source) =>
    `<figure class="diagram"><img src="${escapeHtml(source)}" alt="${escapeHtml(alt)}"><figcaption>Figura — ${escapeHtml(alt)}. Fonte: Elaborado pela equipe (2026).</figcaption></figure>`);
  text = text.replace(/\[([^\]]+)\]\(([^)]+)\)/g, (_, label, target) =>
    `<a href="${target}">${label}</a>`);
  text = text.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
  text = text.replace(/\*([^*]+)\*/g, '<em>$1</em>');
  text = text.replace(/&lt;br\s*\/?&gt;/gi, '<br>');
  text = text.replace(/@@CODE(\d+)@@/g, (_, index) => codeSpans[Number(index)]);
  return text;
}

function splitTableRow(line) {
  return line.trim().replace(/^\|/, '').replace(/\|$/, '').split('|').map(cell => cell.trim());
}

function collectSourceFiles(directory, extensions) {
  return readdirSync(directory, { withFileTypes: true }).flatMap(entry => {
    const entryPath = join(directory, entry.name);
    if (entry.isDirectory()) {
      return collectSourceFiles(entryPath, extensions);
    }
    return extensions.has(entry.name.slice(entry.name.lastIndexOf('.')).toLowerCase())
      ? [entryPath]
      : [];
  });
}

function renderMarkdown(markdown, documentIndex, headingEntries, figureCounter) {
  const lines = markdown.replace(/^\uFEFF/, '').split(/\r?\n/);
  const output = [];
  let index = 0;

  while (index < lines.length) {
    const line = lines[index];
    if (!line.trim()) {
      index += 1;
      continue;
    }

    const fence = line.match(/^```(\w*)\s*$/);
    if (fence) {
      const codeLines = [];
      index += 1;
      while (index < lines.length && !/^```\s*$/.test(lines[index])) {
        codeLines.push(lines[index]);
        index += 1;
      }
      index += 1;
      const language = fence[1] ? ` class="language-${escapeHtml(fence[1])}"` : '';
      output.push(`<pre><code${language}>${escapeHtml(codeLines.join('\n'))}</code></pre>`);
      continue;
    }

    const heading = line.match(/^(#{1,6})\s+(.+?)\s*#*\s*$/);
    if (heading) {
      const level = heading[1].length;
      const title = heading[2].replace(/\*\*/g, '');
      const id = `doc-${documentIndex}-${slugify(title)}`;
      headingEntries.push({ id, level, title });
      output.push(`<h${level} id="${id}">${renderInline(title)}</h${level}>`);
      index += 1;
      continue;
    }

    if (index + 1 < lines.length && /^\s*\|?[\s:|-]+\|?\s*$/.test(lines[index + 1]) && line.includes('|')) {
      const headers = splitTableRow(line);
      index += 2;
      const rows = [];
      while (index < lines.length && lines[index].includes('|') && lines[index].trim()) {
        rows.push(splitTableRow(lines[index]));
        index += 1;
      }
      output.push(`<table><thead><tr>${headers.map(cell => `<th>${renderInline(cell)}</th>`).join('')}</tr></thead><tbody>${rows.map(row =>
        `<tr>${headers.map((_, column) => `<td>${renderInline(row[column] || '')}</td>`).join('')}</tr>`).join('')}</tbody></table>`);
      continue;
    }

    if (/^\s*([-*+]|\d+\.)\s+/.test(line)) {
      const ordered = /^\s*\d+\./.test(line);
      const items = [];
      while (index < lines.length && /^\s*([-*+]|\d+\.)\s+/.test(lines[index])) {
        items.push(lines[index].replace(/^\s*(?:[-*+]|\d+\.)\s+/, ''));
        index += 1;
      }
      const tag = ordered ? 'ol' : 'ul';
      output.push(`<${tag}>${items.map(item => `<li>${renderInline(item)}</li>`).join('')}</${tag}>`);
      continue;
    }

    if (/^\s*([-*_])\s*\1\s*\1\s*$/.test(line)) {
      output.push('<hr>');
      index += 1;
      continue;
    }

    const paragraph = [line.trim()];
    index += 1;
    while (
      index < lines.length
      && lines[index].trim()
      && !/^#{1,6}\s/.test(lines[index])
      && !/^```/.test(lines[index])
      && !/^\s*([-*+]|\d+\.)\s+/.test(lines[index])
      && !(lines[index].includes('|') && index + 1 < lines.length && /^\s*\|?[\s:|-]+\|?\s*$/.test(lines[index + 1]))
    ) {
      paragraph.push(lines[index].trim());
      index += 1;
    }
    const content = renderInline(paragraph.join(' ').replace(/ {2,}/g, ' '));
    if (/^<figure class="diagram">/.test(content)) {
      figureCounter.value += 1;
      output.push(content.replace('Figura —', `Figura ${figureCounter.value} —`));
    } else {
      output.push(`<p>${content}</p>`);
    }
  }

  return output.join('\n');
}

function createTableOfContents(entries, pageNumbers = null) {
  return entries
    .filter(entry => entry.level <= 3 && entry.toc !== false)
    .map(entry => {
      const pageNumber = pageNumbers?.get(entry.id);
      if (pageNumbers && pageNumber === undefined) {
        throw new Error(`Não foi possível localizar a página do item "${entry.title}" no PDF.`);
      }
      const pageLabel = pageNumbers ? escapeHtml(String(pageNumber)) : '000';
      return `<li class="toc-level-${entry.level}"><a class="toc-entry" href="#${entry.id}"><span class="toc-title">${escapeHtml(entry.title)}</span><span class="toc-leader" aria-hidden="true"></span><span class="toc-page">${pageLabel}</span></a></li>`;
    })
    .join('\n');
}

function findEdge() {
  const candidates = [
    process.env.EDGE_PATH,
    'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
    'C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe',
  ].filter(Boolean);
  return candidates.find(candidate => existsSync(candidate));
}

function buildHtml(pageNumbers = null) {
  const headings = [];
  const figureCounter = { value: 0 };
  const documents = documentFiles.map((file, index) => {
    const markdown = readFileSync(join(docsDirectory, file), 'utf8');
    const rendered = renderMarkdown(markdown, index + 1, headings, figureCounter);
    return `<article class="document">${rendered}</article>`;
  });

  const annotatedSourceByPath = new Map(highlightedSourceFiles.map(source => [source.path, source]));
  const sourceRoots = [
    'tamarcado-backend/src/main/java',
    'tamarcado-backend/src/test/java',
    'tamarcado-backend/database/migrations',
    'tamarcado-frontend/src',
  ];
  const discoveredSourcePaths = sourceRoots.flatMap(root => collectSourceFiles(
    join(projectDirectory, root),
    new Set(['.java', '.js', '.jsx', '.css', '.sql']),
  ).map(sourcePath => sourcePath.slice(projectDirectory.length + 1).replaceAll('\\', '/')));
  const sourcePaths = Array.from(new Set([
    ...highlightedSourceFiles.map(source => source.path),
    ...discoveredSourcePaths,
  ])).sort();
  const codeAppendix = sourcePaths.map((sourcePath, index) => {
    const source = annotatedSourceByPath.get(sourcePath);
    const absoluteSourcePath = join(projectDirectory, sourcePath);
    const code = readFileSync(absoluteSourcePath, 'utf8');
    const id = `apendice-codigo-${index + 1}`;
    headings.push({ id, level: 2, title: sourcePath, toc: false });
    const explanation = source?.explanation
      || 'Arquivo-fonte integral da implementação, mantido conforme a versão atual do repositório.';
    return `<section class="source-file"><h2 id="${id}">${escapeHtml(sourcePath)}</h2><p>${escapeHtml(explanation)}</p><pre><code>${escapeHtml(code)}</code></pre></section>`;
  }).join('\n');

  headings.push({ id: 'apendice-video-slides', level: 1, title: 'Apêndice — Apresentação e vídeo demonstrativo' });
  const toc = createTableOfContents(headings, pageNumbers);
  const documentsHtml = documents.join('\n');
  const html = `<!doctype html>
<html lang="pt-BR">
<head>
  <meta charset="utf-8">
  <title>TáMarcado! — Documentação acadêmica</title>
  <style>
    @page {
      size: A4;
      margin: 3cm 2cm 2cm 3cm;
      @top-right {
        content: counter(page);
        font-family: "Times New Roman", serif;
        font-size: 10pt;
      }
    }
    @page cover {
      @top-right { content: none; }
    }
    @page titlepage {
      @top-right { content: none; }
    }
    @page contents {
      @top-right { content: none; }
    }
    * { box-sizing: border-box; }
    html { color: #111; font-family: "Times New Roman", Times, serif; font-size: 12pt; }
    body { margin: 0; line-height: 1.5; text-align: justify; }
    p { margin: 0 0 0.45em; text-indent: 1.5cm; orphans: 3; widows: 3; }
    a { color: inherit; text-decoration: none; }
    .cover, .titlepage, .contents { page-break-after: always; }
    .cover { page: cover; min-height: 23cm; display: flex; flex-direction: column; justify-content: space-between; text-align: center; }
    .cover p, .titlepage p { text-indent: 0; }
    .institution { margin-top: 0.4cm; font-weight: bold; text-transform: uppercase; }
    .authors { margin-top: 2cm; text-transform: uppercase; }
    .cover-title { margin: 3.2cm 0; font-size: 16pt; font-weight: bold; text-transform: uppercase; }
    .cover-place { margin-bottom: 0.4cm; }
    .titlepage { page: titlepage; min-height: 23cm; position: relative; text-align: center; }
    .titlepage .authors { margin-top: 0; }
    .titlepage .title { margin: 2.4cm 0 1.6cm; font-size: 16pt; font-weight: bold; text-transform: uppercase; }
    .titlepage .description { width: 8cm; margin: 0 0 0 auto; text-align: justify; text-indent: 0; }
    .titlepage .advisor { margin-top: 0.7cm; text-align: left; }
    .titlepage .place { position: absolute; bottom: 0.8cm; left: 0; right: 0; text-align: center; }
    .contents { page: contents; }
    .contents h1 { margin: 0 0 1cm; text-align: center; font-size: 14pt; text-transform: uppercase; }
    .contents ul { list-style: none; margin: 0; padding: 0; }
    .contents li { margin: 0.12cm 0; }
    .toc-entry { display: flex; align-items: baseline; gap: 0.12cm; }
    .toc-title { flex: 0 1 auto; }
    .toc-leader { flex: 1 1 auto; min-width: 0.2cm; border-bottom: 0.5pt dotted #777; }
    .toc-page { min-width: 3ch; text-align: right; white-space: nowrap; font-variant-numeric: tabular-nums; }
    .toc-level-2 { padding-left: 0.8cm; }
    .toc-level-3 { padding-left: 1.6cm; font-size: 11pt; }
    .document { page-break-before: always; }
    .document:first-of-type { page-break-before: auto; }
    h1 { margin: 0 0 0.8cm; font-size: 14pt; line-height: 1.3; text-align: left; text-transform: uppercase; page-break-after: avoid; }
    h2 { margin: 0.7cm 0 0.35cm; font-size: 12pt; line-height: 1.3; text-align: left; page-break-after: avoid; }
    h3, h4, h5, h6 { margin: 0.5cm 0 0.25cm; font-size: 12pt; text-align: left; page-break-after: avoid; }
    table { width: 100%; margin: 0.35cm 0 0.5cm; border-collapse: collapse; font-size: 9pt; line-height: 1.25; page-break-inside: auto; }
    thead { display: table-header-group; }
    tr { page-break-inside: avoid; }
    th, td { padding: 0.12cm 0.16cm; border: 0.5pt solid #555; vertical-align: top; overflow-wrap: anywhere; }
    th { text-align: left; font-weight: bold; }
    ul, ol { margin: 0.1cm 0 0.45cm; padding-left: 1.1cm; }
    li { margin: 0.08cm 0; }
    li p { text-indent: 0; }
    pre { margin: 0.3cm 0 0.55cm; padding: 0.2cm; border: 0.5pt solid #aaa; white-space: pre-wrap; overflow-wrap: anywhere; font-family: "Courier New", monospace; font-size: 8pt; line-height: 1.2; text-align: left; }
    pre code { font-family: inherit; }
    code { font-family: "Courier New", monospace; font-size: 0.88em; }
    .diagram { margin: 0.35cm auto 0.6cm; text-align: center; page-break-inside: avoid; }
    .diagram img { display: block; width: 100%; max-width: 100%; max-height: 20cm; margin: 0 auto; object-fit: contain; }
    .diagram figcaption { margin-top: 0.2cm; font-size: 10pt; text-align: center; }
    .source-file { page-break-before: always; }
    .source-file p { text-indent: 0; }
    .video-note { page-break-before: always; }
    .video-note ul { margin-top: 0.3cm; }
    .end-note { margin-top: 1cm; font-style: italic; }
    @media screen {
      body { max-width: 21cm; margin: 1cm auto; padding: 2cm 2cm 2cm 3cm; box-shadow: 0 0 0.5cm #bbb; }
    }
  </style>
</head>
<body>
  <section class="cover">
    <div>
      <p class="institution">Instituto Federal do Paraná — IFPR</p>
      <p>Tecnologia em Análise e Desenvolvimento de Sistemas</p>
      <p class="authors">Emilly Crisanto · Emylly Januzzi · Melissa Dias · Vitória Bauer<br>Equipe VitalTech Labs</p>
    </div>
    <p class="cover-title">TáMarcado!<br>Documentação do ciclo de desenvolvimento de software</p>
    <div><p class="cover-place">Paranaguá — PR</p><p>2026</p></div>
  </section>
  <section class="titlepage">
    <p class="authors">Emilly Crisanto · Emylly Januzzi · Melissa Dias · Vitória Bauer</p>
    <p class="title">TáMarcado!<br>Documentação do ciclo de desenvolvimento de software</p>
    <p class="description">Documentação apresentada à disciplina de Projeto Orientado a Objetos do curso de Tecnologia em Análise e Desenvolvimento de Sistemas do Instituto Federal do Paraná, como parte dos requisitos de avaliação do projeto acadêmico.</p>
    <p class="advisor">Professor: Carlos Magno Nunes</p>
    <p class="place">Paranaguá — PR<br>2026</p>
  </section>
  <nav class="contents" aria-label="Sumário">
    <h1>Sumário</h1>
    <ul>${toc}</ul>
  </nav>
  <main>
    ${documentsHtml}
    <article class="document">
      <h1>Apêndice — Código-fonte comentado</h1>
      <p>Este apêndice reúne os arquivos-fonte Java do back-end e dos testes, os scripts SQL de migração e os arquivos JavaScript, JSX e CSS do front-end. Os comentários e as explicações dos documentos anteriores destacam decisões relevantes de projeto; os arquivos abaixo preservam o código integral do repositório.</p>
      ${codeAppendix}
    </article>
    <article class="document video-note">
      <h1 id="apendice-video-slides">Apêndice — Apresentação e vídeo demonstrativo</h1>
      <p>A apresentação de slides e o vídeo demonstrativo do sistema acompanham este relatório no repositório, em <code>apresentacao/</code>. O vídeo não é incorporado ao PDF estático; deve ser reproduzido como arquivo separado durante a apresentação em sala.</p>
      <ul>
        <li>Apresentação: <code>apresentacao/index.html</code>.</li>
        <li>Vídeo demonstrativo: <code>apresentacao/video-tamarcado.mp4</code>.</li>
      </ul>
      <p class="end-note">O termo de encerramento registra o aceite acadêmico do projeto e mantém documentadas as ressalvas técnicas verificadas durante os testes.</p>
    </article>
  </main>
</body>
</html>`;
  return html;
}

function printPdf(edge) {
  const temporaryProfile = mkdtempSync(join(tmpdir(), 'tamarcado-pdf-'));
  try {
    const result = spawnSync(edge, [
      '--headless',
      '--disable-gpu',
      '--no-first-run',
      '--disable-extensions',
      '--no-pdf-header-footer',
      `--user-data-dir=${temporaryProfile}`,
      `--print-to-pdf=${pdfPath}`,
      pathToFileURL(htmlPath).href,
    ], { encoding: 'utf8', windowsHide: true, timeout: 120000 });

    if (result.error) {
      throw result.error;
    }
    if (result.status !== 0) {
      throw new Error(`Edge falhou ao gerar o PDF: ${result.stderr || result.stdout || `código ${result.status}`}`);
    }
    if (!existsSync(pdfPath) || statSync(pdfPath).size < 5000) {
      throw new Error('O PDF não foi criado corretamente.');
    }
    const signature = readFileSync(pdfPath).subarray(0, 5).toString('ascii');
    if (signature !== '%PDF-') {
      throw new Error('O arquivo gerado não possui uma assinatura PDF válida.');
    }
  } finally {
    rmSync(temporaryProfile, { recursive: true, force: true });
  }
}

function getPdfPageNumbers() {
  const pdf = readFileSync(pdfPath).toString('latin1');
  const catalogMatch = pdf.match(/(\d+)\s+0\s+obj\s*<<\/Type\s*\/Catalog/);
  if (!catalogMatch) {
    throw new Error('Não foi possível localizar o catálogo do PDF para montar o sumário.');
  }

  function getObjectBody(objectId) {
    const objectPattern = new RegExp(`(?:^|\\n)${objectId}\\s+0\\s+obj(?:\\r?\\n|\\s)`);
    const match = objectPattern.exec(pdf);
    if (!match) {
      throw new Error(`Não foi possível localizar o objeto PDF ${objectId}.`);
    }

    const bodyStart = match.index + match[0].length;
    const bodyEnd = pdf.indexOf('endobj', bodyStart);
    if (bodyEnd < 0) {
      throw new Error(`O objeto PDF ${objectId} está incompleto.`);
    }
    return pdf.slice(bodyStart, bodyEnd);
  }

  const catalog = getObjectBody(Number(catalogMatch[1]));
  const pagesRootMatch = catalog.match(/\/Pages\s+(\d+)\s+0\s+R/);
  const destinationsMatch = catalog.match(/\/Dests\s+(\d+)\s+0\s+R/);
  if (!pagesRootMatch || !destinationsMatch) {
    throw new Error('O PDF não contém a árvore de páginas ou os destinos do sumário.');
  }

  const pageObjectIds = [];
  function collectPages(objectId) {
    const body = getObjectBody(objectId);
    if (/\/Type\s*\/Page\b/.test(body)) {
      pageObjectIds.push(objectId);
      return;
    }

    const kidsMatch = body.match(/\/Kids\s*\[([^\]]*)\]/);
    if (!kidsMatch) {
      throw new Error(`Não foi possível ler as páginas filhas do objeto PDF ${objectId}.`);
    }
    for (const match of kidsMatch[1].matchAll(/(\d+)\s+0\s+R/g)) {
      collectPages(Number(match[1]));
    }
  }

  collectPages(Number(pagesRootMatch[1]));
  const pageNumbersByObject = new Map(pageObjectIds.map((objectId, index) => [objectId, index + 1]));
  const destinations = getObjectBody(Number(destinationsMatch[1]));
  const pageNumbers = new Map();
  for (const match of destinations.matchAll(/\/([A-Za-z][A-Za-z0-9_-]*)\s+\[\s*(\d+)\s+0\s+R/g)) {
    const pageNumber = pageNumbersByObject.get(Number(match[2]));
    if (pageNumber !== undefined) {
      pageNumbers.set(match[1], pageNumber);
    }
  }
  if (pageNumbers.size === 0) {
    throw new Error('O PDF não contém destinos de seção para preencher o sumário.');
  }
  return pageNumbers;
}

function haveSamePageNumbers(first, second) {
  return first.size === second.size
    && Array.from(first).every(([id, page]) => second.get(id) === page);
}

function generatePdf() {
  const edge = findEdge();
  if (!edge) {
    throw new Error('Microsoft Edge não foi localizado. Defina EDGE_PATH com o caminho de msedge.exe.');
  }

  let pageNumbers = null;
  for (let attempt = 0; attempt < 3; attempt += 1) {
    writeFileSync(htmlPath, buildHtml(pageNumbers), 'utf8');
    printPdf(edge);

    const renderedPageNumbers = getPdfPageNumbers();
    if (pageNumbers && haveSamePageNumbers(pageNumbers, renderedPageNumbers)) {
      console.log(`PDF gerado: ${pdfPath}`);
      console.log(`HTML-fonte gerado: ${htmlPath}`);
      return;
    }
    pageNumbers = renderedPageNumbers;
  }

  throw new Error('A paginação do sumário não estabilizou após três gerações do PDF.');
}

mkdirSync(docsDirectory, { recursive: true });
generatePdf();
