import { updateOperatorDict } from '@/services/backend/caozuofuzidiguanli';
import { ProColumns, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { message, Modal } from 'antd';
import React from 'react';

interface Props {
  visible: boolean;
  columns: ProColumns<API.OperatorDict>[];
  oldData?: API.OperatorDict;
  onSubmit: () => void;
  onCancel: () => void;
}

/**
 * 更新操作符字典弹窗
 * @param props
 * @constructor
 */
const UpdateModal: React.FC<Props> = (props) => {
  const { visible, columns, oldData, onSubmit, onCancel } = props;

  /**
   * 更新节点
   *
   * @param fields
   */
  const handleUpdate = async (fields: API.OperatorDictUpdateRequest) => {
    if (!oldData?.id) {
      return;
    }

    const hide = message.loading('正在更新');
    try {
      await updateOperatorDict({
        id: oldData.id,
        ...fields,
      });
      hide();
      message.success('更新成功');
      onSubmit?.();
    } catch (error: any) {
      hide();
      message.error('更新失败，' + error.message);
    }
  };

  return (
    <Modal
      destroyOnClose
      title={'更新操作符字典'}
      open={visible}
      footer={null}
      onCancel={() => {
        onCancel?.();
      }}
    >
      <ProTable<API.OperatorDict, API.OperatorDict>
        onSubmit={async (values: API.OperatorDictUpdateRequest) => {
          await handleUpdate(values);
        }}
        rowKey="id"
        type="form"
        columns={columns}
        form={{
          initialValues: oldData,
        }}
      />
    </Modal>
  );
};

export default UpdateModal;