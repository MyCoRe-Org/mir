<template>
  <div class="row mt-2">
    <div v-for="(object, i) in model.value" :key="i" class="col-12">
      <div class="row mt-2">
        <div class="col-3">
          <slot name="label" :object="object" :index="i"></slot>
        </div>
        <div class="col-7">
          <slot name="displayContent" :object="object" :index="i" />
        </div>
        <div class="col-2">
          <repeater-buttons
            :plusEnabled="true"
            :minusEnabled="true"
            :plusVisible="true"
            :minusVisible="true"
            :upEnabled="i > 0"
            :upVisible="true"
            :downEnabled="i < model.value.length - 1"
            :downVisible="true"
            :editEnabled="false"
            :editVisible="false"
            v-on:plusClicked="addChild(i)"
            v-on:minusClicked="removeChild(object, i)"
            v-on:upClicked="moveChildUp(object, i)"
            v-on:downClicked="moveChildDown(object, i)"
          />
        </div>
      </div>
    </div>

    <div class="col-12" v-if="model.value.length == 0">
      <div class="row mt-2">
        <div class="col-3">
          <slot name="label" :object="null" :index="0"></slot>
        </div>

        <div class="offset-7 col-2">
          <button
            :class="`btn btn-sm btn-secondary`"
            type="button"
            :title="i18n['mir.editor.repeater.plus']"
            :aria-label="i18n['mir.editor.repeater.plus']"
            v-on:click.prevent="addChild(0)"
          >
            <i class="fas fa-plus" />
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" generic="T">
import { reactive, VNode, watch } from 'vue';
import RepeaterButtons from './repeater-buttons.vue';
import { provideTranslations } from '../../api/I18N';

const i18n = provideTranslations(['mir.editor.repeater.plus']);

interface Props {
  defaultContent: T;
  modelValue: T[];
}

const props = defineProps<Props>();

const emit = defineEmits(['update:modelValue', 'addDefault']);

defineSlots<{
  label(props: { object: T | null; index: number }): VNode[];
  displayContent(props: { object: T; index: number }): VNode[];
}>();

const model = reactive({
  value: props.modelValue,
}) as { value: T[] };

watch(
  () => props.modelValue,
  newValue => {
    model.value = newValue;
  },
  {
    deep: true,
  }
);

const removeChild = (subjectChild: T, i: number) => {
  model.value.splice(i, 1);
  emit('update:modelValue', model.value);
};

const moveChildUp = (subjectChild: T, i: number) => {
  model.value.splice(i, 1);
  model.value.splice(i - 1, 0, subjectChild);
  emit('update:modelValue', model.value);
};

const moveChildDown = (subjectChild: T, i: number) => {
  model.value.splice(i, 1);
  model.value.splice(i + 1, 0, subjectChild);
  emit('update:modelValue', model.value);
};

const addChild = (i: number) => {
  model.value.splice(
    i + 1,
    0,
    JSON.parse(JSON.stringify(props.defaultContent))
  );
  emit('update:modelValue', model.value);
};
</script>
