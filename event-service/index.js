// ============================================================
//  event-service : Web service REST avec Node.js / Express
//  (autre framework que Spring Boot)
//  - CRUD des événements du campus en JSON
//  - s'enregistre dans Eureka => accessible via la Gateway
//  - expose /metrics pour Prometheus
// ============================================================
const express = require('express');
const { Eureka } = require('eureka-js-client');
const promClient = require('prom-client');

const PORT = process.env.PORT || 8085;
const HOST = process.env.HOST || 'localhost';            // nom du conteneur dans Docker
const EUREKA_HOST = process.env.EUREKA_HOST || 'localhost';
const EUREKA_PORT = process.env.EUREKA_PORT || 8761;

const app = express();
app.use(express.json()); // lire le JSON des requêtes

// ---------- Données (en mémoire) ----------
let events = [
  { id: 1, title: 'Journée portes ouvertes', date: '2026-12-05', location: 'Amphi 1' },
  { id: 2, title: 'Hackathon SOA', date: '2026-12-12', location: 'Labo Info B202' },
];
let nextId = 3;

// ---------- Routes REST ----------
app.get('/api/events', (req, res) => {
  res.json(events);
});

app.get('/api/events/:id', (req, res) => {
  const event = events.find(e => e.id === Number(req.params.id));
  if (!event) return res.status(404).json({ error: 'Événement introuvable' });
  res.json(event);
});

app.post('/api/events', (req, res) => {
  const { title, date, location } = req.body;
  if (!title || !date) return res.status(400).json({ error: 'title et date sont obligatoires' });
  const event = { id: nextId++, title, date, location };
  events.push(event);
  res.status(201).json(event);
});

app.put('/api/events/:id', (req, res) => {
  const event = events.find(e => e.id === Number(req.params.id));
  if (!event) return res.status(404).json({ error: 'Événement introuvable' });
  Object.assign(event, req.body, { id: event.id });
  res.json(event);
});

app.delete('/api/events/:id', (req, res) => {
  events = events.filter(e => e.id !== Number(req.params.id));
  res.status(204).send();
});

// ---------- Santé + métriques Prometheus ----------
app.get('/health', (req, res) => res.json({ status: 'UP' }));

promClient.collectDefaultMetrics({ labels: { application: 'event-service' } });
app.get('/metrics', async (req, res) => {
  res.set('Content-Type', promClient.register.contentType);
  res.end(await promClient.register.metrics());
});

// ---------- Démarrage + enregistrement Eureka ----------
app.listen(PORT, () => {
  console.log(`event-service démarré sur le port ${PORT}`);

  const eurekaClient = new Eureka({
    instance: {
      app: 'event-service',
      instanceId: `${HOST}:event-service:${PORT}`,
      hostName: HOST,
      ipAddr: HOST,
      vipAddress: 'event-service',
      port: { $: PORT, '@enabled': true },
      statusPageUrl: `http://${HOST}:${PORT}/health`,
      healthCheckUrl: `http://${HOST}:${PORT}/health`,
      dataCenterInfo: {
        '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',
        name: 'MyOwn',
      },
    },
    eureka: {
      host: EUREKA_HOST,
      port: EUREKA_PORT,
      servicePath: '/eureka/apps/',
      maxRetries: 20,
      requestRetryDelay: 3000,
    },
  });

  eurekaClient.start(error => {
    if (error) console.log('Erreur Eureka :', error.message);
    else console.log('event-service enregistré dans Eureka');
  });
});
