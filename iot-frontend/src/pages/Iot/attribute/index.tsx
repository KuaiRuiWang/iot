import { addAttribute, deleteAttribute, getAttributeDataTypeNames, attributeList, updateAttribute, getAttributeRule } from '@/services/backend/shebaoshuxingkongzhiqi';
import { PlusOutlined, SettingOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Modal, Space, Typography, Tag, Spin } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import CreateModal from './components/CreateModal';
import UpdateModal from './components/UpdateModal';
import RuleModal from './components/RuleModal';

/**
 * 设备属性管理页面
 *
 * @constructor
 */
const AttributeManagePage: React.FC = () => {
  // 是否显示新建窗口
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  // 是否显示更新窗口
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  // 是否显示规则管理窗口
  const [ruleModalVisible, setRuleModalVisible] = useState<boolean>(false);
  const actionRef = useRef<ActionType>();
  // 当前用户点击的数据
  const [currentRow, setCurrentRow] = useState<API.Attribute>();
  // 当前属性的规则数据
  const [currentRules, setCurrentRules] = useState<API.AttributeRuleVO[]>([]);
  // 展开的行keys
  const [expandedRowKeys, setExpandedRowKeys] = useState<React.Key[]>([]);
  // 规则加载状态
  const [rulesLoading, setRulesLoading] = useState<Record<number, boolean>>({});
  // 规则数据缓存
  const [rulesCache, setRulesCache] = useState<Record<number, API.AttributeRuleVO[]>>({});
  const [dataTypes, setDataTypes] = useState<string[]>([]);

  // 获取数据类型列表
  useEffect(() => {
    const fetchDataTypes = async () => {
      try {
        const { data, code } = await getAttributeDataTypeNames();
        if (code === 0) {
          setDataTypes(data || []);
        }
      } catch (error) {
        console.error('获取数据类型列表失败:', error);
        // 如果获取失败，使用默认选项
        setDataTypes(['string', 'number', 'boolean', 'date']);
      }
    };
    fetchDataTypes();
  }, []);

  /**
   * 获取属性规则
   */
  const fetchAttributeRules = async (attributeId: number) => {
    if (rulesCache[attributeId]) {
      return rulesCache[attributeId];
    }

    setRulesLoading(prev => ({ ...prev, [attributeId]: true }));
    try {
      const { data, code } = await getAttributeRule({ attributeId });
      if (code === 0) {
        const rules = data || [];
        setRulesCache(prev => ({ ...prev, [attributeId]: rules }));
        return rules;
      }
    } catch (error) {
      console.error('获取属性规则失败:', error);
    } finally {
      setRulesLoading(prev => ({ ...prev, [attributeId]: false }));
    }
    return [];
  };

  /**
   * 处理行展开
   */
  const handleExpand = async (expanded: boolean, record: API.Attribute) => {
    if (expanded && record.id) {
      await fetchAttributeRules(record.id);
    }
  };

  /**
   * 打开规则管理弹窗
   */
  const handleOpenRuleModal = async (record: API.Attribute) => {
    if (!record.id) return;
    
    setCurrentRow(record);
    const rules = await fetchAttributeRules(record.id);
    setCurrentRules(rules);
    setRuleModalVisible(true);
  };

  /**
   * 规则管理成功回调
   */
  const handleRuleSuccess = async () => {
    if (currentRow?.id) {
      // 清除缓存，重新获取
      setRulesCache(prev => {
        const newCache = { ...prev };
        delete newCache[currentRow.id!];
        return newCache;
      });
      
      const rules = await fetchAttributeRules(currentRow.id);
      setCurrentRules(rules);
    }
  };

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.Attribute) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteAttribute({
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
  const confirmDelete = (record: API.Attribute) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除属性"${record.name}"吗？`,
      okText: '确认',
      cancelText: '取消',
      onOk: () => handleDelete(record),
    });
  };

  /**
   * 表格列配置
   */
  const columns: ProColumns<API.Attribute>[] = [
    {
      title: '属性名称',
      dataIndex: 'name',
      valueType: 'text',
      formItemProps: {
        rules: [
          {
            required: true,
            message: '属性名称为必填项',
          },
        ],
      },
    },
    {
      title: '属性字段名',
      dataIndex: 'valueName',
      valueType: 'text',
      hideInSearch: true,
    },
    {
      title: '单位',
      dataIndex: 'unit',
      valueType: 'text',
      hideInSearch: true,
    },
    {
      title: '数据类型',
      dataIndex: 'dataType',
      valueType: 'select',
      valueEnum: dataTypes.reduce((acc, type) => {
        acc[type] = {
          text: type === 'string' ? '字符串' :
            type === 'number' ? '数字' :
              type === 'boolean' ? '布尔值' :
                type === 'date' ? '日期' : type
        };
        return acc;
      }, {} as Record<string, { text: string }>),
      formItemProps: {
        rules: [
          {
            required: true,
            message: '数据类型为必填项',
          },
        ],
      },
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      width: 200,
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
            onClick={() => handleOpenRuleModal(record)}
          >
            <SettingOutlined /> 规则管理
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
      <ProTable<API.Attribute>
        headerTitle={'设备属性管理'}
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
            <PlusOutlined /> 新建属性
          </Button>,
        ]}
        expandable={{
          expandedRowKeys,
          onExpandedRowsChange: setExpandedRowKeys,
          onExpand: handleExpand,
          expandedRowRender: (record) => {
            const attributeId = record.id!;
            const loading = rulesLoading[attributeId];
            const rules = rulesCache[attributeId] || [];

            if (loading) {
              return (
                <div style={{ padding: '16px', textAlign: 'center' }}>
                  <Spin size="small" /> 加载规则中...
                </div>
              );
            }

            if (rules.length === 0) {
              return (
                <div style={{ padding: '16px', color: '#999' }}>
                  <Space>
                    <span>暂无报警规则</span>
                    <Button
                      type="link"
                      size="small"
                      onClick={() => handleOpenRuleModal(record)}
                    >
                      添加规则
                    </Button>
                  </Space>
                </div>
              );
            }

            return (
              <div style={{ padding: '16px', backgroundColor: '#fafafa' }}>
                <div style={{ marginBottom: '12px', fontWeight: 'bold' }}>报警规则:</div>
                <Space direction="vertical" style={{ width: '100%' }}>
                  {rules.map((rule, index) => (
                    <div key={index} style={{ padding: '8px', backgroundColor: 'white', borderRadius: '4px', border: '1px solid #d9d9d9' }}>
                      <Space wrap>
                        <Tag color="blue">{rule.ruleDescription}</Tag>
                        <Tag color="green">{rule.operatorName} ({rule.symbol})</Tag>
                        <Tag color="orange">临界值: {rule.thresholdValue}</Tag>
                      </Space>
                    </div>
                  ))}
                </Space>
                <div style={{ marginTop: '12px' }}>
                  <Button
                    type="link"
                    size="small"
                    onClick={() => handleOpenRuleModal(record)}
                  >
                    管理规则
                  </Button>
                </div>
              </div>
            );
          },
        }}
        request={async (params) => {
          try {
            const { data, code } = await attributeList();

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
            if (params.dataType) {
              filteredData = filteredData.filter(item => item.dataType === params.dataType);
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
        onSubmit={async (values) => {
          try {
            const { code } = await addAttribute(values);
            if (code === 0) {
              message.success('创建成功');
              setCreateModalVisible(false);
              actionRef.current?.reload();
            } else {
              message.error('创建失败');
            }
          } catch (error: any) {
            message.error('创建失败：' + error.message);
          }
        }}
        onCancel={() => {
          setCreateModalVisible(false);
        }}
      />
      <UpdateModal
        visible={updateModalVisible}
        initialValues={currentRow}
        onSubmit={async (values) => {
          try {
            const { code } = await updateAttribute({
              ...currentRow,
              ...values,
            });
            if (code === 0) {
              message.success('更新成功');
              setUpdateModalVisible(false);
              setCurrentRow(undefined);
              actionRef.current?.reload();
            } else {
              message.error('更新失败');
            }
          } catch (error: any) {
            message.error('更新失败：' + error.message);
          }
        }}
        onCancel={() => {
          setUpdateModalVisible(false);
          setCurrentRow(undefined);
        }}
      />
      <RuleModal
        visible={ruleModalVisible}
        attributeId={currentRow?.id}
        attributeName={currentRow?.name}
        rules={currentRules}
        onCancel={() => {
          setRuleModalVisible(false);
          setCurrentRow(undefined);
          setCurrentRules([]);
        }}
        onSuccess={handleRuleSuccess}
      />
    </PageContainer>
  );
};

export default AttributeManagePage;