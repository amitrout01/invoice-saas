import React, { createContext, useState, useEffect } from 'react';
import * as SecureStore from 'expo-secure-store';
import api from '../services/api';

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [userToken, setUserToken] = useState(null);
  const [userInfo, setUserInfo] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    checkToken();
  }, []);

  const checkToken = async () => {
    try {
      const token = await SecureStore.getItemAsync('user_token');
      const mobile = await SecureStore.getItemAsync('user_mobile');
      if (token) {
        setUserToken(token);
        setUserInfo({ mobile });
      }
    } catch (e) {
      console.log('Failed to check token:', e);
    } finally {
      setIsLoading(false);
    }
  };

  const loginWithToken = async (token, mobile) => {
    try {
      await SecureStore.setItemAsync('user_token', token);
      if (mobile) await SecureStore.setItemAsync('user_mobile', mobile);
      setUserToken(token);
      setUserInfo({ mobile });
    } catch (e) {
      console.log('Error saving auth state:', e);
    }
  };

  const logout = async () => {
    try {
      await SecureStore.deleteItemAsync('user_token');
      await SecureStore.deleteItemAsync('user_mobile');
      setUserToken(null);
      setUserInfo(null);
    } catch (e) {
      console.log('Error clearing auth:', e);
    }
  };

  return (
    <AuthContext.Provider value={{ userToken, userInfo, isLoading, loginWithToken, logout }}>
      {children}
    </AuthContext.Provider>
  );
};
