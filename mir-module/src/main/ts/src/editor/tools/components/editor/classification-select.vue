<template>
  <select
    class="form-control form-control-sm form-select"
    v-model="model.value"
  >
    <option v-if="props.emptyLabel" :value="undefined">
      {{ props.emptyLabel }}
    </option>
    <option
      v-for="option in model.options"
      :key="option.value"
      :value="option.value"
    >
      {{ option.label }}
    </option>
  </select>
</template>

<script lang="ts" setup>
import { defineProps, defineEmits, watch, reactive, onMounted } from 'vue';

interface ClassificationLabel {
  lang: string;
  text: string;
}

interface ClassificationCategory {
  ID: string;
  labels: ClassificationLabel[];
}

interface ClassificationOption {
  value: string;
  label: string | null;
}

const props = defineProps<{
  url: string;
  modelValue: string;
  emptyLabel?: string;
}>();

const model = reactive({
  value: props.modelValue,
  options: [] as ClassificationOption[],
  currentLoadingURL: null as string | null,
});

const emit = defineEmits(['update:modelValue']);

watch(
  () => props.modelValue,
  value => {
    model.value = value;
  }
);

watch(
  () => model.value,
  value => {
    emit('update:modelValue', value);
  }
);

onMounted(() => {
  loadClassification(props.url);
});

watch(
  () => props.url,
  classURL => {
    loadClassification(classURL);
  }
);

const loadClassification = async (classURL: string) => {
  if (model.currentLoadingURL == props.url) {
    return;
  }

  let remove;
  do {
    remove = model.options.pop();
  } while (remove);

  const response = await fetch(classURL, {
    headers: {
      Accept: 'application/json',
    },
  });
  const data: { categories: ClassificationCategory[] } = await response.json();

  for (const categ of data.categories) {
    model.options.push(convertCategory(categ));
  }
};

const convertCategory = (categ: ClassificationCategory) => {
  return {
    value: categ.ID.toLowerCase(),
    label: findLabel(categ),
  };
};

const findLabel = (
  categ: ClassificationCategory,
  lang: string = window.currentLang,
  fallback = true
) => {
  for (let labelIndex in categ.labels) {
    const label = categ.labels[labelIndex];
    if (label.lang == lang) {
      return label.text;
    }
  }
  return fallback ? categ.labels[0].text : null;
};
</script>

<style></style>
