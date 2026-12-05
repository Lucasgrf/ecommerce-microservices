import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const openApiDir = __dirname;
const assetsDir = path.resolve(__dirname, '..', 'assets');
const port = Number(process.env.PORT || 3000);

const mimeTypes = {
  '.html': 'text/html; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.png': 'image/png',
  '.gif': 'image/gif',
};

function resolveFile(urlPath) {
  const cleanPath = (urlPath || '/').split('?')[0];
  if (cleanPath === '/' || cleanPath === '/index.html') {
    return path.join(openApiDir, 'index.html');
  }
  if (cleanPath === '/microservices.svg' || cleanPath === '/docs/assets/microservices.svg') {
    return path.join(assetsDir, 'microservices.svg');
  }
  const safeName = path.basename(cleanPath);
  const candidate = path.join(openApiDir, safeName);
  if (fs.existsSync(candidate) && fs.statSync(candidate).isFile()) {
    return candidate;
  }
  const assetCandidate = path.join(assetsDir, safeName);
  if (fs.existsSync(assetCandidate) && fs.statSync(assetCandidate).isFile()) {
    return assetCandidate;
  }
  return null;
}

const server = http.createServer((req, res) => {
  const filePath = resolveFile(req.url);
  if (!filePath) {
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Not found');
    return;
  }
  const ext = path.extname(filePath).toLowerCase();
  res.writeHead(200, {
    'Content-Type': mimeTypes[ext] || 'application/octet-stream',
    'Cache-Control': 'no-cache',
  });
  fs.createReadStream(filePath).pipe(res);
});

server.listen(port, '0.0.0.0', () => {
  console.log(`Static OpenAPI Docs preview running on http://0.0.0.0:${port}`);
});
