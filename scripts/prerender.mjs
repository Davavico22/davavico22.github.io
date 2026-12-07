// Inserta el HTML de cada contenido.md dentro de su página de tutorial y regenera sitemap.xml.
// Uso, desde la raíz del repositorio: node scripts/prerender.mjs
// Ejecútalo cada vez que cambies un contenido.md o añadas una página. No necesita instalar nada.
import { createRequire } from 'node:module';
import { readFileSync, writeFileSync, readdirSync, existsSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const require = createRequire(import.meta.url);
const { marked } = require(join(root, 'js/vendor/marked.umd.js'));
const SITE = 'https://davavico.es/';
const START = '<!-- contenido:inicio -->';
const END = '<!-- contenido:fin -->';

marked.setOptions({ gfm: true, breaks: false });

const tutorialsDir = join(root, 'tutoriales');
const guides = readdirSync(tutorialsDir, { withFileTypes: true })
    .filter((entry) => entry.isDirectory() && existsSync(join(tutorialsDir, entry.name, 'index.html')))
    .map((entry) => entry.name)
    .sort();

let changed = 0;
for (const guide of guides) {
    const pagePath = join(tutorialsDir, guide, 'index.html');
    const original = readFileSync(pagePath, 'utf8');
    const eol = original.includes('\r\n') ? '\r\n' : '\n';
    const page = original.replace(/\r\n/g, '\n');
    const source = page.match(/<article[^>]*data-source="([^"]+)"/)?.[1];
    if (!source) continue;

    const markdown = readFileSync(join(tutorialsDir, guide, source), 'utf8');
    let html = marked.parse(markdown).replace(/<h1[^>]*>[\s\S]*?<\/h1>\n?/, '');
    if (/data-strip-heading-numbers="true"/.test(page)) {
        html = html.replace(/(<h2[^>]*>)\d+[.:]\s+/g, '$1');
    }

    const indent = '                ';
    const block = `${START}\n${html.trim()}\n${indent}${END}`;
    let next;
    if (page.includes(START)) {
        next = page.replace(new RegExp(`${START}[\\s\\S]*?${END}`), () => block);
    } else {
        next = page.replace(/(<article[^>]*>)\s*<p class="loading">[\s\S]*?<\/p>\s*(<\/article>)/,
            (_, open, close) => `${open}\n${indent}${block}\n            ${close}`);
    }
    next = next.replace(/(<article[^>]*?)\s*aria-busy="true"/, '$1')
        .replace(/(<article(?![^>]*data-prerendered)[^>]*?)>/, '$1 data-prerendered="true">');

    if (next !== page) {
        writeFileSync(pagePath, next.replace(/\n/g, eol));
        changed++;
    }
}

const urls = ['', 'tutoriales/', ...guides.map((guide) => `tutoriales/${guide}/`)];
const sitemap = '<?xml version="1.0" encoding="UTF-8"?>\n'
    + '<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n'
    + urls.map((path) => `  <url><loc>${SITE}${path}</loc></url>`).join('\n')
    + '\n</urlset>\n';
writeFileSync(join(root, 'sitemap.xml'), sitemap);

console.log(`Guías actualizadas: ${changed} de ${guides.length}. sitemap.xml con ${urls.length} direcciones.`);
