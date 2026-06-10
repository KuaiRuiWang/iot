// @ts-ignore
/* eslint-disable */
// 用户控制器 - 重新导出用户接口函数
import {
  addUser,
  deleteUser,
  getUserById,
  getLoginUser,
  getUserVoById,
  listUserByPage,
  listUserVoByPage,
  userLogin,
  userLoginByWxOpen,
  userLogout,
  userRegister,
  updateUser,
  updateMyUser,
} from '../backend/yonghujiekou';

// 重新导出函数，使用项目中期望的函数名
export const addUserUsingPost = addUser;
export const deleteUserUsingPost = deleteUser;
export const getUserByIdUsingGet = getUserById;
export const getLoginUserUsingGet = getLoginUser;
export const getUserVOByIdUsingGet = getUserVoById;
export const listUserByPageUsingPost = listUserByPage;
export const listUserVOByPageUsingPost = listUserVoByPage;
export const userLoginUsingPost = userLogin;
export const userLoginByWxOpenUsingGet = userLoginByWxOpen;
export const userLogoutUsingPost = userLogout;
export const userRegisterUsingPost = userRegister;
export const updateUserUsingPost = updateUser;
export const updateMyUserUsingPost = updateMyUser;