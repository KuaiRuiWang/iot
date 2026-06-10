import {
  getStatus,
  getSubscriptions,
  publish,
  publishAdvanced,
  reconnect,
  subscribe,
  subscribeAdvanced,
  unsubscribe,
} from '@/services/backend/mqtTkongzhiqi';
import {
  CloudOutlined,
  DisconnectOutlined,
  PlusOutlined,
  ReloadOutlined,
  SendOutlined,
} from '@ant-design/icons';
import { PageContainer } from '@ant-design/pro-components';
import {
  Badge,
  Button,
  Card,
  Col,
  Form,
  Input,
  InputNumber,
  List,
  message,
  Modal,
  Row,
  Select,
  Space,
  Switch,
  Typography,
} from 'antd';
import React, { useEffect, useState } from 'react';

const { TextArea } = Input;
const { Title, Text } = Typography;

/**
 * MQTT管理页面
 */
const MqttManagePage: React.FC = () => {
  const [connectionStatus, setConnectionStatus] = useState<string>('未知');
  const [subscriptions, setSubscriptions] = useState<Record<string, any>>({});
  const [loading, setLoading] = useState(false);
  const [subscribeModalVisible, setSubscribeModalVisible] = useState(false);
  const [publishModalVisible, setPublishModalVisible] = useState(false);
  const [subscribeForm] = Form.useForm();
  const [publishForm] = Form.useForm();
  const [quickSubscribeForm] = Form.useForm();
  const [quickPublishForm] = Form.useForm();

  // 获取连接状态
  const fetchConnectionStatus = async () => {
    try {
      const response = await getStatus();
      if (response.code === 0) {
        setConnectionStatus(response.data || '未知');
      }
    } catch (error: any) {
      message.error('获取连接状态失败：' + error.message);
    }
  };

  // 获取订阅列表
  const fetchSubscriptions = async () => {
    try {
      const response = await getSubscriptions();
      if (response.code === 0) {
        // 处理新的数据结构：response.data.topics
        setSubscriptions(response.data?.topics || {});
      }
    } catch (error: any) {
      message.error('获取订阅列表失败：' + error.message);
    }
  };

  // 重新连接
  const handleReconnect = async () => {
    setLoading(true);
    try {
      const response = await reconnect();
      if (response.code === 0) {
        message.success('重新连接成功');
        await fetchConnectionStatus();
      } else {
        message.error('重新连接失败：' + response.message);
      }
    } catch (error: any) {
      message.error('重新连接失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // 订阅主题
  const handleSubscribe = async (values: any) => {
    try {
      let response;
      if (values.advanced) {
        response = await subscribeAdvanced({
          topic: values.topic,
          qos: values.qos?.toString() || '1',
        });
      } else {
        response = await subscribe({ topic: values.topic });
      }

      if (response.code === 0) {
        message.success('订阅成功');
        setSubscribeModalVisible(false);
        subscribeForm.resetFields();
        await fetchSubscriptions();
      } else {
        message.error('订阅失败：' + response.message);
      }
    } catch (error: any) {
      message.error('订阅失败：' + error.message);
    }
  };

  // 取消订阅
  const handleUnsubscribe = async (topic: string) => {
    try {
      const response = await unsubscribe({ topic });
      if (response.code === 0) {
        message.success('取消订阅成功');
        await fetchSubscriptions();
      } else {
        message.error('取消订阅失败：' + response.message);
      }
    } catch (error: any) {
      message.error('取消订阅失败：' + error.message);
    }
  };

  // 发布消息
  const handlePublish = async (values: any) => {
    try {
      let response;
      if (values.advanced) {
        response = await publishAdvanced({
          topic: values.topic,
          message: values.message,
          qos: values.qos?.toString() || '1',
          retained: values.retained ? 'true' : 'false',
        });
      } else {
        response = await publish({
          topic: values.topic,
          message: values.message,
        });
      }

      if (response.code === 0) {
        message.success('消息发布成功');
        setPublishModalVisible(false);
        publishForm.resetFields();
      } else {
        message.error('消息发布失败：' + response.message);
      }
    } catch (error: any) {
      message.error('消息发布失败：' + error.message);
    }
  };

  // 页面加载时获取数据
  useEffect(() => {
    fetchConnectionStatus();
    fetchSubscriptions();
  }, []);

  // 获取连接状态的显示样式
  const getStatusBadge = (status: string) => {
    if (status.toLowerCase().includes('connected') || status === '已连接') {
      return <Badge status="success" text={status} />;
    } else if (status.toLowerCase().includes('connecting') || status === '连接中') {
      return <Badge status="processing" text={status} />;
    } else {
      return <Badge status="error" text={status} />;
    }
  };

  return (
    <PageContainer>
      <Row gutter={[16, 16]}>
        {/* 连接状态 */}
        <Col span={24}>
          <Card size="small">
            <Row align="middle" justify="space-between">
              <Col>
                <Space>
                  <CloudOutlined style={{ color: '#52c41a' }} />
                  <span>连接状态</span>
                  {getStatusBadge(connectionStatus)}
                </Space>
              </Col>
              <Col>
                <Space>
                  <Button
                    type="primary"
                    size="small"
                    onClick={handleReconnect}
                    loading={loading}
                  >
                    重新连接
                  </Button>
                </Space>
              </Col>
            </Row>
          </Card>
        </Col>

        {/* 消息发布区域 */}
         <Col span={12}>
           <Card title="消息发布" size="small">
             <Form 
               form={quickPublishForm}
               layout="vertical" 
               size="small"
               onFinish={handlePublish}
               initialValues={{ qos: 1, retained: false }}
             >
               <Form.Item 
                 name="topic"
                 label="主题" 
                 style={{ marginBottom: 8 }}
                 rules={[{ required: true, message: '请输入主题名称' }]}
               >
                 <Input placeholder="请输入要发布的主题" />
               </Form.Item>
               <Form.Item 
                 name="message"
                 label="内容消息" 
                 style={{ marginBottom: 8 }}
                 rules={[{ required: true, message: '请输入消息内容' }]}
               >
                 <TextArea rows={3} placeholder="请输入消息内容" />
               </Form.Item>
               <Row gutter={8}>
                 <Col span={12}>
                   <Form.Item name="qos" label="QoS等级" style={{ marginBottom: 8 }}>
                     <Select size="small">
                       <Select.Option value={0}>0 - 至多一次</Select.Option>
                       <Select.Option value={1}>1 - 至少一次</Select.Option>
                       <Select.Option value={2}>2 - 恰好一次</Select.Option>
                     </Select>
                   </Form.Item>
                 </Col>
                 <Col span={12}>
                   <Form.Item name="retained" label="保留消息" style={{ marginBottom: 8 }} valuePropName="checked">
                     <Switch size="small" />
                   </Form.Item>
                 </Col>
               </Row>
               <Form.Item style={{ marginBottom: 0 }}>
                 <Space>
                   <Button type="primary" size="small" htmlType="submit">
                     发布消息
                   </Button>
                   <Button size="small" onClick={() => quickPublishForm.resetFields()}>
                     清空
                   </Button>
                 </Space>
               </Form.Item>
             </Form>
           </Card>
         </Col>

        {/* 主题订阅 */}
         <Col span={12}>
           <Card 
             title="主题订阅" 
             size="small"
           >
             <Form 
               form={quickSubscribeForm}
               layout="vertical" 
               size="small"
               onFinish={handleSubscribe}
               initialValues={{ qos: 1 }}
             >
               <Form.Item 
                 name="topic"
                 label="主题" 
                 style={{ marginBottom: 8 }}
                 rules={[{ required: true, message: '请输入主题名称' }]}
               >
                 <Input placeholder="请输入要订阅的主题" />
               </Form.Item>
               <Row gutter={8}>
                 <Col span={12}>
                   <Form.Item name="qos" label="QoS等级" style={{ marginBottom: 8 }}>
                     <Select size="small">
                       <Select.Option value={0}>0 - 至多一次</Select.Option>
                       <Select.Option value={1}>1 - 至少一次</Select.Option>
                       <Select.Option value={2}>2 - 恰好一次</Select.Option>
                     </Select>
                   </Form.Item>
                 </Col>
                 <Col span={12}>
                   <Form.Item label=" " style={{ marginBottom: 8 }}>
                     <Button type="primary" size="small" htmlType="submit">
                       订阅主题
                     </Button>
                   </Form.Item>
                 </Col>
               </Row>
             </Form>
           </Card>
         </Col>

        {/* 已订阅主题列表 */}
        <Col span={24}>
          <Card 
            title={`已订阅主题 ${Object.keys(subscriptions).length}`}
            size="small"
            extra={
              <Button
                type="text"
                size="small"
                icon={<ReloadOutlined />}
                onClick={fetchSubscriptions}
              >
                刷新数据
              </Button>
            }
          >
            <List
              size="small"
              dataSource={Object.keys(subscriptions)}
              renderItem={(topic) => (
                <List.Item
                  actions={[
                    <Text type="secondary" style={{ fontSize: '12px' }}>QoS {subscriptions[topic]}</Text>,
                    <Button
                      type="link"
                      danger
                      size="small"
                      onClick={() => handleUnsubscribe(topic)}
                    >
                      取消订阅
                    </Button>,
                  ]}
                >
                  <Text>{topic}</Text>
                </List.Item>
              )}
              locale={{ emptyText: '暂无订阅主题' }}
            />
          </Card>
        </Col>
      </Row>

      {/* 订阅主题模态框 */}
      <Modal
        title="订阅MQTT主题"
        open={subscribeModalVisible}
        onCancel={() => {
          setSubscribeModalVisible(false);
          subscribeForm.resetFields();
        }}
        footer={null}
        destroyOnClose
      >
        <Form
          form={subscribeForm}
          layout="vertical"
          onFinish={handleSubscribe}
          initialValues={{ advanced: false, qos: 1 }}
        >
          <Form.Item
            name="topic"
            label="主题"
            rules={[{ required: true, message: '请输入主题名称' }]}
          >
            <Input placeholder="请输入MQTT主题，如：sensor/temperature" />
          </Form.Item>

          <Form.Item name="advanced" valuePropName="checked">
            <Switch checkedChildren="高级模式" unCheckedChildren="简单模式" />
          </Form.Item>

          <Form.Item noStyle shouldUpdate={(prevValues, currentValues) => prevValues.advanced !== currentValues.advanced}>
            {({ getFieldValue }) =>
              getFieldValue('advanced') && (
                <Form.Item
                  name="qos"
                  label="QoS等级"
                  rules={[{ required: true, message: '请选择QoS等级' }]}
                >
                  <Select>
                    <Select.Option value={0}>0 - 最多一次</Select.Option>
                    <Select.Option value={1}>1 - 至少一次</Select.Option>
                    <Select.Option value={2}>2 - 恰好一次</Select.Option>
                  </Select>
                </Form.Item>
              )
            }
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                订阅
              </Button>
              <Button
                onClick={() => {
                  setSubscribeModalVisible(false);
                  subscribeForm.resetFields();
                }}
              >
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      {/* 发布消息模态框 */}
      <Modal
        title="发布MQTT消息"
        open={publishModalVisible}
        onCancel={() => {
          setPublishModalVisible(false);
          publishForm.resetFields();
        }}
        footer={null}
        destroyOnClose
        width={600}
      >
        <Form
          form={publishForm}
          layout="vertical"
          onFinish={handlePublish}
          initialValues={{ advanced: false, qos: 1, retained: false }}
        >
          <Form.Item
            name="topic"
            label="主题"
            rules={[{ required: true, message: '请输入主题名称' }]}
          >
            <Input placeholder="请输入MQTT主题，如：sensor/temperature" />
          </Form.Item>

          <Form.Item
            name="message"
            label="消息内容"
            rules={[{ required: true, message: '请输入消息内容' }]}
          >
            <TextArea
              rows={4}
              placeholder="请输入要发布的消息内容"
            />
          </Form.Item>

          <Form.Item name="advanced" valuePropName="checked">
            <Switch checkedChildren="高级模式" unCheckedChildren="简单模式" />
          </Form.Item>

          <Form.Item noStyle shouldUpdate={(prevValues, currentValues) => prevValues.advanced !== currentValues.advanced}>
            {({ getFieldValue }) =>
              getFieldValue('advanced') && (
                <>
                  <Form.Item
                    name="qos"
                    label="QoS等级"
                    rules={[{ required: true, message: '请选择QoS等级' }]}
                  >
                    <Select>
                      <Select.Option value={0}>0 - 最多一次</Select.Option>
                      <Select.Option value={1}>1 - 至少一次</Select.Option>
                      <Select.Option value={2}>2 - 恰好一次</Select.Option>
                    </Select>
                  </Form.Item>

                  <Form.Item name="retained" valuePropName="checked">
                    <Switch checkedChildren="保留消息" unCheckedChildren="普通消息" />
                  </Form.Item>
                </>
              )
            }
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                发布
              </Button>
              <Button
                onClick={() => {
                  setPublishModalVisible(false);
                  publishForm.resetFields();
                }}
              >
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default MqttManagePage;