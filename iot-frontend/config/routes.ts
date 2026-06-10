import icons from "@/.umi/plugin-layout/icons";
import { ItalicOutlined } from "@ant-design/icons";

export default [
  {
    path: '/user',
    layout: false,
    routes: [
      { path: '/user/login', component: './User/Login' },
      { path: '/user/register', component: './User/Register' },
    ],
  },
  { path: '/welcome', icon: 'smile', component: './Welcome', name: '首页' },
  {
    path: '/iot', icon: 'cloud', name: '物联网', access: 'canAdmin',
    routes: [
      { path: '/iot', redirect: '/iot/device' },
      { path: '/iot/device', component: './Iot/Device', name: '设备管理' },
      { path: '/iot/product', component: './Iot/product', name: '产品管理' },
      { path: '/iot/attribute', component: './Iot/attribute', name: '设备属性管理' },
      { path: '/iot/region', component: './Iot/region', name: '区域管理' },
      { path: '/iot/mqtt', component: './Iot/Mqtt', name: 'MQTT管理' },
      { path: '/iot/alarmLog', component: './Iot/AlarmLog', name: '报警日志', icon: 'warning' },
      { path: '/iot/imageEdit', component: './Iot/ImageEdit', name: '图片标注管理', icon: 'picture' },
      { path: '/iot/cameraManage', component: './Iot/CameraManage', name: '摄像头管理', icon: 'video-camera' },
      { path: '/iot/charts', component: './Iot/Charts', name: '图表展示', icon: 'bar-chart' },
    ]
  },
  {
    path: '/admin',
    icon: 'crown',
    name: '管理页',
    access: 'canAdmin',
    routes: [
      { path: '/admin', redirect: '/admin/user' },
      { icon: 'table', path: '/admin/user', component: './Admin/User', name: '用户管理' },
      { icon: 'setting', path: '/admin/operatorDict', component: './Admin/OperatorDict', name: '规则字典管理' },
      { icon: 'picture', path: '/admin/imageBase64', component: './Admin/ImageBase64', name: '图片Base64转换' },
    ],
  },
  { path: '/', redirect: '/welcome' },
  { path: '*', layout: false, component: './404' },
];
