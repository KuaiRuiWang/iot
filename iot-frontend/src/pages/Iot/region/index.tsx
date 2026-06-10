import { addRegion, getRegionList, deleteRegion, getRegionDeviceList } from '@/services/backend/quyukongzhiqi';
import { getRuntimeDate } from '@/services/backend/shebaokongzhiqi';
import { PlusOutlined, UserAddOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Modal, Space, Typography, Tag, Table } from 'antd';
import React, { useRef, useState, useEffect } from 'react';
import CreateModal from './components/CreateModal';
import UpdateModal from './components/UpdateModal';
import AddDeviceModal from './components/AddDeviceModal';

const { Text } = Typography;

/**
 * 区域管理页面
 */
const RegionManagePage: React.FC = () => {
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  const [addDeviceModalVisible, setAddDeviceModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.RegionListVO>();
  const [expandedRowKeys, setExpandedRowKeys] = useState<readonly React.Key[]>([]);
  const [deviceData, setDeviceData] = useState<Record<number, API.DeviceListVO[]>>({});
  const [deviceRuntimeData, setDeviceRuntimeData] = useState<Record<string, API.DeviceRunTimeDateVO[]>>({});
  const [pollingTimers, setPollingTimers] = useState<Record<string, NodeJS.Timeout>>({});
  const actionRef = useRef<ActionType>();

  /**
   * 获取区域下的设备列表
   */
  const fetchRegionDevices = async (regionId: number) => {
    try {
      const { data, code } = await getRegionDeviceList({ regionId });
      if (code === 0) {
        setDeviceData(prev => ({
          ...prev,
          [regionId]: data || []
        }));
        // 开始轮询设备实时数据
        startPollingDeviceData(data || []);
      }
    } catch (error) {
      message.error('获取设备列表失败');
    }
  };

  /**
   * 获取设备实时数据
   */
  const fetchDeviceRuntimeData = async (deviceId: string) => {
    try {
      const { data, code } = await getRuntimeDate({ id: parseInt(deviceId) });
      if (code === 0) {
        setDeviceRuntimeData(prev => ({
          ...prev,
          [deviceId]: data || []
        }));
      }
    } catch (error) {
      console.error(`获取设备${deviceId}实时数据失败:`, error);
    }
  };

  /**
   * 开始轮询设备数据
   */
  const startPollingDeviceData = (devices: API.DeviceListVO[]) => {
    devices.forEach(device => {
      if (device.deviceId) {
        // 立即获取一次数据
        fetchDeviceRuntimeData(device.deviceId);
        
        // 设置轮询定时器（每5秒轮询一次）
        const timer = setInterval(() => {
          fetchDeviceRuntimeData(device.deviceId!);
        }, 5000);
        
        setPollingTimers(prev => ({
          ...prev,
          [device.deviceId!]: timer
        }));
      }
    });
  };

  /**
   * 停止轮询设备数据
   */
  const stopPollingDeviceData = (devices: API.DeviceListVO[]) => {
    devices.forEach(device => {
      if (device.deviceId) {
        setPollingTimers(prev => {
          if (prev[device.deviceId!]) {
            clearInterval(prev[device.deviceId!]);
            const newTimers = { ...prev };
            delete newTimers[device.deviceId!];
            return newTimers;
          }
          return prev;
        });
      }
    });
  };

  /**
   * 处理展开行变化
   */
  const handleExpand = (expanded: boolean, record: API.RegionListVO) => {
    if (expanded && record.id) {
      fetchRegionDevices(record.id);
    } else if (!expanded && record.id) {
      // 收起时停止轮询
      const devices = deviceData[record.id] || [];
      stopPollingDeviceData(devices);
    }
  };

  // 组件卸载时清理所有定时器
  useEffect(() => {
    return () => {
      setPollingTimers(prev => {
        Object.values(prev).forEach(timer => {
          clearInterval(timer);
        });
        return {};
      });
    };
  }, []);

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.RegionListVO) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteRegion({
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
   * 表格列定义
   */
  const columns: ProColumns<API.RegionListVO>[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      valueType: 'text',
      hideInForm: true,
      hideInTable: true,
      width: 80,
    },
    {
      title: '区域名称',
      dataIndex: 'name',
      valueType: 'text',
      formItemProps: {
        rules: [
          {
            required: true,
            message: '区域名称为必填项',
          },
        ],
      },
    },
    {
      title: '描述',
      dataIndex: 'description',
      valueType: 'textarea',
      hideInSearch: true,
    },
    {
      title: '地址',
      dataIndex: 'address',
      valueType: 'text',
      hideInForm: true,
      render: (_, record) => {
        const addressParts = [
          record.province,
          record.city,
          record.area,
          record.street
        ].filter(part => part && part.trim() !== '');
        
        const fullAddress = addressParts.join(' ');
        return (
          <Text>{fullAddress || '-'}</Text>
        );
      },
    },

    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => [
        <a
          key="config"
          onClick={() => {
            setCurrentRow(record);
            setUpdateModalVisible(true);
          }}
        >
          修改
        </a>,
        <a
          key="addDevice"
          onClick={() => {
            setCurrentRow(record);
            setAddDeviceModalVisible(true);
          }}
        >
          添加设备
        </a>,
        <a
          key="delete"
          style={{ color: 'red' }}
          onClick={() => {
            Modal.confirm({
              title: '确认删除',
              content: `确定要删除区域"${record.name}"吗？`,
              okText: '确认',
              cancelText: '取消',
              onOk: () => handleDelete(record),
            });
          }}
        >
          删除
        </a>,
      ],
    },
  ];

  return (
    <PageContainer>
      <ProTable<API.RegionListVO, API.PageParams>
        headerTitle={'区域管理'}
        actionRef={actionRef}
        rowKey="id"
        search={{
          labelWidth: 120,
        }}
        expandable={{
          expandedRowRender: (record) => {
            const devices = deviceData[record.id!] || [];
            const deviceColumns = [
              {
                title: '设备名称',
                dataIndex: 'name',
                key: 'name',
              },
            
              {
                title: '设备状态',
                dataIndex: 'status',
                key: 'status',
                render: (status: number) => (
                  <Tag color={status === 1 ? 'green' : 'red'}>
                    {status === 1 ? '在线' : '离线'}
                  </Tag>
                ),
              },
              {
                title: '实时数据',
                dataIndex: 'deviceId',
                key: 'runtimeData',
                render: (deviceId: string) => {
                  const runtimeData = deviceRuntimeData[deviceId] || [];
                  if (runtimeData.length === 0) {
                    return <span style={{ color: '#999' }}>暂无数据</span>;
                  }
                  return (
                    <Space wrap>
                      {runtimeData.map((data, index) => (
                        <Tag key={index} color="cyan" title={`${data.name}(${data.valueName})`}>
                          {data.name}({data.valueName}):{data.value} {data.unit}
                        </Tag>
                      ))}
                    </Space>
                  );
                },
              }
            ];

            return (
              <Table
                columns={deviceColumns}
                dataSource={devices}
                pagination={false}
                size="small"
                rowKey="id"
                locale={{ emptyText: '该区域暂无设备' }}
              />
            );
          },
          onExpand: handleExpand,
          expandedRowKeys,
          onExpandedRowsChange: setExpandedRowKeys,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCreateModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建区域
          </Button>,
        ]}
        request={async (params, sort, filter) => {
          try {
            const { data, code } = await getRegionList();
            if (code === 0) {
              return {
                data: data || [],
                success: true,
                total: data?.length || 0,
              };
            }
            return {
              data: [],
              success: false,
              total: 0,
            };
          } catch (error) {
            return {
              data: [],
              success: false,
              total: 0,
            };
          }
        }}
        columns={columns}
      />
      <CreateModal
        visible={createModalVisible}
        onVisibleChange={setCreateModalVisible}
        onSubmitSuccess={() => {
          setCreateModalVisible(false);
          actionRef.current?.reload();
        }}
      />
      <UpdateModal
        visible={updateModalVisible}
        onVisibleChange={setUpdateModalVisible}
        onSubmitSuccess={() => {
          setUpdateModalVisible(false);
          setCurrentRow(undefined);
          actionRef.current?.reload();
        }}
        values={currentRow || {}}
      />
      <AddDeviceModal
        visible={addDeviceModalVisible}
        onVisibleChange={setAddDeviceModalVisible}
        onSubmitSuccess={() => {
          setAddDeviceModalVisible(false);
          setCurrentRow(undefined);
          // 刷新当前展开的设备列表
          if (currentRow?.id) {
            fetchRegionDevices(currentRow.id);
          }
        }}
        regionId={currentRow?.id}
        regionName={currentRow?.name}
      />
    </PageContainer>
  );
};

export default RegionManagePage;