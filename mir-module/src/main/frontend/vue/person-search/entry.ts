import { createApp } from 'vue';
import App from './App.vue';

document.querySelectorAll<HTMLElement>('.nameSearchApp').forEach(element => {
  createApp(App, {
    defineOwnIdentifier:
      element.getAttribute('define-own-identifier') === 'true',
  }).mount(element);
});
