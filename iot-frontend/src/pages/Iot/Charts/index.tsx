import React, { useEffect, useRef } from 'react';
import { PageContainer } from '@ant-design/pro-components';
import { Card, Row, Col } from 'antd';
import * as echarts from 'echarts';

const ChartsPage: React.FC = () => {
  const lineChartRef = useRef<HTMLDivElement>(null);
  const barChartRef = useRef<HTMLDivElement>(null);
  const pieChartRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    // 折线图
    if (lineChartRef.current) {
      const lineChart = echarts.init(lineChartRef.current);
      const lineOption = {
        title: {
          text: '设备数据趋势图'
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['温度', '湿度']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '温度',
            type: 'line',
            stack: 'Total',
            data: [20, 22, 25, 28, 30, 26, 23]
          },
          {
            name: '湿度',
            type: 'line',
            stack: 'Total',
            data: [45, 48, 52, 55, 58, 50, 47]
          }
        ]
      };
      lineChart.setOption(lineOption);

      // 响应式处理
      const handleResize = () => {
        lineChart.resize();
      };
      window.addEventListener('resize', handleResize);

      return () => {
        window.removeEventListener('resize', handleResize);
        lineChart.dispose();
      };
    }
  }, []);

  useEffect(() => {
    // 柱状图
    if (barChartRef.current) {
      const barChart = echarts.init(barChartRef.current);
      const barOption = {
        title: {
          text: '设备状态统计'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            data: ['在线', '离线', '故障', '维护'],
            axisTick: {
              alignWithLabel: true
            }
          }
        ],
        yAxis: [
          {
            type: 'value'
          }
        ],
        series: [
          {
            name: '设备数量',
            type: 'bar',
            barWidth: '60%',
            data: [120, 15, 8, 5],
            itemStyle: {
              color: function(params: any) {
                const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666'];
                return colors[params.dataIndex];
              }
            }
          }
        ]
      };
      barChart.setOption(barOption);

      const handleResize = () => {
        barChart.resize();
      };
      window.addEventListener('resize', handleResize);

      return () => {
        window.removeEventListener('resize', handleResize);
        barChart.dispose();
      };
    }
  }, []);

  useEffect(() => {
    // 饼图
    if (pieChartRef.current) {
      const pieChart = echarts.init(pieChartRef.current);
      const pieOption = {
        title: {
          text: '设备类型分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '设备类型',
            type: 'pie',
            radius: '50%',
            data: [
              { value: 1048, name: '传感器' },
              { value: 735, name: '控制器' },
              { value: 580, name: '执行器' },
              { value: 484, name: '网关' },
              { value: 300, name: '其他' }
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      };
      pieChart.setOption(pieOption);

      const handleResize = () => {
        pieChart.resize();
      };
      window.addEventListener('resize', handleResize);

      return () => {
        window.removeEventListener('resize', handleResize);
        pieChart.dispose();
      };
    }
  }, []);

  return (
    <PageContainer
      header={{
        title: 'ECharts 图表示例',
        breadcrumb: {
          items: [
            {
              path: '/iot',
              title: 'IoT管理',
            },
            {
              title: '图表展示',
            },
          ],
        },
      }}
    >
      <Row gutter={[16, 16]}>
        <Col span={24}>
          <Card title="折线图 - 设备数据趋势">
            <div ref={lineChartRef} style={{ width: '100%', height: '400px' }} />
          </Card>
        </Col>
        <Col span={12}>
          <Card title="柱状图 - 设备状态统计">
            <div ref={barChartRef} style={{ width: '100%', height: '300px' }} />
          </Card>
        </Col>
        <Col span={12}>
          <Card title="饼图 - 设备类型分布">
            <div ref={pieChartRef} style={{ width: '100%', height: '300px' }} />
          </Card>
        </Col>
      </Row>
    </PageContainer>
  );
};

export default ChartsPage;