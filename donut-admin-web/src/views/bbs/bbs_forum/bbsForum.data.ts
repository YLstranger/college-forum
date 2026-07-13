import { BasicColumn, FormSchema } from '@/components/Table';

const forumStatusOptions = [
  { label: '正常', value: 0 },
  { label: '禁止', value: 1 },
];

export const columns: BasicColumn[] = [
  {
    title: '版块名称',
    dataIndex: 'forumName',
    width: 160,
  },
  {
    title: '版块描述',
    dataIndex: 'description',
  },
  {
    title: '图标',
    dataIndex: 'icon',
    width: 180,
  },
  {
    title: '排序',
    dataIndex: 'sortOrder',
    width: 90,
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 90,
    slots: { customRender: 'status' },
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 180,
  },
];

export const searchFormSchema: FormSchema[] = [
  {
    field: 'forumName',
    label: '版块名称',
    component: 'Input',
    colProps: { span: 8 },
  },
  {
    field: 'status',
    label: '状态',
    component: 'Select',
    componentProps: {
      options: forumStatusOptions,
    },
    colProps: { span: 8 },
  },
];

export const formSchema: FormSchema[] = [
  {
    field: 'id',
    label: '版块ID',
    component: 'Input',
    show: false,
  },
  {
    field: 'forumName',
    label: '版块名称',
    component: 'Input',
    required: true,
  },
  {
    field: 'description',
    label: '版块描述',
    component: 'InputTextArea',
  },
  {
    field: 'icon',
    label: '版块图标',
    component: 'Input',
  },
  {
    field: 'sortOrder',
    label: '排序',
    component: 'InputNumber',
    required: true,
  },
  {
    field: 'status',
    label: '状态',
    component: 'Select',
    componentProps: {
      options: forumStatusOptions,
    },
    required: true,
  },
];
