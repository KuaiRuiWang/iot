# Apache ECharts 使用指南

## 1. 安装

```bash
npm install echarts
```

## 2. 基本使用

### 2.1 导入 ECharts

```typescript
import * as echarts from 'echarts';
```

### 2.2 创建图表容器

```tsx
const chartRef = useRef<HTMLDivElement>(null);

// 在JSX中
<div ref={chartRef} style={{ width: '100%', height: '400px' }} />
```

### 2.3 初始化图表

```typescript
useEffect(() => {
  if (chartRef.current) {
    const chart = echarts.init(chartRef.current);
    
    const option = {
      title: {
        text: '图表标题'
      },
      tooltip: {},
      xAxis: {
        data: ['衬衫', '羊毛衫', '雪纺衫', '裤子', '高跟鞋', '袜子']
      },
      yAxis: {},
      series: [{
        name: '销量',
        type: 'bar',
        data: [5, 20, 36, 10, 10, 20]
      }]
    };
    
    chart.setOption(option);
    
    // 响应式处理
    const handleResize = () => {
      chart.resize();
    };
    window.addEventListener('resize', handleResize);
    
    // 清理函数
    return () => {
      window.removeEventListener('resize', handleResize);
      chart.dispose();
    };
  }
}, []);
```

## 3. 常用图表类型

### 3.1 折线图

```typescript
const lineOption = {
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  },
  yAxis: {
    type: 'value'
  },
  series: [{
    data: [820, 932, 901, 934, 1290, 1330, 1320],
    type: 'line'
  }]
};
```

### 3.2 柱状图

```typescript
const barOption = {
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  },
  yAxis: {
    type: 'value'
  },
  series: [{
    data: [120, 200, 150, 80, 70, 110, 130],
    type: 'bar'
  }]
};
```

### 3.3 饼图

```typescript
const pieOption = {
  title: {
    text: '某站点用户访问来源',
    left: 'center'
  },
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [{
    name: '访问来源',
    type: 'pie',
    radius: '50%',
    data: [
      { value: 1048, name: '搜索引擎' },
      { value: 735, name: '直接访问' },
      { value: 580, name: '邮件营销' },
      { value: 484, name: '联盟广告' },
      { value: 300, name: '视频广告' }
    ]
  }]
};
```

## 4. 响应式设计

```typescript
// 监听窗口大小变化
const handleResize = () => {
  chart.resize();
};
window.addEventListener('resize', handleResize);

// 组件卸载时清理
return () => {
  window.removeEventListener('resize', handleResize);
  chart.dispose();
};
```

## 5. 主题定制

```typescript
// 使用内置主题
const chart = echarts.init(chartRef.current, 'dark');

// 或者自定义主题
echarts.registerTheme('myTheme', {
  color: ['#c23531', '#2f4554', '#61a0a8']
});
const chart = echarts.init(chartRef.current, 'myTheme');
```

## 6. 数据更新

```typescript
// 更新数据
const updateData = () => {
  const newOption = {
    series: [{
      data: [Math.random() * 100, Math.random() * 100, Math.random() * 100]
    }]
  };
  chart.setOption(newOption);
};
```

## 7. 事件处理

```typescript
// 添加点击事件
chart.on('click', (params) => {
  console.log('点击了：', params.name, params.value);
});

// 添加鼠标悬停事件
chart.on('mouseover', (params) => {
  console.log('悬停在：', params.name);
});
```

## 8. 最佳实践

1. **性能优化**：对于大数据量，使用数据采样或分页加载
2. **响应式**：始终添加 resize 事件监听
3. **内存管理**：组件卸载时调用 `chart.dispose()`
4. **主题一致性**：使用统一的颜色主题
5. **交互体验**：添加适当的 tooltip 和 legend

## 9. 更多资源

- [ECharts 官方文档](https://echarts.apache.org/zh/index.html)
- [ECharts 配置项手册](https://echarts.apache.org/zh/option.html)
- [ECharts 示例](https://echarts.apache.org/examples/zh/index.html)