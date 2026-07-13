<template>
  <div>
    <BasicTable @register="registerTable">
      <template #toolbar>
        <a-button type="primary" v-auth="'system:bbsPost:save'" @click="handleCreate">
          新增帖子
        </a-button>
      </template>

      <template #isTop="{ record }">
        <BaseStatusSwitch
          :value="toBoolean(record.isTop)"
          :api="saveApi"
          :id="record.id"
          field="isTop"
          :checked-value="true"
          :un-checked-value="false"
          perm-code="system:bbsPost:save"
          @success="reload"
        />
      </template>

      <template #isEssence="{ record }">
        <BaseStatusSwitch
          :value="toBoolean(record.isEssence)"
          :api="saveApi"
          :id="record.id"
          field="isEssence"
          :checked-value="true"
          :un-checked-value="false"
          perm-code="system:bbsPost:save"
          @success="reload"
        />
      </template>

      <template #status="{ record }">
        <a-tag :color="getStatusColor(record.status)">
          {{ getStatusText(record.status) }}
        </a-tag>
      </template>

      <template #action="{ record }">
        <TableAction
          :actions="[
            {
              icon: 'clarity:note-edit-line',
              auth: 'system:bbsPost:save',
              onClick: handleEdit.bind(null, record),
            },
            {
              icon: 'ant-design:delete-outlined',
              color: 'error',
              auth: 'system:bbsPost:remove',
              popConfirm: {
                title: '是否确认删除',
                confirm: handleDelete.bind(null, record),
              },
            },
          ]"
        />
      </template>
    </BasicTable>

    <BbsPostDrawer @register="registerDrawer" @success="reload()" />
  </div>
</template>

<script setup lang="ts">
  import { BasicTable, TableAction, useTable } from '@/components/Table';
  import { useDrawer } from '@/components/Drawer';
  import BaseStatusSwitch from '@/components/Donut/BaseStatusSwitch/index.vue';
  import { deleteApi, listApi, saveApi } from '@/api/bbs/bbsPost';
  import { columns, postStatusOptions, searchFormSchema } from './bbsPost.data';
  import BbsPostDrawer from './BbsDrawer.vue';

  defineOptions({ name: 'BbsPostManagement' });

  const [registerDrawer, { openDrawer }] = useDrawer();

  const [registerTable, { reload }] = useTable({
    title: '校园论坛帖子列表',
    api: listApi,
    columns,
    formConfig: {
      labelWidth: 90,
      schemas: searchFormSchema,
      baseColProps: { xl: 8, xxl: 6 },
    },
    useSearchForm: true,
    showTableSetting: true,
    bordered: true,
    showIndexColumn: true,
    actionColumn: {
      width: 80,
      title: '操作',
      dataIndex: 'action',
      slots: { customRender: 'action' },
      fixed: 'right',
    },
  });

  function handleCreate() {
    openDrawer(true, {
      isUpdate: false,
    });
  }

  function handleEdit(record: Recordable) {
    openDrawer(true, {
      record,
      isUpdate: true,
    });
  }

  function handleDelete(record: Recordable) {
    deleteApi(record.id).then(() => {
      reload();
    });
  }

  function toBoolean(value: unknown) {
    return value === true || value === 1 || value === '1';
  }

  function getStatusText(status: number) {
    return postStatusOptions.find((item) => item.value === status)?.label ?? '未知状态';
  }

  function getStatusColor(status: number) {
    switch (status) {
      case 0:
        return 'default';
      case 1:
        return 'processing';
      case 2:
        return 'success';
      case 3:
        return 'error';
      case 4:
        return 'warning';
      default:
        return 'default';
    }
  }
</script>
