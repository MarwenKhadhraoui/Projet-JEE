// Assemble la variante de démonstration compilée par Angular, sans dépendance réseau.
import { readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';
const root = 'dist/demo/browser';
const read = (path) => readFileSync(join(root, path), 'utf8');
const data = (path) => {
  const mime = path.endsWith('.woff2') ? 'font/woff2' : 'image/svg+xml';
  return 'data:' + mime + ';base64,' + readFileSync(join(root, path)).toString('base64');
};
let html = read('index.html')
  .replace(/<base [^>]*>/, '')
  .replace('href="marque.svg"', 'href="' + data('marque.svg') + '"');
html = html.replace(/<link rel="stylesheet" href="([^"]+)">/g, (_, path) => {
  const css = read(path).replace(
    /url\(["']?(?:\.\/)?(media\/[^"')]+)["']?\)/g,
    (_, asset) => 'url(' + data(asset) + ')',
  );
  return '<style>' + css + '</style>';
});
html = html.replace(
  /<script src="([^"]+)" type="module"><\/script>/g,
  (_, path) => '<script type="module">' + read(path).replace(/<\/script/gi, '<\\/script') + '</script>',
);
const licenses = [
  'dist/demo/3rdpartylicenses.txt',
  'node_modules/@fontsource-variable/dm-sans/LICENSE',
  'node_modules/@fontsource-variable/playfair-display/LICENSE',
  'node_modules/@lucide/angular/LICENSE',
]
  .map((f) => readFileSync(f, 'utf8'))
  .join('\n')
  .replaceAll('--', '- -');
if (/<(?:script|link) [^>]*(?:src|href)="(?!data:)/.test(html) || html.includes('url("./media/'))
  throw Error('Ressource non intégrée');
writeFileSync('dist/Rivage-Demo.html', html + '\n<!--\n' + licenses + '\n-->');
