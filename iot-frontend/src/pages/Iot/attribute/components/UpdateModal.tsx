import { Form, Input, Modal, Select } from 'antd';
import React, { useEffect, useState } from 'react';
import { getAttributeDataTypeNames } from '@/services/backend/shebaoshuxingkongzhiqi';

interface UpdateModalProps {
  visible: boolean;
  initialValues?: API.Attribute;
  onSubmit: (values: API.Attribute) => void;
  onCancel: () => void;
}

/**
 * 更新设备属性模态框
 */
const UpdateModal: React.FC<UpdateModalProps> = ({ visible, initialValues, onSubmit, onCancel }) => {
  const [form] = Form.useForm();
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
    if (visible) {
      fetchDataTypes();
    }
  }, [visible]);

  useEffect(() => {
    if (visible && initialValues) {
      form.setFieldsValue(initialValues);
    }
  }, [visible, initialValues, form]);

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
      title="修改设备属性"
      open={visible}
      onOk={handleSubmit}
      onCancel={handleCancel}
      okText="确认"
      cancelText="取消"
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
      >
        <Form.Item
          name="name"
          label="属性名称"
          rules={[
            {
              required: true,
              message: '请输入属性名称',
            },
            {
              max: 50,
              message: '属性名称不能超过50个字符',
            },
          ]}
        >
          <Input placeholder="请输入属性名称" />
        </Form.Item>

        <Form.Item
          name="valueName"
          label="属性字段名"
          rules={[
            {
              required: true,
              message: '请输入属性字段名',
            },
            {
              max: 50,
              message: '属性字段名不能超过50个字符',
            },
          ]}
        >
          <Input placeholder="请输入属性字段名" />
        </Form.Item>

        <Form.Item
          name="unit"
          label="单位"
          rules={[
            {
              max: 20,
              message: '单位不能超过20个字符',
            },
          ]}
        >
          <Input placeholder="请输入单位（可选）" />
        </Form.Item>

        <Form.Item
          name="dataType"
          label="数据类型"
          rules={[
            {
              required: true,
              message: '请选择数据类型',
            },
          ]}
        >
          <Select placeholder="请选择数据类型">
            {dataTypes.map(type => (
              <Select.Option key={type} value={type}>
                {type === 'string' ? '字符串' : 
                 type === 'number' ? '数字' : 
                 type === 'boolean' ? '布尔值' : 
                 type === 'date' ? '日期' : type}
              </Select.Option>
            ))}
          </Select>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default UpdateModal;