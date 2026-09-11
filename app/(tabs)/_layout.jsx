import { Tabs, Redirect } from 'expo-router';
import { useAuth } from '../../context/AuthContext';
import { colors } from '../../constants/theme';
export default function TabsLayout() {
  const { token, loading, role } = useAuth();
  if (loading) return null;
  if (!token || role !== 'USER') return <Redirect href="/login" />;
  return <Tabs screenOptions={{ headerShown: false, tabBarActiveTintColor: colors.teal, tabBarInactiveTintColor: colors.muted, tabBarLabelStyle: { fontSize: 11, fontWeight: '600' }, tabBarStyle: { height: 68, paddingBottom: 8, paddingTop: 6 } }}><Tabs.Screen name="dashboard" options={{ title: 'Home' }} /><Tabs.Screen name="accounts" options={{ title: 'Accounts' }} /><Tabs.Screen name="transfer" options={{ title: 'Transfer' }} /><Tabs.Screen name="transactions" options={{ title: 'Activity' }} /><Tabs.Screen name="profile" options={{ title: 'Profile' }} /></Tabs>;
}