import { createApp } from 'vue';
import App from './App.vue';

document.querySelectorAll<HTMLElement>('.editorToolsApp').forEach(element => {
  createApp(App, {
    labelledby: element.getAttribute('data-labelledby') ?? undefined,
  }).mount(element);
});
