const jsonServer = require('json-server');
const server = jsonServer.create();
const router = jsonServer.router('db.json');
const middlewares = jsonServer.defaults();

// Set default middlewares (logger, static, cors and no-cache)
server.use(middlewares);

// Add custom routes before JSON Server router
server.use(jsonServer.rewriter(require('./routes.json')));

// Custom middleware - Add delay to simulate network latency
server.use((req, res, next) => {
  setTimeout(next, 500); // 500ms delay
});

// Custom middleware - Add authentication check (example)
server.use((req, res, next) => {
  if (req.method === 'POST' || req.method === 'PUT' || req.method === 'DELETE') {
    const authHeader = req.headers.authorization;
    if (!authHeader) {
      return res.status(401).json({ error: 'Authentication required' });
    }
  }
  next();
});

// Custom endpoint - Login
server.post('/api/login', (req, res) => {
  const { email, password } = req.body;
  
  if (email && password) {
    res.json({
      token: 'mock-jwt-token-' + Date.now(),
      user: {
        id: 1,
        email: email,
        name: 'Mock User'
      }
    });
  } else {
    res.status(400).json({ error: 'Email and password required' });
  }
});

// Custom endpoint - Health check
server.get('/api/health', (req, res) => {
  res.json({
    status: 'ok',
    timestamp: new Date().toISOString(),
    uptime: process.uptime()
  });
});

// Custom endpoint - Healthcheck (alternative endpoint)
server.get('/healthcheck', (req, res) => {
  res.json({
    status: 'ok',
    timestamp: new Date().toISOString(),
    uptime: process.uptime(),
    service: 'mock-server'
  });
});

// Use default router
server.use(router);

// Start server
const PORT = process.env.PORT || 18083;
server.listen(PORT, () => {
  console.log(`Mock Server is running on http://localhost:${PORT}`);
  console.log(`Resources available at:`);
  console.log(`  - http://localhost:${PORT}/users`);
  console.log(`  - http://localhost:${PORT}/posts`);
  console.log(`  - http://localhost:${PORT}/comments`);
  console.log(`  - http://localhost:${PORT}/products`);
  console.log(`\nCustom endpoints:`);
  console.log(`  - POST http://localhost:${PORT}/api/login`);
  console.log(`  - GET  http://localhost:${PORT}/api/health`);
  console.log(`  - GET  http://localhost:${PORT}/healthcheck`);
});
