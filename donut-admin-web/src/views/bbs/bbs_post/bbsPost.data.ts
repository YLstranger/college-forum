import { BasicColumn, FormSchema } from '@/components/Table';
import { optionsApi as forumOptionsApi } from '@/api/bbs/bbsForum';

const yesNoOptions = [
  { label: '是', value: true },
  { label: '否', value: false },
];

export const postStatusOptions = [
  { label: '草稿', value: 0 },
  { label: '待审核', value: 1 },
  { label: '已发布', value: 2 },
  { label: '已驳回', value: 3 },
  { label: '已删除', value: 4 },
];

export const columns: BasicColumn[] = [
  {
    title: '板块名称',
    dataIndex: 'forumName',
    width: 140,
  },
  {
    title: '帖子标题',
    dataIndex: 'title',
    width: 220,
  },
  // {
  //   title: '封面图',
  //   dataIndex: 'coverImage',
  //   width: 180,
  // },
  {
    title: '浏览量',
    dataIndex: 'viewCount',
    width: 90,
  },
  {
    title: '点赞数',
    dataIndex: 'likeCount',
    width: 90,
  },
  {
    title: '评论数',
    dataIndex: 'commentCount',
    width: 90,
  },
  {
    title: '置顶',
    dataIndex: 'isTop',
    width: 120,
    slots: { customRender: 'isTop' },
  },
  {
    title: '精华',
    dataIndex: 'isEssence',
    width: 120,
    slots: { customRender: 'isEssence' },
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 100,
    slots: { customRender: 'status' },
  },
  {
    title: '审核备注',
    dataIndex: 'auditRemark',
  },
  {
    title: '发布时间',
    dataIndex: 'createTime',
    width: 180,
  },
];

export const searchFormSchema: FormSchema[] = [
  {
    field: 'forumId',
    label: '所属板块',
    component: 'ApiSelect',
    componentProps: {
      api: forumOptionsApi,
      resultField: 'items',
      labelField: 'forumName',
      valueField: 'id',
    },
    colProps: { span: 8 },
  },
  {
    field: 'title',
    label: '帖子标题',
    component: 'Input',
    colProps: { span: 8 },
  },
  {
    field: 'status',
    label: '状态',
    component: 'Select',
    componentProps: {
      options: postStatusOptions,
    },
    colProps: { span: 8 },
  },
  {
    field: 'isTop',
    label: '是否置顶',
    component: 'Select',
    componentProps: {
      options: yesNoOptions,
    },
    colProps: { span: 8 },
  },
  {
    field: 'isEssence',
    label: '是否精华',
    component: 'Select',
    componentProps: {
      options: yesNoOptions,
    },
    colProps: { span: 8 },
  },
];

export const formSchema: FormSchema[] = [
  {
    field: 'id',
    label: '帖子ID',
    component: 'Input',
    show: false,
  },
  {
    field: 'forumId',
    label: '所属板块',
    component: 'ApiSelect',
    required: true,
    componentProps: {
      api: forumOptionsApi,
      resultField: 'items',
      labelField: 'forumName',
      valueField: 'id',
    },
  },
  {
    field: 'title',
    label: '帖子标题',
    component: 'Input',
    required: true,
  },
  {
    field: 'content',
    label: '正文',
    component: 'InputTextArea',
    required: true,
    colProps: { lg: 24, md: 24 },
  },
  {
    field: 'contentHtml',
    label: '正文HTML',
    component: 'InputTextArea',
    colProps: { lg: 24, md: 24 },
  },
  {
    field: 'coverImage',
    label: '封面图',
    component: 'Input',
  },
  {
    field: 'isTop',
    label: '是否置顶',
    component: 'Select',
    componentProps: {
      options: yesNoOptions,
    },
    required: true,
  },
  {
    field: 'isEssence',
    label: '是否精华',
    component: 'Select',
    componentProps: {
      options: yesNoOptions,
    },
    required: true,
  },
  {
    field: 'status',
    label: '状态',
    component: 'Select',
    componentProps: {
      options: postStatusOptions,
    },
    required: true,
  },
  {
    field: 'auditRemark',
    label: '审核备注',
    component: 'InputTextArea',
    colProps: { lg: 24, md: 24 },
  },
];
