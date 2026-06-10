import { addRule, deleteRule, updateRule, listAllRules } from '@/services/backend/guizeguanli';
import { listOperatorDict } from '@/services/backend/caozuofuzidiguanli';
import { PlusOutlined, DeleteOutlined, EditOutlined } from '@ant-design/icons';
import { Button, Form, Input, InputNumber, message, Modal, Select, Space, Table, Typography } from 'antd';
import React, { useEffect, useState } from 'react';

interface RuleModalProps {
  visible: boolean;
  attributeId?: number;
  attributeName?: string;
  rules: API.AttributeRuleVO[];
  onCancel: () => void;
  onSuccess: () => void;
}

const RuleModal: React.FC<RuleModalProps> = ({
  visible,
  attributeId,
  attributeName,
  rules,
  onCancel,
  onSuccess,
}) => {
  const [form] = Form.useForm();
  const [editingRule, setEditingRule] = useState<API.RuleVO | null>(null);
  const [isAddModalVisible, setIsAddModalVisible] = useState(false);
  const [isEditModalVisible, setIsEditModalVisible] = useState(false);
  const [operators, setOperators] = useState<API.OperatorDict[]>([]);
  const [loading, setLoading] = useState(false);

  // 获取操作符列表
  useEffect(() => {
    const fetchOperators = async () => {
      try {
        const { data, code } = await listOperatorDict();
        if (code === 0) {
          setOperators(data || []);
        }
      } catch (error) {
        console.error('获取操作符列表失败:', error);
      }
    };
    if (visible) {
      fetchOperators();
    }
  }, [visible]);

  // 添加规则
  const handleAddRule = async (values: any) => {
    if (!attributeId) return;
    
    setLoading(true);
    try {
      const { code } = await addRule({
        attributeId,
        description: values.description,
        thresholdValue: values.thresholdValue,
        operatorId: values.operatorId,
        warn: values.warn,
      });
      
      if (code === 0) {
        message.success('添加规则成功');
        setIsAddModalVisible(false);
        form.resetFields();
        onSuccess();
      } else {
        message.error('添加规则失败');
      }
    } catch (error: any) {
      message.error('添加规则失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // 更新规则
  const handleUpdateRule = async (values: any) => {
    if (!editingRule?.id) return;
    
    setLoading(true);
    try {
      const { code } = await updateRule({
        id: editingRule.id,
        attributeId,
        description: values.description,
        thresholdValue: values.thresholdValue,
        operatorId: values.operatorId,
        warn: values.warn,
      });
      
      if (code === 0) {
        message.success('更新规则成功');
        setIsEditModalVisible(false);
        setEditingRule(null);
        form.resetFields();
        onSuccess();
      } else {
        message.error('更新规则失败');
      }
    } catch (error: any) {
      message.error('更新规则失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // 删除规则
  const handleDeleteRule = async (ruleId: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这条规则吗？',
      okText: '确认',
      cancelText: '取消',
      onOk: async () => {
        try {
          const { code } = await deleteRule({ id: ruleId });
          if (code === 0) {
            message.success('删除规则成功');
            onSuccess();
          } else {
            message.error('删除规则失败');
          }
        } catch (error: any) {
          message.error('删除规则失败：' + error.message);
        }
      },
    });
  };

  // 编辑规则
  const handleEditRule = (rule: API.AttributeRuleVO) => {
    // 需要获取完整的规则信息，这里暂时使用现有数据
    const fullRule: API.RuleVO = {
      id: undefined, // 需要从API获取
      attributeId,
      description: rule.ruleDescription,
      thresholdValue: rule.thresholdValue,
      operatorId: undefined, // 需要根据operatorName查找
      warn: '',
      operatorCode: rule.code,
      operatorSymbol: rule.symbol,
      operatorName: rule.operatorName,
      operatorDescription: rule.operatorDescription,
    };
    
    // 根据操作符名称找到对应的ID
    const operator = operators.find(op => op.name === rule.operatorName);
    if (operator) {
      fullRule.operatorId = operator.id;
    }
    
    setEditingRule(fullRule);
    form.setFieldsValue({
      description: rule.ruleDescription,
      thresholdValue: rule.thresholdValue,
      operatorId: operator?.id,
      warn: '',
    });
    setIsEditModalVisible(true);
  };

  const columns = [
    {
      title: '规则描述',
      dataIndex: 'ruleDescription',
      key: 'ruleDescription',
    },
    {
      title: '操作符',
      key: 'operator',
      render: (record: API.AttributeRuleVO) => (
        <span>{record.operatorName} ({record.symbol})</span>
      ),
    },
    {
      title: '临界值',
      dataIndex: 'thresholdValue',
      key: 'thresholdValue',
    },
    {
      title: '操作',
      key: 'action',
      render: (record: API.AttributeRuleVO) => (
        <Space>
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEditRule(record)}
          >
            编辑
          </Button>
          <Button
            type="link"
            danger
            icon={<DeleteOutlined />}
            onClick={() => {
              // 这里需要规则的ID，暂时无法删除
              message.warning('删除功能需要完整的规则ID信息');
            }}
          >
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <>
      <Modal
        title={`${attributeName} - 报警规则管理`}
        open={visible}
        onCancel={onCancel}
        footer={[
          <Button key="cancel" onClick={onCancel}>
            关闭
          </Button>,
        ]}
        width={800}
        destroyOnClose
      >
        <div style={{ marginBottom: 16 }}>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => setIsAddModalVisible(true)}
          >
            添加规则
          </Button>
        </div>
        
        <Table
          columns={columns}
          dataSource={rules}
          rowKey={(record, index) => `${record.code}-${index}`}
          pagination={false}
          locale={{ emptyText: '暂无报警规则' }}
        />
      </Modal>

      {/* 添加规则弹窗 */}
      <Modal
        title="添加报警规则"
        open={isAddModalVisible}
        onOk={() => form.submit()}
        onCancel={() => {
          setIsAddModalVisible(false);
          form.resetFields();
        }}
        confirmLoading={loading}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleAddRule}
        >
          <Form.Item
            name="description"
            label="规则描述"
            rules={[{ required: true, message: '请输入规则描述' }]}
          >
            <Input placeholder="请输入规则描述" />
          </Form.Item>
          
          <Form.Item
            name="operatorId"
            label="比较方式"
            rules={[{ required: true, message: '请选择比较方式' }]}
          >
            <Select placeholder="请选择比较方式">
              {operators.map(op => (
                <Select.Option key={op.id} value={op.id}>
                  {op.name} ({op.symbol}) - {op.description}
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
          
          <Form.Item
            name="thresholdValue"
            label="临界值"
            rules={[{ required: true, message: '请输入临界值' }]}
          >
            <InputNumber
              placeholder="请输入临界值"
              style={{ width: '100%' }}
              precision={2}
            />
          </Form.Item>
          
          <Form.Item
            name="warn"
            label="报警信息"
          >
            <Input.TextArea
              placeholder="请输入报警信息（可选）"
              rows={3}
            />
          </Form.Item>
        </Form>
      </Modal>

      {/* 编辑规则弹窗 */}
      <Modal
        title="编辑报警规则"
        open={isEditModalVisible}
        onOk={() => form.submit()}
        onCancel={() => {
          setIsEditModalVisible(false);
          setEditingRule(null);
          form.resetFields();
        }}
        confirmLoading={loading}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleUpdateRule}
        >
          <Form.Item
            name="description"
            label="规则描述"
            rules={[{ required: true, message: '请输入规则描述' }]}
          >
            <Input placeholder="请输入规则描述" />
          </Form.Item>
          
          <Form.Item
            name="operatorId"
            label="比较方式"
            rules={[{ required: true, message: '请选择比较方式' }]}
          >
            <Select placeholder="请选择比较方式">
              {operators.map(op => (
                <Select.Option key={op.id} value={op.id}>
                  {op.name} ({op.symbol}) - {op.description}
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
          
          <Form.Item
            name="thresholdValue"
            label="临界值"
            rules={[{ required: true, message: '请输入临界值' }]}
          >
            <InputNumber
              placeholder="请输入临界值"
              style={{ width: '100%' }}
              precision={2}
            />
          </Form.Item>
          
          <Form.Item
            name="warn"
            label="报警信息"
          >
            <Input.TextArea
              placeholder="请输入报警信息（可选）"
              rows={3}
            />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default RuleModal;