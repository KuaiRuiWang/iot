import { deviceAdd, deleteDevice, deviceList, updateDevice, getRuntimeDate, getRuntimeDateHistory, getRuntimeDateHistoryByPage, onlineOrOfflineDevice } from '@/services/backend/shebaokongzhiqi';
import { getProductList } from '@/services/backend/chanpinkongzhiqi';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Modal, Space, Typography, Tag, Card, Descriptions, Spin, Table } from 'antd';
import React, { useRef, useState, useEffect, useCallback } from 'react';
import CreateModal from './components/CreateModal';
import UpdateModal from './components/UpdateModal';

/**
 * 设备管理页面
 */
const DeviceManagePage: React.FC = () => {
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.DeviceListVO>();
  const [products, setProducts] = useState<API.ProductListVO[]>([]);
  const [expandedRowKeys, setExpandedRowKeys] = useState<React.Key[]>([]);
  const [runtimeData, setRuntimeData] = useState<Record<string, API.DeviceRunTimeDateVO[]>>({});
  const [loadingRuntime, setLoadingRuntime] = useState<Record<string, boolean>>({});
  const [historyModalVisible, setHistoryModalVisible] = useState<boolean>(false);
  const [historyData, setHistoryData] = useState<API.DeviceRunTimeDateHistoryVO[]>([]);
  const [loadingHistory, setLoadingHistory] = useState<boolean>(false);
  const [currentHistoryDevice, setCurrentHistoryDevice] = useState<API.DeviceListVO>();
  const [paramHistoryModalVisible, setParamHistoryModalVisible] = useState<boolean>(false);
  const [paramHistoryData, setParamHistoryData] = useState<API.DeviceRunTimeDateHistoryVO>();
  const [loadingParamHistory, setLoadingParamHistory] = useState<boolean>(false);
  const [currentParamInfo, setCurrentParamInfo] = useState<{ device: API.DeviceListVO, param: API.DeviceRunTimeDateVO }>();
  const [deviceListData, setDeviceListData] = useState<API.DeviceListVO[]>([]);
  const actionRef = useRef<ActionType>();
  const pollingIntervals = useRef<Record<string, NodeJS.Timeout>>({});

  // 获取产品列表
  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const { data, code } = await getProductList();
        if (code === 0) {
          setProducts(data || []);
        }
      } catch (error) {
        console.error('获取产品列表失败:', error);
      }
    };
    fetchProducts();
  }, []);

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.DeviceListVO) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteDevice({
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
  const confirmDelete = (record: API.DeviceListVO) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除设备"${record.name}"吗？`,
      okText: '确认',
      cancelText: '取消',
      onOk: () => handleDelete(record),
    });
  };

  /**
   * 创建设备
   */
  const handleAdd = async (fields: API.DeviceAddRequest) => {
    const hide = message.loading('正在添加');
    try {
      await deviceAdd(fields);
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
   * 更新设备
   */
  const handleUpdate = async (fields: API.DeviceUpdateRequest) => {
    const hide = message.loading('正在更新');
    try {
      await updateDevice({ ...fields, id: currentRow?.id });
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

  /**
   * 设备上线或下线
   */
  const handleOnlineOrOffline = async (record: API.DeviceListVO) => {
    const action = record.status === 1 ? '下线' : '上线';
    const hide = message.loading(`正在${action}设备`);
    try {
      const { code } = await onlineOrOfflineDevice({ id: record.id! });
      hide();
      if (code === 0) {
        message.success(`设备${action}成功`);

        // 如果设备从在线变为离线，且该设备正在轮询，则停止轮询
        if (record.status === 1 && expandedRowKeys.includes(record.id!)) {
          stopPolling(record.id!);
        }

        actionRef.current?.reload();
      } else {
        message.error(`设备${action}失败`);
      }
    } catch (error: any) {
      hide();
      message.error(`设备${action}失败：` + error.message);
    }
  };

  // 获取产品名称
  const getProductName = (productId?: number) => {
    const product = products.find(p => p.id === productId);
    return product?.name || '未知产品';
  };

  // 获取设备运行数据
  const fetchRuntimeData = useCallback(async (deviceId: number, showLoading = false) => {
    console.log(`获取设备 ${deviceId} 运行数据，显示加载: ${showLoading}`);
    try {
      if (showLoading) {
        setLoadingRuntime(prev => ({ ...prev, [deviceId]: true }));
      }
      const { data, code } = await getRuntimeDate({ id: deviceId });
      console.log(`设备 ${deviceId} 运行数据响应:`, { code, data });
      if (code === 0) {
        setRuntimeData(prev => ({ ...prev, [deviceId]: data || [] }));
      }
    } catch (error) {
      console.error('获取运行数据失败:', error);
    } finally {
      if (showLoading) {
        setLoadingRuntime(prev => ({ ...prev, [deviceId]: false }));
      }
    }
  }, []);

  // 开始轮询
  const startPolling = useCallback((deviceId: number, deviceStatus: number) => {
    console.log(`尝试开始轮询设备 ${deviceId}，状态: ${deviceStatus}`);
    // 只对在线设备（status === 1）进行轮询
    if (deviceStatus !== 1) {
      console.log(`设备 ${deviceId} 状态为 ${deviceStatus}，跳过轮询`);
      return;
    }
    console.log(`开始轮询设备 ${deviceId}`);
    // 立即获取一次数据，显示加载状态
    fetchRuntimeData(deviceId, true);
    // 设置轮询，后续轮询不显示加载状态
    const interval = setInterval(() => {
      fetchRuntimeData(deviceId, false);
    }, 3000); // 每3秒轮询一次
    pollingIntervals.current[deviceId] = interval;
  }, [fetchRuntimeData]);

  // 停止轮询
  const stopPolling = useCallback((deviceId: number) => {
    if (pollingIntervals.current[deviceId]) {
      clearInterval(pollingIntervals.current[deviceId]);
      delete pollingIntervals.current[deviceId];
    }
  }, []);

  // 处理展开行变化
  const handleExpandedRowsChange = useCallback((expandedRows: React.Key[]) => {
    console.log('展开行变化:', expandedRows);
    console.log('当前设备列表数据:', deviceListData);
    const newExpandedRows = expandedRows.filter(key => !expandedRowKeys.includes(key));
    const collapsedRows = expandedRowKeys.filter(key => !expandedRows.includes(key));

    // 为新展开的行开始轮询（只对在线设备）
    newExpandedRows.forEach(deviceId => {
      const deviceIdNum = Number(deviceId);
      // 检查设备ID的类型并进行正确的匹配
      const device = deviceListData.find(d => {
        // 尝试两种匹配方式：字符串匹配和数字匹配
        return d.id === deviceId || d.id === deviceIdNum || String(d.id) === deviceId;
      });
      console.log(`查找设备 ${deviceId} (转换为数字: ${deviceIdNum}):`, device);
      console.log('设备列表中的所有设备:', deviceListData.map(d => ({ id: d.id, name: d.name, status: d.status, idType: typeof d.id })));
      if (device) {
        startPolling(deviceIdNum, device.status || 0);
      } else {
        console.log(`未找到设备 ${deviceId}，设备列表:`, deviceListData);
      }
    });

    // 为收起的行停止轮询
    collapsedRows.forEach(deviceId => {
      stopPolling(Number(deviceId));
    });

    setExpandedRowKeys(expandedRows);
  }, [expandedRowKeys, startPolling, stopPolling, deviceListData]);

  // 清理轮询
  useEffect(() => {
    return () => {
      Object.values(pollingIntervals.current).forEach(interval => {
        clearInterval(interval);
      });
    };
  }, []);

  // 获取设备历史运行数据
  const fetchHistoryData = async (deviceId: number) => {
    setLoadingHistory(true);
    try {
      const { data, code } = await getRuntimeDateHistory({ id: deviceId });
      if (code === 0) {
        setHistoryData(data || []);
      } else {
        message.error('获取历史数据失败');
      }
    } catch (error) {
      console.error('获取历史数据失败:', error);
      message.error('获取历史数据失败');
    } finally {
      setLoadingHistory(false);
    }
  };

  // 打开历史数据模态框
  const handleShowHistory = (record: API.DeviceListVO) => {
    setCurrentHistoryDevice(record);
    setHistoryModalVisible(true);
    fetchHistoryData(record.id!);
  };

  // 获取单个参数历史数据
  const fetchParamHistoryData = async (device: API.DeviceListVO, param: API.DeviceRunTimeDateVO, current: number = 1, pageSize: number = 20) => {
    console.log('开始获取参数历史数据:', { device, param, current, pageSize });
    setLoadingParamHistory(true);
    try {
      // 直接使用运行数据中的attributeId
      const attributeId = param.attributeId;
      console.log('使用的attributeId:', attributeId);

      if (!attributeId) {
        console.error('参数中没有attributeId:', param);
        message.error('参数中缺少attributeId信息');
        setLoadingParamHistory(false);
        return;
      }

      console.log('准备发送请求:', {
        deviceId: device.id,
        attributeId: attributeId,
        current,
        pageSize
      });

      const { data, code } = await getRuntimeDateHistoryByPage({
        deviceId: device.id,
        attributeId: attributeId,
        current,
        pageSize
      });

      console.log('请求响应:', { code, data });

      if (code === 0) {
        // 处理新的API返回数据结构
        const historyData = {
          records: data?.records?.[0]?.runTimeDate || [],
          current: parseInt(data?.current || current.toString()),
          size: parseInt(data?.size || pageSize.toString()),
          total: parseInt(data?.total || '0'),
        };
        setParamHistoryData(historyData);
      } else {
        message.error('获取参数历史数据失败');
      }
    } catch (error) {
      console.error('获取参数历史数据失败:', error);
      message.error('获取参数历史数据失败');
    } finally {
      setLoadingParamHistory(false);
    }
  };

  // 打开参数历史数据模态框
  const handleShowParamHistory = (device: API.DeviceListVO, param: API.DeviceRunTimeDateVO) => {
    console.log('点击查看历史数据按钮:', { device, param });
    setCurrentParamInfo({ device, param });
    setParamHistoryModalVisible(true);
    fetchParamHistoryData(device, param);
  };

  // 渲染展开行内容
  const renderExpandedRow = (record: API.DeviceListVO) => {
    const deviceId = record.id!;
    const data = runtimeData[deviceId] || [];
    const loading = loadingRuntime[deviceId] || false;

    return (
      <Card title="设备运行数据" size="small" style={{ margin: '8px 0' }}>
        {loading ? (
          <div style={{ textAlign: 'center', padding: '20px' }}>
            <Spin tip="加载运行数据中..." />
          </div>
        ) : data.length > 0 ? (
          <div style={{ maxHeight: '400px', overflowY: 'auto' }}>
            {data.map((item, index) => (
              <Card
                key={index}
                size="small"
                style={{ marginBottom: '10px' }}
                extra={
                  <Button
                    type="link"
                    size="small"
                    onClick={() => handleShowParamHistory(record, item)}
                  >
                    查看历史数据
                  </Button>
                }
              >
                <Descriptions size="small" column={4}>
                  <Descriptions.Item label="参数名称">{item.name}</Descriptions.Item>
                  <Descriptions.Item label="参数值">{item.value}</Descriptions.Item>
                  <Descriptions.Item label="单位">{item.unit || '-'}</Descriptions.Item>
                  <Descriptions.Item label="值名称">{item.valueName || '-'}</Descriptions.Item>
                </Descriptions>
              </Card>
            ))}
          </div>
        ) : (
          <div style={{ textAlign: 'center', padding: '20px', color: '#999' }}>
            暂无运行数据
          </div>
        )}
      </Card>
    );
  };

  const columns: ProColumns<API.DeviceListVO>[] = [
    {
      title: '设备名称',
      dataIndex: 'name',
      valueType: 'text',
      formItemProps: {
        rules: [
          {
            required: true,
            message: '设备名称为必填项',
          },
        ],
      },
    },
    {
      title: '设备描述',
      dataIndex: 'description',
      valueType: 'text',
      hideInSearch: true,
      ellipsis: true,
    },
    {
      title: '所属主题',
      dataIndex: 'topic',
      valueType: 'text',
      hideInSearch: true,
      ellipsis: true,
    },
    {
      title: '所属产品',
      dataIndex: 'productId',
      valueType: 'select',
      valueEnum: products.reduce((acc, product) => {
        acc[product.id!] = {
          text: product.name,
        };
        return acc;
      }, {} as Record<string, { text: string }>),
      render: (_, record) => {
        return (
          <Tag color="blue">
            {getProductName(record.productId)}
          </Tag>
        );
      },
    },
    {
      title: '设备状态',
      dataIndex: 'status',
      valueType: 'select',
      valueEnum: {
        0: {
          text: '离线',
          status: 'Default',
        },
        1: {
          text: '在线',
          status: 'Success',
        },
      },
      render: (_, record) => {
        return (
          <Tag color={record.status === 1 ? 'green' : 'red'}>
            {record.status === 1 ? '在线' : '离线'}
          </Tag>
        );
      },
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      valueType: 'dateTime',
      hideInSearch: true,
      hideInForm: true,
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      width: 260,
      render: (_, record) => (
        <Space size="middle">
          <Typography.Link
            onClick={() => {
              setCurrentRow(record);
              setUpdateModalVisible(true);
            }}
          >
            修改
          </Typography.Link>
          <Typography.Link
            onClick={() => handleShowHistory(record)}
          >
            查看历史数据
          </Typography.Link>
          <Typography.Link
            onClick={() => handleOnlineOrOffline(record)}
          >
            {record.status === 1 ? '下线' : '上线'}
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
      <ProTable<API.DeviceListVO>
        headerTitle={'设备管理'}
        actionRef={actionRef}
        rowKey="id"
        search={{
          labelWidth: 120,
        }}
        expandable={{
          expandedRowKeys,
          onExpandedRowsChange: handleExpandedRowsChange,
          expandedRowRender: renderExpandedRow,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCreateModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建设备
          </Button>,
        ]}
        request={async (params) => {
          try {
            const { data, code } = await deviceList();

            if (code !== 0) {
              message.error('获取数据失败');
              return {
                success: false,
                data: [],
                total: 0,
              };
            }

            // 更新设备列表数据状态
            console.log('更新设备列表数据:', data);
            setDeviceListData(data || []);

            // 根据搜索条件过滤数据
            let filteredData = data || [];
            if (params.name) {
              filteredData = filteredData.filter(item =>
                item.name?.toLowerCase().includes(params.name.toLowerCase())
              );
            }
            if (params.productId) {
              filteredData = filteredData.filter(item => item.productId === params.productId);
            }
            if (params.status !== undefined) {
              filteredData = filteredData.filter(item => item.status === params.status);
            }

            return {
              success: true,
              data: filteredData,
              total: filteredData.length,
            };
          } catch (error: any) {
            message.error('获取数据失败：' + error.message);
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
        products={products}
        onSubmit={handleAdd}
        onCancel={() => {
          setCreateModalVisible(false);
        }}
      />
      <UpdateModal
        visible={updateModalVisible}
        currentRow={currentRow}
        onSubmit={handleUpdate}
        onCancel={() => {
          setUpdateModalVisible(false);
          setCurrentRow(undefined);
        }}
      />
      <Modal
        title={`设备历史运行数据 - ${currentHistoryDevice?.name || ''}`}
        open={historyModalVisible}
        onCancel={() => {
          setHistoryModalVisible(false);
          setCurrentHistoryDevice(undefined);
          setHistoryData([]);
        }}
        footer={[
          <Button key="close" onClick={() => {
            setHistoryModalVisible(false);
            setCurrentHistoryDevice(undefined);
            setHistoryData([]);
          }}>
            关闭
          </Button>
        ]}
        width={1000}
      >
        {loadingHistory ? (
          <div style={{ textAlign: 'center', padding: '50px' }}>
            <Spin size="large" tip="加载历史数据中..." />
          </div>
        ) : historyData.length > 0 ? (
          <div>
            {historyData.map((item, index) => {
              const columns = [
                {
                  title: '时间',
                  dataIndex: 'time',
                  key: 'time',
                },
                {
                  title: '数值',
                  dataIndex: 'value',
                  key: 'value',
                },
              ];

              const tableData = item.runTimeDate?.map((record, recordIndex) => ({
                key: recordIndex,
                time: record.time,
                value: record.value,
              })) || [];

              return (
                <Card
                  key={index}
                  title={`${item.name} ${item.valueName ? `(${item.valueName})` : ''}`}
                  size="small"
                  style={{ marginBottom: '16px' }}
                >
                  <div style={{ marginBottom: '8px' }}>
                    <strong>单位：</strong>{item.unit || '无'}
                  </div>
                  <Table
                    columns={columns}
                    dataSource={tableData}
                    pagination={{
                      pageSize: 10,
                      showSizeChanger: false,
                      showQuickJumper: true,
                    }}
                    size="small"
                    scroll={{ y: 300 }}
                  />
                </Card>
              );
            })}
          </div>
        ) : (
          <div style={{ textAlign: 'center', padding: '50px', color: '#999' }}>
            暂无历史数据
          </div>
        )}
      </Modal>
      <Modal
        title={`参数历史数据 - ${currentParamInfo?.device?.name || ''} - ${currentParamInfo?.param?.name || ''}`}
        open={paramHistoryModalVisible}
        onCancel={() => {
          setParamHistoryModalVisible(false);
          setCurrentParamInfo(undefined);
          setParamHistoryData(undefined);
        }}
        footer={[
          <Button key="close" onClick={() => {
            setParamHistoryModalVisible(false);
            setCurrentParamInfo(undefined);
            setParamHistoryData(undefined);
          }}>
            关闭
          </Button>
        ]}
        width={800}
      >
        {loadingParamHistory ? (
          <div style={{ textAlign: 'center', padding: '50px' }}>
            <Spin size="large" tip="加载参数历史数据中..." />
          </div>
        ) : paramHistoryData?.records && paramHistoryData.records.length > 0 ? (
          <div>
            <div style={{ marginBottom: '16px' }}>
              <strong>参数信息：</strong>
              <Tag color="blue" style={{ marginLeft: '8px' }}>
                {currentParamInfo?.param?.name}
              </Tag>
              {currentParamInfo?.param?.unit && (
                <Tag color="green">
                  单位：{currentParamInfo.param.unit}
                </Tag>
              )}
              {currentParamInfo?.param?.valueName && (
                <Tag color="orange">
                  值名称：{currentParamInfo.param.valueName}
                </Tag>
              )}
            </div>
            <Table
              columns={[
                {
                  title: '时间',
                  dataIndex: 'time',
                  key: 'time',
                  width: 200,
                },
                {
                  title: '数值',
                  dataIndex: 'value',
                  key: 'value',
                },
              ]}
              dataSource={paramHistoryData.records.map((record, index) => ({
                key: index,
                time: record.time,
                value: record.value,
              }))}
              pagination={{
                current: paramHistoryData.current,
                pageSize: paramHistoryData.size,
                total: paramHistoryData.total,
                showSizeChanger: true,
                showQuickJumper: true,
                showTotal: (total, range) => `第 ${range[0]}-${range[1]} 条/共 ${total} 条`,
                defaultPageSize: 20,
                pageSizeOptions: ['10', '20', '50', '100'],
                onChange: (page, pageSize) => {
                  if (currentParamInfo) {
                    fetchParamHistoryData(currentParamInfo.device, currentParamInfo.param, page, pageSize);
                  }
                },
              }}
              size="small"
              scroll={{ y: 400 }}
            />
          </div>
        ) : (
          <div style={{ textAlign: 'center', padding: '50px', color: '#999' }}>
            暂无参数历史数据
          </div>
        )}
      </Modal>
    </PageContainer>
  );
};

export default DeviceManagePage;