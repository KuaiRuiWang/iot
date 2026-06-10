import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Button, message, Modal, Tag, Tooltip } from 'antd';
import React, { useRef, useState } from 'react';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import {
    listAlarmLogByPage,
    deleteAlarmLog,
    batchDeleteAlarmLog,
    getAlarmLogById,
} from '@/services/backend/baojingrizhiguanli';
import { ExclamationCircleOutlined, DeleteOutlined, EyeOutlined } from '@ant-design/icons';
import moment from 'moment';

const { confirm } = Modal;

/**
 * 报警日志管理页面
 */
const AlarmLogPage: React.FC = () => {
    const actionRef = useRef<ActionType>();
    const [selectedRowKeys, setSelectedRowKeys] = useState<number[]>([]);
    const [detailModalVisible, setDetailModalVisible] = useState(false);
    const [currentRecord, setCurrentRecord] = useState<API.AlarmLog>();

    /**
     * 删除报警日志
     */
    const handleDelete = async (id: number) => {
        confirm({
            title: '确认删除',
            icon: <ExclamationCircleOutlined />,
            content: '确定要删除这条报警日志吗？',
            okText: '确认',
            cancelText: '取消',
            onOk: async () => {
                try {
                    await deleteAlarmLog({ id });
                    message.success('删除成功');
                    actionRef.current?.reload();
                } catch (error: any) {
                    message.error('删除失败：' + error.message);
                }
            },
        });
    };

    /**
     * 批量删除报警日志
     */
    const handleBatchDelete = async () => {
        if (selectedRowKeys.length === 0) {
            message.warning('请选择要删除的记录');
            return;
        }

        confirm({
            title: '确认批量删除',
            icon: <ExclamationCircleOutlined />,
            content: `确定要删除选中的 ${selectedRowKeys.length} 条报警日志吗？`,
            okText: '确认',
            cancelText: '取消',
            onOk: async () => {
                try {
                    await batchDeleteAlarmLog(selectedRowKeys);
                    message.success('批量删除成功');
                    setSelectedRowKeys([]);
                    actionRef.current?.reload();
                } catch (error: any) {
                    message.error('批量删除失败：' + error.message);
                }
            },
        });
    };

    /**
     * 查看详情
     */
    const handleViewDetail = async (id: number) => {
        try {
            const res = await getAlarmLogById({ id });
            setCurrentRecord(res.data);
            setDetailModalVisible(true);
        } catch (error: any) {
            message.error('获取详情失败：' + error.message);
        }
    };

    const columns: ProColumns<API.AlarmLog>[] = [
        {
            title: '属性名称',
            dataIndex: 'attributeName',
            width: 120,
            ellipsis: true,
        },
        {
            title: '规则描述',
            dataIndex: 'ruleDescription',
            width: 150,
            ellipsis: true,
        },
        {
            title: '实际值',
            dataIndex: 'value',
            width: 100,
            search: false,
            render: (_, record) => (
                <Tag color="blue">{record.value}</Tag>
            ),
        },
        {
            title: '阈值',
            dataIndex: 'thresholdValue',
            width: 100,
            search: false,
            render: (_, record) => (
                <Tag color="orange">{record.thresholdValue}</Tag>
            ),
        },
        {
            title: '操作符',
            dataIndex: 'operator',
            width: 80,
            search: false,
            render: (_, record) => (
                <Tag color="purple">{record.operator}</Tag>
            ),
        },
        {
            title: '报警消息',
            dataIndex: 'warnMessage',
            width: 250,
            ellipsis: true,
            render: (text) => (
                <Tooltip title={text}>
                    <span>{text}</span>
                </Tooltip>
            ),
        },
        {
            title: '触发时间',
            dataIndex: 'triggeredTime',
            width: 70,
            search: false,
            render: (_, record) => (
                record.triggeredTime ? moment(record.triggeredTime).format('YYYY-MM-DD HH:mm:ss') : '-'
            ),
        },
        {
            title: '触发时间范围',
            dataIndex: 'triggeredTimeRange',
            hideInTable: true,
            valueType: 'dateTimeRange',
            search: {
                transform: (value) => {
                    return {
                        triggeredTimeStart: value[0],
                        triggeredTimeEnd: value[1],
                    };
                },
            },
        },
        {
            title: '操作',
            valueType: 'option',
            width: 120,
            render: (_, record) => [
                <Button
                    key="detail"
                    type="link"
                    size="small"
                    icon={<EyeOutlined />}
                    onClick={() => handleViewDetail(record.id!)}
                >
                    详情
                </Button>,
                <Button
                    key="delete"
                    type="link"
                    size="small"
                    danger
                    icon={<DeleteOutlined />}
                    onClick={() => handleDelete(record.id!)}
                >
                    删除
                </Button>,
            ],
        },
    ];

    return (
        <PageContainer>
            <ProTable<API.AlarmLog>
                headerTitle="报警日志列表"
                actionRef={actionRef}
                rowKey="id"
                search={{
                    labelWidth: 120,
                }}
                toolBarRender={() => [
                    <Button
                        key="batchDelete"
                        danger
                        disabled={selectedRowKeys.length === 0}
                        onClick={handleBatchDelete}
                    >
                        批量删除 ({selectedRowKeys.length})
                    </Button>,
                ]}
                request={async (params, sort, filter) => {
                    try {
                        const queryParams: API.AlarmLogQueryRequest = {
                            current: params.current,
                            pageSize: params.pageSize,
                            ...params,
                        };

                        // 处理排序
                        if (sort) {
                            const sortField = Object.keys(sort)[0];
                            const sortOrder = sort[sortField];
                            queryParams.sortField = sortField;
                            queryParams.sortOrder = sortOrder === 'ascend' ? 'asc' : 'desc';
                        }

                        const res = await listAlarmLogByPage(queryParams);
                        return {
                            data: res.data?.records || [],
                            success: true,
                            total: res.data?.total || 0,
                        };
                    } catch (error: any) {
                        message.error('查询失败：' + error.message);
                        return {
                            data: [],
                            success: false,
                            total: 0,
                        };
                    }
                }}
                columns={columns}
                rowSelection={{
                    selectedRowKeys,
                    onChange: setSelectedRowKeys,
                }}
                pagination={{
                    defaultPageSize: 10,
                    showSizeChanger: true,
                    showQuickJumper: true,
                }}
            />

            {/* 详情弹窗 */}
            <Modal
                title="报警日志详情"
                open={detailModalVisible}
                onCancel={() => setDetailModalVisible(false)}
                footer={[
                    <Button key="close" onClick={() => setDetailModalVisible(false)}>
                        关闭
                    </Button>,
                ]}
                width={800}
            >
                {currentRecord && (
                    <div style={{ padding: '16px 0' }}>
                        <div style={{ marginBottom: 16 }}>
                            <strong>基本信息</strong>
                        </div>
                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: 24 }}>
                            <div>
                                <span style={{ color: '#666' }}>ID：</span>
                                <span>{currentRecord.id}</span>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>设备ID：</span>
                                <span>{currentRecord.deviceId}</span>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>属性ID：</span>
                                <span>{currentRecord.attributeId}</span>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>属性名称：</span>
                                <span>{currentRecord.attributeName}</span>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>规则ID：</span>
                                <span>{currentRecord.ruleId}</span>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>规则描述：</span>
                                <span>{currentRecord.ruleDescription}</span>
                            </div>
                        </div>

                        <div style={{ marginBottom: 16 }}>
                            <strong>报警信息</strong>
                        </div>
                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: 24 }}>
                            <div>
                                <span style={{ color: '#666' }}>实际值：</span>
                                <Tag color="blue">{currentRecord.value}</Tag>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>阈值：</span>
                                <Tag color="orange">{currentRecord.thresholdValue}</Tag>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>操作符：</span>
                                <Tag color="purple">{currentRecord.operator}</Tag>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>触发时间：</span>
                                <span>
                                    {currentRecord.triggeredTime
                                        ? moment(currentRecord.triggeredTime).format('YYYY-MM-DD HH:mm:ss')
                                        : '-'}
                                </span>
                            </div>
                        </div>

                        <div style={{ marginBottom: 16 }}>
                            <strong>报警消息</strong>
                        </div>
                        <div style={{ padding: '12px', backgroundColor: '#f5f5f5', borderRadius: '4px', marginBottom: 24 }}>
                            {currentRecord.warnMessage || '无'}
                        </div>

                        <div style={{ marginBottom: 16 }}>
                            <strong>时间信息</strong>
                        </div>
                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                            <div>
                                <span style={{ color: '#666' }}>创建时间：</span>
                                <span>
                                    {currentRecord.createdTime
                                        ? moment(currentRecord.createdTime).format('YYYY-MM-DD HH:mm:ss')
                                        : '-'}
                                </span>
                            </div>
                            <div>
                                <span style={{ color: '#666' }}>更新时间：</span>
                                <span>
                                    {currentRecord.updatedTime
                                        ? moment(currentRecord.updatedTime).format('YYYY-MM-DD HH:mm:ss')
                                        : '-'}
                                </span>
                            </div>
                        </div>
                    </div>
                )}
            </Modal>
        </PageContainer>
    );
};

export default AlarmLogPage;