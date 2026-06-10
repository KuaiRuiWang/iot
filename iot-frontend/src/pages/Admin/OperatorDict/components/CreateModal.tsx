import { addOperatorDict } from '@/services/backend/caozuofuzidiguanli';
import { ProColumns, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { message, Modal } from 'antd';
import React from 'react';

interface Props {
  visible: boolean;
  columns: ProColumns<API.OperatorDict>[];
  onSubmit: () => void;
  onCancel: () => void;
}

/**
 * 添加操作符字典弹窗
 * @param props
 * @constructor
 */
const CreateModal: React.FC<Props> = (props) => {
  const { visible, columns, onSubmit, onCancel } = props;

  /**
   * 添加节点
   * @param fields
   */
  const handleAdd = async (fields: API.OperatorDictAddRequest) => {
    const hide = message.loading('正在添加');
    try {
      await addOperatorDict(fields);
      hide();
      message.success('创建成功');
      onSubmit?.();
    } catch (error: any) {
      hide();
      message.error('创建失败，' + error.message);
    }
  };

  return (
    <Modal
      destroyOnClose
      title={'新建操作符字典'}
      open={visible}
      footer={null}
      onCancel={() => {
        onCancel?.();
      }}
    >
      <ProTable<API.OperatorDict, API.OperatorDict>
        onSubmit={async (values: API.OperatorDictAddRequest) => {
          await handleAdd(values);
        }}
        rowKey="id"
        type="form"
        columns={columns}
      />
    </Modal>
  );
};

export default CreateModal;