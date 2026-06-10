import { Form, Input, Modal, Select } from 'antd';
import React from 'react';

interface CreateModalProps {
  visible: boolean;
  attributes: API.Attribute[];
  onSubmit: (values: API.ProductAddRequest) => void;
  onCancel: () => void;
}

/**
 * 创建产品模态框
 */
const CreateModal: React.FC<CreateModalProps> = ({ visible, attributes, onSubmit, onCancel }) => {
  const [form] = Form.useForm();

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      onSubmit(values);
      form.resetFields();
    } catch (error) {
      console.error('表单验证失败:', error);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    onCancel();
  };

  return (
    <Modal
      title="新建产品"
      open={visible}
      onOk={handleSubmit}
      onCancel={handleCancel}
      okText="确认"
      cancelText="取消"
      destroyOnClose
      width={600}
    >
      <Form
        form={form}
        layout="vertical"
      >
        <Form.Item
          name="name"
          label="产品名称"
          rules={[
            {
              required: true,
              message: '请输入产品名称',
            },
            {
              max: 100,
              message: '产品名称不能超过100个字符',
            },
          ]}
        >
          <Input placeholder="请输入产品名称" />
        </Form.Item>

        <Form.Item
          name="attributeIds"
          label="关联属性"
          rules={[
            {
              required: false,
              message: '请选择关联属性',
            },
          ]}
        >
          <Select
            mode="multiple"
            placeholder="请选择关联属性（可选）"
            allowClear
            showSearch
            filterOption={(input, option) =>
              (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
            }
            options={attributes.map(attr => ({
              value: attr.id,
              label: `${attr.valueName} (${attr.unit || '无单位'}) - ${attr.dataType}`,
            }))}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default CreateModal;