// Assignment 3 service. See ../AI_ASSISTANCE.md for authorship and verification.
import { createServer } from 'node:http';
import { mkdirSync, readFileSync, renameSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const advice = {
  GAMING: [
    'Thử đến gần router hơn và đo lại trước khi vào trận.',
    'So sánh một chỗ ngồi khác cùng mạng rồi thử trong trò chơi.',
    'Thử một trận ngắn để kiểm tra độ trễ tới máy chủ trò chơi.'
  ],
  STUDY_DOWNLOAD: [
    'Thử chỗ ít vật cản hơn rồi đo lại trước khi tải tệp lớn.',
    'So sánh thêm một chỗ ngồi và kiểm tra với một tệp nhỏ.',
    'Có thể thử tải một tệp nhỏ trước khi tải tài liệu lớn.'
  ],
  VIDEO_CALL: [
    'Thử đến gần router hơn. Nếu phải gọi ngay, ưu tiên chế độ chỉ âm thanh.',
    'Thử cuộc gọi ngắn và kiểm tra âm thanh trước khi bật camera.',
    'Có thể dùng chỗ này cho cuộc gọi thử trước buổi học.'
  ]
};
const events = ['started', 'completed', 'degraded', 'failed', 'cancelled'];
const categories = Object.keys(advice);
const dayMs = 86_400_000;

function readCounters(file, today) {
  try {
    const data = JSON.parse(readFileSync(file, 'utf8'));
    return Object.fromEntries(Object.entries(data).filter(([date]) => date >= today));
  } catch (error) {
    if (error.code === 'ENOENT') return {};
    throw error;
  }
}

function saveEvent(file, day, cutoff, key) {
  const days = readCounters(file, cutoff);
  const counts = days[day] ?? {};
  counts[key] = (counts[key] ?? 0) + 1;
  days[day] = counts;
  mkdirSync(dirname(file), { recursive: true });
  writeFileSync(`${file}.tmp`, JSON.stringify(days));
  renameSync(`${file}.tmp`, file);
}

async function readEvent(request) {
  const chunks = [];
  let size = 0;
  for await (const chunk of request) {
    size += chunk.length;
    if (size > 1024) return null;
    chunks.push(chunk);
  }
  try {
    const data = JSON.parse(Buffer.concat(chunks).toString('utf8'));
    if (data && Object.keys(data).length === 2 &&
        events.includes(data.event) && categories.includes(data.category)) {
      return data;
    }
  } catch (error) {
    if (!(error instanceof SyntaxError)) throw error;
  }
  return null;
}

export function createWloServer({ dataFile, metricsToken }) {
  let requestMinute;
  let eventsThisMinute = 0;
  return createServer(async (request, response) => {
    const respond = (status, body, type = 'application/json; charset=utf-8') => {
      response.writeHead(status, {
        'content-type': type,
        'cache-control': 'no-store',
        'x-content-type-options': 'nosniff'
      });
      response.end(typeof body === 'string' ? body : JSON.stringify(body));
    };
    try {
      const url = new URL(request.url, 'http://localhost');
      const now = new Date();
      const day = now.toISOString().slice(0, 10);
      const cutoff = new Date(now.getTime() - 29 * dayMs).toISOString().slice(0, 10);
      if (request.method === 'GET' && url.pathname === '/health') {
        return respond(200, { status: 'ok', api: 1 });
      }
      if (request.method === 'GET' && url.pathname === '/v1/advice') {
        const category = url.searchParams.get('category');
        const rawScore = url.searchParams.get('score') ?? '';
        if (!categories.includes(category) || !/^(100|[1-9]?[0-9])$/.test(rawScore)) {
          return respond(400, { error: 'invalid_advice_query' });
        }
        const score = Number(rawScore);
        const band = score < 60 ? 0 : score < 80 ? 1 : 2;
        return respond(200, { advice: advice[category][band], revision: 1 });
      }
      if (request.method === 'POST' && url.pathname === '/v1/events') {
        const minute = Math.floor(now.getTime() / 60_000);
        if (minute !== requestMinute) {
          requestMinute = minute;
          eventsThisMinute = 0;
        }
        if (++eventsThisMinute > 120) return respond(429, { error: 'rate_limited' });
        if (!request.headers['content-type']?.startsWith('application/json')) {
          return respond(415, { error: 'json_required' });
        }
        if (Number(request.headers['content-length']) > 1024) {
          return respond(413, { error: 'event_too_large' });
        }
        const data = await readEvent(request);
        if (!data) return respond(400, { error: 'invalid_event' });
        saveEvent(dataFile, day, cutoff, `${data.event}:${data.category}`);
        return respond(204, '');
      }
      if (request.method === 'GET' && ['/metrics', '/v1/summary'].includes(url.pathname)) {
        if (!metricsToken || request.headers.authorization !== `Bearer ${metricsToken}`) {
          return respond(401, { error: 'unauthorized' });
        }
        const days = readCounters(dataFile, cutoff);
        if (url.pathname === '/v1/summary') return respond(200, { days });
        const lines = [
          '# HELP wlo_benchmark_events_today Benchmark events received for the current UTC day.',
          '# TYPE wlo_benchmark_events_today gauge'
        ];
        const today = days[day] ?? {};
        for (const event of events) {
          for (const category of categories) {
            lines.push(`wlo_benchmark_events_today{event="${event}",category="${category}"} ${today[`${event}:${category}`] ?? 0}`);
          }
        }
        return respond(200, lines.join('\n') + '\n', 'text/plain; version=0.0.4; charset=utf-8');
      }
      return respond(404, { error: 'not_found' });
    } catch {
      if (!response.headersSent) respond(500, { error: 'service_unavailable' });
    }
  });
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const server = createWloServer({
    dataFile: resolve(process.env.WLO_DATA_FILE || 'data/events.json'),
    metricsToken: process.env.WLO_METRICS_TOKEN
  });
  const port = Number(process.env.PORT || 8080);
  server.listen(port, process.env.WLO_HOST || '127.0.0.1', () => {
    console.log(`WLO API listening on port ${port}`);
  });
}
