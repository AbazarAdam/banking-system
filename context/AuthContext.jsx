import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { router } from 'expo-router';
import { setUnauthorizedHandler, userApi } from '../services/api';

const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [session, setSession] = useState({ token: null, userId: null, role: null });
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const logout = useCallback(async (redirect = true) => {
    await AsyncStorage.multiRemove(['token', 'userId', 'role']);
    setSession({ token: null, userId: null, role: null });
    setUser(null);
    if (redirect) router.replace('/login');
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => logout());
    (async () => {
      const values = await AsyncStorage.multiGet(['token', 'userId', 'role']);
      const restored = Object.fromEntries(values);
      if (restored.token && restored.userId && restored.role === 'USER') {
        setSession(restored);
        try { setUser((await userApi.get(restored.userId)).data); } catch { setUser(null); }
      } else if (restored.role && restored.role !== 'USER') {
        await logout(false);
      }
      setLoading(false);
    })();
    return () => setUnauthorizedHandler(null);
  }, [logout]);

  const login = async (data) => {
    if (data.role !== 'USER') throw new Error('Only USER accounts can access the mobile app.');
    await AsyncStorage.multiSet([['token', data.token], ['userId', String(data.userId)], ['role', data.role]]);
    setSession({ token: data.token, userId: String(data.userId), role: data.role });
    try { setUser((await userApi.get(data.userId)).data); } catch { setUser(null); }
  };

  return <AuthContext.Provider value={{ ...session, user, loading, login, logout, setUser }}>{children}</AuthContext.Provider>;
}
export const useAuth = () => useContext(AuthContext);