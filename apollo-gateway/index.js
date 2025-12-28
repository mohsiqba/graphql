const { ApolloServer } = require('@apollo/server');
const { startStandaloneServer } = require('@apollo/server/standalone');
const { ApolloGateway, IntrospectAndCompose } = require('@apollo/gateway');

// Configure subgraph URLs
const CATALOG_URL = process.env.CATALOG_URL || 'http://localhost:8081/graphql';
const USER_URL = process.env.USER_URL || 'http://localhost:8082/graphql';
const ORDER_URL = process.env.ORDER_URL || 'http://localhost:8083/graphql';

async function startGateway() {
  console.log('🚀 Starting Apollo Gateway...');
  console.log('📦 Catalog Service:', CATALOG_URL);
  console.log('👤 User Service:', USER_URL);
  console.log('🛒 Order Service:', ORDER_URL);

  // Create the gateway with IntrospectAndCompose
  // This will automatically introspect subgraph schemas
  const gateway = new ApolloGateway({
    supergraphSdl: new IntrospectAndCompose({
      subgraphs: [
        { name: 'catalog', url: CATALOG_URL },
        { name: 'user', url: USER_URL },
        { name: 'order', url: ORDER_URL },
      ],
      // Poll for schema changes every 30 seconds
      pollIntervalInMs: 30000,
    }),
  });

  // Create Apollo Server with the gateway
  const server = new ApolloServer({
    gateway,
    // Disable subscriptions (not supported in gateway mode)
    subscriptions: false,
    // Enable introspection for development
    introspection: true,
  });

  // Start the server
  const { url } = await startStandaloneServer(server, {
    listen: { port: 4000 },
  });

  console.log(`\n✅ Apollo Gateway ready at ${url}`);
  console.log('📊 Open Apollo Sandbox at http://localhost:4000\n');
}

startGateway().catch((error) => {
  console.error('❌ Failed to start gateway:', error);
  process.exit(1);
});
