import { addProduct, deleteProduct, getProductList, updateProduct } from '@/services/backend/chanpinkongzhiqi';
import { attributeList } from '@/services/backend/shebaoshuxingkongzhiqi';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Modal, Space, Typography, Tag } from 'antd';
import React, { useRef, useState, useEffect } from 'react';
import CreateModal from './components/CreateModal';
import UpdateModal from './components/UpdateModal';

/**
 * 产品管理页面
 */
const ProductPage: React.FC = () => {
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.ProductListVO>();
  const [attributes, setAttributes] = useState<API.Attribute[]>([]);
  const actionRef = useRef<ActionType>();

  // 获取属性列表
  useEffect(() => {
    const fetchAttributes = async () => {
      try {
        const { data, code } = await attributeList();
        if (code === 0) {
          setAttributes(data || []);
        }
      } catch (error) {
        console.error('获取属性列表失败:', error);
      }
    };
    fetchAttributes();
  }, []);

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.ProductListVO) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteProduct({
        id: row.id as number,
      });
      hide();
      message.success('删除成功');
      actionRef?.current?.reload();
      return true;
    } catch (error: any) {
      hide();
      message.error('删除失败，' + error.message);
      return false;
    }
  };

  /**
   * 确认删除
   */
  const confirmDelete = (record: API.ProductListVO) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除产品"${record.name}"吗？`,
      okText: '确认',
      cancelText: '取消',
      onOk: () => handleDelete(record),
    });
  };

  /**
   * 创建产品
   */
  const handleAdd = async (fields: API.ProductAddRequest) => {
    const hide = message.loading('正在添加');
    try {
      await addProduct(fields);
      hide();
      message.success('添加成功');
      setCreateModalVisible(false);
      actionRef.current?.reload();
      return true;
    } catch (error: any) {
      hide();
      message.error('添加失败，' + error.message);
      return false;
    }
  };

  /**
   * 更新产品
   */
  const handleUpdate = async (fields: API.ProductUpdateRequest) => {
    const hide = message.loading('正在更新');
    try {
      await updateProduct({ ...fields, id: currentRow?.id });
      hide();
      message.success('更新成功');
      setUpdateModalVisible(false);
      setCurrentRow(undefined);
      actionRef.current?.reload();
      return true;
    } catch (error: any) {
      hide();
      message.error('更新失败，' + error.message);
      return false;
    }
  };

  // 获取属性显示信息
  const getAttributeDisplayInfo = (productAttributes?: API.Attribute[]) => {
    if (!productAttributes || productAttributes.length === 0) return [];
    return productAttributes.map(attr => ({
      name: attr.name || '未知属性',
      valueName: attr.valueName,
      unit: attr.unit,
      dataType: attr.dataType
    }));
  };

  const columns: ProColumns<API.ProductListVO>[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      valueType: 'text',
      hideInSearch: true,
      hideInTable: true,
      width: 80,
    },
    {
      title: '产品名称',
      dataIndex: 'name',
      valueType: 'text',
      formItemProps: {
        rules: [
          {
            required: true,
            message: '产品名称为必填项',
          },
        ],
      },
    },
    {
      title: '关联属性',
      dataIndex: 'attributes',
      hideInSearch: true,
      render: (_, record) => {
        const attributeInfo = getAttributeDisplayInfo(record.attributes);
        return (
          <Space wrap>
            {attributeInfo.map((attr, index) => (
              <Tag key={index} color="blue" title={`${attr.valueName} (${attr.unit || '无单位'}) - ${attr.dataType}`}>
                {attr.name}
              </Tag>
            ))}
            {attributeInfo.length === 0 && <span style={{ color: '#999' }}>暂无关联属性</span>}
          </Space>
        );
      },
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => (
        <Space>
          <Typography.Link
            onClick={() => {
              setCurrentRow(record);
              setUpdateModalVisible(true);
            }}
          >
            修改
          </Typography.Link>
          <Typography.Link type="danger" onClick={() => confirmDelete(record)}>
            删除
          </Typography.Link>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer>
      <ProTable<API.ProductListVO>
        headerTitle={'产品管理'}
        actionRef={actionRef}
        rowKey="id"
        search={{
          labelWidth: 120,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCreateModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建产品
          </Button>,
        ]}
        request={async (params) => {
          try {
            const { data, code } = await getProductList();

            if (code !== 0) {
              message.error('获取数据失败');
              return {
                success: false,
                data: [],
                total: 0,
              };
            }

            // 根据搜索条件过滤数据
            let filteredData = data || [];
            if (params.name) {
              filteredData = filteredData.filter(item =>
                item.name?.toLowerCase().includes(params.name.toLowerCase())
              );
            }

            return {
              success: true,
              data: filteredData,
              total: filteredData.length,
            };
          } catch (error: any) {
            message.error('获取数据失败，' + error.message);
            return {
              success: false,
              data: [],
              total: 0,
            };
          }
        }}
        columns={columns}
      />
      <CreateModal
        visible={createModalVisible}
        attributes={attributes}
        onSubmit={handleAdd}
        onCancel={() => {
          setCreateModalVisible(false);
        }}
      />
      <UpdateModal
        visible={updateModalVisible}
        attributes={attributes}
        initialValues={currentRow}
        onSubmit={handleUpdate}
        onCancel={() => {
          setUpdateModalVisible(false);
          setCurrentRow(undefined);
        }}
      />
    </PageContainer>
  );
};

export default ProductPage;