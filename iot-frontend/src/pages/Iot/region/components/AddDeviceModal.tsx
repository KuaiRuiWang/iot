import { regionDeviceAdd } from '@/services/backend/quyukongzhiqi';
import { deviceList } from '@/services/backend/shebaokongzhiqi';
import { Modal, Form, Select, message } from 'antd';
import React, { useEffect, useState } from 'react';

interface Props {
  visible: boolean;
  onVisibleChange: (visible: boolean) => void;
  onSubmitSuccess: () => void;
  regionId?: number;
  regionName?: string;
}

const AddDeviceModal: React.FC<Props> = ({
  visible,
  onVisibleChange,
  onSubmitSuccess,
  regionId,
  regionName,
}) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [devices, setDevices] = useState<API.DeviceListVO[]>([]);
  const [deviceLoading, setDeviceLoading] = useState(false);

  // 获取设备列表
  const fetchDevices = async () => {
    setDeviceLoading(true);
    try {
      const { data, code } = await deviceList();
      if (code === 0) {
        setDevices(data || []);
      }
    } catch (error) {
      message.error('获取设备列表失败');
    } finally {
      setDeviceLoading(false);
    }
  };

  useEffect(() => {
    if (visible) {
      fetchDevices();
    }
  }, [visible]);

  const handleSubmit = async () => {
    if (!regionId) {
      message.error('区域ID不能为空');
      return;
    }

    try {
      const values = await form.validateFields();
      setLoading(true);

      const { code } = await regionDeviceAdd({
        regionId,
        deviceId: values.deviceId,
      });

      if (code === 0) {
        message.success('添加设备成功');
        form.resetFields();
        onSubmitSuccess();
      }
    } catch (error: any) {
      message.error('添加设备失败：' + (error.message || '未知错误'));
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    onVisibleChange(false);
  };

  return (
    <Modal
      title={`为区域"${regionName}"添加设备`}
      open={visible}
      onOk={handleSubmit}
      onCancel={handleCancel}
      confirmLoading={loading}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        preserve={false}
      >
        <Form.Item
          name="deviceId"
          label="选择设备"
          rules={[
            {
              required: true,
              message: '请选择要添加的设备',
            },
          ]}
        >
          <Select
            placeholder="请选择设备"
            loading={deviceLoading}
            showSearch
            optionFilterProp="children"
            filterOption={(input, option) =>
              (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
            }
            options={devices.map(device => ({
              value: device.id,
              label: `${device.name} (${device.deviceType})`,
            }))}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default AddDeviceModal;