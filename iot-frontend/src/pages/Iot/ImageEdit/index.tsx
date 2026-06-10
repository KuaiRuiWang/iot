import { getImageEditListByPage, imagEditByApiById } from '@/services/backend/tupianbiaozhujiekou';
import { PlusOutlined, EyeOutlined, EditOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Space, Image, Tag, Modal } from 'antd';
import React, { useRef, useState } from 'react';

/**
 * 图片标注管理页面
 */
const ImageEditManagePage: React.FC = () => {
  const [previewVisible, setPreviewVisible] = useState<boolean>(false);
  const [previewImage, setPreviewImage] = useState<string>('');
  const [previewTitle, setPreviewTitle] = useState<string>('');
  const actionRef = useRef<ActionType>();

  /**
   * 预览图片
   */
  const handlePreview = (imageUrl: string, title: string) => {
    setPreviewImage(imageUrl);
    setPreviewTitle(title);
    setPreviewVisible(true);
  };

  /**
   * 关闭预览
   */
  const handlePreviewCancel = () => {
    setPreviewVisible(false);
    setPreviewImage('');
    setPreviewTitle('');
  };

  /**
   * 处理图片标注
   */
  const handleImageAnnotation = async (record: API.ImageEdit) => {
    try {
      const response = await imagEditByApiById({
        id: record.id,
      });

      if (response.code === 0) {
        message.success('图片标注成功');
        // 刷新表格数据
        actionRef.current?.reload();
      } else {
        message.error(response.message || '图片标注失败');
      }
    } catch (error: any) {
      message.error('图片标注失败：' + error.message);
    }
  };

  /**
   * 表格列定义
   */
  const columns: ProColumns<API.ImageEdit>[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      valueType: 'text',
      width: 80,
      search: false,
    },
    {
      title: '设备ID',
      dataIndex: 'deviceId',
      valueType: 'text',
      width: 100,
    },
    {
      title: '设备信息',
      dataIndex: 'deviceInfo',
      valueType: 'text',
      width: 150,
      ellipsis: true,
    },
    {
      title: '标注信息',
      dataIndex: 'marked',
      valueType: 'text',
      width: 150,
      ellipsis: true,
    },
    {
      title: '原始图片',
      dataIndex: 'originalImageUrl',
      valueType: 'text',
      width: 120,
      search: false,
      render: (_, record) => {
        if (!record.originalImageUrl) {
          return <Tag color="default">无图片</Tag>;
        }
        return (
          <Space>
            <Image
              width={60}
              height={40}
              src={record.originalImageUrl}
              style={{ objectFit: 'cover', borderRadius: 4 }}
              fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxN"
            />
            <Button
              type="link"
              size="small"
              icon={<EyeOutlined />}
              onClick={() => handlePreview(record.originalImageUrl!, '原始图片')}
            >
              预览
            </Button>
          </Space>
        );
      },
    },
    {
      title: '标注图片',
      dataIndex: 'markedImageUrl',
      valueType: 'text',
      width: 120,
      search: false,
      render: (_, record) => {
        if (!record.markedImageUrl) {
          return <Tag color="orange">未标注</Tag>;
        }
        return (
          <Space>
            <Image
              width={60}
              height={40}
              src={record.markedImageUrl}
              style={{ objectFit: 'cover', borderRadius: 4 }}
              fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxN"
            />
            <Button
              type="link"
              size="small"
              icon={<EyeOutlined />}
              onClick={() => handlePreview(record.markedImageUrl!, '标注图片')}
            >
              预览
            </Button>
          </Space>
        );
      },
    },
    {
      title: '创建时间',
      dataIndex: 'createdTime',
      valueType: 'dateTime',
      width: 160,
      search: false,
      sorter: true,
    },
    {
      title: '更新时间',
      dataIndex: 'updatedTime',
      valueType: 'dateTime',
      width: 160,
      search: false,
      sorter: true,
    },
    {
      title: '操作',
      valueType: 'option',
      width: 180,
      render: (_, record) => [
        <Button
          key="view"
          type="link"
          size="small"
          onClick={() => {
            // 这里可以添加查看详情的逻辑
            message.info('查看详情功能待开发');
          }}
        >
          查看详情
        </Button>,
        <Button
          key="annotate"
          type="link"
          size="small"
          icon={<EditOutlined />}
          onClick={() => handleImageAnnotation(record)}
        >
          标注
        </Button>,
      ],
    },
  ];

  return (
    <PageContainer
      header={{
        title: '图片标注管理',
        breadcrumb: {
          items: [
            {
              path: '/iot',
              title: 'IoT管理',
            },
            {
              title: '图片标注',
            },
          ],
        },
      }}
    >
      <ProTable<API.ImageEdit>
        headerTitle="图片标注列表"
        actionRef={actionRef}
        rowKey="id"
        search={{
          labelWidth: 120,
          defaultCollapsed: false,
        }}
        toolBarRender={() => [
          <Button
            key="refresh"
            onClick={() => {
              actionRef.current?.reload();
            }}
          >
            刷新
          </Button>,
        ]}
        request={async (params, sort) => {
          try {
            const { current = 1, pageSize = 10, deviceId, deviceInfo } = params;
            const { sortField, sortOrder } = sort || {};

            const queryParams: API.ImageEditQueryRequest = {
              current,
              pageSize,
              deviceId: deviceId ? Number(deviceId) : undefined,
              deviceInfo,
              sortField,
              sortOrder: sortOrder === 'ascend' ? 'asc' : sortOrder === 'descend' ? 'desc' : undefined,
            };

            const response = await getImageEditListByPage(queryParams);

            if (response.code === 0 && response.data) {
              return {
                data: response.data.records || [],
                success: true,
                total: response.data.total || 0,
              };
            } else {
              message.error(response.message || '获取数据失败');
              return {
                data: [],
                success: false,
                total: 0,
              };
            }
          } catch (error: any) {
            message.error('获取数据失败：' + error.message);
            return {
              data: [],
              success: false,
              total: 0,
            };
          }
        }}
        columns={columns}
        pagination={{
          defaultPageSize: 10,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total, range) => `第 ${range[0]}-${range[1]} 条/总共 ${total} 条`,
        }}
      />

      {/* 图片预览模态框 */}
      <Modal
        open={previewVisible}
        title={previewTitle}
        footer={null}
        onCancel={handlePreviewCancel}
        width={800}
        centered
      >
        <div style={{ textAlign: 'center' }}>
          <Image
            src={previewImage}
            style={{ maxWidth: '100%', maxHeight: '70vh' }}
            fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxN"
          />
        </div>
      </Modal>
    </PageContainer>
  );
};

export default ImageEditManagePage;
