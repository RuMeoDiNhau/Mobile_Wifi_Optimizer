import assert from 'node:assert/strict';
import { once } from 'node:events';
import { mkdtemp, readFile, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { createWloServer } from './server.mjs';

async function fixture(t) {
  const folder = await mkdtemp(join(tmpdir(), 'wlo-api-'));
  const dataFile = join(folder, 'events.json');
  const server = createWloServer({ dataFile, metricsToken: 'test-only' });
  server.listen(0, '127.0.0.1');
  await once(server, 'listening');
  t.after(async () => {
    await new Promise((resolve) => server.close(resolve));
    await rm(folder, { recursive: true, force: true });
  });
  return {
    get: (path, options) => fetch(`http://127.0.0.1:${server.address().port}${path}`, options),
    dataFile
  };
}

test('advice depends on the need and score, with strict query validation', async (t) => {
  const { get } = await fixture(t);
  assert.equal((await get('/health')).status, 200);
  const low = await (await get('/v1/advice?category=GAMING&score=25')).json();
  const high = await (await get('/v1/advice?category=GAMING&score=80')).json();
  const call = await (await get('/v1/advice?category=VIDEO_CALL&score=80')).json();
  assert.notEqual(low.advice, high.advice);
  assert.notEqual(call.advice, high.advice);
  for (const query of ['score=', 'score=80.5', 'score=101', 'score=-1']) {
    assert.equal((await get(`/v1/advice?category=GAMING&${query}`)).status, 400);
  }
  assert.equal((await get('/v1/advice?category=OTHER&score=50')).status, 400);
});

test('only allowed fields are aggregated, summary and Prometheus need authorization', async (t) => {
  const { get, dataFile } = await fixture(t);
  const event = (body) => get('/v1/events', {
    method: 'POST', headers: { 'content-type': 'application/json' },
    body: JSON.stringify(body)
  });
  assert.equal((await event({ event: 'started', category: 'GAMING', ssid: 'private' })).status, 400);
  assert.equal((await event({ event: 'other', category: 'GAMING' })).status, 400);
  await Promise.all(['started', 'started', 'completed', 'degraded'].map(async (name) => {
    assert.equal((await event({ event: name, category: 'GAMING' })).status, 204);
  }));
  assert.equal((await get('/v1/summary')).status, 401);
  assert.equal((await get('/metrics')).status, 401);
  const auth = { headers: { authorization: 'Bearer test-only' } };
  const data = await (await get('/v1/summary', auth)).json();
  assert.deepEqual(Object.values(data.days)[0], {
    'started:GAMING': 2, 'completed:GAMING': 1, 'degraded:GAMING': 1
  });
  assert.doesNotMatch(await readFile(dataFile, 'utf8'), /private|ssid/);
  const metrics = await (await get('/metrics', auth)).text();
  assert.match(metrics, /wlo_benchmark_events_today\{event="started",category="GAMING"\} 2/);
});
