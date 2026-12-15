<template>
  <TransitionGroup
    class="list-group list-group-flush"
    name="child-list"
    tag="ol"
  >
    <li
      v-if="model.subject.children.length == 0"
      class="list-group-item text-secondary"
    >
      {{ i18n['mir.editor.subject.empty'] }}
    </li>
    <li
      v-for="(subjectChild, i) in model.subject.children"
      :key="(subjectChild as KeyedSubjectElement).key"
      class="list-group-item subject-child"
    >
      <div class="row">
        <div class="col-xl-8 col-md-6 col-sm-12">
          <div v-if="subjectChild.type == 'Topic'">
            <topic-display mode="editor" :topic="subjectChild as Topic" />
          </div>
          <div v-else-if="subjectChild.type == 'Name'">
            <name-display mode="editor" :name="subjectChild as Name" />
          </div>
          <div v-else-if="subjectChild.type == 'Geographic'">
            <geographic-display
              mode="editor"
              :geographic="subjectChild as Geographic"
            />
          </div>
          <div v-else-if="subjectChild.type == 'TitleInfo'">
            <title-info-display
              mode="editor"
              :titleInfo="subjectChild as TitleInfo"
            />
          </div>
          <div v-else-if="subjectChild.type == 'Cartographics'">
            <cartographics-display
              mode="editor"
              :cartographics="subjectChild as Cartographics"
            />
          </div>
        </div>
        <div class="col-xl-4 col-md-6 col-sm-12 pmud-row">
          <repeater-buttons
            :downEnabled="i < model.subject.children.length - 1"
            :downVisible="props.settings.admin && !notAdminAndMultipleChilds"
            :editEnabled="
              !(
                ('authority' in subjectChild &&
                  subjectChild.authority != undefined) ||
                ('valueURI' in subjectChild &&
                  subjectChild.valueURI != undefined)
              )
            "
            :editPressed="model.editingObject == subjectChild"
            :editVisible="
              props.settings.admin == 'geographicPair' ||
              !notAdminAndMultipleChilds
            "
            :minusEnabled="true"
            :minusVisible="
              props.settings.admin == 'geographicPair' ||
              !notAdminAndMultipleChilds
            "
            :plusEnabled="false"
            :plusVisible="false"
            :upEnabled="i > 0 && !notAdminAndMultipleChilds"
            :upVisible="props.settings.admin"
            v-on:downClicked="moveChildDown(subjectChild, i)"
            v-on:editClicked="editChild(subjectChild)"
            v-on:minusClicked="removeChild(subjectChild, i)"
            v-on:upClicked="moveChildUp(subjectChild, i)"
          />
        </div>
      </div>
    </li>

    <li v-if="'coords' in slots" class="list-group-item">
      <slot name="coords" />
    </li>
  </TransitionGroup>

  <div ref="editDialog" class="modal" role="dialog" tabindex="-1">
    <div class="modal-dialog modal-xl" role="document">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Bearbeiten</h5>
          <button
            :aria-label="i18n['mir.editor.subject.edit.modal.close']"
            class="btn-close"
            data-bs-dismiss="modal"
            type="button"
          ></button>
        </div>
        <div class="modal-body" style="overflow: scroll">
          <div v-if="model.editingObject != null">
            <div v-if="model.editingObject.type == 'Topic'">
              <topic-editor
                v-model="model.editingObjectCopy"
                @invalid:data="markInvalid"
                @valid:data="markValid"
              />
            </div>
            <div v-else-if="model.editingObject.type == 'Name'">
              <name-editor
                v-model="model.editingObjectCopy"
                @invalid:data="markInvalid"
                @valid:data="markValid"
              />
            </div>
            <div v-else-if="model.editingObject.type == 'Geographic'">
              <geographic-editor
                v-model="model.editingObjectCopy"
                @invalid:data="markInvalid"
                @valid:data="markValid"
              />
            </div>
            <div v-else-if="model.editingObject.type == 'TitleInfo'">
              <title-info-editor
                v-model="model.editingObjectCopy"
                @invalid:data="markInvalid"
                @valid:data="markValid"
              />
            </div>
            <div v-else-if="model.editingObject.type == 'Cartographics'">
              <cartographics-editor
                v-model="model.editingObjectCopy"
                @invalid:data="markInvalid"
                @valid:data="markValid"
              />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button
            class="btn btn-secondary"
            type="button"
            @click.prevent="abortEdit()"
          >
            Abbrechen
          </button>
          <button
            :class="'btn btn-primary' + (!model.valid ? ' disabled' : '')"
            type="button"
            @click.prevent="applyEdit()"
          >
            Speichern
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {
  Cartographics,
  Geographic,
  Name,
  Subject,
  SubjectElement,
  TitleInfo,
  Topic,
} from '../../api/Subject';
import TopicEditor from './topic-editor.vue';
import { toggleModal } from '../../api/Modal';
import RepeaterButtons from './repeater-buttons.vue';
import {
  computed,
  defineProps,
  defineSlots,
  nextTick,
  onMounted,
  reactive,
  ref,
  VNode,
  watch,
} from 'vue';
import NameEditor from './name-editor.vue';
import NameDisplay from '../display/name-display.vue';
import GeographicDisplay from '../display/geographic-display.vue';
import GeographicEditor from './geographic-editor.vue';
import TopicDisplay from '../display/topic-display.vue';
import TitleInfoEditor from './title-info-editor.vue';
import TitleInfoDisplay from '../display/title-info-display.vue';
import CartographicsDisplay from '../display/cartographics-display.vue';
import CartographicsEditor from './cartographic-editor.vue';
import { EditorSettings } from '../../api/XEditorConnector';
import { provideTranslations } from '../../api/I18N';

const props = defineProps<{
  modelValue: Subject;
  settings: EditorSettings;
}>();

const emit = defineEmits(['update:modelValue']);

const editDialog = ref<HTMLElement | null>(null);

type KeyedSubjectElement = SubjectElement & { key?: string };

const model = reactive({
  subject: props.modelValue,
  editingObject: null as SubjectElement | null,
  editingObjectCopy: null as SubjectElement | null,
  valid: false,
});

const i18n = provideTranslations([
  'mir.editor.subject.empty',
  'mir.editor.subject.edit.modal.close',
]);

watch(
  () => props.modelValue,
  newValue => {
    addKeys(newValue);
    model.subject = newValue;
  },
  {
    deep: true,
  }
);

watch(
  () => model.subject,
  newValue => {
    emit('update:modelValue', newValue);
  },
  {
    deep: true,
  }
);

const slots = defineSlots<{
  coords: () => VNode[];
}>();

const notAdminAndMultipleChilds = computed(() => {
  return props.settings.admin === false && model.subject.children.length > 1;
});

const removeChild = (subjectChild: SubjectElement, i: number) => {
  console.log('Removing topic', subjectChild, i);
  model.subject.children.splice(i, 1);
};

const moveChildUp = (subjectChild: SubjectElement, i: number) => {
  console.log('Moving topic up', subjectChild, i);
  model.subject.children.splice(i, 1);
  model.subject.children.splice(i - 1, 0, subjectChild);
};

const moveChildDown = (subjectChild: SubjectElement, i: number) => {
  console.log('Moving topic down', subjectChild, i);
  model.subject.children.splice(i, 1);
  model.subject.children.splice(i + 1, 0, subjectChild);
};

const editChild = (subjectChild: SubjectElement) => {
  toggleModal(editDialog.value, 'show');
  model.editingObject = subjectChild;
  model.editingObjectCopy = JSON.parse(JSON.stringify(subjectChild));
};

const addKeys = (subject: Subject) => {
  subject.children
    .filter(val => !('key' in val))
    .forEach(val => {
      (val as KeyedSubjectElement).key = Math.random()
        .toString(36)
        .substring(2, 15);
    });
};

onMounted(() => {
  // the ref to modal is not yet available at this point, so we wait a bit
  nextTick(() => {
    setTimeout(() => {
      if (editDialog.value) {
        $(editDialog.value).modal({});
        $(editDialog.value).on('hidden.bs.modal', function () {
          abortEdit();
        });
      }
    }, 1000);
  });
});

const applyEdit = () => {
  if (model.editingObject && model.editingObjectCopy && model.valid) {
    const index = model.subject.children.indexOf(model.editingObject);
    model.subject.children[index] = model.editingObjectCopy;
    model.editingObject = null;
    model.editingObjectCopy = null;
    model.valid = true;

    toggleModal(editDialog.value, 'hide');
  }
};

const abortEdit = () => {
  model.editingObject = null;
  model.editingObjectCopy = null;
  model.valid = true;

  toggleModal(editDialog.value, 'hide');
};

const markInvalid = () => {
  model.valid = false;
};

const markValid = () => {
  model.valid = true;
};
</script>

<style scoped>
.pmud-row > * {
  float: right;
}

.child-list-enter,
.child-list-move,
.child-list-leave {
  transition: all 1s;
}
</style>
