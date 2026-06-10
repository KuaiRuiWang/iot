import { Form, Input, Modal, Select } from 'antd';
import React, { useEffect, useState } from 'react';
import { getRegionList } from '@/services/backend/quyukongzhiqi';

interface UpdateModalProps {
  visible: boolean;
  currentRow?: API.DeviceListVO;
  onSubmit: (values: API.DeviceUpdateRequest) => Promise<boolean>;
  onCancel: () => void;
}

/**
 * 更新设备模态框
 */
const UpdateModal: React.FC<UpdateModalProps> = ({
  visible,
  currentRow,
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

  useEffect(() => {
    if (visible && currentRow) {
      form.setFieldsValue({
        id: currentRow.id,
        name: currentRow.name,
        description: currentRow.description,
        regionId: currentRow.regionId,
        topic: currentRow.topic,
      });
    }
  }, [visible, currentRow, form]);

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const success = await onSubmit({
        ...values,
        id: currentRow?.id,
      });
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
      title="更新设备"
      open={visible}
      onOk={handleSubmit}
      onCancel={handleCancel}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
      >
        <Form.Item name="id" hidden>
          <Input />
        </Form.Item>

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
          name="regionId"
          label="所属区域"
          rules={[
            {
              required: false,
              message: '请选择所属区域',
            },
          ]}
        >
          <Select placeholder="请选择所属区域" allowClear>
            {regions.map((region) => (
              <Select.Option key={region.id} value={region.id}>
                {region.name}
              </Select.Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item
          name="topic"
          label="MQTT主题"
          rules={[
            {
              max: 100,
              message: 'MQTT主题不能超过100个字符',
            },
          ]}
        >
          <Input placeholder="请输入MQTT主题" />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default UpdateModal;