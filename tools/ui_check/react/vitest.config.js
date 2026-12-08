import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vitest/config';

const here = (p) => fileURLToPath(new URL(p, import.meta.url));

export default defineConfig({
  esbuild: { jsx: 'automatic' },
  // Components live in composeApp/solutions/react, outside this package, so
  // point their `react` imports at this package's copy.
  resolve: {
    alias: [
      { find: /^react$/, replacement: here('./node_modules/react/index.js') },
      { find: /^react\/jsx-runtime$/, replacement: here('./node_modules/react/jsx-runtime.js') },
      { find: /^react\/jsx-dev-runtime$/, replacement: here('./node_modules/react/jsx-dev-runtime.js') },
    ],
  },
  server: { fs: { allow: [here('../../..')] } },
  test: { environment: 'jsdom', include: ['*.test.jsx'] },
});
