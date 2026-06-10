import { getProvinceList, getCityList, getAreaList, getStreetList, updateRegion } from '@/services/backend/quyukongzhiqi';
import { ModalForm, ProFormText, ProFormTextArea, ProFormSelect } from '@ant-design/pro-components';
import '@umijs/max';
import { message } from 'antd';
import React, { useState, useEffect } from 'react';

interface Props {
  visible: boolean;
  onVisibleChange: (visible: boolean) => void;
  onSubmitSuccess: () => void;
  values: API.RegionListVO;
}

/**
 * 更新区域弹窗
 * @param props
 * @constructor
 */
const UpdateModal: React.FC<Props> = (props) => {
  const { visible, onVisibleChange, onSubmitSuccess, values } = props;
  const [provinces, setProvinces] = useState<API.Province[]>([]);
  const [cities, setCities] = useState<API.City[]>([]);
  const [areas, setAreas] = useState<API.Area[]>([]);
  const [streets, setStreets] = useState<API.Street[]>([]);
  const [selectedProvince, setSelectedProvince] = useState<number>();
  const [selectedCity, setSelectedCity] = useState<number>();
  const [selectedArea, setSelectedArea] = useState<number>();

  // 初始化数据
  useEffect(() => {
    if (visible && values) {
      setSelectedProvince(values.provinceId);
      setSelectedCity(values.cityId);
      setSelectedArea(values.areaId);
      
      // 获取省份列表
      const fetchProvinces = async () => {
        try {
          const { data, code } = await getProvinceList();
          if (code === 0) {
            setProvinces(data || []);
          }
        } catch (error) {
          console.error('获取省份列表失败:', error);
        }
      };
      
      fetchProvinces();
      
      // 如果有省份ID，获取城市列表
      if (values.provinceId) {
        fetchCities(values.provinceId);
      }
      
      // 如果有城市ID，获取区县列表
      if (values.cityId) {
        fetchAreas(values.cityId);
      }
      
      // 如果有区县ID，获取街道列表
      if (values.areaId) {
        fetchStreets(values.areaId);
      }
    }
  }, [visible, values]);

  // 获取城市列表
  const fetchCities = async (provinceId: number) => {
    try {
      const { data, code } = await getCityList({ id: provinceId });
      if (code === 0) {
        setCities(data || []);
      }
    } catch (error) {
      console.error('获取城市列表失败:', error);
    }
  };

  // 获取区县列表
  const fetchAreas = async (cityId: number) => {
    try {
      const { data, code } = await getAreaList({ id: cityId });
      if (code === 0) {
        setAreas(data || []);
      }
    } catch (error) {
      console.error('获取区县列表失败:', error);
    }
  };

  // 获取街道列表
  const fetchStreets = async (areaId: number) => {
    try {
      const { data, code } = await getStreetList({ id: areaId });
      if (code === 0) {
        setStreets(data || []);
      }
    } catch (error) {
      console.error('获取街道列表失败:', error);
    }
  };

  /**
   * 提交
   *
   * @param formValues
   */
  const doSubmit = async (formValues: any) => {
    try {
      const { code, message: msg } = await updateRegion({
        id: values.id,
        ...formValues,
      });
      if (code === 0) {
        message.success('更新成功');
        onSubmitSuccess();
      } else {
        message.error(msg || '更新失败');
      }
    } catch (error: any) {
      message.error('更新失败，' + error.message);
    }
  };

  return (
    <ModalForm
      title={'更新区域'}
      width={600}
      open={visible}
      onOpenChange={onVisibleChange}
      onFinish={doSubmit}
      initialValues={values}
      modalProps={{
        destroyOnClose: true,
        onCancel: () => {
          // 重置状态
          setSelectedProvince(undefined);
          setSelectedCity(undefined);
          setSelectedArea(undefined);
          setCities([]);
          setAreas([]);
          setStreets([]);
        },
      }}
    >
      <ProFormText
        name="name"
        label="区域名称"
        placeholder="请输入区域名称"
        rules={[
          {
            required: true,
            message: '请输入区域名称',
          },
        ]}
      />
      <ProFormTextArea
        name="description"
        label="描述"
        placeholder="请输入区域描述"
      />
      <ProFormSelect
        name="provinceId"
        label="省份"
        placeholder="请选择省份"
        options={provinces.map((province) => ({
          label: province.name,
          value: province.id,
        }))}
        fieldProps={{
          onChange: (value: number) => {
            setSelectedProvince(value);
            setSelectedCity(undefined);
            setSelectedArea(undefined);
            if (value) {
              fetchCities(value);
            } else {
              setCities([]);
              setAreas([]);
              setStreets([]);
            }
          },
        }}
      />
      <ProFormSelect
        name="cityId"
        label="城市"
        placeholder="请选择城市"
        disabled={!selectedProvince}
        options={cities.map((city) => ({
          label: city.name,
          value: city.id,
        }))}
        fieldProps={{
          onChange: (value: number) => {
            setSelectedCity(value);
            setSelectedArea(undefined);
            if (value) {
              fetchAreas(value);
            } else {
              setAreas([]);
              setStreets([]);
            }
          },
        }}
      />
      <ProFormSelect
        name="areaId"
        label="区县"
        placeholder="请选择区县"
        disabled={!selectedCity}
        options={areas.map((area) => ({
          label: area.name,
          value: area.id,
        }))}
        fieldProps={{
          onChange: (value: number) => {
            setSelectedArea(value);
            if (value) {
              fetchStreets(value);
            } else {
              setStreets([]);
            }
          },
        }}
      />
      <ProFormSelect
        name="streetId"
        label="街道"
        placeholder="请选择街道"
        disabled={!selectedArea}
        options={streets.map((street) => ({
          label: street.name,
          value: street.id,
        }))}
      />
    </ModalForm>
  );
};

export default UpdateModal;