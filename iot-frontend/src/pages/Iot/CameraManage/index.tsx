import { PlusOutlined, DeleteOutlined, EditOutlined, EyeOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Modal, Space, Card, Input, Form, Popconfirm } from 'antd';
import React, { useRef, useState } from 'react';

// 摄像头数据类型定义
interface CameraItem {
  id: string;
  name: string;
  ipAddress: string;
  description?: string;
  status: 'online' | 'offline';
  createdTime: string;
}

/**
 * 摄像头管理页面
 */
const CameraManagePage: React.FC = () => {
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  const [viewModalVisible, setViewModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<CameraItem>();
  const [cameras, setCameras] = useState<CameraItem[]>([
    {
      id: '1',
      name: '前门摄像头',
      ipAddress: '192.168.1.100',
      description: '监控前门区域',
      status: 'online',
      createdTime: '2024-01-15 10:30:00'
    },
    {
      id: '2', 
      name: '后院摄像头',
      ipAddress: '192.168.1.101:8080',
      description: '监控后院区域，带端口号',
      status: 'online',
      createdTime: '2024-01-15 11:00:00'
    },
    {
      id: '3',
      name: '车库摄像头',
      ipAddress: '192.168.1.102:9090',
      description: '监控车库区域',
      status: 'offline',
      createdTime: '2024-01-15 11:30:00'
    }
  ]);
  const actionRef = useRef<ActionType>();
  const [form] = Form.useForm();

  /**
   * 添加摄像头
   */
  const handleAdd = async (values: any) => {
    try {
      const newCamera: CameraItem = {
        id: Date.now().toString(),
        name: values.name,
        ipAddress: values.ipAddress,
        description: values.description,
        status: 'online',
        createdTime: new Date().toLocaleString('zh-CN')
      };
      setCameras([...cameras, newCamera]);
      setCreateModalVisible(false);
      form.resetFields();
      message.success('添加摄像头成功');
      actionRef.current?.reload();
    } catch (error: any) {
      message.error('添加摄像头失败：' + error.message);
    }
  };

  /**
   * 更新摄像头
   */
  const handleUpdate = async (values: any) => {
    try {
      const updatedCameras = cameras.map(camera => 
        camera.id === currentRow?.id 
          ? { ...camera, ...values }
          : camera
      );
      setCameras(updatedCameras);
      setUpdateModalVisible(false);
      form.resetFields();
      message.success('更新摄像头成功');
      actionRef.current?.reload();
    } catch (error: any) {
      message.error('更新摄像头失败：' + error.message);
    }
  };

  /**
   * 删除摄像头
   */
  const handleDelete = async (id: string) => {
    try {
      const filteredCameras = cameras.filter(camera => camera.id !== id);
      setCameras(filteredCameras);
      message.success('删除摄像头成功');
      actionRef.current?.reload();
    } catch (error: any) {
      message.error('删除摄像头失败：' + error.message);
    }
  };

  /**
   * 查看摄像头画面
   */
  const handleView = (record: CameraItem) => {
    setCurrentRow(record);
    setViewModalVisible(true);
  };

  const columns: ProColumns<CameraItem>[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 80,
      search: false,
    },
    {
      title: '摄像头名称',
      dataIndex: 'name',
      width: 150,
      ellipsis: true,
    },
    {
      title: 'IP地址',
      dataIndex: 'ipAddress',
      width: 150,
      copyable: true,
    },
    {
      title: '描述',
      dataIndex: 'description',
      width: 200,
      ellipsis: true,
      search: false,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      search: false,
      render: (_, record) => (
        <span style={{ color: record.status === 'online' ? '#52c41a' : '#ff4d4f' }}>
          {record.status === 'online' ? '在线' : '离线'}
        </span>
      ),
    },
    {
      title: '创建时间',
      dataIndex: 'createdTime',
      width: 180,
      search: false,
    },
    {
      title: '操作',
      valueType: 'option',
      width: 200,
      render: (_, record) => [
        <Button
          key="view"
          type="link"
          icon={<EyeOutlined />}
          onClick={() => handleView(record)}
        >
          查看画面
        </Button>,
        <Button
          key="edit"
          type="link"
          icon={<EditOutlined />}
          onClick={() => {
            setCurrentRow(record);
            setUpdateModalVisible(true);
            form.setFieldsValue(record);
          }}
        >
          编辑
        </Button>,
        <Popconfirm
          key="delete"
          title="确定要删除这个摄像头吗？"
          onConfirm={() => handleDelete(record.id)}
          okText="确定"
          cancelText="取消"
        >
          <Button
            type="link"
            danger
            icon={<DeleteOutlined />}
          >
            删除
          </Button>
        </Popconfirm>,
      ],
    },
  ];

  return (
    <PageContainer>
      <ProTable<CameraItem>
        headerTitle="摄像头管理"
        actionRef={actionRef}
        rowKey="id"
        search={{
          labelWidth: 120,
        }}
        toolBarRender={() => [
          <Button
            key="add"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => {
              setCreateModalVisible(true);
              form.resetFields();
            }}
          >
            添加摄像头
          </Button>,
        ]}
        request={async (params) => {
          // 模拟搜索过滤
          let filteredCameras = cameras;
          if (params.name) {
            filteredCameras = cameras.filter(camera => 
              camera.name.toLowerCase().includes(params.name.toLowerCase())
            );
          }
          if (params.ipAddress) {
            filteredCameras = filteredCameras.filter(camera => 
              camera.ipAddress.includes(params.ipAddress)
            );
          }
          
          return {
            data: filteredCameras,
            success: true,
            total: filteredCameras.length,
          };
        }}
        columns={columns}
        pagination={{
          defaultPageSize: 10,
          showSizeChanger: true,
          showQuickJumper: true,
        }}
      />

      {/* 添加摄像头弹窗 */}
      <Modal
        title="添加摄像头"
        open={createModalVisible}
        onCancel={() => {
          setCreateModalVisible(false);
          form.resetFields();
        }}
        onOk={() => form.submit()}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleAdd}
        >
          <Form.Item
            name="name"
            label="摄像头名称"
            rules={[{ required: true, message: '请输入摄像头名称' }]}
          >
            <Input placeholder="请输入摄像头名称" />
          </Form.Item>
          <Form.Item
            name="ipAddress"
            label="IP地址"
            rules={[
              { required: true, message: '请输入IP地址' },
              { pattern: /^(?:[0-9]{1,3}\.){3}[0-9]{1,3}(:[0-9]{1,5})?$/, message: '请输入有效的IP地址（可包含端口号）' }
            ]}
          >
            <Input placeholder="请输入IP地址，如：192.168.1.100 或 192.168.1.100:8080" />
          </Form.Item>
          <Form.Item
            name="description"
            label="描述"
          >
            <Input.TextArea placeholder="请输入描述信息" rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      {/* 编辑摄像头弹窗 */}
      <Modal
        title="编辑摄像头"
        open={updateModalVisible}
        onCancel={() => {
          setUpdateModalVisible(false);
          form.resetFields();
        }}
        onOk={() => form.submit()}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleUpdate}
        >
          <Form.Item
            name="name"
            label="摄像头名称"
            rules={[{ required: true, message: '请输入摄像头名称' }]}
          >
            <Input placeholder="请输入摄像头名称" />
          </Form.Item>
          <Form.Item
            name="ipAddress"
            label="IP地址"
            rules={[
              { required: true, message: '请输入IP地址' },
              { pattern: /^(?:[0-9]{1,3}\.){3}[0-9]{1,3}(:[0-9]{1,5})?$/, message: '请输入有效的IP地址（可包含端口号）' }
            ]}
          >
            <Input placeholder="请输入IP地址，如：192.168.1.100 或 192.168.1.100:8080" />
          </Form.Item>
          <Form.Item
            name="description"
            label="描述"
          >
            <Input.TextArea placeholder="请输入描述信息" rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      {/* 查看摄像头画面弹窗 */}
      <Modal
        title={`查看摄像头画面 - ${currentRow?.name}`}
        open={viewModalVisible}
        onCancel={() => setViewModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setViewModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={800}
        destroyOnClose
      >
        {currentRow && (
          <div>
            <Card size="small" style={{ marginBottom: 16 }}>
              <p><strong>摄像头名称：</strong>{currentRow.name}</p>
              <p><strong>IP地址：</strong>{currentRow.ipAddress}</p>
              <p><strong>描述：</strong>{currentRow.description || '无'}</p>
              <p><strong>状态：</strong>
                <span style={{ color: currentRow.status === 'online' ? '#52c41a' : '#ff4d4f' }}>
                  {currentRow.status === 'online' ? '在线' : '离线'}
                </span>
              </p>
            </Card>
            
            {currentRow.status === 'online' ? (
              <div style={{ textAlign: 'center', border: '1px solid #d9d9d9', borderRadius: '6px' }}>
                <iframe
                  src={`http://${currentRow.ipAddress}`}
                  width="100%"
                  height="400px"
                  frameBorder="0"
                  title={`摄像头画面 - ${currentRow.name}`}
                  style={{ borderRadius: '6px' }}
                  onError={() => {
                    message.error('无法加载摄像头画面，请检查IP地址是否正确或摄像头是否在线');
                  }}
                />
              </div>
            ) : (
              <div style={{ 
                textAlign: 'center', 
                padding: '100px 0', 
                backgroundColor: '#f5f5f5',
                border: '1px solid #d9d9d9',
                borderRadius: '6px'
              }}>
                <p style={{ color: '#999', fontSize: '16px' }}>摄像头离线，无法显示画面</p>
              </div>
            )}
          </div>
        )}
      </Modal>
    </PageContainer>
  );
};

export default CameraManagePage;