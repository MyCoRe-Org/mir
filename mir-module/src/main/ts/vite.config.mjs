import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import externalGlobals from 'rollup-plugin-external-globals';
import eslint from 'vite-plugin-eslint';

export default defineConfig({
  plugins: [
    vue(),
    eslint(),
    externalGlobals({
      bootstrap: 'window.bootstrap',
    }),
  ],
  build: {
    rollupOptions: {
      input: {
        'editor-alias': 'src/editor/alias/entry.ts',
        'editor-name': 'src/editor/name/entry.ts',
        'editor-person-search': 'src/editor/person-search/entry.ts',
        'editor-project': 'src/editor/project/entry.ts',
        'editor-tools': 'src/editor/tools/entry.ts',
        'orcid-user': 'src/orcid-user.ts',
        'orcid-result-list': 'src/orcid-result-list.ts',
        'orcid-metadata': 'src/orcid-metadata.ts',
        'orcid-basket': 'src/orcid-basket.ts',
      },
      output: {
        entryFileNames: '[name].js',
        chunkFileNames: '[name].[hash].js',
        assetFileNames: '[name].[ext]',
        dir: '../../../target/classes/META-INF/resources/js/mir',
      },
    },
  },
  test: {
    environment: 'jsdom',
  },
});
