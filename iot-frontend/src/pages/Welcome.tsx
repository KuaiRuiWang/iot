import React, { useEffect, useState, useRef } from 'react';
import { Card, Select, Spin, message, Row, Col } from 'antd';
import * as echarts from 'echarts';
import { PageContainer } from '@ant-design/pro-components';
import {
  getOnlineDevice,
  getDeviceRuntimeDataToEcharts,
  getDeviceRuntimeDataHistoryToEcharts
} from '@/services/backend/tubiaokongzhiqi';

const { Option } = Select;

const Welcome: React.FC = () => {
  const [onlineDevices, setOnlineDevices] = useState<API.OnlineDeviceInfo[]>([]);
  const [selectedDevice, setSelectedDevice] = useState<number | undefined>();
  const [historyData, setHistoryData] = useState<API.DeviceRunTimeDateHistoryVO[]>([]);
  const [historyLoading, setHistoryLoading] = useState(false);
  
  const historyChartRefs = useRef<{ [key: string]: HTMLDivElement | null }>({});
  const historyChartInstances = useRef<{ [key: string]: echarts.ECharts | null }>({});
  const pollingTimer = useRef<NodeJS.Timeout | null>(null);

  // 获取在线设备列表
  const fetchOnlineDevices = async () => {
    try {
      const { data, code } = await getOnlineDevice();
      if (code === 0 && data) {
        setOnlineDevices(data);
        // 默认选择第一个设备
        if (data.length > 0 && data[0].deviceId) {
          setSelectedDevice(data[0].deviceId);
        }
      }
    } catch (error) {
      console.error('获取在线设备失败:', error);
      message.error('获取在线设备失败');
    }
  };



  // 获取设备历史运行数据
  const fetchHistoryData = async (deviceId: number) => {
    setHistoryLoading(true);
    try {
      const { data, code } = await getDeviceRuntimeDataHistoryToEcharts({ deviceId });
      if (code === 0 && data) {
        setHistoryData(data);
      }
    } catch (error) {
      console.error('获取设备历史数据失败:', error);
      message.error('获取设备历史数据失败');
    } finally {
      setHistoryLoading(false);
    }
  };

  // 轮询获取实时数据并追加到图表
  const startPollingRealTimeData = (deviceId: number) => {
    // 清除之前的定时器
    if (pollingTimer.current) {
      clearInterval(pollingTimer.current);
    }

    // 设置轮询定时器，每5秒获取一次实时数据
    pollingTimer.current = setInterval(async () => {
      try {
        console.log('开始轮询获取实时数据...');
        const { data, code } = await getDeviceRuntimeDataToEcharts({ deviceId });
        console.log('轮询响应:', { code, data });
        if (code === 0 && data) {
          appendRealTimeDataToCharts(data);
        }
      } catch (error) {
        console.error('获取实时数据失败:', error);
      }
    }, 5000);
  };

  // 停止轮询
  const stopPolling = () => {
    if (pollingTimer.current) {
      clearInterval(pollingTimer.current);
      pollingTimer.current = null;
    }
  };

  // 将实时数据追加到历史图表
  const appendRealTimeDataToCharts = (realTimeData: API.DeviceRunTimeDateVO[]) => {
    console.log('开始追加实时数据到图表:', realTimeData);
    const currentTime = new Date().toLocaleTimeString();
    
    realTimeData.forEach(realTimeItem => {
      // 找到对应的历史数据项
      const historyItem = historyData.find(item => item.valueName === realTimeItem.valueName);
      console.log(`匹配数据项 ${realTimeItem.valueName}:`, { historyItem, realTimeItem });
      if (!historyItem) {
        console.warn(`未找到匹配的历史数据项: ${realTimeItem.valueName}`);
        return;
      }
      
      const chartKey = `history_${historyItem.valueName}`;
      let chartInstance = historyChartInstances.current[chartKey];
      
      // 如果图表实例不存在，尝试重新初始化
      if (!chartInstance) {
        console.log(`图表实例 ${chartKey} 不存在，尝试重新初始化`);
        const chartRef = historyChartRefs.current[chartKey];
        if (chartRef) {
          chartInstance = echarts.init(chartRef);
          historyChartInstances.current[chartKey] = chartInstance;
          // 重新设置图表配置
          renderChartOption(historyItem, chartKey, chartInstance);
        }
      }
      
      console.log(`图表实例 ${chartKey}:`, chartInstance);
      
      if (chartInstance) {
        // 获取当前图表的配置
        const currentOption = chartInstance.getOption() as any;
        
        if (currentOption.series && currentOption.series[0] && currentOption.xAxis && currentOption.xAxis[0]) {
          // 获取当前数据（历史图表使用分离格式：x轴存时间，series存数值）
          let currentXAxisData = [...(currentOption.xAxis[0].data || [])];
          let currentSeriesData = [...(currentOption.series[0].data || [])];
          
          // 追加新数据
          const newValue = parseFloat(realTimeItem.value);
          currentXAxisData.push(currentTime);
          currentSeriesData.push(newValue);
          
          console.log(`追加数据到 ${chartKey}: 时间=${currentTime}, 值=${newValue}`);
          
          // 保持最多显示100个数据点
          if (currentXAxisData.length > 100) {
            currentXAxisData.shift();
            currentSeriesData.shift();
          }
          
          // 使用ECharts的增量更新方式
          chartInstance.setOption({
            xAxis: {
              data: currentXAxisData
            },
            series: [{
              data: currentSeriesData
            }]
          }, false);
          
          console.log(`图表 ${chartKey} 更新完成，当前数据点数量:`, currentSeriesData.length);
        } else {
          console.warn(`图表 ${chartKey} 配置不完整:`, {
            hasSeries: !!currentOption.series?.[0],
            hasXAxis: !!currentOption.xAxis?.[0]
          });
        }
      }
    });
  };

  // 渲染单个历史数据图表
  const renderSingleHistoryChart = (item: API.DeviceRunTimeDateHistoryVO, chartKey: string) => {
    const chartRef = historyChartRefs.current[chartKey];
    if (!chartRef || !item.runTimeDate || item.runTimeDate.length === 0) return;

    // 销毁已存在的图表实例
    if (historyChartInstances.current[chartKey]) {
      historyChartInstances.current[chartKey]?.dispose();
      historyChartInstances.current[chartKey] = null;
    }

    // 确保DOM元素存在且可见后再创建图表实例
    setTimeout(() => {
      const currentChartRef = historyChartRefs.current[chartKey];
      if (currentChartRef && currentChartRef.offsetWidth > 0) {
        // 创建新的图表实例
        historyChartInstances.current[chartKey] = echarts.init(currentChartRef);
        console.log(`重新初始化图表实例: ${chartKey}`);
        
        // 重新设置图表配置
        const chartInstance = historyChartInstances.current[chartKey];
        if (chartInstance) {
          renderChartOption(item, chartKey, chartInstance);
        }
      } else {
        console.warn(`图表容器 ${chartKey} 不存在或尺寸为0，延迟重试`);
        // 如果容器还没准备好，再次尝试
        setTimeout(() => renderSingleHistoryChart(item, chartKey), 100);
      }
    }, 0);
  };

  // 抽取图表配置设置逻辑
  const renderChartOption = (item: API.DeviceRunTimeDateHistoryVO, chartKey: string, chartInstance: echarts.ECharts) => {
    // 定义颜色配置
    const colors = ['#1890ff', '#52c41a', '#faad14', '#f5222d', '#722ed1', '#13c2c2'];
    const colorIndex = historyData.findIndex(data => data.name === item.name);
    const color = colors[colorIndex % colors.length];
    
    const option = {
      title: {
        text: `${item.name || '未知参数'}历史数据`,
        left: 'center',
        textStyle: {
          fontSize: 16
        }
      },
      tooltip: {
        trigger: 'axis',
        formatter: (params: any) => {
          const timeStr = params[0].axisValue;
          const value = params[0].value;
          const unit = item.unit || '';
          return `<strong>时间:</strong> ${timeStr}<br/><strong>${item.name}:</strong> ${value} ${unit}`;
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: item.runTimeDate.map((record: any) => record.time).sort(),
        axisLabel: {
          rotate: 45,
          interval: 'auto'
        }
      },
      yAxis: {
        type: 'value',
        name: item.unit || '',
        splitLine: {
          show: true,
          lineStyle: {
            type: 'dashed'
          }
        }
      },
      series: [{
        name: item.name || '未知参数',
        type: 'line',
        data: item.runTimeDate
          .sort((a: any, b: any) => a.time.localeCompare(b.time))
          .map((record: any) => parseFloat(record.value || '0')),
        smooth: true,
        lineStyle: {
          width: 3,
          color: color
        },
        itemStyle: {
          color: color,
          borderWidth: 2,
          borderColor: '#fff'
        },
        emphasis: {
          focus: 'series'
        }
      }],
      animation: {
        duration: 1000,
        easing: 'cubicOut'
      },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          start: 0,
          end: 100,
          height: 30
        }
      ]
    };

    chartInstance.setOption(option);
    console.log(`图表 ${chartKey} 配置已设置，数据点数量:`, item.runTimeDate.length);
  };

  // 渲染所有历史数据图表
  const renderHistoryCharts = () => {
    console.log('开始渲染历史图表，数据长度:', historyData.length);
    
    // 先清理所有现有的图表实例
    Object.keys(historyChartInstances.current).forEach(chartKey => {
      const instance = historyChartInstances.current[chartKey];
      if (instance) {
        console.log(`清理图表实例: ${chartKey}`);
        instance.dispose();
        historyChartInstances.current[chartKey] = null;
      }
    });
    
    if (historyData.length === 0) {
      console.log('历史数据为空，跳过图表渲染');
      return;
    }
    
    // 延迟渲染确保DOM完全更新
    setTimeout(() => {
      historyData.forEach((item, index) => {
        const chartKey = `history_${item.valueName || index}`;
        console.log(`准备渲染图表: ${chartKey}`);
        renderSingleHistoryChart(item, chartKey);
      });
    }, 100);
  };

  // 处理设备选择变化
  const handleDeviceChange = (deviceId: number) => {
    setSelectedDevice(deviceId);
  };



  // 组件挂载时获取在线设备
  useEffect(() => {
    fetchOnlineDevices();
  }, []);

  // 当选择的设备变化时，获取数据并启动轮询
  useEffect(() => {
    if (selectedDevice) {
      // 停止之前的轮询
      stopPolling();
      // 获取历史数据
      fetchHistoryData(selectedDevice);
      // 启动实时数据轮询
      startPollingRealTimeData(selectedDevice);
    } else {
      // 如果没有选择设备，停止轮询
      stopPolling();
    }
  }, [selectedDevice]);

  useEffect(() => {
    console.log('historyData变化，触发图表重新渲染');
    renderHistoryCharts();
  }, [historyData]);

  // 强制重新渲染图表的useEffect
  useEffect(() => {
    // 当组件重新挂载或historyData更新时，确保图表能正确显示
    if (historyData.length > 0) {
      console.log('强制重新渲染所有图表');
      // 延迟一段时间确保DOM完全渲染
      const timer = setTimeout(() => {
        renderHistoryCharts();
      }, 200);
      
      return () => clearTimeout(timer);
    }
  }, [historyData.length]);

  // 窗口大小变化时重新调整图表大小
  useEffect(() => {
    const handleResize = () => {
      Object.values(historyChartInstances.current).forEach(instance => {
        instance?.resize();
      });
    };

    window.addEventListener('resize', handleResize);
    return () => {
      window.removeEventListener('resize', handleResize);
      // 清理轮询定时器
      stopPolling();
      // 清理图表实例
      Object.values(historyChartInstances.current).forEach(instance => {
        instance?.dispose();
      });
    };
  }, []);

  return (
    <PageContainer>
      <Row gutter={[16, 16]}>
        <Col span={24}>
          <Card title="设备选择" size="small">
            <Select
              style={{ width: 300 }}
              placeholder="请选择设备"
              value={selectedDevice}
              onChange={handleDeviceChange}
              loading={onlineDevices.length === 0}
            >
              {onlineDevices.map(device => (
                <Option key={device.deviceId} value={device.deviceId!}>
                  {device.deviceName} ({device.deviceDescription})
                </Option>
              ))}
            </Select>
          </Card>
        </Col>
        

        {historyData.length > 0 ? (
          historyData.map((item, index) => {
            const chartKey = `history_${item.valueName || index}`;
            return (
              <Col span={historyData.length === 1 ? 24 : 12} key={chartKey}>
                <Card 
                  title={`${item.name || '未知参数'}历史数据`} 
                  loading={historyLoading}
                  size="small"
                >
                  <div 
                    key={`chart-container-${chartKey}`}
                    ref={(el) => {
                      historyChartRefs.current[chartKey] = el;
                      console.log(`设置图表容器引用: ${chartKey}`, !!el);
                    }}
                    style={{ width: '100%', height: '350px' }}
                  />
                </Card>
              </Col>
            );
          })
        ) : (
          !historyLoading && (
            <Col span={24}>
              <Card title="历史数据趋势">
                <div style={{ textAlign: 'center', padding: '50px', color: '#999' }}>
                  暂无历史数据
                </div>
              </Card>
            </Col>
          )
        )}
      </Row>
    </PageContainer>
  );
};

export default Welcome;