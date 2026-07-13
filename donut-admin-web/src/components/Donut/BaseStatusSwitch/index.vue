<template>
  <div>
    <Switch
      :checked="currentValue"
      :checked-value="checkedValue"
      :un-checked-value="unCheckedValue"
      :loading="loading"
      :disabled="disabled"
      @change="handleStatusChange"
    />
  </div>
</template>

<script setup lang="ts">
  import { Switch } from 'ant-design-vue';
  import { isFunction } from '@/utils/is';
  import { PropType, computed, ref } from 'vue';
  import { usePermission } from '@/hooks/web/usePermission';

  const emit = defineEmits(['success']);

  const { hasPermission } = usePermission();

  const props = defineProps({
    value: {
      type: [String, Number, Boolean],
      required: true,
    },
    id: {
      type: [String, Number],
      required: true,
    },
    api: {
      type: Function as PropType<(arg?: any) => Promise<boolean>>,
      required: true,
    },
    permCode: {
      type: String,
      default: '*',
    },
    field: {
      type: String,
      default: 'status',
    },
    checkedValue: {
      type: [String, Number, Boolean],
      default: '0',
    },
    unCheckedValue: {
      type: [String, Number, Boolean],
      default: '1',
    },
  });

  const currentValue = computed(() => {
    if (props.value === props.checkedValue || props.value === props.unCheckedValue) {
      return props.value;
    }

    if (String(props.value) === String(props.checkedValue)) {
      return props.checkedValue;
    }

    if (String(props.value) === String(props.unCheckedValue)) {
      return props.unCheckedValue;
    }

    return props.value;
  });
  const disabled = computed(() => props.permCode !== '*' && !hasPermission(props.permCode));
  const loading = ref(false);

  const handleStatusChange = async (value) => {
    const api = props.api;
    if (!api || !isFunction(api)) {
      console.error('not function');
      return;
    }

    loading.value = true;
    const data = { id: props.id, [props.field]: value };
    try {
      const res = await props.api(data);
      console.log(res);
      emit('success', value);
    } catch (e) {
      console.error(e);
      /* empty */
    } finally {
      loading.value = false;
    }
  };
</script>
