import React, { useState } from 'react';
import {
  Card,
  Upload,
  Button,
  Input,
  message,
  Row,
  Col,
  Typography,
  Space,
  Divider,
  Form,
  Select,
  Alert,
} from 'antd';
import {
  UploadOutlined,
  DownloadOutlined,
  CheckCircleOutlined,
  CopyOutlined,
} from '@ant-design/icons';
import { PageContainer } from '@ant-design/pro-components';
import {
  imageToBase64,
  batchImageToBase64,
  base64ToImageUpload,
  validateBase64,
} from '@/services/backend/tupianBase64Zhuanhuan';
import type { UploadFile, UploadProps } from 'antd';

const { TextArea } = Input;
const { Title, Text } = Typography;
const { Option } = Select;

/**
 * Base64图片转换页面
 */
const ImageBase64Page: React.FC = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [base64Result, setBase64Result] = useState<string>('');
  const [batchBase64Result, setBatchBase64Result] = useState<Record<string, any>>({});
  const [validationResult, setValidationResult] = useState<Record<string, any> | null>(null);
  const [previewImage, setPreviewImage] = useState<string>('');
  const [fileList, setFileList] = useState<UploadFile[]>([]);
  const [batchFileList, setBatchFileList] = useState<UploadFile[]>([]);

  // 单个图片转Base64
  const handleImageToBase64 = async () => {
    if (fileList.length === 0) {
      message.error('请先选择图片文件');
      return;
    }

    setLoading(true);
    try {
      const file = fileList[0];
      const formData = new FormData();
      formData.append('file', file.originFileObj as File);

      const response = await imageToBase64(formData);
      if (response.data) {
        // 检查返回的数据格式，如果包含dataUrl字段则提取，否则直接使用
        const result = response.data.dataUrl || response.data;
        setBase64Result(typeof result === 'string' ? result : JSON.stringify(response.data, null, 2));
        message.success('图片转换成功');
      }
    } catch (error: any) {
      message.error('转换失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // 批量图片转Base64
  const handleBatchImageToBase64 = async () => {
    if (batchFileList.length === 0) {
      message.error('请先选择图片文件');
      return;
    }

    setLoading(true);
    try {
      const files = batchFileList.map(file => file.name || '');
      const response = await batchImageToBase64({ files });
      if (response.data) {
        // 处理批量转换结果，提取每个文件的dataUrl
        const processedResult = {};
        Object.keys(response.data).forEach(key => {
          const value = response.data[key];
          processedResult[key] = value.dataUrl || value;
        });
        setBatchBase64Result(processedResult);
        message.success('批量转换成功');
      }
    } catch (error: any) {
      message.error('批量转换失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  // Base64转图片下载
  const handleBase64ToImage = async (values: any) => {
    const { base64, fileName, format } = values;
    if (!base64) {
      message.error('请输入Base64编码');
      return;
    }

    setLoading(true);
    try {
      // 由于类型定义缺失，我们直接构造请求体
      const requestBody = {
        base64: base64.trim(),
        fileName: fileName || 'image',
        format: format || 'png',
      };

      const response = await base64ToImageUpload(requestBody as any);

      console.log('API响应:', response);
      console.log('响应类型:', typeof response);
      console.log('响应大小:', response?.size);
      console.log('响应Content-Type:', response?.type);

      // 检查响应是否为有效的二进制数据
      if (!response || response.size === 0) {
        throw new Error('服务器返回的数据为空');
      }

      // 如果响应是JSON格式的错误信息，需要特殊处理
      if (response.type && response.type.includes('application/json')) {
        const text = await response.text();
        const errorData = JSON.parse(text);
        throw new Error(errorData.message || '转换失败');
      }

      // 创建图片预览URL
      const blob = new Blob([response], { type: `image/${format || 'png'}` });
      const url = window.URL.createObjectURL(blob);
      console.log('生成的预览URL:', url);
      setPreviewImage(url);

      message.success('图片转换成功');
    } catch (error: any) {
      console.error('Base64转图片错误:', error);
      message.error('转换失败：' + (error.message || '未知错误'));
    } finally {
      setLoading(false);
    }
  };

  // 验证Base64
  const handleValidateBase64 = async (base64: string) => {
    if (!base64) {
      message.error('请输入Base64编码');
      return;
    }

    setLoading(true);
    try {
      const response = await validateBase64({ base64: base64.trim() } as any);
      if (response.data) {
        setValidationResult(response.data);
        message.success('验证完成');
      }
    } catch (error: any) {
      message.error('验证失败：' + error.message);
      setValidationResult(null);
    } finally {
      setLoading(false);
    }
  };

  // 复制到剪贴板
  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text).then(() => {
      message.success('已复制到剪贴板');
    }).catch(() => {
      message.error('复制失败');
    });
  };

  // 上传配置
  const uploadProps: UploadProps = {
    beforeUpload: () => false, // 阻止自动上传
    accept: 'image/*',
    multiple: false,
    fileList,
    onChange: ({ fileList: newFileList }) => setFileList(newFileList),
  };

  const batchUploadProps: UploadProps = {
    beforeUpload: () => false,
    accept: 'image/*',
    multiple: true,
    fileList: batchFileList,
    onChange: ({ fileList: newFileList }) => setBatchFileList(newFileList),
  };

  return (
    <PageContainer title="Base64图片转换">
      <Row gutter={[16, 16]}>
        {/* 单个图片转Base64 */}
        <Col xs={24} lg={12}>
          <Card title="图片转Base64" size="small">
            <Space direction="vertical" style={{ width: '100%' }}>
              <Upload {...uploadProps}>
                <Button icon={<UploadOutlined />}>选择图片</Button>
              </Upload>
              <Button
                type="primary"
                onClick={handleImageToBase64}
                loading={loading}
                disabled={fileList.length === 0}
              >
                转换为Base64
              </Button>
              {base64Result && (
                <div>
                  <div style={{ marginBottom: 8 }}>
                    <Text strong>转换结果：</Text>
                    <Button
                      type="link"
                      size="small"
                      icon={<CopyOutlined />}
                      onClick={() => copyToClipboard(base64Result)}
                    >
                      复制
                    </Button>
                  </div>
                  <TextArea
                    value={base64Result}
                    rows={6}
                    readOnly
                    style={{ fontSize: '12px' }}
                  />
                </div>
              )}
            </Space>
          </Card>
        </Col>

        {/* 批量图片转Base64 */}
        <Col xs={24} lg={12}>
          <Card title="批量图片转Base64" size="small">
            <Space direction="vertical" style={{ width: '100%' }}>
              <Upload {...batchUploadProps}>
                <Button icon={<UploadOutlined />}>选择多个图片</Button>
              </Upload>
              <Button
                type="primary"
                onClick={handleBatchImageToBase64}
                loading={loading}
                disabled={batchFileList.length === 0}
              >
                批量转换
              </Button>
              {Object.keys(batchBase64Result).length > 0 && (
                <div>
                  <div style={{ marginBottom: 8 }}>
                    <Text strong>批量转换结果：</Text>
                    <Button
                      type="link"
                      size="small"
                      icon={<CopyOutlined />}
                      onClick={() => copyToClipboard(JSON.stringify(batchBase64Result, null, 2))}
                    >
                      复制全部
                    </Button>
                  </div>
                  <TextArea
                    value={JSON.stringify(batchBase64Result, null, 2)}
                    rows={6}
                    readOnly
                    style={{ fontSize: '12px' }}
                  />
                </div>
              )}
            </Space>
          </Card>
        </Col>

        {/* Base64转图片下载 */}
        <Col xs={24} lg={12}>
          <Card title="Base64转图片下载" size="small">
            <Form
              form={form}
              onFinish={handleBase64ToImage}
              layout="vertical"
              initialValues={{
                format: 'png'
              }}
            >
              <Form.Item
                name="base64"
                label="Base64编码"
                rules={[{ required: true, message: '请输入Base64编码' }]}
              >
                <TextArea rows={4} placeholder="请输入Base64编码..." />
              </Form.Item>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item name="fileName" label="文件名">
                    <Input placeholder="image" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="format" label="图片格式">
                    <Select placeholder="选择格式">
                      <Option value="png">PNG</Option>
                      <Option value="jpg">JPG</Option>
                      <Option value="jpeg">JPEG</Option>
                      <Option value="gif">GIF</Option>
                      <Option value="bmp">BMP</Option>
                    </Select>
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item>
                <Button
                  type="primary"
                  htmlType="submit"
                  icon={<DownloadOutlined />}
                  loading={loading}
                >
                  转换并预览
                </Button>
                {previewImage && (
                  <div style={{ marginTop: 16 }}>
                    <div style={{ marginBottom: 8 }}>
                      <Text strong>转换结果：</Text>
                      <Button
                        type="link"
                        size="small"
                        icon={<DownloadOutlined />}
                        onClick={() => {
                          const link = document.createElement('a');
                          link.href = previewImage;
                          link.download = `${form.getFieldValue('fileName') || 'image'}.${form.getFieldValue('format') || 'png'}`;
                          document.body.appendChild(link);
                          link.click();
                          document.body.removeChild(link);
                        }}
                      >
                        下载图片
                      </Button>
                    </div>
                    <img
                      src={previewImage}
                      alt="转换结果"
                      style={{
                        maxWidth: '100%',
                        maxHeight: '300px',
                        border: '1px solid #d9d9d9',
                        borderRadius: '6px'
                      }}
                    />
                  </div>
                )}
              </Form.Item>
            </Form>
          </Card>
        </Col>

        {/* Base64验证 */}
        <Col xs={24} lg={12}>
          <Card title="Base64验证" size="small">
            <Space direction="vertical" style={{ width: '100%' }}>
              <TextArea
                rows={4}
                placeholder="请输入要验证的Base64编码..."
                onChange={(e) => {
                  const value = e.target.value;
                  if (value.trim()) {
                    handleValidateBase64(value);
                  } else {
                    setValidationResult(null);
                  }
                }}
              />
              {validationResult && (
                <Alert
                  message="验证结果"
                  description={
                    <div>
                      {Object.entries(validationResult).map(([key, value]) => (
                        <div key={key}>
                          <Text strong>{key}:</Text> {String(value)}
                        </div>
                      ))}
                    </div>
                  }
                  type="success"
                  icon={<CheckCircleOutlined />}
                  showIcon
                />
              )}
            </Space>
          </Card>
        </Col>
      </Row>

      <Divider />

      <Card title="使用说明" size="small">
        <Row gutter={16}>
          <Col xs={24} md={12}>
            <Title level={5}>功能说明：</Title>
            <ul>
              <li><strong>图片转Base64：</strong>上传单个图片文件，转换为Base64编码</li>
              <li><strong>批量转换：</strong>同时上传多个图片文件进行批量转换</li>
              <li><strong>Base64转图片：</strong>输入Base64编码，转换并下载为图片文件</li>
              <li><strong>Base64验证：</strong>验证Base64编码是否为有效的图片数据</li>
            </ul>
          </Col>
          <Col xs={24} md={12}>
            <Title level={5}>注意事项：</Title>
            <ul>
              <li>支持常见图片格式：PNG、JPG、JPEG、GIF、BMP</li>
              <li>Base64编码请确保完整，包含数据头部信息</li>
              <li>大文件转换可能需要较长时间，请耐心等待</li>
              <li>转换结果可以直接复制使用</li>
            </ul>
          </Col>
        </Row>
      </Card>
    </PageContainer>
  );
};

export default ImageBase64Page;