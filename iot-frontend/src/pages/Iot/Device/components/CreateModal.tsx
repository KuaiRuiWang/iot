import { Form, Input, Modal, Select } from 'antd';
import React, { useEffect, useState } from 'react';
import { getRegionList } from '@/services/backend/quyukongzhiqi';

interface CreateModalProps {
  visible: boolean;
  products: API.ProductListVO[];
  onSubmit: (values: API.DeviceAddRequest) => Promise<boolean>;
  onCancel: () => void;
}

/**
 * 创建设备模态框
 */
const CreateModal: React.FC<CreateModalProps> = ({
  visible,
  products,
  onSubmit,
  onCancel,
}) => {
  const [form] = Form.useForm();
  const [regions, setRegions] = useState<API.RegionListVO[]>([]);

  // 获取区域列表
  useEffect(() => {
    const fetchRegions = async () => {
      try {
        const { data, code } = await getRegionList();
        if (code === 0) {
          setRegions(data || []);
        }
      } catch (error) {
        console.error('获取区域列表失败:', error);
      }
    };
    if (visible) {
      fetchRegions();
    }
  }, [visible]);

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const success = await onSubmit(values);
      if (success) {
        form.resetFields();
      }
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
      title="创建设备"
      open={visible}
      onOk={handleSubmit}
      onCancel={handleCancel}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={{
          status: 0, // 默认离线状态
        }}
      >
        <Form.Item
          name="name"
          label="设备名称"
          rules={[
            {
              required: true,
              message: '请输入设备名称',
            },
            {
              max: 50,
              message: '设备名称不能超过50个字符',
            },
          ]}
        >
          <Input placeholder="请输入设备名称" />
        </Form.Item>

        <Form.Item
          name="description"
          label="设备描述"
          rules={[
            {
              max: 200,
              message: '设备描述不能超过200个字符',
            },
          ]}
        >
          <Input.TextArea
            placeholder="请输入设备描述"
            rows={3}
            showCount
            maxLength={200}
          />
        </Form.Item>

        <Form.Item
          name="productId"
          label="关联产品"
          rules={[
            {
              required: true,
              message: '请选择关联产品',
            },
          ]}
        >
          <Select placeholder="请选择关联产品">
            {products.map((product) => (
              <Select.Option key={product.id} value={product.id}>
                {product.name}
              </Select.Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item
          name="regionId"
          label="关联区域"
          rules={[
            {
              required: true,
              message: '请选择关联区域',
            },
          ]}
        >
          <Select placeholder="请选择关联区域">
            {regions.map((region) => (
              <Select.Option key={region.id} value={region.id}>
                {region.name}
              </Select.Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item
          name="status"
          label="设备状态"
          rules={[
            {
              required: true,
              message: '请选择设备状态',
            },
          ]}
        >
          <Select placeholder="请选择设备状态">
            <Select.Option value={0}>离线</Select.Option>
            <Select.Option value={1}>在线</Select.Option>
          </Select>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default CreateModal;