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
        'editor-alias': './ts/editor/alias/entry.ts',
        'editor-name': './ts/editor/name/entry.ts',
        'editor-person-search': './vue/person-search/entry.ts',
        'editor-project': './ts/editor/project/entry.ts',
        'editor-tools': './vue/tools/entry.ts',
        'orcid-user': './ts/orcid-user.ts',
        'orcid-result-list': './ts/orcid-result-list.ts',
        'orcid-metadata': './ts/orcid-metadata.ts',
        'orcid-basket': './ts/orcid-basket.ts',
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
