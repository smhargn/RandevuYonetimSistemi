import React, { createContext, useContext, useState, useEffect } from 'react';
import { businessApi, userApi } from '../api/api';

const AuthContext = createContext(null);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [userType, setUserType] = useState(null); // 'business' or 'user'
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check if user is logged in on mount
    const token = localStorage.getItem('token');
    const storedUserType = localStorage.getItem('userType');
    const storedUser = localStorage.getItem('user');

    if (token && storedUserType && storedUser) {
      try {
        setUserType(storedUserType);
        setUser(JSON.parse(storedUser));
      } catch (e) {
        // Clear invalid stored data
        localStorage.clear();
      }
    }
    setLoading(false);
  }, []);

  // Business login
  const businessLogin = async (email, password) => {
    try {
      const response = await businessApi.login({ email, password });
      const { token, id, name, email: userEmail, businessCode } = response.data;
      
      const business = { id, name, email: userEmail, businessCode };
      
      localStorage.setItem('token', token);
      localStorage.setItem('userType', 'business');
      localStorage.setItem('user', JSON.stringify(business));
      
      setUserType('business');
      setUser(business);
      return { success: true };
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Giriş başarısız' 
      };
    }
  };

  // Business register
  const businessRegister = async (businessData) => {
    try {
      const response = await businessApi.register(businessData);
      const { token, id, name, email: userEmail, businessCode } = response.data;
      
      const business = { id, name, email: userEmail, businessCode };
      
      localStorage.setItem('token', token);
      localStorage.setItem('userType', 'business');
      localStorage.setItem('user', JSON.stringify(business));
      
      setUserType('business');
      setUser(business);
      return { success: true, businessCode };
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Kayıt başarısız' 
      };
    }
  };

  // User login
  const userLogin = async (loginData) => {
    try {
      const response = await userApi.login(loginData);
      // Backend'den AuthResponse döner (token + user bilgileri)
      const { token, id, name, email, phoneNumber, businessCode, businessName } = response.data;

      const user = { id, name, email, phoneNumber, businessCode, businessName };

      localStorage.setItem('token', token);
      localStorage.setItem('userType', 'user');
      localStorage.setItem('userBusinessCode', businessCode); // Ayrı sakla
      localStorage.setItem('user', JSON.stringify(user));

      setUserType('user');
      setUser(user);
      return { success: true };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || 'Giriş başarısız. Lütfen bilgilerinizi kontrol edin.'
      };
    }
  };

  // Logout
  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userType');
    localStorage.removeItem('user');
    localStorage.removeItem('userBusinessCode');
    setUser(null);
    setUserType(null);
  };

  // Update user profile
  const updateUserProfile = async (profileData) => {
    try {
      const response = await userApi.updateProfile(profileData);
      const updatedUser = response.data;

      localStorage.setItem('user', JSON.stringify(updatedUser));
      setUser(updatedUser);
      return { success: true, data: updatedUser };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || 'Profil güncelleme başarısız'
      };
    }
  };

  const value = {
    user,
    userType,
    loading,
    businessLogin,
    businessRegister,
    userLogin,
    logout,
    updateUserProfile,
    isAuthenticated: !!user,
    isBusiness: userType === 'business',
    isUser: userType === 'user',
  };

  return (
    <AuthContext.Provider value={value}>
      {!loading && children}
    </AuthContext.Provider>
  );
};
