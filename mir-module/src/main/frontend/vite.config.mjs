import { cpSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vite';
import * as Vue from 'vue';
import vue from '@vitejs/plugin-vue';
import externalGlobals from 'rollup-plugin-external-globals';
import eslint from 'vite-plugin-eslint';

const resourcesDir = '../../../target/classes/META-INF/resources';

const copyVue = () => ({
  name: 'copy-vue',
  apply: 'build',
  writeBundle() {
    const vueDist = dirname(
      fileURLToPath(import.meta.resolve('vue/dist/vue.runtime.global.prod.js'))
    );
    cpSync(vueDist, resolve(resourcesDir, 'assets/vue'), { recursive: true });
  },
});

const globalVueId = '\0global-vue';

const globalVue = () => ({
  name: 'global-vue',
  apply: 'build',
  enforce: 'pre',
  resolveId(source) {
    return source === 'vue' ? globalVueId : null;
  },
  load(id) {
    if (id !== globalVueId) {
      return null;
    }
    const names = Object.keys(Vue)
      .filter(name => name !== 'default' && name !== '__esModule')
      .join(', ');
    return [
      'const Vue = window.Vue;',
      `export const { ${names} } = Vue;`,
      'export default Vue;',
    ].join('\n');
  },
});

export default defineConfig({
  plugins: [
    vue(),
    eslint(),
    externalGlobals({
      bootstrap: 'window.bootstrap',
    }),
    globalVue(),
    copyVue(),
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
        dir: `${resourcesDir}/js/mir`,
      },
    },
  },
  test: {
    environment: 'jsdom',
  },
});
